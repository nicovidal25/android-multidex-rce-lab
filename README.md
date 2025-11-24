# Android MultiDex RCE Lab

Este proyecto replica el exploit de ejecución remota de código documentado por NowSecure en 2017, usando **MultiDex 1.0.1 real** de la Support Library de Android.

## Características

- ✅ Usa **MultiDex 1.0.1 real** de Support Library (versión vulnerable)
- ✅ Replica el comportamiento vulnerable exacto del artículo de NowSecure
- ✅ Path traversal mediante extracción insegura de ZIP
- ✅ Carga automática de DEX malicioso por MultiDex 1.0.1
- ✅ **RCE demostrado** mediante creación de archivo `pwned.txt` con evidencia del compromiso
- ✅ Indicador visual en la UI: cambia de "SECURE" (verde) a "COMPROMISED" (rojo)

## Requisitos

- Android SDK con API Level 22+ instalado
- Android Emulator (API 21+) o dispositivo físico
- ADB configurado
- Python 3 con mitmproxy: `pip install mitmproxy`
- Java JDK 8+ para compilar payload

## Configuración del Proyecto

Este proyecto usa **Support Library** (no AndroidX) para ser compatible con MultiDex 1.0.1:

- `compileSdkVersion 27` (última versión compatible con Support Library)
- `targetSdkVersion 22` (importante para MultiDex 1.0.1)
- `com.android.support:multidex:1.0.1` (versión vulnerable)

## Construcción del Payload

```bash
./build_payload.sh
```

Esto crea `exploit_bundle.zip` con el DEX malicioso y path traversal.

## Compilación e Instalación

```bash
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Configuración del Proxy Malicioso

```bash
# Iniciar mitmproxy en background
mitmdump -s mitmproxy/inject_payload.py -p 8090 &

# Configurar proxy en el emulador
adb shell settings put global http_proxy 10.0.2.2:8090
```

## Sobre el Payload

El payload malicioso (`Shell.java`) está diseñado para demostrar la ejecución remota de código. Su funcionalidad es:

1. **Crear archivo de evidencia** (`pwned.txt`) con timestamp, demostrando que el código se ejecutó con los permisos de la aplicación
2. **Registrar en logcat** mensajes que confirman la ejecución del payload

El **RCE está completamente demostrado** mediante la creación del archivo `pwned.txt`, que es la evidencia principal y suficiente del compromiso.

## Ejecución del Ataque

```bash
# Lanzar la aplicación
adb shell am start -n com.app.lab.rcelab_nowsecure/.MainActivity
```

## Verificación del Compromiso

### Indicadores Visuales:

- **UI de la app**: Cambia automáticamente de "SECURE" (verde) a "COMPROMISED" (rojo) cuando detecta el archivo `pwned.txt`

### Verificación Técnica:

```bash
# Verificar archivo de evidencia (evidencia principal del RCE)
adb shell run-as com.app.lab.rcelab_nowsecure cat files/pwned.txt

# Ver logs del payload en logcat
adb logcat -d | grep RCE
```

El archivo `pwned.txt` contiene un timestamp que demuestra que el código malicioso se ejecutó con los permisos de la aplicación, confirmando la ejecución remota de código.

## Componentes del Exploit

- **`RCEApplication.java`**: Application class que extiende `MultiDexApplication` y usa MultiDex 1.0.1 real. Replica el comportamiento vulnerable de carga automática de DEX desde `secondary-dexes/`
- **`AdUpdateService.java`**: Servicio que descarga ZIPs cada 10 segundos y los extrae sin validar rutas internas, permitiendo path traversal
- **`Shell.java`**: Payload malicioso que se ejecuta cuando MultiDex carga el DEX. Crea el archivo `pwned.txt` como evidencia del compromiso
- **`inject_payload.py`**: Script de mitmproxy que intercepta solicitudes HTTP y responde con el `exploit_bundle.zip` malicioso
- **`build_payload.sh`**: Script que compila el payload Java a DEX y crea el ZIP con path traversal para escribir en `secondary-dexes/`

## Flujo del Ataque

1. **Descarga del payload**: La aplicación solicita periódicamente (cada 10 segundos) archivos ZIP desde `api.vungle.com`
2. **Interceptación**: mitmproxy intercepta la solicitud HTTP y responde con el `exploit_bundle.zip` malicioso
3. **Path traversal**: El extractor vulnerable procesa el ZIP sin validar rutas, escribiendo el DEX malicioso en `code_cache/secondary-dexes/` mediante path traversal
4. **Carga automática**: Al reiniciar la aplicación, MultiDex 1.0.1 detecta y carga automáticamente el archivo `classes*.zip` encontrado en `secondary-dexes/`
5. **Ejecución del payload**: El código malicioso se ejecuta, creando el archivo `pwned.txt` como evidencia del compromiso
6. **Indicador visual**: La aplicación detecta el archivo `pwned.txt` y cambia su estado a "COMPROMISED"

## Vulnerabilidades Explotadas

Este escenario demuestra tres vulnerabilidades combinadas:

1. **Comunicación sin cifrar (HTTP)**: Permite interceptación mediante Man-in-the-Middle
2. **Path traversal en extracción ZIP**: El extractor no valida rutas internas, permitiendo escribir archivos fuera del directorio previsto
3. **Carga automática insegura en MultiDex 1.0.1**: La librería carga automáticamente cualquier `classes*.dex` o `classes*.zip` encontrado en `secondary-dexes/` sin validación

## Referencia Original

[NowSecure Blog - A Pattern for Remote Code Execution using Arbitrary File Writes and MultiDex Applications](https://www.nowsecure.com/blog/2017/06/15/a-pattern-for-remote-code-execution-using-arbitrary-file-writes-and-multidex-applications/)

**⚠️ Nota**: Este proyecto es solo para fines educativos y demostración de vulnerabilidades de seguridad. No usar para actividades maliciosas.
