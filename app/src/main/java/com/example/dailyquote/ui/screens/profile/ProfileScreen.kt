package com.example.dailyquote.ui.screens.profile

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dailyquote.ui.theme.AccentPurple
import com.example.dailyquote.ui.theme.BackgroundDark
import com.example.dailyquote.ui.theme.CardDark
// import com.example.dailyquote.ui.theme.Primary
import com.example.dailyquote.ui.theme.SurfaceDark
import com.example.dailyquote.ui.theme.TextWhite
import com.example.dailyquote.ui.theme.TextWhite40
import com.example.dailyquote.ui.theme.TextWhite60

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = viewModel(),
    onSignOut: () -> Unit,
    onNavigateToAuth: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    
    // Edit Profile Dialog
    if (uiState.showEditProfileDialog) {
        com.example.dailyquote.ui.components.EditProfileDialog(
            currentName = uiState.profile?.displayName ?: "",
            currentAvatarUrl = uiState.profile?.avatarUrl,
            isLoading = uiState.editProfileLoading,
            error = uiState.editProfileError,
            onDismiss = { viewModel.hideEditProfileDialog() },
            onSave = { name: String, currentPassword: String?, newPassword: String?, imageUri: Uri? ->
                viewModel.updateProfile(name, currentPassword, newPassword, imageUri)
            }
        )
    }
    
    // Notification Settings Dialog
    if (uiState.showNotificationDialog) {
        com.example.dailyquote.ui.components.NotificationDialog(
            isEnabled = uiState.notificationEnabled,
            savedHour = uiState.notificationHour,
            savedMinute = uiState.notificationMinute,
            onDismiss = { viewModel.hideNotificationDialog() },
            onSave = { enabled, hour, minute ->
                viewModel.saveNotificationSettings(enabled, hour, minute)
            }
        )
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (uiState.isLoading) {
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.align(Alignment.Center)
            )
        } else if (!uiState.isLoggedIn) {
            // Not logged in state
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(64.dp)
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    text = "Sign in to view your profile",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = "Sync your favorites, collections, and stats across devices.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                androidx.compose.material3.Button(
                    onClick = onNavigateToAuth,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Login / Sign Up",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Text(
                    text = "Profile",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                // Avatar
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(MaterialTheme.colorScheme.primary, AccentPurple)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    val avatarUrl = uiState.profile?.avatarUrl
                    if (!avatarUrl.isNullOrBlank()) {
                        // Display actual profile image
                        coil.compose.AsyncImage(
                            model = avatarUrl,
                            contentDescription = "Profile Photo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                        )
                    } else {
                        // Fallback to initial letter
                        val initial = uiState.profile?.displayName?.firstOrNull()?.toString()?.uppercase()
                            ?: uiState.userEmail.firstOrNull()?.toString()?.uppercase() 
                            ?: "U"
                        Text(
                            text = initial.toString(),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Name
                Text(
                    text = uiState.profile?.displayName ?: "User",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
                
                // Email
                Text(
                    text = uiState.userEmail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                

                

                
                Spacer(modifier = Modifier.height(12.dp))
                
                StatsCard(
                    title = "Favorites",
                    value = uiState.stats.favoritesCount.toString(),
                    icon = Icons.Default.Favorite,
                    gradient = listOf(SurfaceDark, SurfaceDark)
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                StatsCard(
                    title = "Streak",
                    value = "${uiState.stats.currentStreak} Days",
                    icon = Icons.Default.LocalFireDepartment,
                    gradient = listOf(SurfaceDark, SurfaceDark)
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Spacer(modifier = Modifier.height(16.dp))

                // Appearance
                Text(
                    text = "Appearance",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Font Size
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.MenuBook,
                                    contentDescription = null,
                                    tint = TextWhite60,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(
                                    text = "Font Size",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextWhite
                                )
                            }
                            Text(
                                text = "${(uiState.fontScale * 100).toInt()}%",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextWhite60
                            )
                        }
                        
                        androidx.compose.material3.Slider(
                            value = uiState.fontScale,
                            onValueChange = { viewModel.updateFontScale(it) },
                            valueRange = 0.8f..1.4f,
                            steps = 5,
                            colors = androidx.compose.material3.SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                inactiveTrackColor = TextWhite40
                            )
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))

                // Accent Color
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = null,
                                tint = TextWhite60,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = "Accent Color",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextWhite
                            )
                        }
                        
                        // Color Circles
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                             val colors = listOf(
                                 Color(0xFF2962FF), // Blue
                                 Color(0xFF7C4DFF), // Purple
                                 Color(0xFF009688)  // Teal
                             )
                             colors.forEachIndexed { index, color ->
                                 Box(
                                     modifier = Modifier
                                         .size(28.dp)
                                         .clip(CircleShape)
                                         .background(color)
                                         .then(
                                             if (uiState.accentColorIndex == index) {
                                                 Modifier.border(2.dp, Color.White, CircleShape)
                                             } else Modifier
                                         )
                                         .clickable { viewModel.updateAccentColorIndex(index) }
                                 )
                             }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                SettingsItemWithSwitch(
                    icon = Icons.Default.DarkMode,
                    title = "App Theme",
                    subtitle = if (uiState.isDarkMode) "Dark" else "Light",
                    isChecked = uiState.isDarkMode,
                    onCheckedChange = { viewModel.toggleDarkMode() }
                )

                Spacer(modifier = Modifier.height(24.dp))
                
                // Account Settings section
                Text(
                    text = "Account Settings",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Settings items
                SettingsItem(
                    icon = Icons.Default.Edit,
                    title = "Edit Profile",
                    enabled = !uiState.isOffline,
                    onClick = { viewModel.showEditProfileDialog() }
                )
                
                SettingsItem(
                    icon = Icons.Default.Notifications,
                    title = "Notifications",
                    onClick = { viewModel.showNotificationDialog() }
                )
                

                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Logout
                SettingsItem(
                    icon = Icons.AutoMirrored.Filled.Logout,
                    title = "Sign Out",
                    titleColor = if (uiState.isOffline) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFFEF4444),
                    enabled = !uiState.isOffline,
                    onClick = { viewModel.signOut(onSignOut) }
                )
                
                // Bottom spacing for nav bar
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}

@Composable
private fun StatsCard(
    title: String,
    value: String,
    icon: ImageVector,
    gradient: List<Color>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(gradient))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextWhite60
                    )
                    Text(
                        text = value,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = TextWhite40,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

@Composable
private fun SettingsItem(
    icon: ImageVector,
    title: String,
    titleColor: Color = TextWhite,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        onClick = { if (enabled) onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) TextWhite60 else TextWhite40,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (enabled) titleColor else TextWhite40
                )
            }
            
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = if (enabled) TextWhite40 else TextWhite40.copy(alpha = 0.5f)
            )
        }
    }
    
    Spacer(modifier = Modifier.height(8.dp))
}

@Composable
private fun SettingsItemWithSwitch(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = TextWhite60,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextWhite
                )
            }
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextWhite60
                )
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = isChecked,
                    onCheckedChange = onCheckedChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.primary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                        uncheckedThumbColor = TextWhite60,
                        uncheckedTrackColor = TextWhite40
                    )
                )
            }
        }
    }
    
    Spacer(modifier = Modifier.height(8.dp))
}
