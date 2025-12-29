package com.shash.questionmaster.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Subject : Screen("subject")
    object PaperSelection : Screen("paper_selection")
    object Quiz : Screen("quiz")
}
