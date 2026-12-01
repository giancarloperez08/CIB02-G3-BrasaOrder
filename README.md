============================================================
BRASAORDER
SISTEMA DE GESTIÓN DE PEDIDOS, COMANDAS Y ANALÍTICA DE VENTAS
============================================================

UNIVERSIDAD NACIONAL DE INGENIERÍA
FACULTAD DE INGENIERÍA ELÉCTRICA Y ELECTRÓNICA
Departamento Académico de Ingeniería del Software

Asignatura       : Ingeniería de Software (CIB02)
Sección          : N
Docente          : Ing. M.I.A. Homar Dávila Padilla
Ciclo Académico  : 2026-2
Grupo            : 3


============================================================
1. INTEGRANTES DEL EQUIPO DE DESARROLLO
============================================================

1. Uchasara Quispe, Miguel
   Código UNI: 20240545F
   Rol: Product Owner

2. Contreras Lapa, Sebastián Marino Miguel
   Código UNI: 20191034G
   Rol: Scrum Master

3. Jancco Alarcón, José Daniel
   Código UNI: 20170471I
   Rol: Equipo de Desarrollo

4. Pérez Rodríguez, Giancarlo
   Código UNI: 20191460F
   Rol: Equipo de Desarrollo


============================================================
2. DESCRIPCIÓN GENERAL DEL PROYECTO
============================================================

BrasaOrder es una aplicación de escritorio diseñada para automatizar la gestión operativa, comercial y culinaria de la microempresa gastronómica Pollería Shaddai.

El sistema reemplaza los registros físicos en papel mediante una solución digitalizada que optimiza la recepción de pedidos en salón, la emisión y el seguimiento de comandas en tiempo real en la estación de cocina/hornos, y el control analítico de las transacciones financieras.

2.1. OBJETIVOS PRINCIPALES

- Eliminar el extravío y la duplicidad en el procesamiento de comandas físicas.
- Garantizar la integridad referencial y consistencia transaccional (propiedades ACID) de las órdenes mediante Microsoft SQL Server.
- Generar métricas operativas y reportes consolidados de ventas:
  * Recaudación por turno.
  * Ticket promedio.
  * Clasificación de platos de mayor rotación.


============================================================
3. ARQUITECTURA DEL SOFTWARE
============================================================

El sistema implementa el patrón arquitectónico Modelo-Vista-Controlador (MVC), complementado con una capa desacoplada de persistencia de datos (DAO).

3.1. CAPA DE PRESENTACIÓN (VISTA)

- Desarrollada en JavaFX 21.
- Utiliza especificaciones declarativas FXML gestionadas mediante Scene Builder.

3.2. CAPA DE CONTROL (CONTROLADOR)

- Clases controladoras encargadas de capturar los eventos del usuario.
- Ejecutan validaciones de interfaz.
- Gestionan el flujo de navegación.

3.3. CAPA DE NEGOCIO (MODELO)

Entidades de dominio que encapsulan las reglas de negocio del establecimiento:

- Pedido.
- Producto.
- DetallePedido.
- RankingProducto.

3.4. CAPA DE PERSISTENCIA (DAO)

- Implementa el patrón Data Access Object.
- Utiliza conexiones JDBC.
- La conexión se gestiona mediante el patrón creacional Singleton.
- Interactúa con Microsoft SQL Server.


============================================================
4. REQUISITOS DEL ENTORNO DE DESARROLLO Y EJECUCIÓN
============================================================

- Entorno de ejecución: Java SE Development Kit 21 (JDK 21 LTS).
- Framework de interfaz gráfica: JavaFX SDK 21.0.2.
- Construcción y gestión de dependencias: Apache Maven 3.9+.
- Motor de base de datos: Microsoft SQL Server 2022 / Express Edition.
- Entorno de modelado UML: Visual Paradigm Community o Standard.
- Sistema de control de versiones: Git.

Metodología de control de versiones:
Flujo de trabajo basado en ramas de características (Feature Branching).


============================================================
5. ESTRUCTURA DEL REPOSITORIO
============================================================

CIB02-G3-BrasaOrder/
|
|-- db-backup/
|   |-- BD_BrasaOrder.bak
|   |   Respaldo nativo de la base de datos SQL Server.
|   |
|   |-- backup_restore.sql
|       Script de restauración estructurado en T-SQL.
|
|-- docs/
|   |-- BrasaOrder_UML.vpp
|   |   Archivo fuente de modelado UML en Visual Paradigm.
|   |
|   |-- Grupo3_Uchasara_Contreras_Jancco_Perez_ProyectoSoftware.docx
|   |   Documento de sustentación (Word).
|   |
|   |-- Grupo3_Uchasara_Contreras_Jancco_Perez_ProyectoSoftware.pdf
|   |   Documento de sustentación (PDF).
|   |
|   |-- imagenes_diagramas/
|       |-- diagrama_paquetes.png
|       |-- diagrama_casos_uso_negocio.png
|       |-- diagrama_casos_uso_sistema.png
|       |-- diagrama_secuencia.png
|       |-- diagrama_actividades.png
|       |-- diagrama_estados.png
|       |-- diagrama_componentes.png
|           Exportación PNG de los 7 diagramas UML.
|
|-- src/
|   |-- main/
|       |-- java/com/brasaorder/
|       |   |-- app/
|       |   |   Clase principal lanzadora de la aplicación (MainApp.java).
|       |   |
|       |   |-- config/
|       |   |   Configuración de conexión JDBC Singleton (ConexionBD.java).
|       |   |
|       |   |-- controller/
|       |   |   Controladores JavaFX (Caja, Cocina, Dashboard).
|       |   |
|       |   |-- dao/
|       |   |   Clases de acceso a datos (PedidoDAO, ProductoDAO).
|       |   |
|       |   |-- model/
|       |       Clases de entidades del dominio.
|       |
|       |-- resources/
|           |-- db.properties
|           |   Archivo de configuración de parámetros de base de datos.
|           |
|           |-- views/
|               Archivos FXML de definición de pantallas.
|
|-- pom.xml
|   Archivo de configuración del proyecto Maven y dependencias.
|
|-- schema.sql
|   Script DDL de definición del esquema y datos iniciales.
|
|-- README.md
    Documentación técnica general del proyecto.


============================================================
6. PROCEDIMIENTO DE RESTAURACIÓN DE LA BASE DE DATOS
============================================================

ENTREGABLE 1: Copia de seguridad nativa de la base de datos.

El archivo de copia de seguridad se encuentra alojado en:

db-backup/BD_BrasaOrder.bak


6.1. MÉTODO 1: RESTAURACIÓN MEDIANTE TRANSACT-SQL (SSMS)

Abrir SQL Server Management Studio (SSMS), ingresar a una nueva ventana de consulta y ejecutar el siguiente comando.

Ruta de referencia del entorno de desarrollo original:

-- RESTORE DATABASE BD_BrasaOrder
-- FROM DISK = 'D:\Almacenamiento\UNI\26-2\ING_SOFTWARE\Proyecto\BrasaOrder\db-backup\BD_BrasaOrder.bak'
-- WITH REPLACE, RECOVERY;
-- GO

Para ejecutar en otro entorno local, reemplazar la ruta por la ubicación correspondiente del repositorio clonado:

RESTORE DATABASE BD_BrasaOrder
FROM DISK = 'C:\ruta_local\CIB02-G3-BrasaOrder\db-backup\BD_BrasaOrder.bak'
WITH REPLACE, RECOVERY;
GO


6.2. MÉTODO 2: REGENERACIÓN MEDIANTE SCRIPT DDL

En caso de requerir la creación directa de la estructura relacional, ejecutar el archivo:

schema.sql

Este script se encuentra disponible en la raíz del repositorio y permite crear:

- Las tablas de la base de datos.
- Las restricciones de clave foránea.
- Las inserciones de datos iniciales.


============================================================
7. CONFIGURACIÓN DE CONEXIÓN A LA BASE DE DATOS
============================================================

Los parámetros de conexión se encuentran definidos en el archivo:

src/main/resources/db.properties

7.1. PARÁMETROS DE CONEXIÓN

db.url=jdbc:sqlserver://localhost:1433;databaseName=BD_BrasaOrder;encrypt=false;trustServerCertificate=true
db.user=sa
db.password=CIB02NGRUPO03

IMPORTANTE:

Verificar que SQL Server esté iniciado, que el puerto de conexión sea el correcto y que las credenciales correspondan al entorno local.


============================================================
8. INSTRUCCIONES DE COMPILACIÓN Y EJECUCIÓN
============================================================

8.1. CLONAR EL REPOSITORIO

Abrir una terminal y ejecutar:

git clone https://github.com/giancarloperez08/CIB02-G3-BrasaOrder

Ingresar al directorio del proyecto:

cd CIB02-G3-BrasaOrder


8.2. COMPILAR Y RESOLVER DEPENDENCIAS

Ejecutar el siguiente comando para limpiar compilaciones anteriores, compilar el proyecto y resolver sus dependencias:

mvn clean compile


8.3. EJECUTAR LA APLICACIÓN

Iniciar la aplicación mediante Maven:

mvn javafx:run


============================================================
9. MATRIZ DE ENTREGABLES OFICIALES DE LA ASIGNATURA
SEMANA 15
============================================================

ENTREGABLE 1
Denominación: Copia de seguridad nativa de la base de datos (.bak).
Ubicación: db-backup/BD_BrasaOrder.bak

ENTREGABLE 2
Denominación: Repositorio GitHub con historial de trabajo colaborativo.
Ubicación:
https://github.com/giancarloperez08/CIB02-G3-BrasaOrder

ENTREGABLE 3
Denominación: Documento formal de sustentación del proyecto (.docx y .pdf).
Ubicación:
docs/Grupo3_Uchasara_Contreras_Jancco_Perez_ProyectoSoftware.*

ENTREGABLE 4
Denominación: Archivo nativo con los 7 diagramas de modelado UML (.vpp).
Ubicación:
docs/BrasaOrder_UML.vpp


============================================================
UNIVERSIDAD NACIONAL DE INGENIERÍA
FACULTAD DE INGENIERÍA ELÉCTRICA Y ELECTRÓNICA
CICLO ACADÉMICO 2026-2
GRUPO 3 - BRASAORDER
============================================================