package com.shoply.shopping

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.shoply.shopping.R

class MainActivity : AppCompatActivity() {
    lateinit var database: ShopDatabase
    private lateinit var navigation: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        database = ShopDatabase(this)
        navigation = findViewById(R.id.bottom_navigation)
        navigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_catalog -> showFragment(CatalogFragment())
                R.id.nav_favorites -> showFragment(FavoritesFragment())
                R.id.nav_cart -> showFragment(CartFragment())
                R.id.nav_profile -> showFragment(ProfileFragment())
            }
            true
        }
        if (savedInstanceState == null) navigation.selectedItemId = R.id.nav_catalog
    }

    fun showFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction().replace(R.id.fragment_container, fragment).commit()
    }

    fun refreshCurrent() {
        val id = navigation.selectedItemId
        navigation.selectedItemId = id
    }
}