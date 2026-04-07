package com.caiosilva.skillforge.core.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.School
import androidx.compose.ui.graphics.vector.ImageVector

object IconMapper {

    private val iconMap = mapOf(
        "framework" to Icons.Outlined.Build,
        "ui_views" to Icons.Outlined.Palette,
        "jetpack" to Icons.Outlined.Extension,
        "business_logic" to Icons.Outlined.Cloud,
        "compose_fundamentals" to Icons.Outlined.Code,
        "compose_advanced" to Icons.Outlined.Brush,
        "build_release" to Icons.Outlined.RocketLaunch,
    )

    fun getIcon(iconName: String): ImageVector =
        iconMap[iconName] ?: Icons.Outlined.School
}
