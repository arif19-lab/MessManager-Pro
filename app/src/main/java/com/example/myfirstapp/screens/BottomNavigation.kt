package com.example.myfirstapp.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CustomBottomNavigation(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    language: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            bottomNavItems.forEach { screen ->
                val selected = currentRoute == screen.route
                val scale by animateFloatAsState(targetValue = if (selected) 1.1f else 1.0f)
                val color by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )

                // Define different active colors for each bottom nav item
                val activeColor = when(screen) {
                    Screen.Dashboard -> Color(0xFF2196F3)  // Blue
                    Screen.Members -> Color(0xFF4CAF50)     // Green
                    Screen.Meals -> Color(0xFFFF9800)       // Orange
                    Screen.Settings -> Color(0xFF607D8B)    // Blue Gray
                    else -> MaterialTheme.colorScheme.primary
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))  // Changed from CircleShape to RoundedCornerShape
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (!selected) onNavigate(screen.route)
                        }
                        .background(if (selected) activeColor.copy(alpha = 0.2f) else Color.Transparent)  // Add background for active state
                        .border(  // Add border for active state
                            width = if (selected) 2.dp else 0.dp,
                            color = if (selected) activeColor else Color.Transparent,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(8.dp)
                ) {
                    if (selected) {
                        if (screen.selectedIconVector != null)
                            Icon(screen.selectedIconVector, contentDescription = screen.getLabel(language), tint = color, modifier = Modifier.size(26.dp).scale(scale))
                        else if (screen.selectedIconDrawable != null)
                            Icon(painterResource(screen.selectedIconDrawable), contentDescription = screen.getLabel(language), tint = color, modifier = Modifier.size(26.dp).scale(scale))
                    } else {
                        if (screen.unselectedIconVector != null)
                            Icon(screen.unselectedIconVector, contentDescription = screen.getLabel(language), tint = color, modifier = Modifier.size(26.dp).scale(scale))
                        else if (screen.unselectedIconDrawable != null)
                            Icon(painterResource(screen.unselectedIconDrawable), contentDescription = screen.getLabel(language), tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(26.dp).scale(scale))
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = screen.getLabel(language),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 10.sp
                        ),
                        color = if (selected) color else color.copy(alpha = 0.7f)
                    )

                }
            }
        }
    }
}