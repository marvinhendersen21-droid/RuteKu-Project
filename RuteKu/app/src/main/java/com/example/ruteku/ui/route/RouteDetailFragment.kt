package com.example.ruteku.ui.route

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.ruteku.R
import com.example.ruteku.data.api.ApiClient
import com.example.ruteku.data.model.BasicResponse
import com.example.ruteku.data.model.RouteResult
import com.example.ruteku.databinding.FragmentRouteDetailBinding
import com.example.ruteku.utils.RouteDataHolder
import com.example.ruteku.utils.SessionManager
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RouteDetailFragment : Fragment(R.layout.fragment_route_detail) {

    private var _binding: FragmentRouteDetailBinding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager
    private var route: RouteResult? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentRouteDetailBinding.bind(view)
        sessionManager = SessionManager(requireContext())

        route = RouteDataHolder.selectedRoute

        if (route == null) {
            Toast.makeText(
                requireContext(),
                "Data detail rute tidak tersedia",
                Toast.LENGTH_SHORT
            ).show()

            requireActivity().onBackPressedDispatcher.onBackPressed()
            return
        }

        showRouteDetail(route!!)

        binding.btnAddFavorite.setOnClickListener {
            val selectedRoute = route

            if (selectedRoute == null) {
                Toast.makeText(
                    requireContext(),
                    "Data rute tidak tersedia",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            addRouteToFavorite(selectedRoute)
        }
    }

    private fun showRouteDetail(route: RouteResult) {
        binding.txtRouteTitle.text = "${route.origin} → ${route.destination}"
        binding.txtEstimatedTime.text = "${route.estimated_time_minute} menit"

        binding.txtTransitCount.text = if (route.transit_count == 0) {
            "Langsung"
        } else {
            "${route.transit_count} Transit"
        }

        binding.txtTransportSummary.text = route.segments
            .joinToString(" → ") { segment ->
                segment.transport_type
            }

        binding.txtSteps.text = route.steps
            .mapIndexed { index, step ->
                "${index + 1}. $step"
            }
            .joinToString("\n\n")

        binding.containerSegments.removeAllViews()

        route.segments.forEachIndexed { index, segment ->
            val segmentText = StringBuilder()

            segmentText.append("${index + 1}. ${segment.transport_type}\n\n")

            if (segment.segment_type == "walk") {
                segmentText.append("${segment.from} → ${segment.to}\n")
                segmentText.append("Jarak: ${segment.distance_meter ?: 0} meter\n")
                segmentText.append("Estimasi jalan kaki: ${segment.walking_time_minute ?: 0} menit\n\n")
                segmentText.append(segment.instruction)
            } else {
                segmentText.append("${segment.line_name ?: "-"}\n")
                segmentText.append("Arah: ${segment.direction ?: "-"}\n")
                segmentText.append("${segment.from} → ${segment.to}\n")

                val stopNames = segment.stops
                    ?.joinToString("\n") { stop ->
                        "• ${stop.name}"
                    }
                    ?: "Tidak ada data pemberhentian"

                segmentText.append("\nPemberhentian yang dilewati:\n")
                segmentText.append(stopNames)
            }

            addSegmentView(segmentText.toString())
        }
    }

    private fun addSegmentView(text: String) {
        val textView = TextView(requireContext())

        textView.text = text
        textView.textSize = 15f
        textView.setTextColor(resources.getColor(R.color.dark_text, null))
        textView.setLineSpacing(4f, 1f)
        textView.setPadding(
            dpToPx(18),
            dpToPx(18),
            dpToPx(18),
            dpToPx(18)
        )
        textView.setBackgroundResource(R.drawable.bg_profile_menu_card)

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        params.setMargins(0, 0, 0, dpToPx(16))
        textView.layoutParams = params

        binding.containerSegments.addView(textView)
    }

    private fun addRouteToFavorite(route: RouteResult) {
        val userId = sessionManager.getUserId()

        if (userId == 0) {
            Toast.makeText(
                requireContext(),
                "Session user tidak ditemukan. Silakan login ulang.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val transportSummary = route.segments.joinToString(" → ") { segment ->
            segment.transport_type
        }

        val routeJson = Gson().toJson(route)

        binding.btnAddFavorite.isEnabled = false
        binding.btnAddFavorite.text = "Menyimpan..."

        ApiClient.apiService.addFavoriteRoute(
            userId = userId,
            origin = route.origin,
            destination = route.destination,
            estimatedTimeMinute = route.estimated_time_minute,
            transitCount = route.transit_count,
            transportSummary = transportSummary,
            routeJson = routeJson
        ).enqueue(object : Callback<BasicResponse> {
            override fun onResponse(
                call: Call<BasicResponse>,
                response: Response<BasicResponse>
            ) {
                binding.btnAddFavorite.isEnabled = true
                binding.btnAddFavorite.text = "☆ Tambah ke Favorit"

                if (response.isSuccessful && response.body()?.success == true) {
                    Toast.makeText(
                        requireContext(),
                        response.body()?.message ?: "Rute berhasil ditambahkan ke favorit",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        requireContext(),
                        response.body()?.message ?: "Gagal menambahkan favorit",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<BasicResponse>, t: Throwable) {
                binding.btnAddFavorite.isEnabled = true
                binding.btnAddFavorite.text = "☆ Tambah ke Favorit"

                Toast.makeText(
                    requireContext(),
                    "Gagal terhubung ke server: ${t.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        })
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}