package com.example.ruteku.ui.community

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.ruteku.R
import com.example.ruteku.data.api.ApiClient
import com.example.ruteku.data.model.Contributor
import com.example.ruteku.data.model.ContributorResponse
import com.example.ruteku.databinding.FragmentTopContributorsBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class TopContributorsFragment : Fragment(R.layout.fragment_top_contributors) {

    private var _binding: FragmentTopContributorsBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentTopContributorsBinding.bind(view)

        loadTopContributors()
    }

    private fun loadTopContributors() {
        binding.progressContributors.visibility = View.VISIBLE
        binding.txtEmptyContributors.visibility = View.GONE
        binding.containerTopContributors.removeAllViews()

        ApiClient.apiService.getTopContributors()
            .enqueue(object : Callback<ContributorResponse> {
                override fun onResponse(
                    call: Call<ContributorResponse>,
                    response: Response<ContributorResponse>
                ) {
                    binding.progressContributors.visibility = View.GONE

                    if (response.isSuccessful && response.body()?.success == true) {
                        val contributors = response.body()?.contributors ?: emptyList()

                        if (contributors.isEmpty()) {
                            binding.txtEmptyContributors.visibility = View.VISIBLE
                        } else {
                            contributors.take(20).forEachIndexed { index, contributor ->
                                addContributorCard(index + 1, contributor)
                            }
                        }
                    } else {
                        Toast.makeText(
                            requireContext(),
                            response.body()?.message ?: "Gagal mengambil kontributor",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<ContributorResponse>, t: Throwable) {
                    binding.progressContributors.visibility = View.GONE

                    Toast.makeText(
                        requireContext(),
                        "Gagal terhubung ke server: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }

    private fun addContributorCard(rank: Int, contributor: Contributor) {
        val card = LinearLayout(requireContext())
        card.orientation = LinearLayout.HORIZONTAL
        card.gravity = Gravity.CENTER_VERTICAL
        card.setPadding(dpToPx(14), dpToPx(14), dpToPx(14), dpToPx(14))
        card.setBackgroundResource(R.drawable.bg_profile_menu_card)

        val cardParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        cardParams.setMargins(0, 0, 0, dpToPx(14))
        card.layoutParams = cardParams

        val rankView = TextView(requireContext())
        rankView.text = "#$rank"
        rankView.gravity = Gravity.CENTER
        rankView.textSize = 15f
        rankView.setTypeface(null, Typeface.BOLD)
        rankView.setTextColor(Color.WHITE)
        rankView.setBackgroundResource(R.drawable.bg_fab_report)

        val rankParams = LinearLayout.LayoutParams(dpToPx(48), dpToPx(48))
        rankView.layoutParams = rankParams

        val contentLayout = LinearLayout(requireContext())
        contentLayout.orientation = LinearLayout.VERTICAL
        contentLayout.setPadding(dpToPx(14), 0, 0, 0)

        val contentParams = LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            1f
        )
        contentLayout.layoutParams = contentParams

        val name = TextView(requireContext())
        name.text = contributor.full_name
        name.textSize = 16f
        name.setTypeface(null, Typeface.BOLD)
        name.setTextColor(resources.getColor(R.color.dark_text, null))

        val username = TextView(requireContext())
        username.text = "@${contributor.username ?: "ruteku_user"}"
        username.textSize = 13f
        username.setTextColor(resources.getColor(R.color.gray_text, null))
        username.setPadding(0, dpToPx(3), 0, 0)

        val stats = TextView(requireContext())
        stats.text = "${contributor.total_posts} post · ${contributor.total_likes_received} like · ${contributor.total_comments} komentar"
        stats.textSize = 13f
        stats.setTextColor(resources.getColor(R.color.gray_text, null))
        stats.setPadding(0, dpToPx(8), 0, 0)

        val score = TextView(requireContext())
        score.text = "Skor ${contributor.contribution_score}"
        score.textSize = 13f
        score.setTypeface(null, Typeface.BOLD)
        score.setTextColor(resources.getColor(R.color.blue_primary, null))
        score.setPadding(0, dpToPx(6), 0, 0)

        contentLayout.addView(name)
        contentLayout.addView(username)
        contentLayout.addView(stats)
        contentLayout.addView(score)

        card.addView(rankView)
        card.addView(contentLayout)

        binding.containerTopContributors.addView(card)
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}