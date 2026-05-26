package com.example.ruteku

import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.ruteku.databinding.ActivityMainBinding
import com.example.ruteku.ui.community.CommunityFragment
import com.example.ruteku.ui.community.TopContributorsFragment
import com.example.ruteku.ui.home.HomeFragment
import com.example.ruteku.ui.notification.NotificationFragment
import com.example.ruteku.ui.profile.ChangePasswordFragment
import com.example.ruteku.ui.profile.EditProfileFragment
import com.example.ruteku.ui.profile.FavoriteRouteFragment
import com.example.ruteku.ui.profile.ProfileFragment
import com.example.ruteku.ui.route.RouteDetailFragment
import com.example.ruteku.ui.route.RouteFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        showMainHeader()
        replaceMainFragment(HomeFragment())

        setupBottomNavigation()
        setupClickListeners()
        setupBackPressed()
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    showMainHeader()
                    replaceMainFragment(HomeFragment())
                    true
                }

                R.id.nav_route -> {
                    showMainHeader()
                    replaceMainFragment(RouteFragment())
                    true
                }

                R.id.nav_hub -> {
                    showMainHeader()
                    replaceMainFragment(CommunityFragment())
                    true
                }

                R.id.nav_profile -> {
                    showMainHeader()
                    replaceMainFragment(ProfileFragment())
                    true
                }

                else -> false
            }
        }
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.imgNotification.setOnClickListener {
            openNotification()
        }
    }

    private fun setupBackPressed() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (supportFragmentManager.backStackEntryCount > 0) {
                    supportFragmentManager.popBackStack()
                    showMainHeader()
                } else {
                    finish()
                }
            }
        })
    }

    private fun replaceMainFragment(fragment: Fragment) {
        supportFragmentManager.popBackStack(
            null,
            androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE
        )

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    private fun replaceSubFragment(fragment: Fragment, title: String) {
        showSubHeader(title)

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .addToBackStack(null)
            .commit()
    }

    fun openRoutePage() {
        showMainHeader()

        binding.bottomNavigation.menu.findItem(R.id.nav_route).isChecked = true

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, RouteFragment())
            .commit()
    }

    fun openRouteWithSearch(origin: String, destination: String) {
        showMainHeader()

        binding.bottomNavigation.menu.findItem(R.id.nav_route).isChecked = true

        val fragment = RouteFragment.newInstance(
            origin = origin,
            destination = destination,
            showResult = origin.isNotBlank() && destination.isNotBlank()
        )

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    fun openHubPage() {
        showMainHeader()

        binding.bottomNavigation.menu.findItem(R.id.nav_hub).isChecked = true

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, CommunityFragment())
            .commit()
    }

    fun openRouteDetail() {
        replaceSubFragment(
            fragment = RouteDetailFragment(),
            title = "Detail Rute"
        )
    }

    fun openEditProfile() {
        replaceSubFragment(
            fragment = EditProfileFragment(),
            title = "Edit Profil"
        )
    }

    fun openChangePassword() {
        replaceSubFragment(
            fragment = ChangePasswordFragment(),
            title = "Ganti Kata Sandi"
        )
    }

    fun openFavoriteRoute() {
        replaceSubFragment(
            fragment = FavoriteRouteFragment(),
            title = "Rute Favorit"
        )
    }

    fun openFavoriteRoutes() {
        openFavoriteRoute()
    }

    fun openNotification() {
        replaceSubFragment(
            fragment = NotificationFragment(),
            title = "Notifikasi"
        )
    }

    fun openTopContributors() {
        replaceSubFragment(
            fragment = TopContributorsFragment(),
            title = "Kontributor Aktif"
        )
    }

    private fun showMainHeader() {
        binding.mainHeader.visibility = View.VISIBLE
        binding.subHeader.visibility = View.GONE
        binding.bottomNavigation.visibility = View.VISIBLE
    }

    fun showSubHeader(title: String) {
        binding.mainHeader.visibility = View.GONE
        binding.subHeader.visibility = View.VISIBLE
        binding.txtHeaderTitle.text = title
        binding.bottomNavigation.visibility = View.GONE
    }
}