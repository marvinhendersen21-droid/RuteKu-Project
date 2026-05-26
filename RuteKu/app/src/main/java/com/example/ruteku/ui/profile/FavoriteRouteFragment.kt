package com.example.ruteku.ui.profile

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.ruteku.MainActivity
import com.example.ruteku.R
import com.example.ruteku.data.api.ApiClient
import com.example.ruteku.data.model.BasicResponse
import com.example.ruteku.data.model.FavoriteRoute
import com.example.ruteku.data.model.FavoriteRouteResponse
import com.example.ruteku.data.model.RouteResult
import com.example.ruteku.databinding.FragmentFavoriteRouteBinding
import com.example.ruteku.utils.RouteDataHolder
import com.example.ruteku.utils.SessionManager
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class FavoriteRouteFragment : Fragment(R.layout.fragment_favorite_route) {

    private var _binding: FragmentFavoriteRouteBinding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager
    private val gson = Gson()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentFavoriteRouteBinding.bind(view)
        sessionManager = SessionManager(requireContext())

        loadFavoriteRoutes()
    }

    private fun loadFavoriteRoutes() {
        val userId = sessionManager.getUserId()

        if (userId == 0) {
            Toast.makeText(
                requireContext(),
                "Session user tidak ditemukan. Silakan login ulang.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        binding.progressFavorite.visibility = View.VISIBLE
        binding.txtEmptyFavorite.visibility = View.GONE
        binding.containerFavoriteRoutes.removeAllViews()

        ApiClient.apiService.getFavoriteRoutes(userId)
            .enqueue(object : Callback<FavoriteRouteResponse> {
                override fun onResponse(
                    call: Call<FavoriteRouteResponse>,
                    response: Response<FavoriteRouteResponse>
                ) {
                    binding.progressFavorite.visibility = View.GONE

                    if (response.isSuccessful && response.body()?.success == true) {
                        val favorites = response.body()?.favorites ?: emptyList()

                        if (favorites.isEmpty()) {
                            binding.txtEmptyFavorite.visibility = View.VISIBLE
                        } else {
                            binding.txtEmptyFavorite.visibility = View.GONE
                            favorites.forEach { favorite ->
                                addFavoriteCard(favorite)
                            }
                        }
                    } else {
                        Toast.makeText(
                            requireContext(),
                            response.body()?.message ?: "Gagal mengambil data favorit",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<FavoriteRouteResponse>, t: Throwable) {
                    binding.progressFavorite.visibility = View.GONE

                    Toast.makeText(
                        requireContext(),
                        "Gagal terhubung ke server: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }

    private fun addFavoriteCard(favorite: FavoriteRoute) {
        val card = LinearLayout(requireContext())
        card.orientation = LinearLayout.VERTICAL
        card.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16))
        card.setBackgroundResource(R.drawable.bg_profile_menu_card)

        val cardParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        cardParams.setMargins(0, 0, 0, dpToPx(16))
        card.layoutParams = cardParams

        val title = TextView(requireContext())
        title.text = "${favorite.origin} → ${favorite.destination}"
        title.textSize = 16f
        title.setTextColor(resources.getColor(R.color.dark_text, null))
        title.setTypeface(null, android.graphics.Typeface.BOLD)

        val summary = TextView(requireContext())
        summary.text = favorite.transport_summary ?: "Rute transportasi"
        summary.textSize = 13f
        summary.setTextColor(resources.getColor(R.color.gray_text, null))
        summary.setPadding(0, dpToPx(6), 0, 0)

        val info = TextView(requireContext())
        info.text = buildInfoText(favorite)
        info.textSize = 13f
        info.setTextColor(resources.getColor(R.color.blue_primary, null))
        info.setPadding(0, dpToPx(10), 0, 0)
        info.setTypeface(null, android.graphics.Typeface.BOLD)

        val buttonRow = LinearLayout(requireContext())
        buttonRow.orientation = LinearLayout.HORIZONTAL
        buttonRow.setPadding(0, dpToPx(16), 0, 0)

        val btnDetail = TextView(requireContext())
        btnDetail.text = "Lihat Detail"
        btnDetail.gravity = android.view.Gravity.CENTER
        btnDetail.textSize = 14f
        btnDetail.setTypeface(null, android.graphics.Typeface.BOLD)
        btnDetail.setTextColor(resources.getColor(R.color.blue_primary, null))
        btnDetail.setBackgroundResource(R.drawable.bg_outline_blue)

        val btnDetailParams = LinearLayout.LayoutParams(
            0,
            dpToPx(46),
            1f
        )
        btnDetail.layoutParams = btnDetailParams

        val spacer = View(requireContext())
        spacer.layoutParams = LinearLayout.LayoutParams(dpToPx(12), 1)

        val btnDelete = TextView(requireContext())
        btnDelete.text = "Hapus"
        btnDelete.gravity = android.view.Gravity.CENTER
        btnDelete.textSize = 14f
        btnDelete.setTypeface(null, android.graphics.Typeface.BOLD)
        btnDelete.setTextColor(android.graphics.Color.parseColor("#DC2626"))
        btnDelete.setBackgroundResource(R.drawable.bg_delete_small)

        val btnDeleteParams = LinearLayout.LayoutParams(
            dpToPx(90),
            dpToPx(46)
        )
        btnDelete.layoutParams = btnDeleteParams

        btnDetail.setOnClickListener {
            openFavoriteDetail(favorite)
        }

        btnDelete.setOnClickListener {
            deleteFavoriteRoute(favorite.id)
        }

        buttonRow.addView(btnDetail)
        buttonRow.addView(spacer)
        buttonRow.addView(btnDelete)

        card.addView(title)
        card.addView(summary)
        card.addView(info)
        card.addView(buttonRow)

        binding.containerFavoriteRoutes.addView(card)
    }

    private fun buildInfoText(favorite: FavoriteRoute): String {
        val transitText = if (favorite.transit_count == 0) {
            "Langsung"
        } else {
            "${favorite.transit_count} Transit"
        }

        return "${favorite.estimated_time_minute} menit · $transitText"
    }

    private fun openFavoriteDetail(favorite: FavoriteRoute) {
        if (favorite.route_json.isNullOrEmpty()) {
            Toast.makeText(
                requireContext(),
                "Data detail favorit tidak tersedia",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        try {
            val routeResult = gson.fromJson(favorite.route_json, RouteResult::class.java)

            RouteDataHolder.selectedRoute = routeResult
            (activity as MainActivity).openRouteDetail()

        } catch (e: Exception) {
            Toast.makeText(
                requireContext(),
                "Gagal membuka detail favorit",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun deleteFavoriteRoute(favoriteId: Int) {
        val userId = sessionManager.getUserId()

        if (userId == 0) {
            Toast.makeText(
                requireContext(),
                "Session user tidak ditemukan. Silakan login ulang.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        ApiClient.apiService.deleteFavoriteRoute(favoriteId, userId)
            .enqueue(object : Callback<BasicResponse> {
                override fun onResponse(
                    call: Call<BasicResponse>,
                    response: Response<BasicResponse>
                ) {
                    if (response.isSuccessful && response.body()?.success == true) {
                        Toast.makeText(
                            requireContext(),
                            response.body()?.message ?: "Rute favorit berhasil dihapus",
                            Toast.LENGTH_SHORT
                        ).show()

                        loadFavoriteRoutes()
                    } else {
                        Toast.makeText(
                            requireContext(),
                            response.body()?.message ?: "Gagal menghapus favorit",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<BasicResponse>, t: Throwable) {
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