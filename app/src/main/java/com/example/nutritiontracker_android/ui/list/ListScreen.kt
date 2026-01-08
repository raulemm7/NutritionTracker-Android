package com.example.nutritiontracker_android.ui.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.nutritiontracker_android.worker.DailyReminderWorker
import java.util.concurrent.TimeUnit

@Composable
fun ListScreen(
    navController: NavController,
    repository: com.example.nutritiontracker_android.data.repository.NutritionRepository,
    userPreferences: com.example.nutritiontracker_android.data.local.UserPreferencesManager,
    tokenManager: com.example.nutritiontracker_android.data.network.TokenManager,
    listViewModel: ListViewModel = viewModel { ListViewModel(repository, userPreferences, tokenManager) }
) {
    val meals by listViewModel.meals.collectAsState()
    val selectedDate by listViewModel.selectedDate.collectAsState()

    var showAddMealDialog by remember { mutableStateOf(false) }

    if (showAddMealDialog) {
        AddMealDialog(
            onDismiss = { showAddMealDialog = false },
            onConfirm = { name, type ->
                listViewModel.addMeal(name, type)
                showAddMealDialog = false
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Network status banner at the top
        com.example.nutritiontracker_android.ui.components.NetworkStatusBanner()
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Your Meals",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // Sync button
                IconButton(
                    onClick = {
                        com.example.nutritiontracker_android.worker.WorkManagerScheduler
                            .triggerImmediateSync(navController.context)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Sync Data"
                    )
                }
                
                // Add meal button
                FloatingActionButton(
                    onClick = { showAddMealDialog = true },
                    modifier = Modifier.size(48.dp)
                ) {
                    Text("+", style = MaterialTheme.typography.headlineMedium)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Demo: Test notification button
        val context = LocalContext.current
        Button(
            onClick = {
                val testRequest = OneTimeWorkRequestBuilder<DailyReminderWorker>()
                    .setInitialDelay(5, TimeUnit.SECONDS)
                    .setInputData(workDataOf(DailyReminderWorker.KEY_MEAL_TYPE to "breakfast"))
                    .build()
                WorkManager.getInstance(context).enqueue(testRequest)
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary
            )
        ) {
            Text("🔔 Test Notification (5 seconds)")
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Sensor monitoring button
        Button(
            onClick = {
                navController.navigate("sensor")
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.tertiary
            )
        ) {
            Text("📱 Monitorul de Orientare")
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Date selector
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { listViewModel.changeDate(-1) }
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Previous Day"
                    )
                }
                
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = formatDateDisplay(selectedDate),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = selectedDate,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                    )
                }
                
                IconButton(
                    onClick = { listViewModel.changeDate(1) }
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "Next Day"
                    )
                }
            }
        }
        
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(meals) { meal ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { navController.navigate("edit/${meal.id}/$selectedDate") },
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = meal.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Tap to manage foods",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun AddMealDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, mealType: String) -> Unit
) {
    var mealName by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("breakfast") }
    val mealTypes = listOf("breakfast", "lunch", "dinner", "snack")
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Add New Meal",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                
                OutlinedTextField(
                    value = mealName,
                    onValueChange = { mealName = it },
                    label = { Text("Meal Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                Text(
                    text = "Meal Type",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    mealTypes.forEach { type ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedType = type }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedType == type,
                                onClick = { selectedType = type }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = type.replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (mealName.isNotBlank()) {
                                onConfirm(mealName, selectedType)
                            }
                        },
                        enabled = mealName.isNotBlank()
                    ) {
                        Text("Add")
                    }
                }
            }
        }
    }
}

private fun formatDateDisplay(dateString: String): String {
    return try {
        val parser = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        val formatter = java.text.SimpleDateFormat("EEEE, MMM dd", java.util.Locale.getDefault())
        val date = parser.parse(dateString)
        formatter.format(date ?: java.util.Date())
    } catch (e: Exception) {
        dateString
    }
}
