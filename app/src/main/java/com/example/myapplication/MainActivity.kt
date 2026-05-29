package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.composables.MainScreen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

data class HpCharacter(
    val id: String,
    val name: String,
    val house: String,
    val actor: String,
    val image: String,
    val patronus: String
)

data class HouseLore(
    val name: String,
    val color: Color,
    val icon: ImageVector,
    val founder: String,
    val values: String,
    val lore: String
)

data class MagicPlace(
    val id: String,
    val name: String,
    val description: String,
    val history: String
)

interface ApiService {
    @GET("characters")
    suspend fun getCharacters(): List<HpCharacter>
}

object RetrofitClient {
    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://hp-api.onrender.com/api/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}

sealed class Screen(val route: String, val title: String = "", val icon: ImageVector? = null) {
    object CharsTab : Screen("chars_tab", "Personajes", Icons.Default.Person)
    object HousesTab : Screen("houses_tab", "Casas", Icons.Default.Home)
    object PlacesTab : Screen("places_tab", "Lugares", Icons.Default.Place)
}

data class HpUiState(
    val isLoading: Boolean = false,
    val characters: List<HpCharacter> = emptyList(),
    val errorMessage: String? = null,      // Controla el contenido del Snackbar
    val showErrorDialog: Boolean = false   // Controla la visibilidad del AlertDialog
)

class HpViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(HpUiState())
    val uiState: StateFlow<HpUiState> = _uiState.asStateFlow()

    val houses = listOf(
        HouseLore("Gryffindor", Color(0xFF740001), Icons.Default.Star, "Godric Gryffindor", "Valor, caballerosidad, osadía.", "Una de las cuatro casas del Colegio Hogwarts de Magia y Hechicería."),
        HouseLore("Slytherin", Color(0xFF1A472A), Icons.Default.Build, "Salazar Slytherin", "Ambición, astucia, determinación.", "Una de las cuatro casas del Colegio Hogwarts de Magia y Hechicería."),
        HouseLore("Hufflepuff", Color(0xFFECB939), Icons.Default.Favorite, "Helga Hufflepuff", "Trabajo duro, lealtad, paciencia.", "Una de las cuatro casas del Colegio Hogwarts de Magia y Hechicería."),
        HouseLore("Ravenclaw", Color(0xFF0E1A40), Icons.Default.Info, "Rowena Ravenclaw", "Inteligencia, curiosidad, sabiduría.", "Una de las cuatro casas del Colegio Hogwarts de Magia y Hechicería.")
    )

    val magicPlaces = listOf(
        MagicPlace("diagonal", "Callejón Diagon", "El centro comercial mágico de Londres.", "Oculto tras el Caldero Chorreante, es donde los estudiantes compran sus varitas y calderos en tiendas emblemáticas como Ollivanders."),
        MagicPlace("hogsmeade", "Hogsmeade", "El pueblo de las golosinas mágicas.", "Un pueblo pintoresco cubierto de nieve cerca de Hogwarts, famoso por la cerveza de mantequilla y la tienda de bromas Zonko."),
        MagicPlace("hogwarts", "Castillo de Hogwarts", "El Colegio Hogwarts de Magia y Hechicería.", "Un castillo inmenso y majestuoso situado en las montañas de Escocia, protegido por innumerables encantamientos antiguos y fundado hace más de mil años."),
        MagicPlace("azkaban", "Prisión de Azkaban", "La prisión de máxima seguridad para magos.", "Situada en una isla en medio del Mar del Norte, fue custodiada durante siglos por los terroríficos Dementores, hasta 1998.")
    )

    init { fetchCharacters() }

    fun fetchCharacters() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, showErrorDialog = false) }
            try {
                val res = RetrofitClient.apiService.getCharacters()
                _uiState.update { it.copy(isLoading = false, characters = res.filter { c -> c.image.isNotEmpty() }) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Error de red: No se pudo conectar al servidor.",
                        showErrorDialog = true
                    )
                }
            }
        }
    }

    fun clearErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun dismissErrorDialog() {
        _uiState.update { it.copy(showErrorDialog = false) }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                MainScreen()
            }
        }
    }
}