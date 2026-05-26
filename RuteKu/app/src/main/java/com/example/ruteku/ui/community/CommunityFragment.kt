package com.example.ruteku.ui.community

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.widget.NestedScrollView
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.example.ruteku.MainActivity
import com.example.ruteku.R
import com.example.ruteku.data.api.ApiClient
import com.example.ruteku.data.model.BasicResponse
import com.example.ruteku.data.model.CommentResponse
import com.example.ruteku.data.model.CommunityPost
import com.example.ruteku.data.model.CommunityPostResponse
import com.example.ruteku.data.model.Contributor
import com.example.ruteku.data.model.ContributorResponse
import com.example.ruteku.data.model.LikeResponse
import com.example.ruteku.data.model.PostComment
import com.example.ruteku.databinding.FragmentCommunityBinding
import com.example.ruteku.utils.SessionManager
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import android.content.Context
import android.view.inputmethod.InputMethodManager
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.appcompat.app.AlertDialog

class CommunityFragment : Fragment(R.layout.fragment_community) {

    private var _binding: FragmentCommunityBinding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager

    private var selectedCategory = "Kepadatan"
    private var selectedPostIdForComment = 0

    private val allPosts = mutableListOf<CommunityPost>()
    private val selectedImageUris = mutableListOf<Uri>()

    private val timeUpdateHandler = Handler(Looper.getMainLooper())

    private val timeUpdateRunnable = object : Runnable {
        override fun run() {
            if (_binding != null) {
                val currentScroll = getCurrentScrollY()
                filterPosts(binding.edtSearchPost.text.toString())
                restoreScrollY(currentScroll)

                timeUpdateHandler.postDelayed(this, 60_000)
            }
        }
    }

    private val imagePickerLauncher =
        registerForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
            if (uris.isNullOrEmpty()) return@registerForActivityResult

            val availableSlots = 5 - selectedImageUris.size

            if (availableSlots <= 0) {
                Toast.makeText(
                    requireContext(),
                    "Maksimal 5 gambar",
                    Toast.LENGTH_SHORT
                ).show()
                return@registerForActivityResult
            }

            val selectedUris = uris.take(availableSlots)
            selectedImageUris.addAll(selectedUris)

            if (uris.size > availableSlots) {
                Toast.makeText(
                    requireContext(),
                    "Hanya $availableSlots gambar yang ditambahkan. Maksimal 5 gambar.",
                    Toast.LENGTH_SHORT
                ).show()
            }

            showSelectedImages()
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentCommunityBinding.bind(view)
        sessionManager = SessionManager(requireContext())

        setupClickListeners()
        setupCommentKeyboardBehavior()
        setCategoryChip()
        showSelectedImages()
        loadTopContributors()
        loadPosts()

        timeUpdateHandler.postDelayed(timeUpdateRunnable, 60_000)
    }

    private fun setupClickListeners() {
        binding.btnCreateReport.setOnClickListener {
            showCreatePostSheet()
        }

        binding.btnCloseSheet.setOnClickListener {
            hideCreatePostSheet()
        }

        binding.btnPickImages.setOnClickListener {
            if (selectedImageUris.size >= 5) {
                Toast.makeText(
                    requireContext(),
                    "Maksimal 5 gambar",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            imagePickerLauncher.launch("image/*")
        }

        binding.edtSearchPost.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {
            }

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                filterPosts(s.toString())
            }

            override fun afterTextChanged(s: Editable?) {
            }
        })

        binding.chipCrowded.setOnClickListener {
            selectedCategory = "Kepadatan"
            setCategoryChip()
        }

        binding.chipFacility.setOnClickListener {
            selectedCategory = "Fasilitas Rusak"
            setCategoryChip()
        }

        binding.chipRouteInfo.setOnClickListener {
            selectedCategory = "Info Rute"
            setCategoryChip()
        }

        binding.btnSubmitReport.setOnClickListener {
            val location = binding.edtPostLocation.text.toString().trim()
            val content = binding.edtReport.text.toString().trim()

            if (location.isEmpty()) {
                binding.edtPostLocation.error = "Lokasi wajib diisi"
                return@setOnClickListener
            }

            if (content.isEmpty()) {
                binding.edtReport.error = "Isi laporan wajib diisi"
                return@setOnClickListener
            }

            createPost(location, content)
        }

        binding.btnCloseCommentSheet.setOnClickListener {
            hideCommentSheet()
        }

        binding.btnSendComment.setOnClickListener {
            val comment = binding.edtComment.text.toString().trim()

            if (comment.isEmpty()) {
                binding.edtComment.error = "Komentar wajib diisi"
                return@setOnClickListener
            }

            if (selectedPostIdForComment == 0) {
                Toast.makeText(
                    requireContext(),
                    "Postingan belum dipilih",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            addComment(selectedPostIdForComment, comment)
        }

        binding.txtSeeAllContributors.setOnClickListener {
            (activity as MainActivity).openTopContributors()
        }
    }

    private fun setCategoryChip() {
        binding.chipCrowded.setBackgroundResource(
            if (selectedCategory == "Kepadatan") R.drawable.bg_chip_blue
            else R.drawable.bg_chip_outline
        )
        binding.chipCrowded.setTextColor(
            if (selectedCategory == "Kepadatan") Color.WHITE
            else resources.getColor(R.color.dark_text, null)
        )

        binding.chipFacility.setBackgroundResource(
            if (selectedCategory == "Fasilitas Rusak") R.drawable.bg_chip_blue
            else R.drawable.bg_chip_outline
        )
        binding.chipFacility.setTextColor(
            if (selectedCategory == "Fasilitas Rusak") Color.WHITE
            else resources.getColor(R.color.dark_text, null)
        )

        binding.chipRouteInfo.setBackgroundResource(
            if (selectedCategory == "Info Rute") R.drawable.bg_chip_blue
            else R.drawable.bg_chip_outline
        )
        binding.chipRouteInfo.setTextColor(
            if (selectedCategory == "Info Rute") Color.WHITE
            else resources.getColor(R.color.dark_text, null)
        )
    }

    private fun loadPosts(
        restoreScrollY: Int? = null,
        showLoading: Boolean = true
    ) {
        val userId = sessionManager.getUserId()

        if (userId == 0) {
            Toast.makeText(
                requireContext(),
                "Session user tidak ditemukan",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        if (showLoading) {
            binding.progressPosts.visibility = View.VISIBLE
        }

        binding.txtEmptyPosts.visibility = View.GONE

        ApiClient.apiService.getCommunityPosts(userId)
            .enqueue(object : Callback<CommunityPostResponse> {
                override fun onResponse(
                    call: Call<CommunityPostResponse>,
                    response: Response<CommunityPostResponse>
                ) {
                    binding.progressPosts.visibility = View.GONE

                    if (response.isSuccessful && response.body()?.success == true) {
                        val posts = response.body()?.posts ?: emptyList()

                        allPosts.clear()
                        allPosts.addAll(posts)

                        filterPosts(binding.edtSearchPost.text.toString())

                        restoreScrollY?.let {
                            restoreScrollY(it)
                        }
                    } else {
                        Toast.makeText(
                            requireContext(),
                            response.body()?.message ?: "Gagal mengambil postingan",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(
                    call: Call<CommunityPostResponse>,
                    t: Throwable
                ) {
                    binding.progressPosts.visibility = View.GONE

                    Toast.makeText(
                        requireContext(),
                        "Gagal terhubung ke server: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }

    private fun filterPosts(keyword: String) {
        binding.containerPosts.removeAllViews()

        val cleanKeyword = keyword.trim().lowercase()

        val filteredPosts = if (cleanKeyword.isEmpty()) {
            allPosts
        } else {
            allPosts.filter { post ->
                post.full_name.lowercase().contains(cleanKeyword) ||
                        (post.username ?: "").lowercase().contains(cleanKeyword) ||
                        (post.email ?: "").lowercase().contains(cleanKeyword) ||
                        post.category.lowercase().contains(cleanKeyword) ||
                        post.location.lowercase().contains(cleanKeyword) ||
                        post.content.lowercase().contains(cleanKeyword)
            }
        }

        if (filteredPosts.isEmpty()) {
            binding.txtEmptyPosts.visibility = View.VISIBLE

            binding.txtEmptyPosts.text = if (cleanKeyword.isEmpty()) {
                "Belum ada laporan komunitas.\nBuat laporan pertama kamu."
            } else {
                "Postingan tidak ditemukan.\nCoba pakai kata kunci lain."
            }
        } else {
            binding.txtEmptyPosts.visibility = View.GONE

            filteredPosts.forEach { post ->
                addPostCard(post)
            }
        }
    }

    private fun addPostCard(post: CommunityPost) {
        val card = LinearLayout(requireContext())
        card.orientation = LinearLayout.VERTICAL
        card.setPadding(
            dpToPx(16),
            dpToPx(16),
            dpToPx(16),
            dpToPx(14)
        )
        card.setBackgroundResource(R.drawable.bg_profile_menu_card)

        val cardParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        cardParams.setMargins(0, dpToPx(18), 0, 0)
        card.layoutParams = cardParams

        val headerRow = makePostHeader(post)

        val content = TextView(requireContext())
        content.text = post.content
        content.textSize = 15f
        content.setTextColor(resources.getColor(R.color.dark_text, null))
        content.setLineSpacing(4f, 1f)
        content.setPadding(0, dpToPx(12), 0, 0)

        val actionRow = LinearLayout(requireContext())
        actionRow.orientation = LinearLayout.HORIZONTAL
        actionRow.gravity = Gravity.CENTER_VERTICAL
        actionRow.setPadding(0, dpToPx(14), 0, 0)

        val btnLike = makePostAction(
            iconRes = if (post.is_liked == 1) {
                R.drawable.ic_hub_like_filled
            } else {
                R.drawable.ic_hub_like_outline
            },
            count = post.like_count,
            active = post.is_liked == 1
        )

        val btnComment = makePostAction(
            iconRes = R.drawable.ic_hub_comment,
            count = post.comment_count,
            active = false
        )

        val btnShare = makePostAction(
            iconRes = R.drawable.ic_hub_share,
            count = post.share_count,
            active = false
        )

        btnLike.setOnClickListener {
            toggleLike(post.id)
        }

        btnComment.setOnClickListener {
            showCommentSheet(post.id)
        }

        btnShare.setOnClickListener {
            sharePost(post)
        }

        actionRow.addView(btnLike)
        actionRow.addView(makeSmallSpacer())
        actionRow.addView(btnComment)
        actionRow.addView(makeSmallSpacer())
        actionRow.addView(btnShare)

        card.addView(headerRow)
        card.addView(content)

        if (!post.images.isNullOrEmpty()) {
            card.addView(makePostImagesView(post.images))
        }

        card.addView(actionRow)

        binding.containerPosts.addView(card)
    }

    private fun makePostHeader(post: CommunityPost): View {
        val headerRow = LinearLayout(requireContext())
        headerRow.orientation = LinearLayout.HORIZONTAL
        headerRow.gravity = Gravity.CENTER_VERTICAL

        val avatarContainer = FrameLayout(requireContext())
        val avatarParams = LinearLayout.LayoutParams(
            dpToPx(42),
            dpToPx(42)
        )
        avatarContainer.layoutParams = avatarParams

        val avatarImage = ImageView(requireContext())
        avatarImage.scaleType = ImageView.ScaleType.CENTER_CROP
        avatarImage.setBackgroundResource(R.drawable.bg_user_avatar)

        val imageParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        )
        avatarImage.layoutParams = imageParams

        val avatarInitial = TextView(requireContext())
        avatarInitial.text = post.full_name.trim().take(1).uppercase()
        avatarInitial.gravity = Gravity.CENTER
        avatarInitial.textSize = 16f
        avatarInitial.setTypeface(null, Typeface.BOLD)
        avatarInitial.setTextColor(resources.getColor(R.color.blue_primary, null))
        avatarInitial.setBackgroundResource(R.drawable.bg_user_avatar)

        val initialParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        )
        avatarInitial.layoutParams = initialParams

        val profilePhoto = getPostProfilePhoto(post)

        if (!profilePhoto.isNullOrBlank()) {
            avatarInitial.visibility = View.GONE
            avatarImage.visibility = View.VISIBLE

            Glide.with(this)
                .load(profilePhoto)
                .circleCrop()
                .placeholder(R.drawable.bg_user_avatar)
                .error(R.drawable.bg_user_avatar)
                .into(avatarImage)
        } else {
            avatarImage.visibility = View.GONE
            avatarInitial.visibility = View.VISIBLE
        }

        avatarContainer.addView(avatarImage)
        avatarContainer.addView(avatarInitial)

        val userInfo = LinearLayout(requireContext())
        userInfo.orientation = LinearLayout.VERTICAL
        userInfo.setPadding(dpToPx(12), 0, 0, 0)

        val userName = TextView(requireContext())
        userName.text = post.full_name
        userName.textSize = 15f
        userName.setTextColor(resources.getColor(R.color.dark_text, null))
        userName.setTypeface(null, Typeface.BOLD)

        val meta = TextView(requireContext())
        meta.text = "${post.category} · ${post.location} · ${formatTimeAgo(post.created_at)}"
        meta.textSize = 12f
        meta.setTextColor(resources.getColor(R.color.blue_primary, null))
        meta.setPadding(0, dpToPx(3), 0, 0)
        meta.setTypeface(null, Typeface.BOLD)

        userInfo.addView(userName)
        userInfo.addView(meta)

        headerRow.addView(avatarContainer)
        headerRow.addView(userInfo)

        return headerRow
    }

    private fun getPostProfilePhoto(post: CommunityPost): String? {
        return try {
            val field = post.javaClass.getDeclaredField("profile_photo")
            field.isAccessible = true
            field.get(post) as? String
        } catch (e: Exception) {
            null
        }
    }

    private fun makePostAction(
        iconRes: Int,
        count: Int,
        active: Boolean = false
    ): LinearLayout {
        val layout = LinearLayout(requireContext())
        layout.orientation = LinearLayout.HORIZONTAL
        layout.gravity = Gravity.CENTER_VERTICAL
        layout.setPadding(
            dpToPx(8),
            dpToPx(6),
            dpToPx(12),
            dpToPx(6)
        )

        val icon = ImageView(requireContext())
        icon.setImageResource(iconRes)

        if (!active) {
            icon.setColorFilter(Color.parseColor("#6B7280"))
        }

        val iconParams = LinearLayout.LayoutParams(
            dpToPx(20),
            dpToPx(20)
        )
        icon.layoutParams = iconParams

        val text = TextView(requireContext())
        text.text = count.toString()
        text.textSize = 13f
        text.setTypeface(null, Typeface.BOLD)
        text.setTextColor(
            if (active) Color.parseColor("#EF4444")
            else Color.parseColor("#6B7280")
        )
        text.setPadding(dpToPx(6), 0, 0, 0)

        layout.addView(icon)
        layout.addView(text)

        return layout
    }

    private fun makePostImagesView(images: List<String>): View {
        val scrollView = HorizontalScrollView(requireContext())
        scrollView.isHorizontalScrollBarEnabled = false

        val container = LinearLayout(requireContext())
        container.orientation = LinearLayout.HORIZONTAL
        container.setPadding(0, dpToPx(12), 0, 0)

        images.take(5).forEach { imageUrl ->
            val imageView = ImageView(requireContext())
            imageView.scaleType = ImageView.ScaleType.CENTER_CROP
            imageView.setBackgroundResource(R.drawable.bg_white_rounded)

            val params = LinearLayout.LayoutParams(
                dpToPx(150),
                dpToPx(120)
            )
            params.setMargins(0, 0, dpToPx(10), 0)
            imageView.layoutParams = params

            Glide.with(this)
                .load(imageUrl)
                .centerCrop()
                .into(imageView)

            container.addView(imageView)
        }

        scrollView.addView(container)
        return scrollView
    }

    private fun makeSmallSpacer(): View {
        val view = View(requireContext())
        view.layoutParams = LinearLayout.LayoutParams(dpToPx(16), 1)
        return view
    }

    private fun createPost(location: String, content: String) {
        val userId = sessionManager.getUserId()

        if (userId == 0) {
            Toast.makeText(
                requireContext(),
                "Session user tidak ditemukan. Silakan login ulang.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        binding.btnSubmitReport.isEnabled = false
        binding.btnSubmitReport.text = "Mengirim..."

        val userIdBody = userId.toString().toRequestBody("text/plain".toMediaTypeOrNull())
        val categoryBody = selectedCategory.toRequestBody("text/plain".toMediaTypeOrNull())
        val locationBody = location.toRequestBody("text/plain".toMediaTypeOrNull())
        val contentBody = content.toRequestBody("text/plain".toMediaTypeOrNull())

        val imageParts = selectedImageUris.mapNotNull { uri ->
            uriToMultipart(uri)
        }

        ApiClient.apiService.createCommunityPost(
            userId = userIdBody,
            category = categoryBody,
            location = locationBody,
            content = contentBody,
            images = imageParts
        ).enqueue(object : Callback<BasicResponse> {
            override fun onResponse(
                call: Call<BasicResponse>,
                response: Response<BasicResponse>
            ) {
                binding.btnSubmitReport.isEnabled = true
                binding.btnSubmitReport.text = "Kirim Laporan"

                if (response.isSuccessful && response.body()?.success == true) {
                    Toast.makeText(
                        requireContext(),
                        response.body()?.message ?: "Laporan berhasil dibuat",
                        Toast.LENGTH_SHORT
                    ).show()

                    binding.edtPostLocation.text.clear()
                    binding.edtReport.text.clear()

                    selectedImageUris.clear()
                    showSelectedImages()

                    hideCreatePostSheet()
                    loadTopContributors()
                    loadPosts()
                } else {
                    Toast.makeText(
                        requireContext(),
                        response.body()?.message ?: "Gagal membuat laporan",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(
                call: Call<BasicResponse>,
                t: Throwable
            ) {
                binding.btnSubmitReport.isEnabled = true
                binding.btnSubmitReport.text = "Kirim Laporan"

                Toast.makeText(
                    requireContext(),
                    "Gagal terhubung ke server: ${t.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        })
    }

    private fun showSelectedImages() {
        binding.containerSelectedImages.removeAllViews()
        binding.txtImageInfo.text = "Dipilih ${selectedImageUris.size}/5 gambar"

        selectedImageUris.forEachIndexed { index, uri ->
            val imageLayout = LinearLayout(requireContext())
            imageLayout.orientation = LinearLayout.VERTICAL
            imageLayout.gravity = Gravity.CENTER

            val params = LinearLayout.LayoutParams(
                dpToPx(82),
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(0, 0, dpToPx(10), 0)
            imageLayout.layoutParams = params

            val imageView = ImageView(requireContext())
            imageView.setImageURI(uri)
            imageView.scaleType = ImageView.ScaleType.CENTER_CROP
            imageView.setBackgroundResource(R.drawable.bg_white_rounded)

            val imageParams = LinearLayout.LayoutParams(
                dpToPx(82),
                dpToPx(82)
            )
            imageView.layoutParams = imageParams

            val removeButton = TextView(requireContext())
            removeButton.text = "Hapus"
            removeButton.gravity = Gravity.CENTER
            removeButton.textSize = 12f
            removeButton.setTextColor(Color.parseColor("#DC2626"))
            removeButton.setPadding(0, dpToPx(6), 0, 0)

            removeButton.setOnClickListener {
                selectedImageUris.removeAt(index)
                showSelectedImages()
            }

            imageLayout.addView(imageView)
            imageLayout.addView(removeButton)

            binding.containerSelectedImages.addView(imageLayout)
        }
    }

    private fun uriToMultipart(uri: Uri): MultipartBody.Part? {
        return try {
            val file = uriToFile(uri)
            val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())

            MultipartBody.Part.createFormData(
                "images[]",
                file.name,
                requestFile
            )
        } catch (e: Exception) {
            null
        }
    }

    private fun uriToFile(uri: Uri): File {
        val fileName = getFileName(uri)
        val tempFile = File(requireContext().cacheDir, fileName)

        requireContext().contentResolver.openInputStream(uri)?.use { inputStream ->
            FileOutputStream(tempFile).use { outputStream ->
                inputStream.copyTo(outputStream)
            }
        }

        return tempFile
    }

    private fun getFileName(uri: Uri): String {
        var fileName = "image_${System.currentTimeMillis()}.jpg"

        val cursor = requireContext().contentResolver.query(uri, null, null, null, null)

        cursor?.use {
            val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)

            if (it.moveToFirst() && nameIndex >= 0) {
                fileName = it.getString(nameIndex)
            }
        }

        return fileName
    }

    private fun formatTimeAgo(createdAt: String): String {
        return try {
            val possibleFormats = listOf(
                "yyyy-MM-dd HH:mm:ss",
                "yyyy-MM-dd'T'HH:mm:ss",
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'"
            )

            var postDate: Date? = null

            for (formatText in possibleFormats) {
                try {
                    val formatter = SimpleDateFormat(formatText, Locale.getDefault())

                    if (formatText.contains("'Z'")) {
                        formatter.timeZone = TimeZone.getTimeZone("UTC")
                    }

                    postDate = formatter.parse(createdAt)
                    break
                } catch (_: Exception) {
                }
            }

            if (postDate == null) {
                return "baru saja"
            }

            val now = Date()
            val diffMillis = now.time - postDate.time

            if (diffMillis < 0) {
                return "baru saja"
            }

            val diffSeconds = diffMillis / 1000
            val diffMinutes = diffSeconds / 60
            val diffHours = diffMinutes / 60
            val diffDays = diffHours / 24

            when {
                diffSeconds < 60 -> "baru saja"
                diffMinutes < 60 -> "$diffMinutes menit"
                diffHours < 24 -> "$diffHours jam"
                diffDays == 1L -> "1 hari"
                diffDays < 30 -> "$diffDays hari"
                diffDays < 365 -> {
                    val months = diffDays / 30
                    if (months <= 1) "1 bulan" else "$months bulan"
                }
                else -> {
                    val years = diffDays / 365
                    if (years <= 1) "1 tahun" else "$years tahun"
                }
            }
        } catch (e: Exception) {
            "baru saja"
        }
    }

    private fun toggleLike(postId: Int) {
        val userId = sessionManager.getUserId()
        val scrollY = getCurrentScrollY()
        val keyword = binding.edtSearchPost.text.toString()

        if (userId == 0) {
            Toast.makeText(
                requireContext(),
                "Session user tidak ditemukan. Silakan login ulang.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Update tampilan langsung, supaya terasa smooth
        updateLikeLocally(postId)
        filterPosts(keyword)
        restoreScrollY(scrollY)

        ApiClient.apiService.toggleLikePost(postId, userId)
            .enqueue(object : Callback<LikeResponse> {
                override fun onResponse(
                    call: Call<LikeResponse>,
                    response: Response<LikeResponse>
                ) {
                    if (response.isSuccessful && response.body()?.success == true) {
                        // Tidak perlu loadPosts lagi supaya tidak reload ke atas
                        loadTopContributors()
                    } else {
                        // Kalau gagal, balikin lagi like-nya
                        updateLikeLocally(postId)
                        filterPosts(keyword)
                        restoreScrollY(scrollY)

                        Toast.makeText(
                            requireContext(),
                            response.body()?.message ?: "Gagal memproses like",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(
                    call: Call<LikeResponse>,
                    t: Throwable
                ) {
                    // Kalau gagal koneksi, balikin lagi like-nya
                    updateLikeLocally(postId)
                    filterPosts(keyword)
                    restoreScrollY(scrollY)

                    Toast.makeText(
                        requireContext(),
                        "Gagal terhubung ke server: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }

    private fun updateLikeLocally(postId: Int) {
        val index = allPosts.indexOfFirst { it.id == postId }

        if (index == -1) return

        val post = allPosts[index]
        val currentlyLiked = post.is_liked == 1

        val updatedPost = post.copy(
            is_liked = if (currentlyLiked) 0 else 1,
            like_count = if (currentlyLiked) {
                maxOf(0, post.like_count - 1)
            } else {
                post.like_count + 1
            }
        )

        allPosts[index] = updatedPost
    }

    private fun sharePost(post: CommunityPost) {
        val userId = sessionManager.getUserId()
        val scrollY = getCurrentScrollY()

        if (userId == 0) {
            Toast.makeText(
                requireContext(),
                "Session user tidak ditemukan. Silakan login ulang.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        ApiClient.apiService.sharePost(post.id, userId)
            .enqueue(object : Callback<BasicResponse> {
                override fun onResponse(
                    call: Call<BasicResponse>,
                    response: Response<BasicResponse>
                ) {
                    val shareText = """
                        Info RuteKu:
                        ${post.content}
                        
                        Kategori: ${post.category}
                        Lokasi: ${post.location}
                    """.trimIndent()

                    val intent = Intent(Intent.ACTION_SEND)
                    intent.type = "text/plain"
                    intent.putExtra(Intent.EXTRA_TEXT, shareText)

                    startActivity(Intent.createChooser(intent, "Bagikan postingan"))

                    loadPosts(
                        restoreScrollY = scrollY,
                        showLoading = false
                    )
                }

                override fun onFailure(
                    call: Call<BasicResponse>,
                    t: Throwable
                ) {
                    Toast.makeText(
                        requireContext(),
                        "Gagal mencatat share: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }

    private fun showCommentSheet(postId: Int) {
        selectedPostIdForComment = postId
        binding.overlayComments.visibility = View.VISIBLE
        binding.btnCreateReport.visibility = View.GONE
        binding.edtComment.text.clear()
        binding.edtComment.clearFocus()

        binding.overlayComments.updatePadding(bottom = 0)
        binding.overlayComments.requestApplyInsets()

        loadComments(postId)
    }

    private fun hideCommentSheet() {
        hideKeyboard()

        binding.overlayComments.visibility = View.GONE
        binding.btnCreateReport.visibility = View.VISIBLE
        selectedPostIdForComment = 0
    }

    private fun loadComments(postId: Int) {
        binding.containerComments.removeAllViews()

        ApiClient.apiService.getComments(postId, sessionManager.getUserId())
            .enqueue(object : Callback<CommentResponse> {
                override fun onResponse(
                    call: Call<CommentResponse>,
                    response: Response<CommentResponse>
                ) {
                    if (response.isSuccessful && response.body()?.success == true) {
                        val comments = response.body()?.comments ?: emptyList()

                        if (comments.isEmpty()) {
                            val empty = TextView(requireContext())
                            empty.text = "Belum ada komentar."
                            empty.textSize = 14f
                            empty.gravity = Gravity.CENTER
                            empty.setTextColor(resources.getColor(R.color.gray_text, null))
                            empty.setPadding(0, dpToPx(24), 0, dpToPx(24))

                            binding.containerComments.addView(empty)
                        } else {
                            comments.forEach { comment ->
                                addCommentView(comment)
                            }
                        }
                    } else {
                        Toast.makeText(
                            requireContext(),
                            response.body()?.message ?: "Gagal mengambil komentar",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(
                    call: Call<CommentResponse>,
                    t: Throwable
                ) {
                    Toast.makeText(
                        requireContext(),
                        "Gagal mengambil komentar: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }

    private fun addCommentView(comment: PostComment) {
        val currentUserId = sessionManager.getUserId()
        val isMine = comment.user_id == currentUserId

        val item = LinearLayout(requireContext())
        item.orientation = LinearLayout.HORIZONTAL
        item.gravity = Gravity.TOP
        item.setPadding(
            dpToPx(12),
            dpToPx(12),
            dpToPx(12),
            dpToPx(12)
        )
        item.setBackgroundResource(R.drawable.bg_white_rounded)

        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(0, 0, 0, dpToPx(10))
        item.layoutParams = params

        val avatarContainer = FrameLayout(requireContext())
        avatarContainer.layoutParams = LinearLayout.LayoutParams(
            dpToPx(38),
            dpToPx(38)
        )

        val avatarImage = ImageView(requireContext())
        avatarImage.scaleType = ImageView.ScaleType.CENTER_CROP
        avatarImage.setBackgroundResource(R.drawable.bg_user_avatar)
        avatarImage.layoutParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        )

        val avatarInitial = TextView(requireContext())
        avatarInitial.text = comment.full_name.trim().take(1).uppercase()
        avatarInitial.gravity = Gravity.CENTER
        avatarInitial.textSize = 15f
        avatarInitial.setTypeface(null, Typeface.BOLD)
        avatarInitial.setTextColor(resources.getColor(R.color.blue_primary, null))
        avatarInitial.setBackgroundResource(R.drawable.bg_user_avatar)
        avatarInitial.layoutParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        )

        if (!comment.profile_photo.isNullOrBlank()) {
            avatarInitial.visibility = View.GONE
            avatarImage.visibility = View.VISIBLE

            Glide.with(this)
                .load(comment.profile_photo)
                .circleCrop()
                .placeholder(R.drawable.bg_user_avatar)
                .error(R.drawable.bg_user_avatar)
                .into(avatarImage)
        } else {
            avatarImage.visibility = View.GONE
            avatarInitial.visibility = View.VISIBLE
        }

        avatarContainer.addView(avatarImage)
        avatarContainer.addView(avatarInitial)

        val contentContainer = LinearLayout(requireContext())
        contentContainer.orientation = LinearLayout.VERTICAL
        contentContainer.setPadding(dpToPx(10), 0, 0, 0)

        val contentParams = LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        contentParams.weight = 1f
        contentContainer.layoutParams = contentParams

        val topRow = LinearLayout(requireContext())
        topRow.orientation = LinearLayout.HORIZONTAL
        topRow.gravity = Gravity.CENTER_VERTICAL

        val username = TextView(requireContext())
        username.layoutParams = LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            1f
        )
        username.text = comment.username?.takeIf { it.isNotBlank() } ?: comment.full_name
        username.textSize = 13f
        username.setTypeface(null, Typeface.BOLD)
        username.setTextColor(resources.getColor(R.color.dark_text, null))

        val menuDots = TextView(requireContext())
        menuDots.text = "⋮"
        menuDots.textSize = 20f
        menuDots.gravity = Gravity.CENTER
        menuDots.setTextColor(Color.parseColor("#6B7280"))
        menuDots.setPadding(dpToPx(8), 0, dpToPx(4), 0)
        menuDots.visibility = if (isMine) View.VISIBLE else View.GONE

        menuDots.setOnClickListener {
            showDeleteCommentDialog(comment)
        }

        topRow.addView(username)
        topRow.addView(menuDots)

        val commentText = TextView(requireContext())
        commentText.text = comment.comment
        commentText.textSize = 14f
        commentText.setTextColor(resources.getColor(R.color.dark_text, null))
        commentText.setLineSpacing(3f, 1f)
        commentText.setPadding(0, dpToPx(3), 0, 0)

        contentContainer.addView(topRow)
        contentContainer.addView(commentText)

        item.addView(avatarContainer)
        item.addView(contentContainer)

        binding.containerComments.addView(item)
    }

    private fun showDeleteCommentDialog(comment: PostComment) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus komentar")
            .setMessage("Komentar ini akan dihapus dari postingan.")
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .setPositiveButton("Hapus") { dialog, _ ->
                dialog.dismiss()
                deleteComment(comment.id)
            }
            .show()
    }

    private fun deleteComment(commentId: Int) {
        val userId = sessionManager.getUserId()

        if (userId == 0) {
            Toast.makeText(
                requireContext(),
                "Session user tidak ditemukan. Silakan login ulang.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        ApiClient.apiService.deleteComment(commentId, userId)
            .enqueue(object : Callback<BasicResponse> {
                override fun onResponse(
                    call: Call<BasicResponse>,
                    response: Response<BasicResponse>
                ) {
                    val body = response.body()

                    if (response.isSuccessful && body?.success == true) {
                        Toast.makeText(
                            requireContext(),
                            body.message ?: "Komentar berhasil dihapus",
                            Toast.LENGTH_SHORT
                        ).show()

                        if (selectedPostIdForComment != 0) {
                            loadComments(selectedPostIdForComment)
                        }

                        val scrollY = getCurrentScrollY()
                        loadPosts(
                            restoreScrollY = scrollY,
                            showLoading = false
                        )
                    } else {
                        Toast.makeText(
                            requireContext(),
                            body?.message ?: "Gagal menghapus komentar",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onFailure(
                    call: Call<BasicResponse>,
                    t: Throwable
                ) {
                    Toast.makeText(
                        requireContext(),
                        "Gagal terhubung ke server: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }

    private fun addComment(postId: Int, comment: String) {
        val userId = sessionManager.getUserId()
        val scrollY = getCurrentScrollY()

        if (userId == 0) {
            Toast.makeText(
                requireContext(),
                "Session user tidak ditemukan. Silakan login ulang.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        ApiClient.apiService.addComment(postId, userId, comment)
            .enqueue(object : Callback<BasicResponse> {
                override fun onResponse(
                    call: Call<BasicResponse>,
                    response: Response<BasicResponse>
                ) {
                    if (response.isSuccessful && response.body()?.success == true) {
                        binding.edtComment.text.clear()
                        hideKeyboard()

                        loadComments(postId)
                        loadTopContributors()
                        loadPosts(
                            restoreScrollY = scrollY,
                            showLoading = false
                        )
                    } else {
                        Toast.makeText(
                            requireContext(),
                            response.body()?.message ?: "Gagal menambahkan komentar",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(
                    call: Call<BasicResponse>,
                    t: Throwable
                ) {
                    Toast.makeText(
                        requireContext(),
                        "Gagal terhubung ke server: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }

    private fun loadTopContributors() {
        binding.containerContributors.removeAllViews()

        ApiClient.apiService.getTopContributors()
            .enqueue(object : Callback<ContributorResponse> {
                override fun onResponse(
                    call: Call<ContributorResponse>,
                    response: Response<ContributorResponse>
                ) {
                    if (response.isSuccessful && response.body()?.success == true) {
                        val contributors = response.body()?.contributors ?: emptyList()

                        contributors.take(6).forEach { contributor ->
                            addContributorItem(contributor)
                        }
                    }
                }

                override fun onFailure(
                    call: Call<ContributorResponse>,
                    t: Throwable
                ) {
                }
            })
    }

    private fun addContributorItem(contributor: Contributor) {
        val item = LinearLayout(requireContext())

        item.orientation = LinearLayout.VERTICAL
        item.gravity = Gravity.CENTER

        val params = LinearLayout.LayoutParams(
            dpToPx(76),
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(0, 0, dpToPx(12), 0)
        item.layoutParams = params

        val avatar = TextView(requireContext())
        avatar.text = contributor.full_name.take(1).uppercase()
        avatar.gravity = Gravity.CENTER
        avatar.textSize = 22f
        avatar.setTypeface(null, Typeface.BOLD)
        avatar.setTextColor(Color.WHITE)
        avatar.setBackgroundResource(R.drawable.bg_fab_report)

        avatar.layoutParams = LinearLayout.LayoutParams(
            dpToPx(54),
            dpToPx(54)
        )

        val name = TextView(requireContext())
        name.text = contributor.full_name.split(" ").firstOrNull() ?: "User"
        name.gravity = Gravity.CENTER
        name.textSize = 12f
        name.setTextColor(resources.getColor(R.color.dark_text, null))
        name.setPadding(0, dpToPx(6), 0, 0)

        item.addView(avatar)
        item.addView(name)

        binding.containerContributors.addView(item)
    }

    private fun showCreatePostSheet() {
        binding.overlayCreatePost.visibility = View.VISIBLE
        binding.btnCreateReport.visibility = View.GONE
    }

    private fun hideCreatePostSheet() {
        binding.overlayCreatePost.visibility = View.GONE
        binding.btnCreateReport.visibility = View.VISIBLE
    }

    private fun getCurrentScrollY(): Int {
        val scrollView = findNestedScrollView(binding.root)
        return scrollView?.scrollY ?: 0
    }

    private fun restoreScrollY(scrollY: Int) {
        val scrollView = findNestedScrollView(binding.root)

        scrollView?.post {
            scrollView.scrollTo(0, scrollY)
        }
    }

    private fun findNestedScrollView(view: View): NestedScrollView? {
        if (view is NestedScrollView) {
            return view
        }

        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                val result = findNestedScrollView(view.getChildAt(i))
                if (result != null) return result
            }
        }

        return null
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    private fun setupCommentKeyboardBehavior() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.overlayComments) { view, insets ->
            val imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime())
            val navInsets = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
            val isKeyboardVisible = insets.isVisible(WindowInsetsCompat.Type.ime())

            val bottomPadding = if (isKeyboardVisible) {
                maxOf(0, imeInsets.bottom - navInsets.bottom)
            } else {
                0
            }

            view.updatePadding(bottom = bottomPadding)

            insets
        }

        binding.edtComment.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                binding.overlayComments.requestApplyInsets()
            }
        }
    }

    private fun hideKeyboard() {
        val inputMethodManager =
            requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager

        inputMethodManager.hideSoftInputFromWindow(
            binding.edtComment.windowToken,
            0
        )

        binding.edtComment.clearFocus()
        binding.overlayComments.updatePadding(bottom = 0)
    }

    override fun onDestroyView() {
        timeUpdateHandler.removeCallbacks(timeUpdateRunnable)
        _binding = null
        super.onDestroyView()
    }
}