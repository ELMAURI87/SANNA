# MauriAsist

Asistente de voz Android independiente para lectura inteligente de notificaciones.

## Objetivo

MauriAsist lee notificaciones compatibles en español y utiliza Gemini de forma opcional para resumir o analizar mensajes largos, en lugar de leerlos íntegramente.

## Requisitos principales

- Lectura de notificaciones de WhatsApp y Telegram mediante Notification Listener.
- TTS en español y controles de reproducción.
- Mensajes cortos: lectura literal.
- Mensajes largos: resumen hablado o análisis con Gemini cuando el usuario haya configurado su propia API key.
- Descubrimiento dinámico de modelos Gemini compatibles con `generateContent`; comprobar disponibilidad y precios actuales, priorizando modelos con nivel gratuito y sin asumir que una cuota gratuita está garantizada.
- No fijar modelos obsoletos ni nombres de modelos sin verificarlos.
- API key protegida con Android Keystore; nunca subir secretos al repositorio.
- Fallback local cuando Gemini no esté disponible.
- Respuestas por RemoteInput solo cuando Android exponga una acción compatible y con confirmación del usuario.
- Controles de micrófono transparentes, permisos explícitos y servicio foreground cuando corresponda.
- No afirmar que se puede leer el contenido completo de chats, mensajes eliminados o archivos multimedia cuando Android solo expone una vista previa de notificación.

## Seguridad y privacidad

- No incluir claves API, contraseñas, keystores ni datos personales en Git.
- Informar al usuario antes de enviar el texto de una notificación a Gemini.
- Permitir desactivar Gemini por aplicación y borrar el historial local.

## Estado

Repositorio inicializado. El código de la aplicación, las pruebas y el flujo de compilación deben añadirse y validarse antes de publicar una APK.
