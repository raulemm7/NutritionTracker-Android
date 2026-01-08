package com.example.nutritiontracker_android.ui.sensor

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nutritiontracker_android.service.PhoneOrientation

@Composable
fun OrientationStatusScreen(viewModel: SensorViewModel = viewModel()) {
    val orientation by viewModel.orientationState.collectAsState()
    val context = LocalContext.current
    
    // Track previous orientation to show toast only on change
    val previousOrientation = remember { mutableListOf<PhoneOrientation>(PhoneOrientation.Unknown) }
    
    LaunchedEffect(orientation) {
        if (previousOrientation.lastOrNull() != orientation && orientation != PhoneOrientation.Unknown) {
            // Show toast when orientation changes
            Toast.makeText(
                context,
                orientation.getDescription(),
                Toast.LENGTH_SHORT
            ).show()
            previousOrientation.clear()
            previousOrientation.add(orientation)
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Title
            Text(
                text = "Monitorul de Orientare",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            
            // Info card with current orientation
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Icon based on orientation
                    Icon(
                        imageVector = when (orientation) {
                            is PhoneOrientation.PortraitVertical -> Icons.Filled.Phone
                            is PhoneOrientation.LandscapeHorizontal -> Icons.Filled.Refresh
                            else -> Icons.Filled.Phone
                        },
                        contentDescription = "Phone orientation icon",
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    
                    // Current orientation text
                    Text(
                        text = orientation.getDescription(),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            
            // Status messages for each orientation
            StatusCard(
                title = "📱 Vertical",
                description = "Telefonul ţine poziţie portret",
                isActive = orientation is PhoneOrientation.PortraitVertical
            )
            
            StatusCard(
                title = "🔄 Orizontal",
                description = "Telefonul ţine poziţie peisaj",
                isActive = orientation is PhoneOrientation.LandscapeHorizontal
            )
            
            StatusCard(
                title = "📺 Paralel",
                description = "Telefonul este paralel cu solul",
                isActive = orientation is PhoneOrientation.FlatHorizontal
            )
        }
    }
}

@Composable
private fun StatusCard(
    title: String,
    description: String,
    isActive: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isActive) 8.dp else 2.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) {
                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (isActive) {
                Text(
                    text = "✓ Activ",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
