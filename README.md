# StockPro

Prototipo Android en Jetpack Compose para gestionar inventario de bodega.

## Requisitos cumplidos

- 4 pantallas conectadas con `NavHost`.
- Paso de argumentos: nombre del operario e id del producto.
- Un unico `StockViewModel` compartido por todas las pantallas.
- Modelo `Producto`.
- Lista reactiva con `mutableStateListOf`.
- Filtro de stock critico.
- Edicion de stock con validacion para evitar inventario negativo.
- Reporte financiero calculado desde el ViewModel.

## Como abrirlo

1. Abre Android Studio.
2. Selecciona `Open`.
3. Escoge la carpeta `StockPro`.
4. Espera la sincronizacion de Gradle.
5. Ejecuta la app en un emulador o telefono Android.

## Commits sugeridos para GitHub

1. `Crear proyecto base StockPro`
2. `Agregar modelo Producto y StockViewModel`
3. `Implementar navegacion multipantalla`
4. `Crear pantalla de ingreso de operario`
5. `Crear catalogo con filtros de inventario`
6. `Agregar edicion de stock y reporte financiero`

## Defensa breve

Cuando se suma o resta stock en la pantalla de edicion, la funcion `actualizarStock` modifica la lista `mutableStateListOf` dentro del `StockViewModel`. Esa lista es observada por las pantallas Compose. Como el mismo ViewModel se comparte desde el `NavHost`, el catalogo y el reporte leen el mismo estado actualizado. Por eso, al volver al catalogo o abrir el reporte, los nuevos valores aparecen inmediatamente sin perder datos.
