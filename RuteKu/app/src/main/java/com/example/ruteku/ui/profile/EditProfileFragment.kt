package com.example.ruteku.ui.profile

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.ruteku.R
import com.example.ruteku.data.api.ApiClient
import com.example.ruteku.data.model.AuthResponse
import com.example.ruteku.databinding.FragmentEditProfileBinding
import com.example.ruteku.utils.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class EditProfileFragment : Fragment(R.layout.fragment_edit_profile) {

    private var _binding: FragmentEditProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentEditProfileBinding.bind(view)
        sessionManager = SessionManager(requireContext())

        showUserData()

        binding.btnChangePhoto.setOnClickListener {
            Toast.makeText(
                requireContext(),
                "Ubah foto belum aktif di versi MVP",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.btnSaveProfile.setOnClickListener {
            val fullName = binding.edtFullName.text.toString().trim()
            val email = binding.edtEmail.text.toString().trim()
            val phone = binding.edtPhone.text.toString().trim()
            val username = binding.edtUsername.text.toString().trim()
            val location = binding.edtLocation.text.toString().trim()

            if (fullName.isEmpty()) {
                binding.edtFullName.error = "Nama wajib diisi"
                return@setOnClickListener
            }

            if (username.isEmpty()) {
                binding.edtUsername.error = "Username wajib diisi"
                return@setOnClickListener
            }

            if (email.isEmpty()) {
                binding.edtEmail.error = "Email wajib diisi"
                return@setOnClickListener
            }

            if (phone.isEmpty()) {
                binding.edtPhone.error = "Nomor telepon wajib diisi"
                return@setOnClickListener
            }

            if (location.isEmpty()) {
                binding.edtLocation.error = "Lokasi wajib diisi"
                return@setOnClickListener
            }

            updateProfile(
                id = sessionManager.getUserId(),
                fullName = fullName,
                username = username,
                email = email,
                phone = phone,
                location = location
            )
        }

        binding.btnDeleteAccount.setOnClickListener {
            Toast.makeText(
                requireContext(),
                "Hapus akun belum aktif di versi MVP",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun showUserData() {
        binding.edtFullName.setText(sessionManager.getFullName())
        binding.edtUsername.setText(sessionManager.getUsername())
        binding.edtEmail.setText(sessionManager.getEmail())
        binding.edtPhone.setText(sessionManager.getPhone())
        binding.edtLocation.setText(sessionManager.getLocation())
    }

    private fun updateProfile(
        id: Int,
        fullName: String,
        username: String,
        email: String,
        phone: String,
        location: String
    ) {
        if (id == 0) {
            Toast.makeText(
                requireContext(),
                "Session user tidak ditemukan. Silakan login ulang.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        binding.btnSaveProfile.isEnabled = false
        binding.btnSaveProfile.text = "Menyimpan..."

        ApiClient.apiService.updateProfile(
            id = id,
            fullName = fullName,
            username = username,
            email = email,
            phone = phone,
            location = location
        ).enqueue(object : Callback<AuthResponse> {
            override fun onResponse(
                call: Call<AuthResponse>,
                response: Response<AuthResponse>
            ) {
                binding.btnSaveProfile.isEnabled = true
                binding.btnSaveProfile.text = "Simpan Perubahan"

                if (response.isSuccessful && response.body()?.success == true) {
                    val updatedUser = response.body()?.user

                    if (updatedUser != null) {
                        sessionManager.saveUser(updatedUser)
                    }

                    Toast.makeText(
                        requireContext(),
                        response.body()?.message ?: "Profil berhasil diperbarui",
                        Toast.LENGTH_SHORT
                    ).show()

                    requireActivity().onBackPressedDispatcher.onBackPressed()
                } else {
                    Toast.makeText(
                        requireContext(),
                        response.body()?.message ?: "Gagal memperbarui profil",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<AuthResponse>, t: Throwable) {
                binding.btnSaveProfile.isEnabled = true
                binding.btnSaveProfile.text = "Simpan Perubahan"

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