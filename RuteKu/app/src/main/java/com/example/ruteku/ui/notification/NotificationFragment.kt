package com.example.ruteku.ui.notification

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.ruteku.R
import com.example.ruteku.databinding.FragmentNotificationBinding

class NotificationFragment : Fragment(R.layout.fragment_notification) {

    private var _binding: FragmentNotificationBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentNotificationBinding.bind(view)

        binding.btnMarkAllRead.setOnClickListener {
            Toast.makeText(requireContext(), "Semua notifikasi ditandai sudah dibaca", Toast.LENGTH_SHORT).show()
        }

        binding.notificationItem1.setOnClickListener {
            Toast.makeText(requireContext(), "Membuka detail notifikasi sementara", Toast.LENGTH_SHORT).show()
        }

        binding.notificationItem2.setOnClickListener {
            Toast.makeText(requireContext(), "Membuka detail notifikasi sementara", Toast.LENGTH_SHORT).show()
        }

        binding.notificationItem3.setOnClickListener {
            Toast.makeText(requireContext(), "Membuka detail notifikasi sementara", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}