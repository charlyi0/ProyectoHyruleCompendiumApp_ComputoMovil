# Proyecto CM2026 — Hyrule Compendium App

Aplicación Android nativa inspirada en *The Legend of Zelda: Breath of the Wild* y *Tears of the Kingdom*, desarrollada como proyecto final para la materia de **Cómputo Móvil (UNAM, 2026)**. Profesor nunca he jugado un juego de estos espero poder cumplir con la tematica me la pase investigando del juego y en base a los videos grabados e indagando mas en youtube con las ligas que nos paso profesor. El menu que cambia la vista se trabajo en base a la pagina de coppel 

- **Alumno:** Juan Carlos Torres Chávez
- **Nombre de la app:** `Proyecto CM2026`
- **Repositorio:** [ProyectoHyruleCompendiumApp_ComputoMovil](https://github.com/charlyi0/ProyectoHyruleCompendiumApp_ComputoMovil)
- 
-**Se deja un link a un video de la evidencia: https://youtu.be/AGp074jIO6o**
-**El nivel  de API es 24.**
---

## Credenciales de prueba (Login)

Para ingresar desde la pantalla de inicio de sesión:

- **Email:** `tallercmovil@gmail.com`
- **Password:** `t4ll3rcm0v1l?`

> También pueden consultarse dentro de la app presionando el botón **`Forgot your password?`** en la pantalla de Login.

---


### Pasos para correr el proyecto

1. **Clonar el repositorio:**
   ```bash
   git clone https://github.com/charlyi0/ProyectoHyruleCompendiumApp_ComputoMovil.git
   cd ProyectoHyruleCompendiumApp_ComputoMovil
   ```
2. **Abrir en Android Studio:**
   - Seleccionar **File → Open** y elegir la carpeta raíz del proyecto.
   - Android Studio generará automáticamente el archivo local `local.properties` apuntando al Android SDK instalado en su equipo.
   - Esperar a que finalice el **Gradle Sync** (descargará las dependencias indicadas en `settings.gradle.kts` y `app/build.gradle.kts`).
3. **Ejecutar en emulador o dispositivo físico (Android 7.0+ / API 24+):**
   - Presionar **Run (`app`)**.
   - Se recomienda conexión a Internet activa para consultar las entradas en tiempo real desde la API y cargar sus fotografías con Coil.
4. **Compilación opcional por terminal (APK Debug):**
   - En Windows (PowerShell):
     ```powershell
     .\gradlew.bat assembleDebug
     ```
   - En macOS / Linux:
     ```bash
     ./gradlew assembleDebug
     ```

