package com.cscorner.taskmenager

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.cscorner.taskmenager.databinding.ActivityMainBinding
import com.cscorner.taskmenager.perference.SessionManager
import com.cscorner.taskmenager.persentation.auth.LoginActivity

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        setupNavigation()
        setupDrawer()
        setupHeader()
        setupBackPress()
    }

    // ---------------------------------------------------------
    // Navigation
    // ---------------------------------------------------------

    private fun setupNavigation() {

        val navHost = supportFragmentManager.findFragmentById(
            R.id.navHostFragment
        ) as NavHostFragment

        navController = navHost.navController
    }

    // ---------------------------------------------------------
    // Drawer
    // ---------------------------------------------------------

    private fun setupDrawer() {

        binding.navigationView.setNavigationItemSelectedListener { item ->

            when (item.itemId) {

                // Dashboard
                R.id.nav_dashboard -> {
                    openDashboard()
                    true
                }

                // Teams
                R.id.nav_teams -> {
                    navController.navigate(
                        R.id.teamListFragment
                    )

                    closeDrawer()
                    true
                }

                // Members
                R.id.nav_members -> {

                    navController.navigate(
                        R.id.memberListFragment
                    )

                    closeDrawer()
                    true
                }

                // Tasks
                R.id.nav_tasks -> {

                    navController.navigate(
                        R.id.taskListFragment
                    )

                    closeDrawer()
                    true
                }

                // My Tasks
                R.id.nav_my_tasks -> {

                    navController.navigate(
                        R.id.myTasksFragment
                    )

                    closeDrawer()
                    true
                }

                // Today's Tasks
                R.id.nav_today -> {

                    openMyTasksWithFilter("TODAY")
                    true
                }

                // Weekly Tasks
                R.id.nav_week -> {

                    openMyTasksWithFilter("WEEK")
                    true
                }

                // Completed Tasks
                R.id.nav_completed -> {

                    openMyTasksWithFilter("COMPLETED")
                    true
                }

                // Logout
                R.id.nav_logout -> {

                    logout()
                    true
                }

                else -> false
            }
        }
    }

    // ---------------------------------------------------------
    // Dashboard
    // ---------------------------------------------------------

    private fun openDashboard() {

        if (sessionManager.isAdmin()) {

            navController.navigate(
                R.id.adminDashboardFragment
            )

        } else {

            navController.navigate(
                R.id.memberDashboardFragment
            )
        }

        closeDrawer()
    }

    // ---------------------------------------------------------
    // My Tasks Filter
    // ---------------------------------------------------------

    private fun openMyTasksWithFilter(filter: String) {

        val bundle = Bundle()

        bundle.putString(
            "filter",
            filter
        )

        navController.navigate(
            R.id.myTasksFragment,
            bundle
        )

        closeDrawer()
    }

    // ---------------------------------------------------------
    // Drawer Header
    // ---------------------------------------------------------

    private fun setupHeader() {

        val header = binding.navigationView.getHeaderView(0)

        val tvName = header.findViewById<android.widget.TextView>(
            R.id.tvHeaderName
        )

        val tvEmail = header.findViewById<android.widget.TextView>(
            R.id.tvHeaderEmail
        )

        val tvRole = header.findViewById<android.widget.TextView>(
            R.id.tvHeaderRole
        )

        tvName.text = sessionManager.getName()
        tvEmail.text = sessionManager.getEmail()
        tvRole.text = sessionManager.getRole()
    }

    // ---------------------------------------------------------
    // Logout
    // ---------------------------------------------------------

    private fun logout() {

        // Clear saved session
        sessionManager.logout()

        // Close drawer
        binding.drawerLayout.closeDrawers()

        // Open LoginActivity
        val intent = Intent(
            this,
            LoginActivity::class.java
        )

        startActivity(intent)

        // Remove MainActivity from back stack
        finish()
    }

    // ---------------------------------------------------------
    // Close Drawer
    // ---------------------------------------------------------

    private fun closeDrawer() {

        binding.drawerLayout.closeDrawer(
            GravityCompat.START
        )
    }

    // ---------------------------------------------------------
    // Modern Back Button / Gesture Handling
    // ---------------------------------------------------------

    private fun setupBackPress() {

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {

                override fun handleOnBackPressed() {

                    // If drawer is open → close drawer
                    if (
                        binding.drawerLayout.isDrawerOpen(
                            GravityCompat.START
                        )
                    ) {

                        binding.drawerLayout.closeDrawer(
                            GravityCompat.START
                        )

                    } else {

                        // Drawer is closed
                        // Let Android Navigation handle back
                        isEnabled = false

                        onBackPressedDispatcher.onBackPressed()

                        isEnabled = true
                    }
                }
            }
        )
    }
}