package com.example.ruteku.ui.home

import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.ruteku.MainActivity
import com.example.ruteku.R
import com.example.ruteku.data.api.ApiClient
import com.example.ruteku.data.model.CommunityPost
import com.example.ruteku.data.model.CommunityPostResponse
import com.example.ruteku.databinding.FragmentHomeBinding
import com.example.ruteku.utils.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Calendar

class HomeFragment : Fragment(R.layout.fragment_home) {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager

    private val newsAutoScrollHandler = Handler(Looper.getMainLooper())
    private var currentNewsIndex = 0

    private val newsAutoScrollRunnable = object : Runnable {
        override fun run() {
            if (_binding == null) return

            val childCount = binding.containerNewsCards.childCount

            if (childCount > 0) {
                currentNewsIndex++

                if (currentNewsIndex >= childCount) {
                    currentNewsIndex = 0
                }

                val targetView = binding.containerNewsCards.getChildAt(currentNewsIndex)

                binding.horizontalNews.post {
                    binding.horizontalNews.smoothScrollTo(targetView.left, 0)
                }
            }

            newsAutoScrollHandler.postDelayed(this, 4000)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentHomeBinding.bind(view)
        sessionManager = SessionManager(requireContext())

        setupGreeting()
        setupSearchRoute()
        setupQuickAccess()
        setupSectionActions()
        setupNewsAutoScroll()
        loadRecentCommunityPosts()
    }

    private fun setupGreeting() {
        val fullName = sessionManager.getFullName()

        val firstName = if (fullName.isNotBlank()) {
            fullName.trim().split(" ").first()
        } else {
            "User"
        }

        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

        val greeting = when (hour) {
            in 4..10 -> "Selamat pagi"
            in 11..14 -> "Selamat siang"
            in 15..17 -> "Selamat sore"
            else -> "Selamat malam"
        }

        binding.txtGreeting.text = "$greeting, $firstName"
    }

    private fun setupSearchRoute() {
        binding.btnHomeSearchRoute.setOnClickListener {
            val origin = binding.edtHomeOrigin.text.toString().trim()
            val destination = binding.edtHomeDestination.text.toString().trim()

            if (origin.isEmpty()) {
                binding.edtHomeOrigin.error = "Lokasi awal wajib diisi"
                return@setOnClickListener
            }

            if (destination.isEmpty()) {
                binding.edtHomeDestination.error = "Tujuan wajib diisi"
                return@setOnClickListener
            }

            (activity as MainActivity).openRouteWithSearch(origin, destination)
        }
    }

    private fun setupQuickAccess() {
        binding.menuAllRoutes.setOnClickListener {
            (activity as MainActivity).openRoutePage()
        }

        binding.menuStops.setOnClickListener {
            showComingSoonAlert("Halte/Stasiun")
        }

        binding.menuFavoriteRoute.setOnClickListener {
            (activity as MainActivity).openFavoriteRoutes()
        }

        binding.menuEducationVideo.setOnClickListener {
            showComingSoonAlert("Video Edukasi")
        }
    }

    private fun setupSectionActions() {
        binding.txtSeeAllPopularRoute.setOnClickListener {
            showComingSoonAlert("Rute Populer")
        }

        binding.txtSeeAllNearby.setOnClickListener {
            showComingSoonAlert("Halte/Stasiun Terdekat")
        }

        binding.txtSeeAllCommunity.setOnClickListener {
            (activity as MainActivity).openHubPage()
        }

        binding.txtSeeAllNews.setOnClickListener {
            showComingSoonAlert("Berita Transportasi")
        }

        binding.txtSeeAllTips.setOnClickListener {
            showComingSoonAlert("Tips Perjalanan")
        }
    }

    private fun setupNewsAutoScroll() {
        newsAutoScrollHandler.removeCallbacksAndMessages(null)
        newsAutoScrollHandler.postDelayed(newsAutoScrollRunnable, 4000)
    }

    private fun showComingSoonAlert(featureName: String) {
        AlertDialog.Builder(requireContext())
            .setTitle("Fitur akan datang")
            .setMessage("$featureName sedang dalam tahap pengembangan dan akan tersedia pada versi berikutnya.")
            .setPositiveButton("Oke") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun loadRecentCommunityPosts() {
        val userId = sessionManager.getUserId()

        binding.containerRecentCommunity.removeAllViews()
        binding.txtEmptyCommunity.visibility = View.GONE

        if (userId == 0) {
            binding.txtEmptyCommunity.visibility = View.VISIBLE
            return
        }

        ApiClient.apiService.getCommunityPosts(userId)
            .enqueue(object : Callback<CommunityPostResponse> {
                override fun onResponse(
                    call: Call<CommunityPostResponse>,
                    response: Response<CommunityPostResponse>
                ) {
                    if (_binding == null) return

                    if (response.isSuccessful && response.body()?.success == true) {
                        val posts = response.body()?.posts ?: emptyList()
                        val recentPosts = posts.take(3)

                        binding.containerRecentCommunity.removeAllViews()

                        if (recentPosts.isEmpty()) {
                            binding.txtEmptyCommunity.visibility = View.VISIBLE
                        } else {
                            binding.txtEmptyCommunity.visibility = View.GONE

                            recentPosts.forEach { post ->
                                addRecentCommunityCard(post)
                            }
                        }
                    } else {
                        binding.txtEmptyCommunity.visibility = View.VISIBLE
                    }
                }

                override fun onFailure(
                    call: Call<CommunityPostResponse>,
                    t: Throwable
                ) {
                    if (_binding == null) return
                    binding.txtEmptyCommunity.visibility = View.VISIBLE
                }
            })
    }

    private fun addRecentCommunityCard(post: CommunityPost) {
        val card = LinearLayout(requireContext())
        card.orientation = LinearLayout.VERTICAL
        card.setPadding(
            dpToPx(16),
            dpToPx(14),
            dpToPx(16),
            dpToPx(14)
        )
        card.setBackgroundResource(R.drawable.bg_profile_menu_card)

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(0, dpToPx(12), 0, 0)
        card.layoutParams = params

        val userName = TextView(requireContext())
        userName.text = post.full_name
        userName.textSize = 15f
        userName.setTypeface(null, Typeface.BOLD)
        userName.setTextColor(resources.getColor(R.color.dark_text, null))

        val meta = TextView(requireContext())
        meta.text = "${post.category} · ${post.location}"
        meta.textSize = 12f
        meta.setTextColor(resources.getColor(R.color.blue_primary, null))
        meta.setPadding(0, dpToPx(4), 0, 0)
        meta.setTypeface(null, Typeface.BOLD)

        val content = TextView(requireContext())
        content.text = post.content
        content.textSize = 14f
        content.setTextColor(resources.getColor(R.color.dark_text, null))
        content.setPadding(0, dpToPx(8), 0, 0)
        content.maxLines = 2

        val interaction = TextView(requireContext())
        interaction.text =
            "Like ${post.like_count} · Komentar ${post.comment_count} · Share ${post.share_count}"
        interaction.textSize = 12f
        interaction.setTextColor(resources.getColor(R.color.gray_text, null))
        interaction.setPadding(0, dpToPx(10), 0, 0)

        card.addView(userName)
        card.addView(meta)
        card.addView(content)
        card.addView(interaction)

        binding.containerRecentCommunity.addView(card)
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    override fun onDestroyView() {
        newsAutoScrollHandler.removeCallbacksAndMessages(null)
        super.onDestroyView()
        _binding = null
    }
}