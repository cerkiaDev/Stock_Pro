package com.example.stockpro

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

data class Producto(
    val id: Int,
    val nombre: String,
    val descripcion: String,
    val precio: Double,
    val stockActual: Int
)

class StockViewModel : ViewModel() {
    private val _productos: SnapshotStateList<Producto> = listOf(
        Producto(1, "Taladro industrial", "Herramienta eléctrica para perforación.", 85.50, 8),
        Producto(2, "Casco de seguridad", "Casco resistente para operarios.", 18.75, 4),
        Producto(3, "Guantes anticorte", "Guantes de protección nivel industrial.", 9.99, 14),
        Producto(4, "Caja de tornillos", "Tornillos galvanizados de uso general.", 12.40, 0),
        Producto(5, "Cinta métrica", "Cinta de medición de 5 metros.", 6.25, 3),
        Producto(6, "Linterna recargable", "Linterna LED para trabajo nocturno.", 22.00, 11)
    ).toMutableStateList()

    val productos: List<Producto>
        get() = _productos

    fun obtenerProducto(id: Int): Producto? {
        return _productos.firstOrNull { it.id == id }
    }

    fun actualizarStock(id: Int, nuevaCantidad: Int) {
        val indice = _productos.indexOfFirst { it.id == id }
        if (indice != -1 && nuevaCantidad >= 0) {
            _productos[indice] = _productos[indice].copy(stockActual = nuevaCantidad)
        }
    }

    fun calcularValorTotalInventario(): Double {
        return _productos.sumOf { it.precio * it.stockActual }
    }

    fun obtenerProductosEnRiesgo(): List<Producto> {
        return _productos.filter { it.stockActual < 5 }
    }

    fun contarProductosSinStock(): Int {
        return _productos.count { it.stockActual == 0 }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    StockProApp()
                }
            }
        }
    }
}

@Composable
fun StockProApp() {
    val navController = rememberNavController()
    val stockViewModel: StockViewModel = viewModel()

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(
                onIngresar = { nombre ->
                    navController.navigate("catalogo/${Uri.encode(nombre)}")
                }
            )
        }
        composable(
            route = "catalogo/{operario}",
            arguments = listOf(navArgument("operario") { type = NavType.StringType })
        ) { backStackEntry ->
            val operario = backStackEntry.arguments?.getString("operario").orEmpty()
            CatalogoScreen(
                operario = operario,
                viewModel = stockViewModel,
                onEditarProducto = { productoId ->
                    navController.navigate("editar/$productoId")
                },
                onReporte = {
                    navController.navigate("reporte/${Uri.encode(operario)}")
                }
            )
        }
        composable(
            route = "editar/{productoId}",
            arguments = listOf(navArgument("productoId") { type = NavType.IntType })
        ) { backStackEntry ->
            val productoId = backStackEntry.arguments?.getInt("productoId") ?: 0
            EditarStockScreen(
                productoId = productoId,
                viewModel = stockViewModel,
                onVolver = { navController.popBackStack() }
            )
        }
        composable(
            route = "reporte/{operario}",
            arguments = listOf(navArgument("operario") { type = NavType.StringType })
        ) {
            ReporteScreen(
                viewModel = stockViewModel,
                onVolver = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun LoginScreen(onIngresar: (String) -> Unit) {
    Button(onClick = { onIngresar("Operario") }) {
        Text("Ingresar al Sistema")
    }
}

@Composable
fun CatalogoScreen(
    operario: String,
    viewModel: StockViewModel,
    onEditarProducto: (Int) -> Unit,
    onReporte: () -> Unit
) {
    Button(onClick = { onEditarProducto(viewModel.productos.first().id) }) {
        Text("Operario: $operario")
    }
}

@Composable
fun EditarStockScreen(
    productoId: Int,
    viewModel: StockViewModel,
    onVolver: () -> Unit
) {
    Button(onClick = onVolver) {
        Text(viewModel.obtenerProducto(productoId)?.nombre ?: "Producto no encontrado")
    }
}

@Composable
fun ReporteScreen(
    viewModel: StockViewModel,
    onVolver: () -> Unit
) {
    Button(onClick = onVolver) {
        Text("Capital Invertido Total: ${viewModel.calcularValorTotalInventario()}")
    }
}
