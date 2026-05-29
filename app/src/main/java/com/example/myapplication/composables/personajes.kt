package com.example.myapplication.composables

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import coil.compose.AsyncImage
import com.example.myapplication.*

@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val viewModel: HpViewModel = viewModel()

    val snackbarHostState = remember { SnackbarHostState() }
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message = message)
            viewModel.clearErrorMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = { BottomBar(navController) }
    ) { padding ->
        NavHost(navController, Screen.CharsTab.route, Modifier.padding(padding)) {
            // Aquí manda a llamar a las funciones de tus otros archivos de forma automática
            composable(Screen.CharsTab.route) { CharactersTab(viewModel, navController) }
            composable(Screen.HousesTab.route) { HousesTab(viewModel, navController) }
            composable(Screen.PlacesTab.route) { PlacesTab(viewModel, navController) }

            composable("char_detail/{id}") { it.arguments?.getString("id")?.let { id -> CharacterDetailScreen(id, viewModel, navController) } }
            composable("house_detail/{name}") { it.arguments?.getString("name")?.let { name -> HouseDetailScreen(name, viewModel, navController) } }
            composable("place_detail/{id}") { it.arguments?.getString("id")?.let { id -> PlaceDetailScreen(id, viewModel, navController) } }
        }
    }
}

@Composable
fun BottomBar(navController: NavHostController) {
    val items = listOf(Screen.CharsTab, Screen.HousesTab, Screen.PlacesTab)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar {
        items.forEach { screen ->
            NavigationBarItem(
                label = { Text(screen.title) },
                icon = { Icon(screen.icon!!, contentDescription = null) },
                selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharactersTab(viewModel: HpViewModel, navController: NavHostController) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(topBar = { TopAppBar(title = { Text("Personajes") }) }) { p ->
        if (state.showErrorDialog) {
            AlertDialog(
                onDismissRequest = { viewModel.dismissErrorDialog() },
                title = { Text("Error de Conexión") },
                text = { Text("Hubo un problema al cargar el mundo mágico. Verifica tu conexión a internet e inténtalo de nuevo.") },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.dismissErrorDialog()
                        viewModel.fetchCharacters()
                    }) {
                        Text("Reintentar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.dismissErrorDialog() }) {
                        Text("Cancelar")
                    }
                }
            )
        }

        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else {
            LazyColumn(Modifier.padding(p)) {
                items(state.characters) { char ->
                    ListItem(
                        headlineContent = { Text(char.name) },
                        supportingContent = { Text(char.house) },
                        leadingContent = { AsyncImage(char.image, null, Modifier.size(55.dp).clip(RoundedCornerShape(8.dp)), contentScale = ContentScale.Crop) },
                        modifier = Modifier.clickable { navController.navigate("char_detail/${char.id}") }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterDetailScreen(id: String, viewModel: HpViewModel, navController: NavHostController) {
    val char = viewModel.uiState.collectAsState().value.characters.find { it.id == id }
    Scaffold(topBar = { TopAppBar(title = { Text("Personaje") }, navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } }) }) { p ->
        char?.let {
            Column(Modifier.padding(p).fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                AsyncImage(it.image, null, Modifier.height(300.dp).clip(RoundedCornerShape(16.dp)), contentScale = ContentScale.Fit)
                Spacer(Modifier.height(16.dp))
                Text(it.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("Casa: ${it.house}", style = MaterialTheme.typography.titleLarge)
                Text("Actor: ${it.actor}", style = MaterialTheme.typography.bodyLarge)
                if (it.patronus.isNotEmpty()) Text("Patronus: ${it.patronus}", style = MaterialTheme.typography.bodyLarge, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
            }
        }
    }
}