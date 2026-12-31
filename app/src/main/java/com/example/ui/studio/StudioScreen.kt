package com.example.ui.studio

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewSidebar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.OutfitFontFamily

@Composable
fun StudioScreen(
    onOpenRealOndiApp: () -> Unit,
    onOpenLivePrompt: (String) -> Unit,
    onOpenLiveTalk: () -> Unit,
    onOpenLiveImageSearch: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val prefs = remember(context) {
        context.applicationContext.getSharedPreferences("ondi_studio_prefs", Context.MODE_PRIVATE)
    }

    var activeTemplate by remember {
        val saved = prefs.getString("active_template", StudioTemplate.ONDI_HOME.name)
        mutableStateOf(
            StudioTemplate.entries.firstOrNull { it.name == saved } ?: StudioTemplate.ONDI_HOME
        )
    }
    var ondiCode by remember {
        mutableStateOf(
            prefs.getString("code_ondi", StudioTemplates.ONDI_HOME_CODE)
                ?: StudioTemplates.ONDI_HOME_CODE
        )
    }
    var chatListCode by remember {
        mutableStateOf(
            prefs.getString("code_chatlist", StudioTemplates.CHAT_LIST_CODE)
                ?: StudioTemplates.CHAT_LIST_CODE
        )
    }
    var webCode by remember {
        mutableStateOf(
            prefs.getString("code_web", StudioTemplates.WEB_GAME_HTML)
                ?: StudioTemplates.WEB_GAME_HTML
        )
    }
    var frameStyle by remember { mutableStateOf(DeviceFrameStyle.IPHONE_ISLAND) }
    var layoutMode by remember { mutableStateOf(StudioLayoutMode.SIDE_BY_SIDE) }
    var splitFraction by remember { mutableFloatStateOf(0.46f) }
    var syncTick by remember { mutableIntStateOf(0) }

    val activeCode = when (activeTemplate) {
        StudioTemplate.ONDI_HOME -> ondiCode
        StudioTemplate.CHAT_LIST -> chatListCode
        StudioTemplate.WEB_PREVIEW -> webCode
    }
    val ondiConfig = remember(ondiCode) { LivePreviewParser.parseOndiConfig(ondiCode) }
    val chatListConfig = remember(chatListCode) { LivePreviewParser.parseChatListConfig(chatListCode) }

    fun updateActiveCode(newCode: String) {
        when (activeTemplate) {
            StudioTemplate.ONDI_HOME -> {
                ondiCode = newCode
                prefs.edit().putString("code_ondi", newCode).apply()
            }
            StudioTemplate.CHAT_LIST -> {
                chatListCode = newCode
                prefs.edit().putString("code_chatlist", newCode).apply()
            }
            StudioTemplate.WEB_PREVIEW -> {
                webCode = newCode
                prefs.edit().putString("code_web", newCode).apply()
            }
        }
        syncTick += 1
    }

    fun selectTemplate(template: StudioTemplate) {
        activeTemplate = template
        prefs.edit().putString("active_template", template.name).apply()
        syncTick += 1
    }

    fun resetActiveCode() {
        val fresh = when (activeTemplate) {
            StudioTemplate.ONDI_HOME -> StudioTemplates.ONDI_HOME_CODE
            StudioTemplate.CHAT_LIST -> StudioTemplates.CHAT_LIST_CODE
            StudioTemplate.WEB_PREVIEW -> StudioTemplates.WEB_GAME_HTML
        }
        updateActiveCode(fresh)
        onShowMessage("Template reset")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF101216))
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Unified IDE top toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF181A1F))
                .padding(start = 10.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(Color(0xFFC1F0DF)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "O",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color(0xFF163329)
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Ondi Studio",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = Color(0xFFF3F4F6),
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = "Infinix Hot 60i · Live",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = Color(0xFF9CA3AF),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Toggle Side-by-Side (Phone left + Code right)
                IconButton(
                    onClick = {
                        layoutMode = if (layoutMode == StudioLayoutMode.SIDE_BY_SIDE) {
                            StudioLayoutMode.STACKED
                        } else {
                            StudioLayoutMode.SIDE_BY_SIDE
                        }
                    },
                    modifier = Modifier.testTag("studio_toggle_split_orientation")
                ) {
                    Icon(
                        imageVector = if (layoutMode == StudioLayoutMode.SIDE_BY_SIDE) {
                            Icons.Rounded.ViewAgenda
                        } else {
                            Icons.Rounded.ViewSidebar
                        },
                        contentDescription = "Switch split layout",
                        tint = Color(0xFFE5E7EB),
                        modifier = Modifier.size(19.dp)
                    )
                }

                // Preview only toggle
                IconButton(
                    onClick = {
                        layoutMode = if (layoutMode == StudioLayoutMode.PREVIEW_ONLY) {
                            StudioLayoutMode.AUTO
                        } else {
                            StudioLayoutMode.PREVIEW_ONLY
                        }
                    },
                    modifier = Modifier.testTag("studio_toggle_preview_only")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Smartphone,
                        contentDescription = "Toggle simulator only",
                        tint = if (layoutMode == StudioLayoutMode.PREVIEW_ONLY) Color(0xFF6EE7B7) else Color(0xFF9CA3AF),
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Code only toggle
                IconButton(
                    onClick = {
                        layoutMode = if (layoutMode == StudioLayoutMode.CODE_ONLY) {
                            StudioLayoutMode.AUTO
                        } else {
                            StudioLayoutMode.CODE_ONLY
                        }
                    },
                    modifier = Modifier.testTag("studio_toggle_code_only")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Code,
                        contentDescription = "Toggle editor only",
                        tint = if (layoutMode == StudioLayoutMode.CODE_ONLY) Color(0xFF6EE7B7) else Color(0xFF9CA3AF),
                        modifier = Modifier.size(19.dp)
                    )
                }

                // Launch full interactive Ondi AI app
                Surface(
                    onClick = onOpenRealOndiApp,
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFC1F0DF),
                    modifier = Modifier
                        .padding(start = 2.dp, end = 2.dp)
                        .testTag("studio_run_full_app")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Run Ondi App",
                            tint = Color(0xFF142620),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "App",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF142620),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        // Main adaptive split-screen workspace
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val isWide = maxWidth >= 600.dp
            val effectiveMode = when (layoutMode) {
                StudioLayoutMode.AUTO -> if (isWide) StudioLayoutMode.SIDE_BY_SIDE else StudioLayoutMode.STACKED
                else -> layoutMode
            }

            val simulatorContent: @Composable (Modifier) -> Unit = { mod ->
                PhoneSimulatorPane(
                    template = activeTemplate,
                    rawCode = activeCode,
                    syncTick = syncTick,
                    ondiConfig = ondiConfig,
                    chatListConfig = chatListConfig,
                    frameStyle = frameStyle,
                    onCycleFrameStyle = {
                        val all = DeviceFrameStyle.entries
                        frameStyle = all[(all.indexOf(frameStyle) + 1) % all.size]
                    },
                    onToggleSimTheme = {
                        updateActiveCode(LivePreviewParser.toggleBooleanInCode(activeCode, "darkMode"))
                    },
                    onResetCode = ::resetActiveCode,
                    onOpenFullApp = onOpenRealOndiApp,
                    onOpenLivePrompt = onOpenLivePrompt,
                    onOpenLiveTalk = onOpenLiveTalk,
                    onOpenLiveImageSearch = onOpenLiveImageSearch,
                    modifier = mod
                )
            }

            val editorContent: @Composable (Modifier) -> Unit = { mod ->
                CodeEditorPane(
                    activeTemplate = activeTemplate,
                    code = activeCode,
                    onSelectTemplate = ::selectTemplate,
                    onCodeChange = ::updateActiveCode,
                    onToggleTheme = {
                        updateActiveCode(LivePreviewParser.toggleBooleanInCode(activeCode, "darkMode"))
                    },
                    onToggleBadgeOrSearch = {
                        val key = if (activeTemplate == StudioTemplate.ONDI_HOME) "showBadge" else "showSearchBar"
                        updateActiveCode(LivePreviewParser.toggleBooleanInCode(activeCode, key))
                    },
                    onResetTemplate = ::resetActiveCode,
                    onCopyCode = {
                        clipboard.setText(AnnotatedString(activeCode))
                        onShowMessage("Code copied")
                    },
                    modifier = mod
                )
            }

            when (effectiveMode) {
                StudioLayoutMode.PREVIEW_ONLY -> simulatorContent(Modifier.fillMaxSize())
                StudioLayoutMode.CODE_ONLY -> editorContent(Modifier.fillMaxSize())

                StudioLayoutMode.SIDE_BY_SIDE -> {
                    val totalW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                    Row(modifier = Modifier.fillMaxSize()) {
                        simulatorContent(
                            Modifier
                                .weight(splitFraction.coerceIn(0.32f, 0.65f))
                                .fillMaxHeight()
                        )
                        // Draggable vertical divider
                        Box(
                            modifier = Modifier
                                .width(10.dp)
                                .fillMaxHeight()
                                .background(Color(0xFF181A1F))
                                .pointerInput(totalW) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        splitFraction = (splitFraction + dragAmount.x / totalW)
                                            .coerceIn(0.32f, 0.65f)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(38.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF4B5563))
                            )
                        }
                        editorContent(
                            Modifier
                                .weight((1f - splitFraction).coerceIn(0.35f, 0.68f))
                                .fillMaxHeight()
                        )
                    }
                }

                StudioLayoutMode.STACKED, StudioLayoutMode.AUTO -> {
                    val totalH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
                    val topFraction = splitFraction.coerceIn(0.36f, 0.68f)
                    Column(modifier = Modifier.fillMaxSize()) {
                        simulatorContent(
                            Modifier
                                .fillMaxWidth()
                                .weight(topFraction)
                        )
                        // Draggable horizontal divider
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .background(Color(0xFF181A1F))
                                .pointerInput(totalH) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        splitFraction = (splitFraction + dragAmount.y / totalH)
                                            .coerceIn(0.36f, 0.68f)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(42.dp)
                                    .height(3.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF4B5563))
                            )
                        }
                        editorContent(
                            Modifier
                                .fillMaxWidth()
                                .weight((1f - topFraction).coerceIn(0.32f, 0.64f))
                        )
                    }
                }
            }
        }
    }
}
