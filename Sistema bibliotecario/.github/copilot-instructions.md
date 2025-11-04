# Instrucciones para Agentes de IA - Sistema Bibliotecario

## Arquitectura General

Este es un sistema de gestión bibliotecaria en Java con interfaz gráfica Swing y base de datos SQL Server. La arquitectura se divide en:

### Capas Principales
- `database/`: Conexión y operaciones con SQL Server
- `interfaz/`: Componentes de UI en Swing 
- `objetos/`: Modelos de dominio (Libro, Usuario, Prestamo)

## Convenciones Importantes

### Gestión de Base de Datos
- Conexión centralizada en `database/conexion.java`
- **CRÍTICO**: Las operaciones SQL actuales son vulnerables a inyección - usar PreparedStatement para nuevas funciones
- Ejemplo de patrón seguro:
```java
String sql = "INSERT INTO tabla (campo) VALUES (?)";
try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
    pstmt.setString(1, valor);
    pstmt.executeUpdate();
}
```

### Interfaz de Usuario
- Paneles heredan de `JPanel` con patrón de diseño consistente
- Convención de nombramiento: `NombreEntidadPanel.java`
- Gestores por entidad (ej: `GestorUsuarios.java`, `GestorLibros.java`)
- Imágenes de fondo en `src/imgs/`

## Flujos de Desarrollo

### Pruebas de Conexión
```bash
# Ejecutar test.java para verificar conexión a BD
java src/database/test.java
```

### Debugging
- Clase `test.java` disponible para pruebas de conexión y operaciones CRUD
- Los gestores incluyen logs de operaciones críticas

## Puntos de Integración

### Base de Datos
- SQL Server en localhost:1433
- Credenciales en `conexion.java`
- Tablas principales: USUARIOS, LIBROS, PRESTAMOS

### Recursos Externos
- Imágenes de fondo en `src/imgs/`
- Driver JDBC para SQL Server requerido

## Patrones de Código

### Manejo de Errores
- SQLException capturado y registrado en cada operación de BD
- Mensajes de error en UI usando JOptionPane
- Logging de errores en consola con stack trace

### Validación de Datos
- Campos obligatorios verificados antes de operaciones CRUD
- Validación de duplicados por identificadores únicos (ISBN, ID)