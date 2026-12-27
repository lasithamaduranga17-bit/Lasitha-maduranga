package com.example.ui.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.StageAccepted
import com.example.ui.theme.StageAppointments
import com.example.ui.theme.StageCalled
import com.example.ui.theme.StageFollowUp
import com.example.ui.theme.StageNamerCall
import com.example.ui.theme.StageProposal
import com.example.ui.theme.StageQuotations
import com.example.ui.theme.StageVisited

enum class PipelineStage(
    val route: String,
    val title: String,
    val sinhalaSubtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val stepNumber: Int,
) {
    NAMER_CALL(
        route = "namer_call",
        title = "Namer Call",
        sinhalaSubtitle = "පාරිභෝගික ලැයිස්තුව",
        icon = Icons.Rounded.PersonAdd,
        accent = StageNamerCall,
        stepNumber = 1,
    ),
    CALLED(
        route = "called",
        title = "Called",
        sinhalaSubtitle = "දුරකථන ඇමතුම්",
        icon = Icons.Rounded.Call,
        accent = StageCalled,
        stepNumber = 2,
    ),
    APPOINTMENTS(
        route = "appointments",
        title = "Appointments",
        sinhalaSubtitle = "හමුවීම් වේලාවන්",
        icon = Icons.Rounded.CalendarMonth,
        accent = StageAppointments,
        stepNumber = 3,
    ),
    VISITED(
        route = "visited",
        title = "Visited",
        sinhalaSubtitle = "හමුවීම් සටහන්",
        icon = Icons.Rounded.DirectionsWalk,
        accent = StageVisited,
        stepNumber = 4,
    ),
    QUOTATIONS(
        route = "quotations",
        title = "Quotations",
        sinhalaSubtitle = "කොටේෂන් ලේඛන",
        icon = Icons.Rounded.Description,
        accent = StageQuotations,
        stepNumber = 5,
    ),
    PROPOSAL(
        route = "proposal",
        title = "Proposal",
        sinhalaSubtitle = "යෝජනා පෝරම",
        icon = Icons.Rounded.Assignment,
        accent = StageProposal,
        stepNumber = 6,
    ),
    FOLLOW_UP(
        route = "follow_up",
        title = "Follow Up",
        sinhalaSubtitle = "පසු විපරම්",
        icon = Icons.Rounded.Repeat,
        accent = StageFollowUp,
        stepNumber = 7,
    ),
    ACCEPTED(
        route = "accepted",
        title = "Accepted",
        sinhalaSubtitle = "අනුමත පොලිසි",
        icon = Icons.Rounded.Verified,
        accent = StageAccepted,
        stepNumber = 8,
    ),
}
