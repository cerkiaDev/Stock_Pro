package com.example.stockpro

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import java.text.NumberFormat
import java.util.Locale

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
    var nombre by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Bienvenido a StockPro",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre del operario") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = { onIngresar(nombre.trim()) },
            enabled = nombre.trim().length >= 3,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ingresar al Sistema")
        }
    }
}

@Composable
fun CatalogoScreen(
    operario: String,
    viewModel: StockViewModel,
    onEditarProducto: (Int) -> Unit,
    onReporte: () -> Unit
) {
    var mostrarCriticos by remember { mutableStateOf(false) }
    val productos = if (mostrarCriticos) {
        viewModel.obtenerProductosEnRiesgo()
    } else {
        viewModel.productos
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onReporte) {
                Text("$")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = "Operario: $operario",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { mostrarCriticos = false }) {
                    Text("Ver Todo")
                }
                OutlinedButton(onClick = { mostrarCriticos = true }) {
                    Text("Stock Crítico")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(productos, key = { it.id }) { producto ->
                    ProductoCard(producto = producto, onClick = { onEditarProducto(producto.id) })
                }
            }
        }
    }
}

@Composable
fun ProductoCard(producto: Producto, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = producto.nombre,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text("Precio unitario: ${formatearDinero(producto.precio)}")
            Text(
                text = "Stock actual: ${producto.stockActual}",
                color = if (producto.stockActual < 5) Color.Red else Color.Unspecified,
                fontWeight = if (producto.stockActual < 5) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Composable
fun EditarStockScreen(
    productoId: Int,
    viewModel: StockViewModel,
    onVolver: () -> Unit
) {
    val producto = viewModel.obtenerProducto(productoId)

    if (producto == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Producto no encontrado")
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onVolver) {
                Text("Volver")
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = producto.nombre,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(producto.descripcion)
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Stock actual: ${producto.stockActual}",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = {
                    viewModel.actualizarStock(producto.id, producto.stockActual + 1)
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("+1")
            }
            OutlinedButton(
                onClick = {
                    viewModel.actualizarStock(producto.id, producto.stockActual - 1)
                },
                enabled = producto.stockActual > 0,
                modifier = Modifier.weight(1f)
            ) {
                Text("-1")
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar y Volver")
        }
    }
}

@Composable
fun ReporteScreen(
    viewModel: StockViewModel,
    onVolver: () -> Unit
) {
    val valorTotal = viewModel.calcularValorTotalInventario()
    val productosSinStock = viewModel.contarProductosSinStock()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Capital Invertido Total",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = formatearDinero(valorTotal),
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Total de productos con stock en cero: $productosSinStock",
            fontSize = 18.sp
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = onVolver, modifier = Modifier.fillMaxWidth()) {
            Text("Volver al catálogo")
        }
    }
}

fun formatearDinero(valor: Double): String {
    return NumberFormat.getCurrencyInstance(Locale.US).format(valor)
}
