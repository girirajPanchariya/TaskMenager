package com.cscorner.taskmenager.persentation.dashbord


import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import com.cscorner.taskmenager.R

class DashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_dashbord)

        // Get user role
        val role = intent.getStringExtra("USER_ROLE") ?: "MEMBER"

        // Create NavHostFragment
        val navHostFragment = NavHostFragment()

        supportFragmentManager.beginTransaction()
            .replace(
                R.id.nav_host_fragment,
                navHostFragment
            )
            .setPrimaryNavigationFragment(navHostFragment)
            .commitNow()

        // Get navigation controller
        val navController = navHostFragment.navController

        // Load navigation graph
        val navGraph = navController.navInflater.inflate(
            R.navigation.nav_graph
        )

        // Set dashboard based on role
        navGraph.setStartDestination(
            if (role.equals("ADMIN", ignoreCase = true)) {
                R.id.adminDashboardFragment
            } else {
                R.id.memberDashboardFragment
            }
        )

        // Apply navigation graph
        navController.graph = navGraph
    }
}
