# AI Chat Widget

**Repo:** https://github.com/satopyio/ai-chat-widget

## Stack
- Kotlin, Android SDK 34, minSdk 26
- AppWidgetProvider + RemoteViews
- OpenRouter/OpenAI-compatible API (embed in AiService.kt)

## Build & Run
- Open in Android Studio → File → Open → `/root/ai-chat-widget`
- Wait Gradle sync → Run (Shift+F10) with phone connected (USB Debugging)
- **Widget:** long-press homescreen → Widgets → "AI Chat" → drag

## Key Files
| File | Purpose |
|------|---------|
| `ChatWidget.kt` | AppWidgetProvider — layout, tap handler |
| `ChatActivity.kt` | Transparent activity — chat UI atas homescreen |
| `AiService.kt` | API call to OpenRouter/OpenAI |
| `ChatStorage.kt` | SharedPreferences — simpan conversation per widget |

## API Config
API key + base URL hardcoded dalam `AiService.kt`. Kalau nak tukar:
```kotlin
private const val BASE_URL = "https://ninerouter-deploy.onrender.com/v1"
private const val API_KEY = "sk-..."
private const val MODEL = "gpt-3.5-turbo"
```

## Notes
- Widget tak support EditText native — guna transparent Activity sebagai workaround
- Conversation disimpan per widget ID (SharedPreferences)
- Kalau multiple widgets, masing-masing ada conversation sendiri
