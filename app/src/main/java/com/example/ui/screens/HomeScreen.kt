package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddComment
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FilterCenterFocus
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.local.ChatSessionEntity
import com.example.data.local.OndiModel
import com.example.ui.components.OndiChatRowCard
import com.example.ui.components.OndiCurvedArcHeader
import com.example.ui.components.OndiProfileSheet
import com.example.ui.components.OndiPromptBar
import com.example.ui.components.OndiRenameDialog
import com.example.ui.components.OndiSunburstBackground
import com.example.ui.theme.OndiThemeTokens

@Composable
fun HomeScreen(
    userName: String,
    selectedModel: OndiModel,
    isDarkTheme: Boolean,
    sessions: List<ChatSessionEntity>,
    onSelectModel: (OndiModel) -> Unit,
    onUpdateUserName: (String) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onTalkClick: () -> Unit,
    onNewChatClick: () -> Unit,
    onImageSearchClick: () -> Unit,
    onSeeAllClick: () -> Unit,
    onOpenSession: (String) -> Unit,
    onSendPrompt: (String) -> Unit,
    onRenameSession: (String, String) -> Unit,
    onTogglePin: (ChatSessionEntity) -> Unit,
    onDeleteSession: (String) -> Unit
) {
    val tokens = OndiThemeTokens.colors
    var promptText by remember { mutableStateOf("") }
    var modelMenuExpanded by remember { mutableStateOf(false) }
    var showProfileSheet by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<ChatSessionEntity?>(null) }
    var appeared by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { appeared = true }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Signature curved mint ribbon arc sweeping behind top-right corner
        OndiCurvedArcHeader(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .fillMaxWidth()
                .height(220.dp)
                .offset(x = 28.dp, y = (-8).dp)
        )

        // Centered responsive content container for handheld + tablet widths
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 14.dp,
                    bottom = 112.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Top Bar: Model dropdown pill & circular coral avatar
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box {
                            Surface(
                                onClick = { modelMenuExpanded = true },
                                shape = RoundedCornerShape(24.dp),
                                color = tokens.pillBg,
                                border = BorderStroke(1.dp, tokens.chatRowBorder),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("model_selector_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = selectedModel.displayName,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = stringResource(R.string.cd_model_selector),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = modelMenuExpanded,
                                onDismissRequest = { modelMenuExpanded = false },
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                OndiModel.entries.forEach { model ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(
                                                    text = model.displayName,
                                                    style = MaterialTheme.typography.titleSmall
                                                )
                                                Text(
                                                    text = model.subtitle,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        },
                                        trailingIcon = {
                                            if (model == selectedModel) {
                                                Icon(
                                                    Icons.Rounded.Check,
                                                    contentDescription = "Selected",
                                                    tint = tokens.mintSubtleInk,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        },
                                        onClick = {
                                            modelMenuExpanded = false
                                            onSelectModel(model)
                                        }
                                    )
                                }
                            }
                        }

                        // Coral-orange circular avatar ("Y") with 48.dp touch target
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { showProfileSheet = true }
                                .testTag("profile_avatar_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(tokens.avatarBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = userName.trim().firstOrNull()?.uppercase() ?: "Y",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                // Greeting section
                item {
                    AnimatedVisibility(
                        visible = appeared,
                        enter = fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
                            slideInVertically(initialOffsetY = { it / 4 })
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 18.dp, bottom = 12.dp)
                        ) {
                            Text(
                                text = "${stringResource(R.string.greeting_prefix)} $userName",
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = 36.sp,
                                    lineHeight = 42.sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.greeting_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Bento Grid: Left tall mint card + Right stacked peach & charcoal cards
                item {
                    AnimatedVisibility(
                        visible = appeared,
                        enter = fadeIn(spring(stiffness = Spring.StiffnessLow)) +
                            slideInVertically(initialOffsetY = { it / 5 })
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(248.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Tall Left Card: Talk with Ondi (Mint + rotating sunburst rays)
                            Surface(
                                onClick = onTalkClick,
                                shape = RoundedCornerShape(26.dp),
                                color = tokens.mintCard,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("card_talk_with_ondi")
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    OndiSunburstBackground(
                                        modifier = Modifier.fillMaxSize(),
                                        rayColor = tokens.mintRay
                                    )

                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(18.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (tokens.isDark) Color.White.copy(alpha = 0.14f)
                                                    else Color.White
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Mic,
                                                contentDescription = null,
                                                tint = tokens.mintCardInk,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }

                                        Column {
                                            Text(
                                                text = stringResource(R.string.talk_with_ondi_title),
                                                style = MaterialTheme.typography.headlineMedium.copy(
                                                    fontSize = 23.sp,
                                                    lineHeight = 26.sp
                                                ),
                                                color = tokens.mintCardInk
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = stringResource(R.string.talk_with_ondi_hint),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = tokens.mintSubtleInk
                                            )
                                        }
                                    }
                                }
                            }

                            // Right Column: Stacked New Chat (Peach + New badge) & Search by Image (Charcoal)
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Peach "New chat" card with floating coral "New" pill
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                ) {
                                    Surface(
                                        onClick = onNewChatClick,
                                        shape = RoundedCornerShape(24.dp),
                                        color = tokens.peachCard,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .testTag("card_new_chat")
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(16.dp),
                                            verticalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (tokens.isDark) Color.White.copy(alpha = 0.14f)
                                                        else Color.White
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.AddComment,
                                                    contentDescription = null,
                                                    tint = tokens.peachCardInk,
                                                    modifier = Modifier.size(19.dp)
                                                )
                                            }
                                            Text(
                                                text = stringResource(R.string.new_chat),
                                                style = MaterialTheme.typography.titleLarge.copy(
                                                    fontSize = 18.sp
                                                ),
                                                color = tokens.peachCardInk
                                            )
                                        }
                                    }

                                    // Floating coral-orange "New" badge matching screenshot overlap
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = tokens.badgeNew,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = (-8).dp, y = (-7).dp)
                                            .zIndex(2f)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.badge_new),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 11.sp
                                            ),
                                            color = Color.White,
                                            modifier = Modifier.padding(
                                                horizontal = 10.dp,
                                                vertical = 3.dp
                                            )
                                        )
                                    }
                                }

                                // Charcoal "Search by image" card
                                Surface(
                                    onClick = onImageSearchClick,
                                    shape = RoundedCornerShape(24.dp),
                                    color = tokens.imageCard,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .testTag("card_search_by_image")
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(tokens.imageCardIconBg),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.FilterCenterFocus,
                                                contentDescription = null,
                                                tint = tokens.imageCardInk,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                        Text(
                                            text = stringResource(R.string.search_by_image_title),
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontSize = 18.sp,
                                                lineHeight = 21.sp
                                            ),
                                            color = tokens.imageCardInk
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // "Recent chats" section header with "See all"
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 14.dp, bottom = 0.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.recent_chats),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        TextButton(
                            onClick = onSeeAllClick,
                            modifier = Modifier.testTag("see_all_chats_button")
                        ) {
                            Text(
                                text = stringResource(R.string.see_all),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Recent chats list (max 3 preview rows on Home)
                if (sessions.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = tokens.chatRowBg,
                            border = BorderStroke(1.dp, tokens.chatRowBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ChatBubbleOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Your conversations will appear here.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(
                        items = sessions.take(3),
                        key = { it.id }
                    ) { session ->
                        OndiChatRowCard(
                            session = session,
                            onClick = { onOpenSession(session.id) },
                            onRename = { renameTarget = session },
                            onTogglePin = { onTogglePin(session) },
                            onDelete = { onDeleteSession(session.id) }
                        )
                    }
                }
            }

            // Floating bottom dark prompt pill bar
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                OndiPromptBar(
                    value = promptText,
                    onValueChange = { promptText = it },
                    onSend = {
                        val toSend = promptText.trim()
                        if (toSend.isNotEmpty()) {
                            promptText = ""
                            onSendPrompt(toSend)
                        } else {
                            onNewChatClick()
                        }
                    }
                )
            }
        }
    }

    renameTarget?.let { target ->
        OndiRenameDialog(
            initialTitle = target.title,
            onDismiss = { renameTarget = null },
            onConfirm = { newTitle ->
                onRenameSession(target.id, newTitle)
                renameTarget = null
            }
        )
    }

    if (showProfileSheet) {
        OndiProfileSheet(
            userName = userName,
            selectedModel = selectedModel,
            isDarkTheme = isDarkTheme,
            onDismiss = { showProfileSheet = false },
            onSaveName = onUpdateUserName,
            onSelectModel = onSelectModel,
            onToggleDarkTheme = onToggleDarkTheme
        )
    }
}
