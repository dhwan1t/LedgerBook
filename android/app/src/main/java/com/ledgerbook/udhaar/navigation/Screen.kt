package com.ledgerbook.udhaar.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Home : Screen("home")
    object AddCustomer : Screen("add_customer")
    object CustomerProfile : Screen("customer_profile/{contactId}") {
        fun createRoute(contactId: Long) = "customer_profile/$contactId"
    }
    object AddTransaction : Screen("add_transaction/{contactId}") {
        fun createRoute(contactId: Long) = "add_transaction/$contactId"
    }
    object Camera : Screen("camera/{returnRoute}") {
        fun createRoute(returnRoute: String) = "camera/$returnRoute"
    }
    object Speech : Screen("speech")
    object Reports : Screen("reports")
    object Parties : Screen("parties")
    object Bills : Screen("bills")
    object Items : Screen("items")
    object More : Screen("more")
}
