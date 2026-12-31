package com.example.ui.studio

import androidx.compose.ui.graphics.Color

enum class StudioTemplate(
    val fileName: String,
    val breadcrumb: String,
    val languageLabel: String,
    val statusDeviceName: String,
    val statusOsVersion: String,
    val statusClock: String
) {
    ONDI_HOME(
        fileName = "home_screen.dart",
        breadcrumb = "lib > screens > home_screen.dart",
        languageLabel = "Dart",
        statusDeviceName = "Infinix Hot 60i",
        statusOsVersion = "720×1600 · 20:9",
        statusClock = "3:12"
    ),
    CHAT_LIST(
        fileName = "ChatListScreen.tsx",
        breadcrumb = "src > screens > ChatListScreen.tsx",
        languageLabel = "TSX",
        statusDeviceName = "Infinix Hot 60i",
        statusOsVersion = "720×1600 · 20:9",
        statusClock = "7:17"
    ),
    WEB_PREVIEW(
        fileName = "index.html",
        breadcrumb = "web > index.html",
        languageLabel = "HTML",
        statusDeviceName = "Infinix Hot 60i",
        statusOsVersion = "WebView · 360px",
        statusClock = "9:41"
    )
}

enum class DeviceFrameStyle(val label: String) {
    IPHONE_ISLAND("Island"),
    ANDROID_PUNCH("Android"),
    FRAMELESS("Clean")
}

enum class StudioLayoutMode {
    AUTO,
    SIDE_BY_SIDE,
    STACKED,
    PREVIEW_ONLY,
    CODE_ONLY
}

data class OndiPreviewConfig(
    val modelName: String = "Ondi 2.4",
    val avatarLetter: String = "Y",
    val greeting: String = "Hello Yaqoob",
    val subtitle: String = "Let's make today a little lighter",
    val arcText: String = "Ask anything with Ondi · Ask anything",
    val talkTitle: String = "Talk with Ondi",
    val talkHint: String = "Let's try it now",
    val newChatTitle: String = "New chat",
    val badgeText: String = "New",
    val showBadge: Boolean = true,
    val imageTitle: String = "Search by image",
    val recentTitle: String = "Recent chats",
    val chatOne: String = "How my reading time changed",
    val chatTwo: String = "Ideas for a rainy Sunday",
    val promptHint: String = "Ask Ondi anything...",
    val darkMode: Boolean = false,
    val bgColor: Color = Color(0xFFF7F6F2),
    val mintColor: Color = Color(0xFFC1F0DF),
    val peachColor: Color = Color(0xFFFDE0CB),
    val charcoalColor: Color = Color(0xFF191D20),
    val badgeColor: Color = Color(0xFFF45B3C),
    val avatarColor: Color = Color(0xFFF06A3E)
)

data class SimulatedChatItem(
    val name: String,
    val message: String,
    val time: String,
    val unread: Int,
    val avatarColor: Color
)

data class ChatListPreviewConfig(
    val headerTitle: String = "Whatsapp",
    val accentColor: Color = Color(0xFF25D366),
    val bgColor: Color = Color(0xFF0B141A),
    val surfaceColor: Color = Color(0xFF1F2C34),
    val showSearchBar: Boolean = true,
    val darkMode: Boolean = true,
    val searchPlaceholder: String = "Ask or search chats...",
    val chats: List<SimulatedChatItem> = defaultSimulatedChats
)

val defaultSimulatedChats = listOf(
    SimulatedChatItem("Yaqoob Dev", "Cek animasi sliver terbaru!", "7:14", 2, Color(0xFF25D366)),
    SimulatedChatItem("UI Design Club", "Font Outfit + cream palette cocok", "6:48", 5, Color(0xFFF06A3E)),
    SimulatedChatItem("Khalil Developer", "Sudah push layout ChatListScreen", "5:30", 0, Color(0xFF4A90E2)),
    SimulatedChatItem("Raka Studio", "Kirim file APK build terbaru ya", "Yesterday", 1, Color(0xFF9B59B6)),
    SimulatedChatItem("Nadia", "Oke sip, langsung preview!", "Yesterday", 0, Color(0xFFE67E22))
)

object StudioTemplates {
    val ONDI_HOME_CODE: String = """
// Ondi Home UI — Edit values below to live-update!
class HomeScreen extends StatefulWidget {
  final modelName = "Ondi 2.4";
  final avatarLetter = "Y";
  final greeting = "Hello Yaqoob";
  final subtitle = "Let's make today a little lighter";
  final arcText = "Ask anything with Ondi · Ask anything";

  // Theme & Colors
  final darkMode = false;
  final bgColor = "#F7F6F2";
  final mintColor = "#C1F0DF";
  final peachColor = "#FDE0CB";
  final charcoalColor = "#191D20";
  final badgeColor = "#F45B3C";
  final avatarColor = "#F06A3E";

  // Bento Action Cards
  final talkTitle = "Talk with Ondi";
  final talkHint = "Let's try it now";
  final newChatTitle = "New chat";
  final showBadge = true;
  final badgeText = "New";
  final imageTitle = "Search by image";

  // Recent Chats & Prompt Bar
  final recentTitle = "Recent chats";
  final chatOne = "How my reading time changed";
  final chatTwo = "Ideas for a rainy Sunday";
  final promptHint = "Ask Ondi anything...";
}
""".trimIndent()

    val CHAT_LIST_CODE: String = """
// ChatListScreen.tsx — Edit values below to live-update!
export function ChatListScreen() {
  const headerTitle = "Whatsapp";
  const accentColor = "#25D366";
  const darkMode = true;
  const bgColor = "#0B141A";
  const surfaceColor = "#1F2C34";
  const showSearchBar = true;
  const searchPlaceholder = "Ask or search chats...";

  // Sample chat rows
  const chat1 = "Yaqoob Dev | Cek animasi sliver terbaru! | 7:14 | 2";
  const chat2 = "UI Design Club | Font Outfit + cream palette | 6:48 | 5";
  const chat3 = "Khalil Developer | Sudah push ChatListScreen | 5:30 | 0";
  const chat4 = "Raka Studio | Kirim file APK build terbaru | Yesterday | 1";
  const chat5 = "Nadia | Oke sip, langsung preview! | Yesterday | 0";

  return (
    <Chat.Screen theme={darkMode ? "dark" : "light"}>
      <Chat.Header title={headerTitle} color={accentColor} />
      <Chat.List items={[chat1, chat2, chat3, chat4, chat5]} />
    </Chat.Screen>
  );
}
""".trimIndent()

    val WEB_GAME_HTML: String = """
<!DOCTYPE html>
<html>
<head>
<meta name="viewport" content="width=device-width,initial-scale=1">
<style>
  body {
    margin: 0; font-family: sans-serif;
    background: #121517; color: #f7f6f2;
    display: flex; flex-direction: column;
    align-items: center; justify-content: center;
    height: 100vh; overflow: hidden;
  }
  h2 { margin: 8px 0 4px; font-size: 16px; color: #c1f0df; }
  p { margin: 0 0 12px; font-size: 12px; color: #9ea4a0; }
  #score { font-size: 28px; font-weight: 700; margin-bottom: 12px; }
  #star {
    width: 68px; height: 68px; border-radius: 50%;
    border: none; background: #f06a3e; color: #fff;
    font-size: 28px; cursor: pointer;
    box-shadow: 0 6px 20px rgba(240,106,62,0.45);
    transition: transform 0.1s;
  }
  #star:active { transform: scale(0.88); }
</style>
</head>
<body>
  <h2>Tap Star Mini Game</h2>
  <p>Edit kode HTML di kanan!</p>
  <div id="score">0</div>
  <button id="star" onclick="hit()">★</button>
  <script>
    let s = 0;
    function hit() {
      s++;
      document.getElementById('score').textContent = s;
    }
  </script>
</body>
</html>
""".trimIndent()
}
