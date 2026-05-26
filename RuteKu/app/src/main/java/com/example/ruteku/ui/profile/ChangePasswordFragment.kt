package com.example.ruteku.ui.profile

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.ruteku.R
import com.example.ruteku.data.api.ApiClient
import com.example.ruteku.data.model.BasicResponse
import com.example.ruteku.databinding.FragmentChangePasswordBinding
import com.example.ruteku.utils.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ChangePasswordFragment : Fragment(R.layout.fragment_change_password) {

    private var _binding: FragmentChangePasswordBinding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentChangePasswordBinding.bind(view)
        sessionManager = SessionManager(requireContext())

        binding.btnUpdatePassword.setOnClickListener {
            val currentPassword = binding.edtCurrentPassword.text.toString().trim()
            val newPassword = binding.edtNewPassword.text.toString().trim()
            val confirmPassword = binding.edtConfirmNewPassword.text.toString().trim()

            if (currentPassword.isEmpty()) {
                binding.edtCurrentPassword.error = "Kata sandi saat ini wajib diisi"
                return@setOnClickListener
            }

            if (newPassword.isEmpty()) {
                binding.edtNewPassword.error = "Kata sandi baru wajib diisi"
                return@setOnClickListener
            }

            if (newPassword.length < 8) {
                binding.edtNewPassword.error = "Kata sandi minimal 8 karakter"
                return@setOnClickListener
            }

            if (confirmPassword.isEmpty()) {
                binding.edtConfirmNewPassword.error = "Konfirmasi kata sandi wajib diisi"
                return@setOnClickListener
            }

            if (newPassword != confirmPassword) {
                binding.edtConfirmNewPassword.error = "Konfirmasi kata sandi tidak sama"
                return@setOnClickListener
            }

            changePassword(
                currentPassword = currentPassword,
                newPassword = newPassword
            )
        }
    }

    private fun changePassword(currentPassword: String, newPassword: String) {
        val userId = sessionManager.getUserId()

        if (userId == 0) {
            Toast.makeText(
                requireContext(),
                "Session user tidak ditemukan. Silakan login ulang.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        binding.btnUpdatePassword.isEnabled = false
        binding.btnUpdatePassword.text = "Memperbarui..."

        ApiClient.apiService.changePassword(
            id = userId,
            currentPassword = currentPassword,
            newPassword = newPassword
        ).enqueue(object : Callback<BasicResponse> {
            override fun onResponse(
                call: Call<BasicResponse>,
                response: Response<BasicResponse>
            ) {
                binding.btnUpdatePassword.isEnabled = true
                binding.btnUpdatePassword.text = "Perbarui Kata Sandi"

                if (response.isSuccessful && response.body()?.success == true) {
                    Toast.makeText(
                        requireContext(),
                        response.body()?.message ?: "Password berhasil diperbarui",
                        Toast.LENGTH_SHORT
                    ).show()

                    requireActivity().onBackPressedDispatcher.onBackPressed()
                } else {
                    Toast.makeText(
                        requireContext(),
                        response.body()?.message ?: "Gagal memperbarui password",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<BasicResponse>, t: Throwable) {
                binding.btnUpdatePassword.isEnabled = true
                binding.btnUpdatePassword.text = "Perbarui Kata Sandi"

                Toast.makeText(
                    requireContext(),
                    "Gagal terhubung ke server: ${t.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}