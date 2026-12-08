# Gestor de pesca

Aplicación de escritorio para gestionar pescadores, sitios de pesca, favoritos y capturas. Está desarrollada en Java 17 con JavaFX y Maven, y utiliza MySQL mediante JDBC.

## Requisitos

- JDK 17 y Maven.
- Servidor MySQL iniciado.
- Base de datos creada con el script `src/main/resources/sql/mysql/gestor_pesca.sql`.

La base de datos está preparada para MySQL/InnoDB. SQLite no forma parte de la configuración actual.

## Configuración y ejecución

1. Copia `database.properties.example` como `database.properties` en la raíz del proyecto.
2. Ajusta la URL JDBC, el usuario y la contraseña de tu servidor:

   ```properties
   db.url=jdbc:mysql://localhost:3306/gestor_pesca
   db.user=root
   db.password=tu_contraseña
   ```

   `database.properties` está excluido de Git para no publicar credenciales. Por defecto se busca en la raíz del proyecto; si la propiedad de JVM `gestorpesca.config` está definida, se usa esa ruta.
3. Ejecuta `mvn javafx:run`.

## Organización

- `modelo`: entidades (`Usuario`, `Sitio`, `Captura`), conexión JDBC y DAO.
- `controlador`: coordina las operaciones y aplica las reglas de acceso.
- `vista`: pantallas JavaFX y componentes visuales.
- `src/main/resources/sql/mysql`: esquema relacional de MySQL.
- `docs`: memoria técnica y presentación final del proyecto.

Los DAO reciben una `Connection` y usan `PreparedStatement` para sus consultas. Los controladores conectan las vistas con el modelo. La conexión se obtiene desde el Singleton `ConexionBD.getInstance()` (la llamada estática `getConnection()` se conserva para los DAO y controladores existentes) y se cierra al salir.

## Funcionalidades y datos

- Alta, autenticación y listado de usuarios; CRUD de sitios y capturas, con actualización y borrado restringidos al propietario cuando corresponde.
- Relación 1:N entre usuario y sitios; entre usuario y capturas; y entre sitio y capturas.
- Relación N:M entre usuarios y sitios mediante `favorito`, con clave primaria compuesta y claves foráneas con borrado en cascada.
- Consulta de favoritos mediante `JOIN`, consulta de capturas por pescador y filtros por especie y sitio.
- Validación de campos y gestión de errores SQL mostrados en la interfaz.
- Alta conjunta de un sitio y su favorito dentro de una transacción JDBC sobre la misma conexión. Ante un error se ejecuta `rollback()` y se restaura el valor previo de `autoCommit`.

La conexión carga `db.url`, `db.user` y `db.password` desde `database.properties`. El alta conjunta usa el identificador generado por MySQL y solo confirma ambos INSERT si se completan correctamente:

```java
conexion.setAutoCommit(false);
try {
    int idSitio = sitios.crearYObtenerId(idUsuario, nombre, ubicacion);
    favoritos.marcar(idUsuario, idSitio);
    conexion.commit();
} catch (SQLException | RuntimeException ex) {
    conexion.rollback();
    throw ex;
} finally {
    conexion.setAutoCommit(autoCommitOriginal);
}
```

La implementación también conserva los errores de rollback/restauración como excepciones suprimidas para no ocultar el error original.

## Comprobación

Ejecuta `mvn test` para compilar y lanzar las pruebas, incluidas las que verifican que un fallo al insertar el favorito revierte el sitio y restaura `autoCommit`. Para usar la aplicación con datos reales es necesario que MySQL esté iniciado y que `database.properties` tenga credenciales válidas.
