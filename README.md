# appGastos

Aplicación de escritorio para gestionar las **finanzas personales**: ingresos, gastos y metas de ahorro.
Proyecto de la **Unidad 2 · Acceso a Datos** (2.º DAM), hecho con **JavaFX**, **JDBC puro** (sin ORM) y el patrón **DAO**, siguiendo la arquitectura **MVC**.

## Funcionalidades

- **Registro e inicio de sesión.** Al registrarse se crean el usuario y su cuenta a la vez, con un saldo inicial. La contraseña se guarda con hash SHA-256.
- **Resumen.** Total de ingresos y gastos, últimos 5 movimientos y progreso de las metas de ahorro.
- **Movimientos.** Alta, edición y borrado de ingresos y gastos. Cada cambio actualiza el saldo de la cuenta, que se muestra siempre en la cabecera. Se puede filtrar por tipo, categoría y fijo/puntual, y buscar por texto.
- **Categorías.** Catálogo de categorías de ingreso y de gasto, con el número de movimientos de cada una.
- **Metas de ahorro.** Creación de objetivos, aportaciones de dinero desde la cuenta e historial de aportaciones con barra de progreso.

## Tecnologías

| | |
|---|---|
| Lenguaje | Java 21 |
| Interfaz | JavaFX 21 (FXML) |
| Acceso a datos | JDBC + `PreparedStatement` (patrón DAO) |
| Base de datos | MySQL 8 · conector `mysql-connector-j` 9.1.0 |
| Configuración | Fichero XML leído con JAXB |
| Construcción | Maven |

## Arquitectura (MVC + DAO)

```text
src/main/java/org/gastos/appgastos/
├── entity/        Modelo: Usuario, Cuenta, Categoria, TipoCategoria, Movimiento, Meta_Ahorro, Aportacion_meta
├── DAO/           Acceso a datos: UsuarioDAO, CuentaDAO, CategoriaDAO, MovimientoDAO, Meta_AhorroDAO
├── dataAccess/    Conexión: ConnectionBD (Singleton), ConnectionProperties, XMLManager
├── controllers/   Controladores de las pantallas (+ formularios/ con los de las ventanas modales)
├── utils/         Sesion, Alertas, Utils
└── Main.java      Arranque de la aplicación

src/main/resources/org/gastos/appgastos/    Vistas FXML (+ formularios/)
```

- **Modelo (`entity`)**: clases que representan las filas de las tablas. No contienen SQL.
- **Vista (`.fxml`)**: describe la interfaz de cada pantalla.
- **Controlador (`controllers`)**: recibe las acciones del usuario, valida los datos y llama a los DAO. Nunca escribe SQL.
- **DAO**: único sitio donde hay SQL. Todas las consultas usan `PreparedStatement`.

## Base de datos

```mermaid
erDiagram
    USUARIO ||--|| CUENTA : posee
    CUENTA ||--o{ MOVIMIENTO : registra
    CUENTA ||--o{ META_AHORRO : tiene
    CATEGORIA ||--o{ MOVIMIENTO : clasifica
    MOVIMIENTO ||--o{ APORTACION_META : origina
    META_AHORRO ||--o{ APORTACION_META : recibe

    USUARIO {
        int idUsuario PK
        string nombre
        string email UK
        string password
    }
    CUENTA {
        int idCuenta PK
        decimal saldo_actual
        int idUsuario FK
    }
    CATEGORIA {
        int idCategoria PK
        string nombre
        enum tipo
    }
    MOVIMIENTO {
        int idMovimiento PK
        string concepto
        decimal cantidad
        date fecha
        boolean es_fijo
        string metodo_pago
        int idCuenta FK
        int idCategoria FK
    }
    META_AHORRO {
        int idMeta PK
        string nombre
        decimal cantidad_objetivo
        decimal cantidad_actual
        date fecha_limite
        int idCuenta FK
    }
    APORTACION_META {
        int idMovimiento PK
        int idMeta PK
        decimal cantidad_asignada
    }
```

- **1:1** `USUARIO`–`CUENTA` (garantizada con `UNIQUE` sobre `idUsuario`).
- **1:N** `CUENTA`–`MOVIMIENTO`, `CUENTA`–`META_AHORRO` y `CATEGORIA`–`MOVIMIENTO`.
- **N:M** `MOVIMIENTO`–`META_AHORRO`, resuelta con la tabla `APORTACION_META`, que lleva el atributo propio `cantidad_asignada`.

El script completo está en [`database/schema.sql`](database/schema.sql).

## Instalación y ejecución

**Requisitos:** JDK 21, Maven (o el wrapper incluido) y MySQL 8.

1. **Crear la base de datos.** Ejecuta `database/schema.sql` en MySQL Workbench. Crea el esquema `app_gastos` y las categorías iniciales (¡borra la base de datos si ya existía!).
2. **Configurar la conexión.** Copia `src/connection.xml.dist` como `src/connection.xml` y pon tu puerto, usuario y contraseña de MySQL. Este fichero no se sube al repositorio.
3. **Ejecutar.** Desde IntelliJ, ejecuta `Main`, o desde la raíz del proyecto:

```bash
./mvnw javafx:run        # en Windows: mvnw.cmd javafx:run
```

La aplicación debe ejecutarse **desde la raíz del proyecto**, porque busca `src/connection.xml` con una ruta relativa. Si no conecta, el motivo queda registrado en `errores.log`.

## Reglas de negocio y control de integridad

- El **saldo nunca puede quedar negativo**: ningún gasto, edición, borrado ni aportación puede dejarlo por debajo de cero.
- La categoría **"Ahorro a Meta"** es del sistema: no se puede editar ni borrar, y sus movimientos solo se crean y se consultan desde la pantalla de Metas.
- No se puede **borrar una categoría con movimientos** ni cambiarle el tipo.
- No se puede **borrar una meta con aportaciones**, ni bajar su objetivo por debajo de lo ya ahorrado.
- No se puede aportar a una meta **más de lo que le falta** para llegar a su objetivo.
- Cada usuario solo ve **sus** movimientos y **sus** metas.

## Transacciones

Las operaciones que modifican varias tablas a la vez se ejecutan en una **transacción** (`setAutoCommit(false)`, `commit()` y `rollback()`), de modo que o se hacen todos los pasos o no se hace ninguno:

- **Movimientos** (`MovimientoDAO.add/update/delete`): modificar el movimiento y el saldo de la cuenta.
- **Aportar a una meta** (`Meta_AhorroDAO.aportar`): crear el movimiento de gasto, restar el saldo, anotar la aportación en la tabla intermedia y sumar a la meta.
- **Registro** (`UsuarioDAO`): crear el usuario y su cuenta.

## Cumplimiento del enunciado

| Requisito | Dónde se cumple |
|---|---|
| Clase de conexión con JDBC, con manejo de errores | `dataAccess/ConnectionBD` |
| Configuración externa de la conexión | `src/connection.xml` leído con `XMLManager` (JAXB) |
| Patrón Singleton para la conexión | `ConnectionBD` |
| Proyecto Maven | `pom.xml` |
| Relación N:M y relación 1:N | `APORTACION_META` (N:M); `CUENTA`–`MOVIMIENTO` (1:N) |
| CRUD completo con control de integridad | `CategoriaDAO`, `MovimientoDAO`, `Meta_AhorroDAO`, `UsuarioDAO` |
| Transacciones con reversión en caso de fallo | `MovimientoDAO`, `Meta_AhorroDAO.aportar`, registro de usuario |
| Consultas con filtros | `MovimientoDAO.findByTipo/findByCategoria/findByFijo/findByConcepto` |
| Consultas con `JOIN` | `MovimientoDAO` (con `CATEGORIA`) y `Meta_AhorroDAO.getAportaciones` (con `MOVIMIENTO`) |
| Clases de modelo y DAO | `entity` y `DAO` |
| Patrón MVC | `entity` + `.fxml` + `controllers` |

## Estructura del repositorio

```text
README.md
pom.xml
database/schema.sql      Script de creación de la base de datos
docs/                    Diagramas (E/R, relacional, clases)
src/                     Código fuente y recursos
```

## Autores

Proyecto realizado en equipo por [@DaniRuiz273](https://github.com/DaniRuiz273) y [@trujilloyepes](https://github.com/trujilloyepes).

## Posibles mejoras

- Guardar las contraseñas con sal y un algoritmo específico (por ejemplo BCrypt) en lugar de SHA-256 simple.
- Soportar también una base de datos embebida (H2 o SQLite) además de MySQL.
- Presupuestos mensuales por categoría y gráficos de evolución de los gastos.
- Edición del perfil de usuario y cambio de contraseña.
- Hoja de estilos CSS compartida en lugar de estilos escritos en cada vista.
