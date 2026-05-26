package com.example.ruteku.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.ruteku.MainActivity
import com.example.ruteku.data.api.ApiClient
import com.example.ruteku.data.model.AuthResponse
import com.example.ruteku.databinding.ActivityLoginBinding
import com.example.ruteku.utils.SessionManager
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        binding.btnLogin.setOnClickListener {
            val email = binding.edtEmail.text.toString().trim()
            val password = binding.edtPassword.text.toString().trim()

            if (email.isEmpty()) {
                binding.edtEmail.error = "Email wajib diisi"
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                binding.edtPassword.error = "Kata sandi wajib diisi"
                return@setOnClickListener
            }

            loginUser(email, password)
        }

        binding.txtRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.btnGoogle.setOnClickListener {
            showGoogleAlert()
        }

        binding.txtForgotPassword.setOnClickListener {
            Toast.makeText(
                this,
                "Fitur lupa kata sandi belum tersedia",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun loginUser(email: String, password: String) {
        binding.btnLogin.isEnabled = false
        binding.btnLogin.text = "Masuk..."

        ApiClient.apiService.login(email, password)
            .enqueue(object : Callback<AuthResponse> {
                override fun onResponse(
                    call: Call<AuthResponse>,
                    response: Response<AuthResponse>
                ) {
                    binding.btnLogin.isEnabled = true
                    binding.btnLogin.text = "Masuk"

                    if (response.isSuccessful && response.body()?.success == true) {
                        val authResponse = response.body()
                        val user = authResponse?.user

                        if (user != null) {
                            sessionManager.saveUser(user)
                        } else {
                            Toast.makeText(
                                this@LoginActivity,
                                "Data user tidak ditemukan",
                                Toast.LENGTH_SHORT
                            ).show()
                            return
                        }

                        Toast.makeText(
                            this@LoginActivity,
                            authResponse.message.ifEmpty { "Login berhasil" },
                            Toast.LENGTH_SHORT
                        ).show()

                        val intent = Intent(this@LoginActivity, MainActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()

                    } else {
                        Toast.makeText(
                            this@LoginActivity,
                            response.body()?.message ?: "Login gagal. Periksa email dan kata sandi.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<AuthResponse>, t: Throwable) {
                    binding.btnLogin.isEnabled = true
                    binding.btnLogin.text = "Masuk"

                    Toast.makeText(
                        this@LoginActivity,
                        "Gagal terhubung ke server: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }

    private fun showGoogleAlert() {
        AlertDialog.Builder(this)
            .setTitle("Fitur belum tersedia")
            .setMessage("Login dengan Google belum aktif pada versi MVP RuteKu.")
            .setPositiveButton("Oke") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }
}