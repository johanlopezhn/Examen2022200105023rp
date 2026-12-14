# Directorio de empleados con Firebase

Aplicación Android individual (Java) para la clase de Programación Móvil I.
Permite iniciar sesión, administrar un directorio de empleados (CRUD) y ver sus ubicaciones en Google Maps.
Todos los datos son **ficticios**.

- **Autor:** Johan Moises Lopez Moran
- **Cuenta:** 202220010502
- **Paquete:** `com.uth.directorioempleados`

## Funcionalidades

| Requisito | Dónde está |
|---|---|
| Autenticación correo/contraseña, mensaje si falla, cerrar sesión | `LoginActivity`, botón *Cerrar sesión* en `MainActivity` |
| CRUD en Realtime Database (id único, nombre, cargo, latitud, longitud) | `MainActivity`, `EmpleadoActivity`, `EmpleadoAdapter`, nodo `empleados/{id}` |
| Reglas y validación | `database.rules.json` (solo autenticados + `.validate`) y validación previa en `EmpleadoActivity` |
| Google Maps con marcadores (3 empleados de prueba, nombre al tocar el marcador) | `MapaActivity` |
| Evidencia | carpeta `evidencia/` |

## Requisitos

- Android Studio (Koala o superior), JDK 17 (incluido en Android Studio).
- Una cuenta de Google para Firebase y Google Cloud.
- Emulador con **Google Play** (o un teléfono físico) para que funcione Google Maps.

## Configuración de Firebase

1. Entre a https://console.firebase.google.com y cree un proyecto.
2. *Agregar app* > Android, con el nombre de paquete **`com.uth.directorioempleados`**.
3. Descargue `google-services.json` y cópielo en la carpeta **`app/`** (este archivo está en `.gitignore`, no se sube).
4. **Authentication** > *Sign-in method* > habilite **Correo electrónico/contraseña**.
5. En **Authentication** > *Users* cree un usuario de prueba (correo y contraseña ficticios), o use el botón *Crear cuenta de prueba* de la app.
6. **Realtime Database** > *Crear base de datos* (modo bloqueado).
7. Pestaña **Reglas**: pegue el contenido de `database.rules.json` y pulse *Publicar*.

## Configuración de Google Maps

1. En https://console.cloud.google.com seleccione el mismo proyecto y habilite **Maps SDK for Android**.
2. Cree una **API key** (puede restringirla al paquete y a la huella SHA-1 de depuración).
3. Copie `local.properties.example` como `local.properties` (en la raíz) y complete:

   ```
   MAPS_API_KEY=SU_API_KEY
   ```

   Android Studio agrega `sdk.dir` automáticamente. El archivo `local.properties` no se sube a Git.

## Ejecución

1. Abra la carpeta del proyecto en Android Studio y espere el *Gradle Sync*.
2. Ejecute la app (▶) en un emulador con Google Play o un dispositivo.
3. Inicie sesión con la cuenta de prueba.
4. Pulse **Cargar 3 de prueba** para guardar tres empleados ficticios (Ana Pérez, Carlos Mejía, Lucía Flores) en la base de datos.
5. Pruebe **Nuevo**, **Editar** y **Eliminar**. Cierre y vuelva a abrir la app: los datos se conservan.
6. Pulse **Mapa** y toque un marcador para ver el nombre del empleado.

## Prueba de acceso denegado sin sesión

Con la sesión cerrada la app no permite entrar al listado. Para comprobar que las **reglas** bloquean el acceso sin autenticación:

- En la consola de Firebase > Realtime Database > pestaña **Reglas** > *Simulador de reglas*: elija operación *get*, ubicación `/empleados`, y deje **No autenticado**. El resultado debe ser **Denegado**.
- Alternativa desde un navegador, sin token: abra `https://SU-PROYECTO-default-rtdb.firebaseio.com/empleados.json`; la respuesta es `{"error": "Permission denied"}`.

Tome captura del resultado para la evidencia.

## Validaciones

- Nombre y cargo: entre 2 y 60 caracteres.
- Latitud: número entre -90 y 90. Longitud: número entre -180 y 180.
- Si los datos son inválidos la app muestra un mensaje y no guarda. Las mismas reglas se aplican también en el servidor (`.validate`).

## Seguridad

No se incluyen contraseñas, claves privadas, `google-services.json` ni archivos de cuentas de servicio. Use únicamente cuentas y datos de prueba.
