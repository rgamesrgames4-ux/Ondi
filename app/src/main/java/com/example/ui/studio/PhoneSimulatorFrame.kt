package com.example.ui.studio

import android.annotation.SuppressLint
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddComment
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FilterCenterFocus
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.PhoneIphone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import com.example.ui.components.OndiSunburstBackground
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun PhoneSimulatorPane(
    template: StudioTemplate,
    rawCode: String,
    syncTick: Int,
    ondiConfig: OndiPreviewConfig,
    chatListConfig: ChatListPreviewConfig,
    frameStyle: DeviceFrameStyle,
    onCycleFrameStyle: () -> Unit,
    onToggleSimTheme: () -> Unit,
    onResetCode: () -> Unit,
    onOpenFullApp: () -> Unit,
    onOpenLivePrompt: (String) -> Unit,
    onOpenLiveTalk: () -> Unit,
    onOpenLiveImageSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isHtmlPreview = template == StudioTemplate.WEB_PREVIEW || LivePreviewParser.isHtmlCode(rawCode)
    val isDarkPreview = when {
        isHtmlPreview -> true
        template == StudioTemplate.ONDI_HOME -> ondiConfig.darkMode
        else -> chatListConfig.darkMode
    }
    var justSynced by remember { mutableStateOf(false) }
    LaunchedEffect(syncTick) {
        if (syncTick > 0) {
            justSynced = true
            delay(450L)
            justSynced = false
        }
    }
    val liveDotColor by animateColorAsState(
        targetValue = if (justSynced) Color(0xFFFBBF24) else Color(0xFF34D399),
        animationSpec = tween(220),
        label = "sync_dot"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF14161A))
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Subtle macOS/Xcode simulator header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = template.statusDeviceName,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = Color(0xFFE5E7EB),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isHtmlPreview) "Live WebView" else template.statusOsVersion,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = Color(0xFF8C929C),
                    maxLines = 1
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(liveDotColor)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (justSynced) "SYNC" else "LIVE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        letterSpacing = 0.6.sp
                    ),
                    color = if (justSynced) Color(0xFFFDE68A) else Color(0xFF6EE7B7)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Responsive Titanium Phone Frame centered cleanly in available space
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            val targetAspect = 0.45f // Infinix Hot 60i (720×1600, 20:9)
            val maxW = maxWidth
            val maxH = maxHeight
            val frameWidth = minOf(maxW, maxH * targetAspect).coerceAtLeast(136.dp)
            val frameHeight = minOf(maxH, frameWidth / targetAspect)
            val outerCorner = if (frameStyle == DeviceFrameStyle.FRAMELESS) 18.dp else 28.dp
            val bezelPadding = if (frameStyle == DeviceFrameStyle.FRAMELESS) 0.dp else 4.dp

            Box(
                modifier = Modifier
                    .width(frameWidth)
                    .height(frameHeight)
                    .shadow(18.dp, RoundedCornerShape(outerCorner))
                    .clip(RoundedCornerShape(outerCorner))
                    .background(Color(0xFF0A0C0F))
                    .border(
                        width = if (frameStyle == DeviceFrameStyle.FRAMELESS) 1.dp else 1.5.dp,
                        color = Color(0xFF474D57),
                        shape = RoundedCornerShape(outerCorner)
                    )
                    .padding(bezelPadding)
                    .testTag("phone_simulator_frame")
            ) {
                val innerCorner = if (frameStyle == DeviceFrameStyle.FRAMELESS) 17.dp else 25.dp
                val screenBg = when {
                    isHtmlPreview -> Color(0xFF121517)
                    template == StudioTemplate.ONDI_HOME -> ondiConfig.bgColor
                    else -> chatListConfig.bgColor
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(innerCorner))
                        .background(screenBg)
                ) {
                    // Direct live rendering (no AnimatedContent caching delay on edits)
                    when {
                        isHtmlPreview -> SimulatedWebView(
                            html = rawCode,
                            compact = frameWidth < 210.dp
                        )

                        template == StudioTemplate.ONDI_HOME -> SimulatedOndiHome(
                            config = ondiConfig,
                            compact = frameWidth < 210.dp,
                            onTalkClick = onOpenLiveTalk,
                            onNewChatClick = { onOpenLivePrompt("") },
                            onImageSearchClick = onOpenLiveImageSearch,
                            onPromptClick = { onOpenLivePrompt(it) }
                        )

                        else -> SimulatedChatList(
                            config = chatListConfig,
                            compact = frameWidth < 210.dp
                        )
                    }

                    // Simulated status bar + notch / punch-hole overlay
                    SimulatedStatusBar(
                        clock = template.statusClock,
                        darkContent = !isDarkPreview,
                        frameStyle = frameStyle,
                        compact = frameWidth < 210.dp,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .then(
                                if (isHtmlPreview) Modifier.background(Color.Black.copy(alpha = 0.28f))
                                else Modifier
                            )
                            .zIndex(5f)
                    )

                    // Simulated bottom gesture home indicator
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 5.dp)
                            .width(frameWidth * 0.34f)
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                if (isDarkPreview) Color.White.copy(alpha = 0.55f)
                                else Color.Black.copy(alpha = 0.25f)
                            )
                    )
                }
            }
        }

        // Bottom simulator control bar: equal-width slots prevent the 4th icon from clipping on narrow 360dp phones
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onCycleFrameStyle,
                modifier = Modifier
                    .weight(1f)
                    .testTag("sim_frame_toggle")
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhoneIphone,
                    contentDescription = "Switch device bezel",
                    tint = Color(0xFFB6BDC7),
                    modifier = Modifier.size(17.dp)
                )
            }
            IconButton(
                onClick = onToggleSimTheme,
                modifier = Modifier
                    .weight(1f)
                    .testTag("sim_theme_toggle")
            ) {
                Icon(
                    imageVector = if (isDarkPreview) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = "Toggle simulator dark mode",
                    tint = Color(0xFFB6BDC7),
                    modifier = Modifier.size(17.dp)
                )
            }
            IconButton(
                onClick = onResetCode,
                modifier = Modifier
                    .weight(1f)
                    .testTag("sim_reset_code")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Reset template code",
                    tint = Color(0xFFB6BDC7),
                    modifier = Modifier.size(17.dp)
                )
            }
            IconButton(
                onClick = onOpenFullApp,
                modifier = Modifier
                    .weight(1f)
                    .testTag("sim_open_full_app")
            ) {
                Icon(
                    imageVector = Icons.Rounded.OpenInFull,
                    contentDescription = "Launch full Ondi app",
                    tint = Color(0xFF6EE7B7),
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}

@Composable
private fun SimulatedStatusBar(
    clock: String,
    darkContent: Boolean,
    frameStyle: DeviceFrameStyle,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val tint = if (darkContent) Color(0xFF191D20) else Color.White
    val iconSize = if (compact) 10.dp else 12.dp
    val clockSize = if (compact) 9.sp else 10.5.sp

    Box(
        modifier = modifier
            .padding(horizontal = if (compact) 10.dp else 14.dp, vertical = if (compact) 5.dp else 7.dp)
    ) {
        Text(
            text = clock,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = clockSize,
            color = tint,
            modifier = Modifier.align(Alignment.CenterStart)
        )

        when (frameStyle) {
            DeviceFrameStyle.IPHONE_ISLAND -> {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .width(if (compact) 46.dp else 62.dp)
                        .height(if (compact) 13.dp else 17.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black)
                )
            }

            DeviceFrameStyle.ANDROID_PUNCH -> {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(if (compact) 8.dp else 10.dp)
                        .clip(CircleShape)
                        .background(Color.Black)
                )
            }

            DeviceFrameStyle.FRAMELESS -> Unit
        }

        Row(
            modifier = Modifier.align(Alignment.CenterEnd),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(Icons.Rounded.SignalCellularAlt, contentDescription = null, tint = tint, modifier = Modifier.size(iconSize))
            Icon(Icons.Rounded.Wifi, contentDescription = null, tint = tint, modifier = Modifier.size(iconSize))
            Icon(Icons.Rounded.BatteryFull, contentDescription = null, tint = tint, modifier = Modifier.size(iconSize))
        }
    }
}

@Composable
private fun SimulatedOndiHome(
    config: OndiPreviewConfig,
    compact: Boolean,
    onTalkClick: () -> Unit,
    onNewChatClick: () -> Unit,
    onImageSearchClick: () -> Unit,
    onPromptClick: (String) -> Unit
) {
    val isDark = config.darkMode
    val primaryInk = if (isDark) Color(0xFFF4F3EE) else Color(0xFF191D20)
    val secondaryInk = if (isDark) Color(0xFF9EA4A0) else Color(0xFF6B6F69)
    val cardRowBg = if (isDark) Color(0xFF1F2428) else Color(0xFFF1EFE9)
    val cardRowBorder = if (isDark) Color(0xFF2F353A) else Color(0xFFE5E2DA)
    val pad = if (compact) 10.dp else 14.dp
    val mintBg = if (isDark) config.mintColor.copy(alpha = 0.24f) else config.mintColor
    val peachBg = if (isDark) config.peachColor.copy(alpha = 0.22f) else config.peachColor
    val mintInk = if (isDark) config.mintColor else Color(0xFF163329)
    val peachInk = if (isDark) config.peachColor else Color(0xFF2E1D13)

    Box(modifier = Modifier.fillMaxSize()) {
        // Curved mint ribbon arc sweeping behind top-right
        Canvas(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .fillMaxWidth()
                .height(if (compact) 115.dp else 145.dp)
                .offset(x = 18.dp, y = (-4).dp)
        ) {
            val radius = size.width * 0.56f
            val cx = size.width * 0.72f
            val cy = -size.height * 0.14f
            drawCircle(
                color = config.mintColor.copy(alpha = if (isDark) 0.22f else 0.72f),
                radius = radius,
                center = Offset(cx, cy),
                style = Stroke(width = (if (compact) 16.dp else 22.dp).toPx(), cap = StrokeCap.Round)
            )
            drawIntoCanvas { canvas ->
                val path = android.graphics.Path().apply {
                    addArc(cx - radius, cy - radius, cx + radius, cy + radius, 178f, -120f)
                }
                val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    color = (if (isDark) config.mintColor else Color(0xFF2E6E59)).toArgb()
                    textSize = (if (compact) 7.5.sp else 9.sp).toPx()
                    textAlign = android.graphics.Paint.Align.CENTER
                }
                canvas.nativeCanvas.drawTextOnPath(config.arcText, path, 0f, 3.dp.toPx(), paint)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = pad, end = pad, top = if (compact) 26.dp else 34.dp, bottom = if (compact) 46.dp else 56.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 7.dp else 10.dp)
        ) {
            // Top bar: Model pill + Coral Avatar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isDark) Color(0xFF242A2E) else Color(0xFFEFEDE7),
                    border = BorderStroke(0.8.dp, cardRowBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = if (compact) 8.dp else 10.dp, vertical = if (compact) 3.dp else 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = config.modelName,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = if (compact) 8.sp else 10.sp,
                            color = primaryInk,
                            maxLines = 1
                        )
                        Icon(
                            Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            tint = secondaryInk,
                            modifier = Modifier.size(if (compact) 10.dp else 12.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(if (compact) 22.dp else 28.dp)
                        .clip(CircleShape)
                        .background(config.avatarColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = config.avatarLetter,
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = if (compact) 10.sp else 12.sp,
                        color = Color.White
                    )
                }
            }

            // Greeting
            Column(modifier = Modifier.padding(top = if (compact) 2.dp else 6.dp)) {
                Text(
                    text = config.greeting,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Light,
                    fontSize = if (compact) 16.sp else 21.sp,
                    lineHeight = if (compact) 19.sp else 24.sp,
                    color = primaryInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = config.subtitle,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = if (compact) 7.5.sp else 9.5.sp,
                    color = secondaryInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Bento Grid
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compact) 118.dp else 156.dp),
                horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp)
            ) {
                // Mint Talk Card
                Surface(
                    onClick = onTalkClick,
                    shape = RoundedCornerShape(if (compact) 14.dp else 18.dp),
                    color = mintBg,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        OndiSunburstBackground(
                            modifier = Modifier.fillMaxSize(),
                            rayColor = config.mintColor.copy(alpha = if (isDark) 0.16f else 0.72f)
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(if (compact) 8.dp else 10.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (compact) 22.dp else 28.dp)
                                    .clip(CircleShape)
                                    .background(if (isDark) Color.White.copy(alpha = 0.15f) else Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.Mic,
                                    contentDescription = null,
                                    tint = mintInk,
                                    modifier = Modifier.size(if (compact) 11.dp else 14.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = config.talkTitle,
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = if (compact) 11.sp else 13.5.sp,
                                    lineHeight = if (compact) 12.5.sp else 15.5.sp,
                                    color = mintInk,
                                    maxLines = 2
                                )
                                Text(
                                    text = config.talkHint,
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontSize = if (compact) 6.5.sp else 8.sp,
                                    color = mintInk.copy(alpha = 0.72f),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Right Column
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp)
                ) {
                    // Peach New chat card + optional floating coral badge
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        Surface(
                            onClick = onNewChatClick,
                            shape = RoundedCornerShape(if (compact) 12.dp else 16.dp),
                            color = peachBg,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(if (compact) 7.dp else 9.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(if (compact) 19.dp else 23.dp)
                                        .clip(CircleShape)
                                        .background(if (isDark) Color.White.copy(alpha = 0.15f) else Color.White),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Outlined.AddComment,
                                        contentDescription = null,
                                        tint = peachInk,
                                        modifier = Modifier.size(if (compact) 9.dp else 11.dp)
                                    )
                                }
                                Text(
                                    text = config.newChatTitle,
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = if (compact) 9.5.sp else 11.5.sp,
                                    color = peachInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (config.showBadge) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = config.badgeColor,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = (-4).dp, y = (-4).dp)
                                    .zIndex(2f)
                            ) {
                                Text(
                                    text = config.badgeText,
                                    fontFamily = PlusJakartaSansFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = if (compact) 6.sp else 7.sp,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp)
                                )
                            }
                        }
                    }

                    // Charcoal Search by image card
                    Surface(
                        onClick = onImageSearchClick,
                        shape = RoundedCornerShape(if (compact) 12.dp else 16.dp),
                        color = config.charcoalColor,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(if (compact) 7.dp else 9.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (compact) 19.dp else 23.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.FilterCenterFocus,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(if (compact) 9.dp else 11.dp)
                                )
                            }
                            Text(
                                text = config.imageTitle,
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = if (compact) 9.sp else 11.sp,
                                lineHeight = if (compact) 10.sp else 12.5.sp,
                                color = Color.White,
                                maxLines = 2
                            )
                        }
                    }
                }
            }

            // Recent chats header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = config.recentTitle,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (compact) 8.5.sp else 10.5.sp,
                    color = primaryInk
                )
                Text(
                    text = "See all",
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = if (compact) 7.sp else 8.5.sp,
                    color = secondaryInk
                )
            }

            // Two live editable chat rows
            listOf(
                config.chatOne to config.peachColor,
                config.chatTwo to config.mintColor
            ).forEach { (title, tint) ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = cardRowBg,
                    border = BorderStroke(0.7.dp, cardRowBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPromptClick(title) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = if (compact) 5.dp else 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (compact) 18.dp else 22.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(tint.copy(alpha = if (isDark) 0.25f else 0.7f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.ChatBubbleOutline,
                                contentDescription = null,
                                tint = if (isDark) tint else Color(0xFF28302E),
                                modifier = Modifier.size(if (compact) 9.dp else 11.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = title,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = if (compact) 7.5.sp else 9.sp,
                            color = primaryInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            Icons.Rounded.MoreHoriz,
                            contentDescription = null,
                            tint = secondaryInk,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
            }
        }

        // Bottom floating dark prompt bar inside phone frame
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = config.charcoalColor,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = pad, vertical = if (compact) 10.dp else 12.dp)
                .clickable { onNewChatClick() }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = config.promptHint,
                    fontFamily = PlusJakartaSansFontFamily,
                    fontSize = if (compact) 7.5.sp else 9.sp,
                    color = Color(0xFF9EA4A9),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(if (compact) 20.dp else 24.dp)
                        .clip(CircleShape)
                        .background(config.mintColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.ArrowUpward,
                        contentDescription = null,
                        tint = Color(0xFF142620),
                        modifier = Modifier.size(if (compact) 10.dp else 12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SimulatedChatList(
    config: ChatListPreviewConfig,
    compact: Boolean
) {
    val isDark = config.darkMode
    val primaryInk = if (isDark) Color(0xFFE9EDEF) else Color(0xFF111B21)
    val secondaryInk = if (isDark) Color(0xFF8696A0) else Color(0xFF667781)
    val pad = if (compact) 10.dp else 14.dp
    var selectedName by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = if (compact) 26.dp else 34.dp, bottom = 26.dp)
        ) {
            // WhatsApp-style bold accent header matching Screenshot 2!
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = pad, vertical = if (compact) 4.dp else 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = config.headerTitle,
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (compact) 14.sp else 18.sp,
                    color = config.accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 10.dp)) {
                    Icon(
                        Icons.Rounded.CameraAlt,
                        contentDescription = null,
                        tint = primaryInk,
                        modifier = Modifier.size(if (compact) 13.dp else 16.dp)
                    )
                    Icon(
                        Icons.Rounded.Search,
                        contentDescription = null,
                        tint = primaryInk,
                        modifier = Modifier.size(if (compact) 13.dp else 16.dp)
                    )
                    Icon(
                        Icons.Rounded.Add,
                        contentDescription = null,
                        tint = primaryInk,
                        modifier = Modifier.size(if (compact) 14.dp else 17.dp)
                    )
                }
            }

            if (config.showSearchBar) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = config.surfaceColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = pad, vertical = if (compact) 4.dp else 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = if (compact) 5.dp else 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Search,
                            contentDescription = null,
                            tint = secondaryInk,
                            modifier = Modifier.size(if (compact) 11.dp else 13.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = config.searchPlaceholder,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = if (compact) 7.5.sp else 9.5.sp,
                            color = secondaryInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            config.chats.forEach { item ->
                val isSelected = selectedName == item.name
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (isSelected) config.accentColor.copy(alpha = 0.14f)
                            else Color.Transparent
                        )
                        .clickable { selectedName = if (isSelected) null else item.name }
                        .padding(horizontal = pad, vertical = if (compact) 6.dp else 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (compact) 26.dp else 34.dp)
                            .clip(CircleShape)
                            .background(item.avatarColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item.name.firstOrNull()?.uppercase() ?: "?",
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = if (compact) 10.sp else 13.sp,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(if (compact) 7.dp else 10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.name,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = if (compact) 8.5.sp else 10.5.sp,
                                color = primaryInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = item.time,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = if (compact) 6.5.sp else 8.sp,
                                color = if (item.unread > 0) config.accentColor else secondaryInk
                            )
                        }
                        Spacer(modifier = Modifier.height(1.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.message,
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = if (compact) 7.sp else 9.sp,
                                color = secondaryInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (item.unread > 0) {
                                Box(
                                    modifier = Modifier
                                        .padding(start = 4.dp)
                                        .size(if (compact) 13.dp else 16.dp)
                                        .clip(CircleShape)
                                        .background(config.accentColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = item.unread.toString(),
                                        fontFamily = PlusJakartaSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = if (compact) 6.5.sp else 8.sp,
                                        color = Color(0xFF0B141A)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Floating green FAB inside simulated WhatsApp
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = pad, bottom = 16.dp)
                .size(if (compact) 28.dp else 36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(config.accentColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Rounded.Add,
                contentDescription = null,
                tint = Color(0xFF0B141A),
                modifier = Modifier.size(if (compact) 15.dp else 18.dp)
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun SimulatedWebView(
    html: String,
    compact: Boolean
) {
    var debouncedHtml by remember { mutableStateOf(html) }
    LaunchedEffect(html) {
        delay(200L)
        debouncedHtml = html
    }
    val cleanedHtml = remember(debouncedHtml) {
        LivePreviewParser.cleanHtmlForPreview(debouncedHtml)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = if (compact) 22.dp else 26.dp, bottom = 8.dp)
            .testTag("phone_simulator_webview")
    ) {
        // Measure real 360dp Infinix Hot 60i virtual phone screen and scale the native WebView view smoothly.
        val virtualWidthDp = 360.dp
        val scale = (maxWidth.value / virtualWidthDp.value).coerceIn(0.25f, 1.0f)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .layout { measurable, constraints ->
                    val virtualW = virtualWidthDp.roundToPx()
                    val virtualH = (constraints.maxHeight / scale).roundToInt().coerceAtLeast(1)
                    val placeable = measurable.measure(
                        Constraints.fixed(virtualW, virtualH)
                    )
                    layout(constraints.maxWidth, constraints.maxHeight) {
                        placeable.place(0, 0)
                    }
                }
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        webViewClient = WebViewClient()
                        webChromeClient = WebChromeClient()
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.allowFileAccess = false
                        settings.allowContentAccess = false
                        settings.useWideViewPort = false
                        settings.loadWithOverviewMode = false
                        settings.textZoom = 100
                        settings.builtInZoomControls = false
                        settings.displayZoomControls = false
                        pivotX = 0f
                        pivotY = 0f
                        scaleX = scale
                        scaleY = scale
                        setBackgroundColor(android.graphics.Color.parseColor("#121517"))
                    }
                },
                update = { webView ->
                    webView.pivotX = 0f
                    webView.pivotY = 0f
                    if (webView.scaleX != scale) webView.scaleX = scale
                    if (webView.scaleY != scale) webView.scaleY = scale
                    if (webView.tag != cleanedHtml) {
                        webView.tag = cleanedHtml
                        webView.loadDataWithBaseURL(
                            "about:blank",
                            cleanedHtml,
                            "text/html",
                            "UTF-8",
                            null
                        )
                    }
                }
            )
        }
    }
}
