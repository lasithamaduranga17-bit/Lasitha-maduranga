package com.example.ui.navigation

object AppRoutes {
    const val AUTH = "auth"
    const val HOME = "home"
    const val NAMER_CALL = "namer_call"
    const val CALLED = "called"
    const val APPOINTMENTS = "appointments"
    const val APPOINTMENT_NOTES = "appointment_notes/{appointmentId}"
    const val VISITED = "visited"
    const val QUOTATIONS = "quotations"
    const val PROPOSAL = "proposal"
    const val FOLLOW_UP = "follow_up"
    const val ACCEPTED = "accepted"
    const val CUSTOMER_JOURNEY = "customer_journey/{customerId}"
    const val ADMIN = "admin"
    const val PROFILE = "profile"
    const val INCOME_PLANNING = "income_planning"
    const val DAILY_ACTIVITY_REVIEW = "daily_activity_review"
    const val POLICY_PREMIUM_CARD = "policy_premium_card"

    fun appointmentNotes(appointmentId: Long): String = "appointment_notes/$appointmentId"
    fun customerJourney(customerId: Long): String = "customer_journey/$customerId"
}
