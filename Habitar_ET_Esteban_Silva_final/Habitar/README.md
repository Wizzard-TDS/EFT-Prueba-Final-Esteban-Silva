# Corredora Habitar (Caso 17) - Variante R1 e I3

## Cómo ejecutar con XAMPP
1. Iniciar Apache y MySQL.
2. Importar `sql/habitar_mysql.sql` en phpMyAdmin (si ya existe la base `habitar`, no hace falta).
3. Abrir como proyecto Maven (JDK 17+) y ejecutar `cl.habitar.Launcher`.

## Capas
Vista (FXML) -> Controlador -> PropiedadRepository -> interfaz DAO <- DAO MySQL -> base de datos

## Dónde está cada requisito
| Requisito | Dónde |
|---|---|
| Herencia y clase abstracta | Propiedad, Departamento, Casa, LocalComercial |
| Polimorfismo | getComision() |
| Interfaz de comportamiento común | ConGastosComunes |
| Sobrecarga | PropiedadRepository.buscar(texto) y buscar(texto, tipo) |
| Excepciones | DatoInvalidoException, PersistenciaException |
| Colecciones | ArrayList e Iterator en PropiedadRepository |
| DAO / Repository | PropiedadDAO, PropiedadDAOMySQL, PropiedadRepository |
| Conexión | datos/Conexion.java |
| R1 | Propiedad.avanzarEstado(), PropiedadRepository, SQL del DAO |
| I3 | PropiedadRepository.buscar(texto, tipo) |
| MER | docs/MER.png |

## Supuesto
El caso no indica el gasto común: se usó $1.200/m2 (departamento) y $1.800/m2 (local).
