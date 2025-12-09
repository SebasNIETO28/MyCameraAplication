📱 Descripción del Proyecto
Esta es una aplicación móvil para Android que permite capturar fotografías, comprimirlas automáticamente y gestionarlas en una galería organizada. Desarrollada completamente en Kotlin utilizando Jetpack Compose para la interfaz de usuario y CameraX para el manejo de la cámara.


La aplicación cumple con todos los requisitos técnicos del proyecto evaluativo: integración con hardware, gestión de permisos, persistencia de datos, navegación fluida y una interfaz responsive siguiendo las pautas de Material Design 3.

🚀 Instrucciones de Instalación y Configuración
Requisitos Previos
Android Studio Hedgehog (2023.1.1) o superior

JDK 11 o superior

SDK mínimo: API 26 (Android 8.0 Oreo)

SDK objetivo: API 36 (o superior recomendado)

Dispositivo físico o emulador con cámara habilitada

Pasos de Instalación
Clona el repositorio:

git clone <URL_DEL_REPOSITORIO>
Abre el proyecto en Android Studio:

Selecciona "Open" y navega a la carpeta del proyecto.

Sincroniza las dependencias:

Android Studio descargará automáticamente las librerías necesarias.

Ejecuta la aplicación:

Selecciona un dispositivo (físico o emulador).

Haz clic en el botón Run (▶️) o presiona Shift + F10.

🛠️ Requisitos del Sistema
Stack Tecnológico
Lenguaje: Kotlin 1.9+

UI Framework: Jetpack Compose

Arquitectura: Basada en componentes, con navegación declarativa

Dependencias principales:

CameraX (cámara)

Coil (carga de imágenes)

Navigation Compose (navegación)

Accompanist (permisos)

Material Design 3 (componentes UI)

Permisos Necesarios
android.permission.CAMERA (obligatorio)

android.permission.WRITE_EXTERNAL_STORAGE (solo para Android <= 28)

android.permission.READ_EXTERNAL_STORAGE (solo para Android <= 32)

La aplicación solicita permisos en tiempo de ejecución y maneja adecuadamente los casos de denegación.

📂 Estructura del Proyecto
text
app/src/main/java/co/nietodev/mycamera/
├── MainActivity.kt              # Punto de entrada y navegación
├── screens/
│   ├── CameraScreen.kt          # Pantalla de captura fotográfica
│   └── GalleryScreen.kt         # Pantalla de galería y detalle
└── ui/theme/
└── Theme.kt                 # Configuración de tema Material 3
📸 Funcionalidades Implementadas


Botón de captura intuitivo y responsivo

Guardado automático en formato JPEG

Compresión automática (85% calidad)

Feedback visual mediante Snackbar

✅ Galería de Fotos
Vista en cuadrícula (3 columnas) con LazyVerticalGrid

Carga eficiente de imágenes con Coil

Actualización automática al capturar nuevas fotos

Mensaje amigable cuando no hay fotos

✅ Vista Detallada
Visualización en pantalla completa con HorizontalPager

Navegación entre fotos con gestos o indicador

Función de eliminación con confirmación

Interfaz limpia con controles flotantes

✅ Gestión de Permisos
Solicitud en tiempo de ejecución con Accompanist

Manejo de estados: concedido, denegado, permanentemente denegado

Redirección a configuración del sistema si es necesario

✅ Navegación
Implementada con Navigation Compose

Flujo: Cámara ↔ Galería

Manejo correcto del back stack



⚙️ Configuración del Build
El archivo build.gradle.kts incluye todas las dependencias necesarias. Para generar el APK:

Modo Debug (para pruebas):

text
Build > Build Bundle(s) / APK(s) > Build APK(s)
Modo Release (para distribución):

text
Build > Generate Signed Bundle / APK
🧪 Pruebas Realizadas
La aplicación ha sido probada en:

Emulador Pixel 5 (API 34)

Dispositivo físico Samsung A54 (API 33)

Emulador Nexus 5 (API 26 - compatibilidad mínima)

Casos de prueba validados:
Captura de fotos en diferentes condiciones de luz

Navegación completa entre pantallas

Eliminación de fotos con confirmación

Denegación y concesión de permisos

Rotación de pantalla (portrait)

Rendimiento con más de 50 fotos en galería

🐛 Problemas Conocidos
En emuladores sin cámara física:
La vista previa puede mostrarse en negro. Se recomienda usar emuladores con soporte de cámara virtual o dispositivos físicos.

Android 13+ (API 33+):
No requiere permisos de almacenamiento debido a los cambios en Scoped Storage. Las fotos se guardan en el directorio interno de la aplicación.

Primera ejecución lenta:
La inicialización de CameraX puede tomar 2-3 segundos la primera vez. Mejora en ejecuciones posteriores.

📄 Licencia
Este proyecto fue desarrollado como parte de la actividad evaluativa de la asignatura Desarrollo de Aplicaciones Móviles.
El código es proporcionado con fines educativos y de evaluación.

👨‍💻 Autor
Sebastian Andres Nieto Palacio

