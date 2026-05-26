package com.example.ruteku.ui.route

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.ruteku.MainActivity
import com.example.ruteku.R
import com.example.ruteku.data.api.ApiClient
import com.example.ruteku.data.model.RoutePoint
import com.example.ruteku.data.model.RouteResult
import com.example.ruteku.data.model.RouteSearchResponse
import com.example.ruteku.databinding.FragmentRouteBinding
import com.example.ruteku.utils.RouteDataHolder
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.Dash
import com.google.android.gms.maps.model.Gap
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.PolylineOptions
import com.google.android.material.bottomsheet.BottomSheetBehavior
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RouteFragment : Fragment(R.layout.fragment_route) {

    private var _binding: FragmentRouteBinding? = null
    private val binding get() = _binding!!

    private var googleMap: GoogleMap? = null
    private lateinit var bottomSheetBehavior: BottomSheetBehavior<LinearLayout>

    private var originArg: String = ""
    private var destinationArg: String = ""
    private var showResultArg: Boolean = false

    private var currentRoute: RouteResult? = null
    private var userLatLng: LatLng? = null

    private val locationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                showUserLocation()
            } else {
                Toast.makeText(
                    requireContext(),
                    "Izin lokasi diperlukan untuk menampilkan lokasi Anda",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    companion object {
        private const val ARG_ORIGIN = "origin"
        private const val ARG_DESTINATION = "destination"
        private const val ARG_SHOW_RESULT = "show_result"

        fun newInstance(
            origin: String,
            destination: String,
            showResult: Boolean
        ): RouteFragment {
            val fragment = RouteFragment()
            val bundle = Bundle()

            bundle.putString(ARG_ORIGIN, origin)
            bundle.putString(ARG_DESTINATION, destination)
            bundle.putBoolean(ARG_SHOW_RESULT, showResult)

            fragment.arguments = bundle
            return fragment
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        originArg = arguments?.getString(ARG_ORIGIN).orEmpty()
        destinationArg = arguments?.getString(ARG_DESTINATION).orEmpty()
        showResultArg = arguments?.getBoolean(ARG_SHOW_RESULT, false) ?: false
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentRouteBinding.bind(view)

        setupInitialState()
        setupBottomSheet()
        setupInputFromArguments()
        setupClickListeners()
        setupMap()
    }

    private fun setupInitialState() {
        binding.progressRoute.visibility = View.GONE
        binding.cardRouteResult.visibility = View.GONE
    }

    private fun setupBottomSheet() {
        bottomSheetBehavior = BottomSheetBehavior.from(binding.cardRouteResult)

        bottomSheetBehavior.peekHeight = dpToPx(126)
        bottomSheetBehavior.isHideable = true
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN

        bottomSheetBehavior.addBottomSheetCallback(
            object : BottomSheetBehavior.BottomSheetCallback() {
                override fun onStateChanged(bottomSheet: View, newState: Int) {
                    googleMap?.setPadding(
                        0,
                        dpToPx(145),
                        0,
                        dpToPx(24)
                    )
                }

                override fun onSlide(bottomSheet: View, slideOffset: Float) {
                    // Tidak perlu aksi khusus
                }
            }
        )
    }

    private fun setupInputFromArguments() {
        if (originArg.isNotBlank()) {
            binding.edtOrigin.setText(originArg)
        }

        if (destinationArg.isNotBlank()) {
            binding.edtDestination.setText(destinationArg)
        }
    }

    private fun setupClickListeners() {
        binding.btnSearchRoute.setOnClickListener {
            val origin = binding.edtOrigin.text.toString().trim()
            val destination = binding.edtDestination.text.toString().trim()

            if (origin.isEmpty()) {
                binding.edtOrigin.error = "Lokasi awal wajib diisi"
                return@setOnClickListener
            }

            if (destination.isEmpty()) {
                binding.edtDestination.error = "Tujuan wajib diisi"
                return@setOnClickListener
            }

            searchRoute(origin, destination)
        }

        binding.btnSeeDetail.setOnClickListener {
            val route = currentRoute

            if (route == null) {
                Toast.makeText(
                    requireContext(),
                    "Data detail rute belum tersedia",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            RouteDataHolder.selectedRoute = route
            (activity as MainActivity).openRouteDetail()
        }
    }

    private fun setupMap() {
        val mapFragment = childFragmentManager
            .findFragmentById(R.id.mapFragment) as? SupportMapFragment

        if (mapFragment == null) {
            Toast.makeText(
                requireContext(),
                "Map tidak ditemukan",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        mapFragment.getMapAsync { map ->
            googleMap = map

            val jakarta = LatLng(-6.2088, 106.8456)

            map.moveCamera(
                CameraUpdateFactory.newLatLngZoom(jakarta, 11f)
            )

            map.uiSettings.isZoomControlsEnabled = true
            map.uiSettings.isCompassEnabled = true
            map.uiSettings.isMapToolbarEnabled = true

            // Jangan pakai padding bawah besar, nanti logo Google dan tombol zoom naik ke tengah.
            map.setPadding(
                0,
                dpToPx(145),
                0,
                dpToPx(24)
            )

            checkLocationPermission()

            if (
                showResultArg &&
                originArg.isNotBlank() &&
                destinationArg.isNotBlank()
            ) {
                searchRoute(originArg, destinationArg)
            }
        }
    }

    private fun checkLocationPermission() {
        val fineLocationGranted = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseLocationGranted = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (fineLocationGranted || coarseLocationGranted) {
            showUserLocation()
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    @SuppressLint("MissingPermission")
    private fun showUserLocation() {
        val map = googleMap ?: return

        val fineLocationGranted = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseLocationGranted = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!fineLocationGranted && !coarseLocationGranted) return

        map.isMyLocationEnabled = true

        val fusedLocationClient =
            LocationServices.getFusedLocationProviderClient(requireActivity())

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                if (_binding == null) return@addOnSuccessListener

                if (location != null) {
                    userLatLng = LatLng(location.latitude, location.longitude)

                    addUserLocationMarker()

                    map.animateCamera(
                        CameraUpdateFactory.newLatLngZoom(userLatLng!!, 15f)
                    )

                    if (binding.edtOrigin.text.toString().trim().isEmpty()) {
                        binding.edtOrigin.setText("Lokasi Saya")
                    }
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Lokasi belum tersedia. Pastikan GPS aktif.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .addOnFailureListener {
                Toast.makeText(
                    requireContext(),
                    "Gagal mengambil lokasi saat ini",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun addUserLocationMarker() {
        val map = googleMap ?: return
        val location = userLatLng ?: return

        map.addMarker(
            MarkerOptions()
                .position(location)
                .title("Lokasi Anda")
        )
    }

    private fun searchRoute(origin: String, destination: String) {
        binding.progressRoute.visibility = View.VISIBLE
        binding.cardRouteResult.visibility = View.GONE
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN

        binding.btnSearchRoute.isEnabled = false
        binding.btnSearchRoute.text = "Mencari..."

        currentRoute = null
        googleMap?.clear()
        addUserLocationMarker()

        ApiClient.apiService.searchRoute(origin, destination)
            .enqueue(object : Callback<RouteSearchResponse> {
                override fun onResponse(
                    call: Call<RouteSearchResponse>,
                    response: Response<RouteSearchResponse>
                ) {
                    binding.progressRoute.visibility = View.GONE
                    binding.btnSearchRoute.isEnabled = true
                    binding.btnSearchRoute.text = "Cari Rute"

                    if (response.isSuccessful && response.body()?.success == true) {
                        val route = response.body()?.route

                        if (route != null) {
                            currentRoute = route
                            showRouteResult(route)
                            drawRouteOnMap(route)
                        } else {
                            showRouteNotFound(origin, destination)
                        }
                    } else {
                        Toast.makeText(
                            requireContext(),
                            response.body()?.message ?: "Rute tidak ditemukan",
                            Toast.LENGTH_SHORT
                        ).show()

                        showRouteNotFound(origin, destination)
                    }
                }

                override fun onFailure(
                    call: Call<RouteSearchResponse>,
                    t: Throwable
                ) {
                    binding.progressRoute.visibility = View.GONE
                    binding.btnSearchRoute.isEnabled = true
                    binding.btnSearchRoute.text = "Cari Rute"

                    Toast.makeText(
                        requireContext(),
                        "Gagal terhubung ke server: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()

                    showRouteNotFound(origin, destination)
                }
            })
    }

    private fun showRouteResult(route: RouteResult) {
        binding.cardRouteResult.visibility = View.VISIBLE

        // Saat user klik Cari Rute, detail singkat tampil penuh dulu.
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED

        binding.txtRouteTitle.text = "${route.origin} → ${route.destination}"

        binding.txtTransportType.text = route.segments
            .joinToString(" → ") { segment -> segment.transport_type }
            .ifBlank { "Rute" }

        binding.txtTransitCount.text = if (route.transit_count == 0) {
            "Langsung"
        } else {
            "${route.transit_count} Transit"
        }

        binding.txtEstimatedTime.text = "${route.estimated_time_minute} menit"
        binding.txtRouteSteps.text = buildPreviewRouteSteps(route)
    }

    private fun showRouteNotFound(origin: String, destination: String) {
        currentRoute = null

        binding.cardRouteResult.visibility = View.VISIBLE
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_COLLAPSED

        binding.txtRouteTitle.text = "$origin → $destination"
        binding.txtTransportType.text = "Tidak ditemukan"
        binding.txtTransitCount.text = "-"
        binding.txtEstimatedTime.text = "-"
        binding.txtRouteSteps.text =
            "Rute belum tersedia di database. Pastikan data halte/stasiun, jalur, urutan stop, transfer, dan polyline sudah diinput oleh admin."
    }

    private fun buildPreviewRouteSteps(route: RouteResult): String {
        val maxPreviewSteps = 3

        val allSteps = if (route.steps.isNotEmpty()) {
            route.steps
        } else {
            route.segments.map { segment ->
                val builder = StringBuilder()

                if (segment.segment_type == "walk") {
                    builder.append("Jalan kaki dari ${segment.from} ke ${segment.to}")

                    val distance = segment.distance_meter ?: 0
                    val walkingTime = segment.walking_time_minute ?: 0

                    if (distance > 0) {
                        builder.append(" sejauh $distance meter")
                    }

                    if (walkingTime > 0) {
                        builder.append(", sekitar $walkingTime menit")
                    }
                } else {
                    builder.append("Naik ${segment.transport_type}")

                    if (!segment.line_name.isNullOrBlank()) {
                        builder.append(" ${segment.line_name}")
                    }

                    if (!segment.direction.isNullOrBlank()) {
                        builder.append(" arah ${segment.direction}")
                    }

                    builder.append(" dari ${segment.from} ke ${segment.to}")
                }

                builder.toString()
            }
        }

        if (allSteps.isEmpty()) {
            return "Belum ada detail langkah rute."
        }

        val previewSteps = allSteps.take(maxPreviewSteps)

        val result = previewSteps
            .mapIndexed { index, step -> "${index + 1}. $step" }
            .joinToString("\n\n")

        val remainingSteps = allSteps.size - maxPreviewSteps

        return if (remainingSteps > 0) {
            "$result\n\n+ $remainingSteps langkah lainnya. Klik Lihat Selengkapnya untuk detail lengkap."
        } else {
            result
        }
    }

    private fun drawRouteOnMap(route: RouteResult) {
        val map = googleMap ?: return

        map.clear()
        addUserLocationMarker()

        val boundsBuilder = LatLngBounds.Builder()
        var hasPoint = false

        userLatLng?.let {
            boundsBuilder.include(it)
            hasPoint = true
        }

        route.segments.forEach { segment ->
            val polylinePoints = segment.polyline.map { point ->
                LatLng(point.lat, point.lng)
            }

            if (polylinePoints.size >= 2) {
                val polylineOptions = PolylineOptions()
                    .addAll(polylinePoints)
                    .width(if (segment.segment_type == "walk") 7f else 9f)
                    .color(getSegmentColor(segment.transport_type))
                    .geodesic(false)

                if (segment.segment_type == "walk") {
                    polylineOptions.pattern(listOf(Dash(16f), Gap(10f)))
                }

                map.addPolyline(polylineOptions)

                polylinePoints.forEach { latLng ->
                    boundsBuilder.include(latLng)
                    hasPoint = true
                }
            }

            segment.stops?.forEach { stop ->
                val latLng = LatLng(stop.lat, stop.lng)

                map.addMarker(
                    MarkerOptions()
                        .position(latLng)
                        .title(stop.name)
                        .snippet(segment.transport_type)
                )

                boundsBuilder.include(latLng)
                hasPoint = true
            }

            if (segment.segment_type == "walk") {
                addWalkingMarkers(
                    points = segment.polyline,
                    from = segment.from,
                    to = segment.to
                )
            }
        }

        if (hasPoint) {
            try {
                val bounds = boundsBuilder.build()

                map.animateCamera(
                    CameraUpdateFactory.newLatLngBounds(
                        bounds,
                        dpToPx(80)
                    )
                )
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Gagal menampilkan rute di maps",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun addWalkingMarkers(
        points: List<RoutePoint>,
        from: String,
        to: String
    ) {
        val map = googleMap ?: return

        if (points.size < 2) return

        val start = points.first()
        val end = points.last()

        map.addMarker(
            MarkerOptions()
                .position(LatLng(start.lat, start.lng))
                .title(from)
                .snippet("Mulai jalan kaki")
        )

        map.addMarker(
            MarkerOptions()
                .position(LatLng(end.lat, end.lng))
                .title(to)
                .snippet("Selesai jalan kaki")
        )
    }

    private fun getSegmentColor(transportType: String): Int {
        return when (transportType.lowercase()) {
            "krl" -> Color.rgb(37, 99, 235)
            "transjakarta" -> Color.rgb(239, 68, 68)
            "mrt" -> Color.rgb(22, 163, 74)
            "lrt" -> Color.rgb(147, 51, 234)
            "jalan kaki", "walk" -> Color.rgb(31, 41, 55)
            else -> Color.rgb(37, 99, 235)
        }
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    override fun onDestroyView() {
        googleMap = null
        _binding = null
        super.onDestroyView()
    }
}