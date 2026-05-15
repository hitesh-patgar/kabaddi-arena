package com.kabaddi.arena

import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.kabaddi.arena.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("MainActivity", "onCreate started")
        
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        Log.d("MainActivity", "Layout inflated")

        // Set up toolbar
        setSupportActionBar(binding.toolbar)

        try {
            // Get NavController from NavHostFragment instead of using findNavController
            val navHostFragment = supportFragmentManager
                .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
            val navController = navHostFragment.navController
            
            binding.bottomNavigation.setupWithNavController(navController)
            Log.d("MainActivity", "Navigation setup complete")
        } catch (e: Exception) {
            Log.e("MainActivity", "Error setting up navigation", e)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_profile -> {
                showProfileDialog()
                true
            }
            R.id.menu_rules -> {
                showRulesDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showProfileDialog() {
        AlertDialog.Builder(this)
            .setTitle("Profile / Login")
            .setMessage("Email authentication feature coming soon!\n\nThis will allow you to:\n• Create an account\n• Login with email\n• Sync data across devices\n• Backup match history")
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showRulesDialog() {
        val rulesText = """
            📋 HOW TO USE KABADDI ARENA
            
            🟡 RAIDING BUTTONS:
            
            • RAID ✓ - Successful raid with touch points
              Use when: Raider touches defenders and returns safely
            
            • RAID ✗ - Failed raid
              Use when: Raider gets caught/tackled by defenders
            
            • EMPTY RAID - Successful raid without points
              Use when: Raider crosses the line and returns without touching anyone
            
            • BONUS POINT - Bonus point earned
              Use when: Raider crosses the bonus line
            
            • TOUCH POINT - Add touch point
              Use when: Raider touches 1, 2, or 3 defenders
              Press multiple times for multiple touches
            
            🛡️ DEFENDING BUTTONS:
            
            • TACKLE ✓ - Successful tackle
              Use when: Your defender successfully tackles the raider
            
            • TACKLE ✗ - Failed tackle
              Use when: Raider makes your defender out
            
            • SUPER TACKLE - Super tackle (3+ defenders)
              Use when: 3 or more defenders tackle the raider together
            
            ⚙️ OTHER FEATURES:
            
            • UNDO LAST - Remove the last logged event
            • END MATCH - Finish match and view performance card
            • Long press on match in history to DELETE
            
            💡 TIP: Stats update in real-time as you log events!
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Rules & Instructions")
            .setMessage(rulesText)
            .setPositiveButton("Got it!", null)
            .show()
    }
}