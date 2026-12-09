# MauriAsist

Asistente de voz Android independiente para lectura inteligente de notificaciones.

## Objetivo y requisitos

MauriAsist procesa vistas previas de notificaciones compatibles en español. Los mensajes cortos se leen con TTS; los largos reciben un fallback local en esta base inicial. Gemini es opcional y la API key se almacena cifrada mediante Android Keystore.

- Notificaciones WhatsApp y Telegram mediante Notification Listener.
- TTS en español con controles de pausa, reanudación y detención.
- Umbral configurable para mensajes largos y almacenamiento local básico.
- Servicio foreground de micrófono opt-in; no se ha implementado detección continua de wake word.
- No se puede asumir acceso al chat completo, mensajes eliminados ni archivos multimedia: Android solo expone lo incluido en la notificación.

## Estado real de esta importación

El código base procedente del ZIP del propietario se ha incorporado a este repositorio. La conexión de Gemini al flujo de notificaciones, el consentimiento por notificación, la selección automática verificada de modelos/precios y la respuesta mediante RemoteInput siguen pendientes. La clase cliente Gemini es una base HTTP, no una integración completa de producto. No se afirma que esas funciones estén terminadas.

El nivel gratuito de un modelo, si existe según la documentación vigente, no garantiza cuota disponible para cada proyecto. No se debe enviar contenido a Gemini sin consentimiento explícito.

## Compilar

Requiere JDK 17 y Android SDK 35. El workflow de GitHub Actions ejecuta tests y genera una APK debug como artefacto cuando la compilación termina correctamente. No se ha validado todavía en un dispositivo físico.

## Seguridad

No subir API keys, keystores, contraseñas ni datos privados. La APK debug no es una versión de distribución firmada de forma permanente.
