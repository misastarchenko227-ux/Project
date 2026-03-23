package com.example.myapplication

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val navHost = supportFragmentManager.findFragmentById(R.id.navHostFragment) as NavHostFragment
        val navController = navHost.navController
        val bottomMenu = findViewById<BottomNavigationView>(R.id.bottomMenu)

        bottomMenu.setupWithNavController(navController)

        navController.addOnDestinationChangedListener { _, destination, _ ->
            bottomMenu.isVisible = destination.id !in setOf(
                R.id.onboardingFragment,
                R.id.loginFragment,
                R.id.registerFragment,
                R.id.resetPasswordFragment
            )
        }

        bottomMenu.setOnItemReselectedListener {
            // Keep current destination state.
        }
    }
}
