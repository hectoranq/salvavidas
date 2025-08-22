package com.salvavidas.app.core.navigation

import com.salvavidas.app.R

sealed class NavigationItem(var route: String, var icon: Int, var title: Int) {
    object Home : NavigationItem("home", R.drawable.baseline_home_24, R.string.home)
    object Contact : NavigationItem("contact", R.drawable.baseline_person_24, R.string.contacts)
    object Location : NavigationItem("location", R.drawable.map_16dp, R.string.my_location)
    object Device : NavigationItem("device", R.drawable.rocket_launch_16dp, R.string.sync)
    object Setting : NavigationItem("setting", R.drawable.settings_16dp, R.string.settings)
    //Module Help
    object Term : NavigationItem("term", R.drawable.settings_16dp, R.string.settings)
    object Help : NavigationItem("help", R.drawable.settings_16dp, R.string.settings)

}