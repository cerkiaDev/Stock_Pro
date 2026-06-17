package com.example.stockpro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel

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
                    Text("StockPro")
                }
            }
        }
    }
}
