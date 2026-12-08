# Torneo Barrio 6v6 - Sistema de Gestión de Inscripciones

Aplicación de escritorio desarrollada en JavaFX para la Evaluación Final Transversal de **Programación Orientada a Objetos (DSY1102)**. 

Permite gestionar la inscripción de equipos de futbolito (Nuevos e Históricos), 
asociarlos a un delegado, controlar su estado en el torneo y calcular automáticamente sus cuotas y descuentos.

## Tecnologías Utilizadas
* **Lenguaje:** Java (JDK 21)
* **Interfaz Gráfica:** JavaFX + FXML + CSS (Arquitectura MVC)
* **Gestor de Dependencias:** Maven
* **Base de Datos:** MySQL (Patrón DAO / Repository con JDBC)

## Instrucciones de Configuración y Ejecución
1. **Base de Datos:**
   * Iniciar el servidor MySQL (XAMPP / MySQL Workbench).
   * Importar el archivo `database/torneo_futbolito_bd.sql` para crear la base de datos `torneo_futbolito_bd` y sus tablas (`delegado` e `inscripcion_equipo`).
   * Verificar las credenciales de conexión en `src/main/java/cl/duoc/torneofutbolito/conexion/ConexionBD.java`.
2. **Ejecución del Proyecto:**
   * Clonar el repositorio: `git clone https://github.com/gacv123/Torneo_Barrio_6v6-.git`
   * Abrir el proyecto en IntelliJ IDEA como proyecto Maven y recargar dependencias.
   * Ejecutar la clase `cl.duoc.torneofutbolito.Launcher`.

## Integrantes
* Francisco Córdova
* Gabriel Cofré
