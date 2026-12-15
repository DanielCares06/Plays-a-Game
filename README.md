# Play's a Game

Aplicación de escritorio para gestionar sesiones de juego por hora en consolas y computadores.

## Tecnologías
Java 21, JavaFX (MVC con FXML), Maven, MySQL (XAMPP) y JDBC con patrón DAO/Repository.

## Cómo ejecutarlo
1. Iniciar MySQL en XAMPP.
2. Ejecutar el script `database/playsagame.sql` en phpMyAdmin.
3. Abrir el proyecto en IntelliJ IDEA y ejecutar la clase `PlaysAGameApplication`.
   (Conexión: usuario `root`, sin contraseña, base `playsagame`.)

## Estructura
- `model`: Cliente, Sesion (abstracta), SesionConsola, SesionComputador, Promocion
- `dao` y `repository`: acceso a datos con sentencias parametrizadas
- `controlador` y `resources`: controladores y vistas FXML con hoja de estilos

## Diseño
El MER está en `database/MER.png`.