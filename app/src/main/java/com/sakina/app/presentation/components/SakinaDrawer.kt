package com.sakina.app.presentation.components

import com.sakina.app.ui.theme.SakinaColors

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.automirrored.outlined.ExitToApp
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sakina.app.data.user.User
import com.sakina.app.data.user.UserRole

@Composable
fun SakinaDrawer(
    user: User?,
    onProfileClick: () -> Unit,
    onNotesClick: () -> Unit,
    onFindMosqueClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSignOutClick: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = SakinaColors.Background,
        modifier = Modifier
            .fillMaxHeight()
            .width(300.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = SakinaColors.PrimaryGreen,
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = (user?.displayName?.firstOrNull()?.uppercase() ?: "?"),
                            color = SakinaColors.AccentGold,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Sakina",
                        color = SakinaColors.PrimaryGreen,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Daily worship companion",
                        color = SakinaColors.MutedText,
                        fontSize = 11.sp
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = user?.displayName ?: "Guest",
                color = SakinaColors.BodyText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = user?.email ?: "",
                color = SakinaColors.SecondaryText,
                fontSize = 13.sp
            )
            user?.role?.let { role ->
                Spacer(Modifier.height(6.dp))
                RoleBadge(role)
            }
        }

        HorizontalDivider(color = Color(0xFFE5E0D5))

        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            DrawerItem(
                label = "Profile",
                icon = Icons.Outlined.Person,
                onClick = onProfileClick
            )
            DrawerItem(
                label = "Notes",
                icon = Icons.AutoMirrored.Outlined.Article,
                onClick = onNotesClick
            )
            DrawerItem(
                label = "Find a mosque",
                icon = Icons.Outlined.LocationOn,
                onClick = onFindMosqueClick
            )
            DrawerItem(
                label = "Settings",
                icon = Icons.Outlined.Settings,
                onClick = onSettingsClick
            )
        }

        HorizontalDivider(color = Color(0xFFE5E0D5))

        DrawerItem(
            label = "Sign out",
            icon = Icons.AutoMirrored.Outlined.ExitToApp,
            onClick = onSignOutClick,
            tint = SakinaColors.ErrorRed
        )
    }
}

@Composable
private fun DrawerItem(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    tint: Color = SakinaColors.BodyText
) {
    NavigationDrawerItem(
        label = { Text(label, color = tint, fontSize = 14.sp) },
        icon = { Icon(icon, contentDescription = label, tint = tint) },
        selected = false,
        onClick = onClick,
        colors = NavigationDrawerItemDefaults.colors(
            unselectedContainerColor = Color.Transparent
        ),
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
    )
}

@Composable
private fun RoleBadge(role: UserRole) {
    val (text, bg, fg) = when (role) {
        UserRole.MEMBER -> Triple("MEMBER", Color(0xFFE5E0D5), SakinaColors.BodyText)
        UserRole.PENDING_IMAM -> Triple("PENDING IMAM", SakinaColors.WarningBackground, SakinaColors.WarningAmber)
        UserRole.IMAM -> Triple("IMAM", SakinaColors.PrimaryGreen, SakinaColors.AccentGold)
        UserRole.ADMIN -> Triple("ADMIN", SakinaColors.BodyText, SakinaColors.AccentGold)
        UserRole.UNKNOWN -> Triple("UNKNOWN", Color(0xFFE5E0D5), SakinaColors.SecondaryText)
    }
    Surface(
        color = bg,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(11.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = text,
                color = fg,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
