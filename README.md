# MPAZ Pro - EVA3

## Descripción

Aplicación móvil educativa orientada a estudiantes de primero básico, docentes y jefes UTP. Permite gestionar materiales educativos, consultar contenidos, realizar actividades y evaluaciones, registrar el avance y visualizar recursos sin conexión.

## Integrantes

- Eliot Yaser Armijo Ramírez.
- Isaac Alejandro Arias Mellado.

## Funcionalidades por perfil

### Docente
- Inicio de sesión y navegación por perfil.
- Carga de materiales PDF por asignatura y envío a revisión de UTP.
- Consulta de materiales propios, estados y materiales publicados.

### Jefe UTP
- Inicio de sesión y navegación por perfil.
- Visualización, aprobación y rechazo de materiales pendientes, con observaciones.
- Carga y publicación directa de materiales PDF.

### Estudiante
- Inicio de sesión y navegación por perfil.
- Acceso a materiales autorizados por UTP.
- Descarga y visualización de PDF sin conexión.
- Actividades, desafíos y evaluaciones por asignatura.
- Registro local de resultados, intentos y barras de avance.

## Tecnologías

- Android: Kotlin, Jetpack Compose, Material 3, Navigation Compose, ViewModel, StateFlow, Retrofit, OkHttp, Room/SQLite, SharedPreferences y Gradle.
- Backend: Java 25, Spring Boot, Spring Security, Spring Data JPA, Hibernate, MySQL y Maven.

## Arquitectura

```text
Android (Kotlin) → API REST (Spring Boot / Spring Security) → MySQL
       |
       └── Almacenamiento local: progreso y materiales descargados
```

La autenticación y los materiales educativos se gestionan mediante el backend. El progreso académico y los PDF descargados se conservan localmente en el dispositivo; el progreso no se sincroniza con MySQL.

## Requisitos

- Android Studio y Android SDK.
- JDK 25 para el backend.
- MySQL Server.
- Git.
- Emulador Android o dispositivo compatible conectado por ADB.

## Instalación y ejecución en Windows

### 1. Clonar el repositorio

```powershell
git clone -b eva3 https://github.com/Eliot-yaser/Desarrollo-aplicaciones-moviles.git
cd Desarrollo-aplicaciones-moviles
```

### 2. Configurar MySQL

Con una cuenta administradora, ejecutar en MySQL Workbench o en el cliente de MySQL:

```sql
CREATE DATABASE IF NOT EXISTS mpaz_eva3
CHARACTER SET utf8mb4;

CREATE USER IF NOT EXISTS 'mpaz_app'@'localhost'
IDENTIFIED BY 'REEMPLAZAR_POR_CONTRASENA_LOCAL';

GRANT ALL PRIVILEGES ON mpaz_eva3.*
TO 'mpaz_app'@'localhost';
```

Reemplazar el valor de ejemplo por una contraseña propia. Si el usuario ya existe, utilizar su contraseña vigente. Hibernate genera o actualiza las tablas al iniciar el backend.

### 3. Iniciar Spring Boot

Desde PowerShell, en la raíz del proyecto:

```powershell
cd backend
$env:DB_PASSWORD = Read-Host "Contraseña MySQL"
$env:MPAZ_DEMO_PASSWORD = "1234"
.\mvnw.cmd spring-boot:run
```

El servidor escucha en `http://127.0.0.1:8080`. Mantener esta terminal abierta durante el uso online de la aplicación. No publicar la contraseña real de MySQL.

### 4. Ejecutar Android

1. Abrir la carpeta raíz del proyecto en Android Studio.
2. Sincronizar Gradle e iniciar el emulador.
3. En una segunda terminal, configurar la conexión al backend:

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:8080 tcp:8080
```

Si el SDK está instalado en otra ubicación, ajustar la ruta a `adb.exe`. Si hay varios dispositivos conectados, seleccionar el dispositivo correspondiente con `adb -s`.

4. Ejecutar la aplicación con el botón **Run** de Android Studio.

Compilación opcional desde la raíz del proyecto:

```powershell
.\gradlew.bat :app:assembleDebug
```

## Usuarios de demostración

| Perfil | Usuario | Contraseña de prueba |
|---|---|---|
| Estudiante | estudiante1 | 1234 |
| Docente | docente1 | 1234 |
| Jefe UTP | utp1 | 1234 |

Los usuarios de demostración se crean automáticamente cuando no existen y se configura `MPAZ_DEMO_PASSWORD`. Las cuentas existentes conservan su contraseña original. El registro de nuevos usuarios no está habilitado en esta versión.

## Funcionamiento sin conexión

El estudiante debe iniciar sesión y descargar previamente los materiales. Posteriormente puede abrir los PDF descargados sin conexión con el backend. El avance de actividades, desafíos y evaluaciones se conserva localmente por estudiante.

## Seguridad

- Autenticación mediante tokens Bearer y permisos por rol.
- Hash BCrypt para las contraseñas en MySQL.
- Invalidación del token al cerrar sesión correctamente.
- Credenciales del backend mediante variables de entorno.
- Validación de archivos PDF de hasta 5 MB.

La comunicación HTTP y las cuentas de demostración están destinadas al entorno de desarrollo local. El proyecto no está configurado para producción.

## Cumplimiento de la rúbrica EVA3

| Criterio | Puntaje máximo |
|---|---:|
| Navegación segura | 10 |
| Autenticación para tres usuarios diferentes | 10 |
| Carga de material por el docente | 10 |
| Autorización y carga de material por el jefe UTP | 15 |
| Acceso a contenido, barra de avance y evaluaciones del estudiante | 15 |
| Backend Spring Boot conectado a base de datos | 10 |
| Descarga y visualización de recursos sin conexión | 10 |
| Total | 80 |

**Asignatura:** Desarrollo de Aplicaciones Móviles.  
**Entrega:** 2 de diciembre de 2026.
