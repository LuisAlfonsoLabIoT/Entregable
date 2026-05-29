package com.example.myapplication.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.myapplication.HpViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HousesTab(viewModel: HpViewModel, navController: NavHostController) {
    Scaffold(topBar = { TopAppBar(title = { Text("Casas de Hogwarts") }) }) { p ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            Modifier.padding(p).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(viewModel.houses) { house ->
                Card(
                    modifier = Modifier.height(180.dp).clickable { navController.navigate("house_detail/${house.name}") },
                    colors = CardDefaults.cardColors(containerColor = house.color.copy(alpha = 0.9f))
                ) {
                    Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Icon(house.icon, contentDescription = null, Modifier.size(70.dp), tint = Color.White)
                        Spacer(Modifier.height(12.dp))
                        Text(house.name, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 20.sp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HouseDetailScreen(houseName: String, viewModel: HpViewModel, navController: NavHostController) {
    val house = viewModel.houses.find { it.name == houseName }
    val members = viewModel.uiState.collectAsState().value.characters.filter { it.house == houseName }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(houseName) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, null)
                    }
                }
            )
        }
    ) { p ->
        house?.let {
            LazyColumn(Modifier.padding(p).fillMaxSize().padding(16.dp)) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(80.dp).clip(CircleShape).background(it.color), contentAlignment = Alignment.Center) {
                            Icon(it.icon, contentDescription = null, Modifier.size(50.dp), tint = Color.White)
                        }
                        Spacer(Modifier.width(20.dp))
                        Column {
                            Text("Fundador:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(it.founder, style = MaterialTheme.typography.titleLarge, color = it.color, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(it.lore, style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(12.dp))
                    Text("Valores:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                    Text(it.values, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(24.dp))
                    Text("Miembros Famosos (en la app):", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    HorizontalDivider(Modifier.padding(vertical = 10.dp))
                }
                items(members) { char ->
                    Text("• ${char.name}", Modifier.padding(vertical = 5.dp), fontSize = 16.sp)
                }
            }
        }
    }
}