package com.example.ruteku.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.ruteku.MainActivity
import com.example.ruteku.R
import com.example.ruteku.data.api.ApiClient
import com.example.ruteku.data.model.ProfileStatsResponse
import com.example.ruteku.databinding.FragmentProfileBinding
import com.example.ruteku.ui.auth.LoginActivity
import com.example.ruteku.utils.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ProfileFragment : Fragment(R.layout.fragment_profile) {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentProfileBinding.bind(view)
        sessionManager = SessionManager(requireContext())

        showUserData()
        setupClickListeners()
        loadProfileStats()
    }

    private fun showUserData() {
        val fullName = sessionManager.getFullName()
        val email = sessionManager.getEmail()

        binding.txtProfileName.text = if (fullName.isNotBlank()) fullName else "User"
        binding.txtProfileEmail.text = if (email.isNotBlank()) email else "email@example.com"

        val firstName = if (fullName.isNotBlank()) {
            fullName.trim().split(" ").first()
        } else {
            "user"
        }

        binding.txtProfileUsername.text = "@${firstName.lowercase()}"
    }

    private fun setupClickListeners() {
        binding.btnEditProfile.setOnClickListener {
            (activity as MainActivity).openEditProfile()
        }

        binding.menuFavoriteRoute.setOnClickListener {
            (activity as MainActivity).openFavoriteRoute()
        }

        binding.menuRouteHistory.setOnClickListener {
            showComingSoon("Riwayat Rute")
        }

        binding.menuLikedPost.setOnClickListener {
            showComingSoon("Postingan yang Disukai")
        }

        binding.menuChangePassword.setOnClickListener {
            (activity as MainActivity).openChangePassword()
        }

        binding.menuDarkMode.setOnClickListener {
            showComingSoon("Dark Mode")
        }

        binding.menuLanguage.setOnClickListener {
            showComingSoon("Bahasa")
        }

        binding.menuNotification.setOnClickListener {
            showComingSoon("Notifikasi")
        }

        binding.menuPrivacy.setOnClickListener {
            showComingSoon("Privasi")
        }

        binding.menuAbout.setOnClickListener {
            showComingSoon("Tentang Aplikasi")
        }

        binding.menuHelpCenter.setOnClickListener {
            showComingSoon("Pusat Bantuan")
        }

        binding.menuFaq.setOnClickListener {
            showComingSoon("FAQ")
        }

        binding.menuReview.setOnClickListener {
            showComingSoon("Beri Ulasan")
        }

        binding.btnLogout.setOnClickListener {
            sessionManager.logout()

            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    private fun loadProfileStats() {
        val userId = sessionManager.getUserId()

        if (userId == 0) {
            setDefaultStats()
            return
        }

        ApiClient.apiService.getProfileStats(userId)
            .enqueue(object : Callback<ProfileStatsResponse> {
                override fun onResponse(
                    call: Call<ProfileStatsResponse>,
                    response: Response<ProfileStatsResponse>
                ) {
                    if (_binding == null) return

                    if (response.isSuccessful && response.body()?.success == true) {
                        val stats = response.body()?.stats

                        binding.txtActiveReports.text =
                            (stats?.active_reports ?: 0).toString()

                        binding.txtTotalLikes.text =
                            (stats?.total_likes ?: 0).toString()

                        binding.txtContributorScore.text =
                            (stats?.contributor_score ?: 0).toString()
                    } else {
                        setDefaultStats()
                    }
                }

                override fun onFailure(
                    call: Call<ProfileStatsResponse>,
                    t: Throwable
                ) {
                    if (_binding == null) return
                    setDefaultStats()
                }
            })
    }

    private fun setDefaultStats() {
        binding.txtActiveReports.text = "0"
        binding.txtTotalLikes.text = "0"
        binding.txtContributorScore.text = "0"
    }

    private fun showComingSoon(featureName: String) {
        Toast.makeText(
            requireContext(),
            "$featureName akan tersedia pada versi berikutnya",
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}