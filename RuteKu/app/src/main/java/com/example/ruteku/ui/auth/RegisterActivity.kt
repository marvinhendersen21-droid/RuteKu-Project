package com.example.ruteku.ui.auth

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.ruteku.data.api.ApiClient
import com.example.ruteku.data.model.AuthResponse
import com.example.ruteku.databinding.ActivityRegisterBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRegister.setOnClickListener {
            val fullName = binding.edtFullName.text.toString().trim()
            val username = binding.edtUsername.text.toString().trim()
            val email = binding.edtEmail.text.toString().trim()
            val phone = binding.edtPhone.text.toString().trim()
            val location = binding.edtLocation.text.toString().trim()
            val password = binding.edtPassword.text.toString().trim()
            val confirmPassword = binding.edtConfirmPassword.text.toString().trim()

            if (fullName.isEmpty()) {
                binding.edtFullName.error = "Nama lengkap wajib diisi"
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

            if (password.isEmpty()) {
                binding.edtPassword.error = "Kata sandi wajib diisi"
                return@setOnClickListener
            }

            if (password.length < 8) {
                binding.edtPassword.error = "Kata sandi minimal 8 karakter"
                return@setOnClickListener
            }

            if (confirmPassword.isEmpty()) {
                binding.edtConfirmPassword.error = "Konfirmasi kata sandi wajib diisi"
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                binding.edtConfirmPassword.error = "Konfirmasi kata sandi tidak sama"
                return@setOnClickListener
            }

            if (!binding.cbTerms.isChecked) {
                Toast.makeText(this, "Setujui syarat dan ketentuan terlebih dahulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            registerUser(fullName, username, email, phone, location, password)
        }

        binding.txtLogin.setOnClickListener {
            finish()
        }

        binding.btnGoogle.setOnClickListener {
            showGoogleAlert()
        }
    }

    private fun registerUser(
        fullName: String,
        username: String,
        email: String,
        phone: String,
        location: String,
        password: String
    ) {
        ApiClient.apiService.register(
            fullName,
            username,
            email,
            phone,
            location,
            password
        ).enqueue(object : Callback<AuthResponse> {
            override fun onResponse(
                call: Call<AuthResponse>,
                response: Response<AuthResponse>
            ) {
                if (response.isSuccessful && response.body()?.success == true) {
                    Toast.makeText(
                        this@RegisterActivity,
                        response.body()?.message ?: "Register berhasil",
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()
                } else {
                    Toast.makeText(
                        this@RegisterActivity,
                        response.body()?.message ?: "Register gagal",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(call: Call<AuthResponse>, t: Throwable) {
                Toast.makeText(
                    this@RegisterActivity,
                    "Gagal terhubung ke server: ${t.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        })
    }

    private fun showGoogleAlert() {
        AlertDialog.Builder(this)
            .setTitle("Fitur belum tersedia")
            .setMessage("Daftar dengan Google belum aktif pada versi MVP RuteKu.")
            .setPositiveButton("Oke") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
}