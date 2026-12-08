\# RecordatoriosApp



\## Información del proyecto



\- Institución: TECLAB

\- Carrera: Tecnicatura en Programación

\- Materia: Programación Mobile

\- Actividad: API 4

\- Versión: 1.4

\- VersionCode: 4

\- Fecha: 08/12/2026



\## Descripción



RecordatoriosApp es una aplicación móvil desarrollada para

Android que permite crear, consultar, modificar, eliminar

y organizar recordatorios personales.



La aplicación utiliza una arquitectura offline-first,

permitiendo trabajar sin conexión a Internet y sincronizar

posteriormente los datos con Firebase.



\## Funcionalidades principales



\- Registro de usuarios.

\- Inicio y cierre de sesión.

\- Persistencia de la sesión.

\- Creación de recordatorios.

\- Modificación de recordatorios.

\- Eliminación lógica de recordatorios.

\- Clasificación por categorías.

\- Asignación de prioridades.

\- Gestión del estado de los recordatorios.

\- Preferencias de visualización.

\- Modo claro y oscuro.

\- Ordenamiento de recordatorios.

\- Almacenamiento local sin Internet.

\- Sincronización manual y automática.

\- Recuperación de datos desde otro dispositivo.

\- Separación de datos entre usuarios.

\- Detección de sesiones inválidas.



\## Tecnologías utilizadas



\- Kotlin.

\- Android Studio.

\- Jetpack Compose.

\- Material Design 3.

\- ViewModel.

\- StateFlow.

\- Coroutines.

\- Room.

\- DataStore.

\- Firebase Authentication.

\- Cloud Firestore.

\- WorkManager.

\- Gradle.

\- Git y GitHub.



\## Arquitectura de la aplicación



La aplicación utiliza una separación de responsabilidades

entre la interfaz de usuario, la lógica de presentación

y la capa de datos.



\### Capa de presentación



Jetpack Compose permite construir las pantallas de la

aplicación.



ViewModel administra los estados de la interfaz mediante

StateFlow.



\### Capa de datos



Room funciona como fuente principal de información local.



RepositorioRoom administra las operaciones de almacenamiento,

actualización, eliminación y sincronización.



AuthRepository administra la autenticación de usuarios.



FirestoreRepository administra la comunicación con la

base de datos remota.



\### Sincronización



SincronizacionWorker ejecuta las tareas de sincronización

en segundo plano mediante WorkManager.



SincronizacionScheduler programa las operaciones pendientes

para su ejecución cuando exista conexión a Internet.



\## Funcionamiento offline-first



Los recordatorios se almacenan inicialmente en Room.



Cuando no existe conexión a Internet, las operaciones

permanecen pendientes de sincronización.



Al recuperar la conexión, WorkManager permite enviar

los cambios pendientes a Cloud Firestore.



Se utilizan identificadores remotos estables para evitar

la creación de registros duplicados.



Las eliminaciones se realizan de manera lógica mediante

el campo eliminado.



\## Firebase Authentication



La aplicación permite registrar e identificar usuarios

mediante correo electrónico y contraseña.



Cada usuario dispone de un identificador único denominado UID.



Se implementó una validación remota de la sesión para

detectar cuentas inhabilitadas o inválidas.



La falta de conexión a Internet no provoca por sí sola

el cierre de la sesión local.



\## Cloud Firestore



Los recordatorios se almacenan utilizando la siguiente

estructura:



&#x20;   users/{uid}/reminders/{reminderId}



Cada usuario dispone de una ruta independiente para

almacenar sus propios recordatorios.



\## Reglas de seguridad



Las reglas de Cloud Firestore restringen el acceso a

los recordatorios según el UID del usuario autenticado.



&#x20;   rules\_version = '2';



&#x20;   service cloud.firestore {

&#x20;       match /databases/{database}/documents {

&#x20;           match /users/{uid}/reminders/{reminderId} {

&#x20;               allow read, write: if request.auth != null

&#x20;                   \&\& request.auth.uid == uid;

&#x20;           }

&#x20;       }

&#x20;   }



Se comprobó mediante el simulador de reglas que un

usuario no autorizado no puede leer ni modificar

los recordatorios de otra cuenta.



\## Pruebas realizadas



\- Registro e inicio de sesión.

\- Inicio de sesión con credenciales incorrectas.

\- Cierre de sesión.

\- Persistencia de la sesión.

\- Creación de recordatorios con Internet.

\- Creación de recordatorios sin Internet.

\- Sincronización al recuperar la conexión.

\- Modificación de recordatorios sin Internet.

\- Sincronización automática de modificaciones.

\- Eliminación de recordatorios sin Internet.

\- Sincronización automática de eliminaciones.

\- Conservación de identificadores originales.

\- Ausencia de duplicados en las operaciones probadas.

\- Separación de datos entre usuarios.

\- Lectura autorizada de datos propios.

\- Lectura no autorizada de datos ajenos.

\- Escritura no autorizada de datos ajenos.

\- Acceso sin autenticación.

\- Recuperación de recordatorios en otro dispositivo.

\- Persistencia local de los datos recuperados.

\- Detección de cuentas inhabilitadas.

\- Instalación y ejecución del APK firmado.



\## Correcciones realizadas durante el desarrollo



Se incorporó la programación automática de WorkManager

en las operaciones de modificación y eliminación.



Se agregó la validación remota de sesiones mediante

Firebase Authentication.



Se contemplaron errores temporales de conexión para

permitir nuevos intentos de sincronización.



Durante la prueba de la versión release se detectó

un error IllegalAccessError relacionado con la

optimización del código.



Se desactivó la optimización en la configuración

release de Gradle y se comprobó posteriormente

la ejecución correcta del APK firmado.



\## Configuración de la versión final



\- VersionName: 1.4

\- VersionCode: 4

\- MinSdk: 26

\- TargetSdk: 37

\- CompileSdk: 37

\- Build Variant: release

\- Firma digital: configurada.

\- Optimización de release: desactivada.



\## Archivos de distribución



Los archivos definitivos fueron generados el 08/12/2026.



\- app-release.apk

&#x20; - Tamaño: 13.716.208 bytes.

&#x20; - Generación: 05:33:34.

&#x20; - Instalado y ejecutado correctamente.



\- app-release.aab

&#x20; - Tamaño: 13.212.828 bytes.

&#x20; - Generación: 05:40:34.

&#x20; - Generado con la configuración corregida.



Ambos archivos fueron firmados utilizando la misma

clave digital.



La clave privada y sus contraseñas no forman parte

del repositorio ni de los archivos de entrega.



\## Compilación del proyecto



Para compilar el proyecto se requiere Android Studio,

el SDK correspondiente y la configuración de Firebase.



Compilación de desarrollo:



&#x20;   .\\gradlew assembleDebug



Compilación de la versión release:



&#x20;   .\\gradlew assembleRelease



Para generar los archivos firmados se utiliza la opción

Generate Signed App Bundle or APK de Android Studio.



\## Dispositivos utilizados para las pruebas



\- Motorola Moto G84 5G.

\- Emulador Medium Phone API 37.0.



\## Evidencias



Se recopilaron 55 capturas correspondientes a la

configuración, implementación, pruebas, correcciones,

seguridad, sincronización y generación de los archivos

firmados.



Las evidencias acompañan el informe técnico de la API 4.



\## Conclusión



RecordatoriosApp integra almacenamiento local,

autenticación, servicios en la nube y sincronización

automática de datos.



Las pruebas realizadas permitieron comprobar las

principales funcionalidades, detectar errores y

aplicar las correcciones correspondientes.



El proyecto incorpora una versión release firmada,

con el APK instalado y probado satisfactoriamente

en el emulador.



