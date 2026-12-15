# SeguridadCiudadanaV3 — version 5

Aplicación Android de Seguridad Ciudadana desarrollada con Kotlin, Jetpack Compose, Room y MapLibre.

## Funciones

- Inicio de sesión y registro de ciudadanos con cuentas guardadas localmente.
- Modo claro y oscuro desde Configuración, con preferencia persistente.
- Registro de incidentes con categoría, descripción y ubicación en el mapa.
- Derivación simulada a la entidad correspondiente más cercana del directorio de demostración.
- Notificación dentro de la aplicación y marcadores de entidades después de guardar el reporte.
- Consulta de reportes, panel ciudadano, administración y mapa del delito.
- Gestos del mapa independientes del desplazamiento de la pantalla.

Las entidades y sus ubicaciones son ficticias. Las distancias se calculan en línea recta desde el punto reportado. No se contacta a instituciones ni se envían avisos reales de emergencia. Los datos se guardan en el dispositivo; no existe sincronización de cuentas con un servidor.

## Abrir y ejecutar

1. Clona el repositorio y abre su carpeta en Android Studio.
2. Deja que Gradle sincronice las dependencias y configura el SDK solicitado por el proyecto.
3. Selecciona un emulador o dispositivo Android y ejecuta el módulo `app`.

Android Studio genera `local.properties` con la ruta local del SDK. Este archivo no se incluye en el repositorio. Los mapas requieren conexión a Internet para cargar sus imágenes.

## Cuentas de demostración

| Rol | Correo | Contraseña de demostración |
| --- | --- | --- |
| Ciudadano | ciudadano@gmail.com | 123456 |
| Administrador | admin@gmail.com | admin123 |

Estas cuentas están incluidas para probar el proyecto. También puedes crear una cuenta ciudadana desde **Ingresar → Regístrate**.

## Compilar y verificar en Windows

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
.\gradlew.bat :app:connectedDebugAndroidTest
```

La segunda instrucción requiere un emulador o dispositivo conectado. El APK se genera en `app/build/outputs/apk/debug/app-debug.apk`.

La versión incluye pruebas de registro, persistencia del tema, gestos del mapa, selección de entidades por categoría y distancia, y visibilidad de la simulación solo después de guardar correctamente.
