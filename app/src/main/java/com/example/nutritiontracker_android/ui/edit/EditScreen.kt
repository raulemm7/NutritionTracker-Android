package com.example.nutritiontracker_android.ui.edit

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.nutritiontracker_android.data.Food
import com.example.nutritiontracker_android.ui.components.CameraCapture

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditScreen(
    navController: NavController,
    mealId: Int,
    date: String,
    repository: com.example.nutritiontracker_android.data.repository.NutritionRepository,
    userPreferences: com.example.nutritiontracker_android.data.local.UserPreferencesManager,
    tokenManager: com.example.nutritiontracker_android.data.network.TokenManager,
    editViewModel: EditViewModel = viewModel { EditViewModel(mealId, date, repository, userPreferences, tokenManager) }
) {
    val meal by editViewModel.meal.collectAsState()
    val foods by editViewModel.foods.collectAsState()
    val isLoading by editViewModel.isLoading.collectAsState()
    val errorMessage by editViewModel.errorMessage.collectAsState()
    val foodToUpdateImage by editViewModel.foodToUpdateImage.collectAsState()

    var foodName by remember { mutableStateOf(TextFieldValue("")) }
    var foodCalories by remember { mutableStateOf(TextFieldValue("")) }

    val context = LocalContext.current
    var foodForPermissionRequest by remember { mutableStateOf<Food?>(null) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            foodForPermissionRequest?.let {
                editViewModel.onTakePhotoClick(it)
            }
        }
        foodForPermissionRequest = null
    }

    if (foodToUpdateImage != null) {
        CameraCapture(
            onImageFileTaken = { file ->
                editViewModel.onImageFileTaken(file)
            },
            onClose = { editViewModel.onTakePhotoClick(null) }
        )
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(meal?.name ?: "Loading...") },
                    navigationIcon = {
                        IconButton(onClick = { navController.navigateUp() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                if (isLoading) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    // Total calories card
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Total Calories",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${editViewModel.getTotalCalories()}",
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Add food section
                    Text(
                        text = "Add Food",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    OutlinedTextField(
                        value = foodName,
                        onValueChange = { foodName = it },
                        label = { Text("Food Name") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = foodCalories,
                        onValueChange = { foodCalories = it },
                        label = { Text("Calories") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (errorMessage != null) {
                        Text(
                            text = errorMessage!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    Button(
                        onClick = {
                            val calories = foodCalories.text.toIntOrNull() ?: 0
                            editViewModel.addFood(foodName.text, calories)
                            foodName = TextFieldValue("")
                            foodCalories = TextFieldValue("")
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add Food")
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Foods list
                    Text(
                        text = "Foods (${foods.size})",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(foods) { food ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = food.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(
                                                text = "${food.calories} cal",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = {
                                            when (PackageManager.PERMISSION_GRANTED) {
                                                ContextCompat.checkSelfPermission(
                                                    context,
                                                    Manifest.permission.CAMERA
                                                ) -> {
                                                    editViewModel.onTakePhotoClick(food)
                                                }
                                                else -> {
                                                    foodForPermissionRequest = food
                                                    launcher.launch(Manifest.permission.CAMERA)
                                                }
                                            }
                                        }) {
                                            Icon(
                                                Icons.Default.CameraAlt,
                                                contentDescription = "Take Photo"
                                            )
                                        }
                                        IconButton(onClick = { editViewModel.deleteFood(food.id) }) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Delete",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                    food.imagePath?.let {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Image(
                                            painter = rememberAsyncImagePainter(it),
                                            contentDescription = "Food Image",
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(200.dp),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
