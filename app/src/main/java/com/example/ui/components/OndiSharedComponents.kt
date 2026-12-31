package com.example.ui.components

import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DriveFileRenameOutline
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.local.ChatAccent
import com.example.data.local.ChatSessionEntity
import com.example.data.local.OndiModel
import com.example.ui.theme.OndiThemeTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun OndiCurvedArcHeader(
    modifier: Modifier = Modifier,
    text: String = "Ask anything with Ondi  ·  Ask anything  ·  "
) {
    val tokens = OndiThemeTokens.colors
    val context = androidx.compose.ui.platform.LocalContext.current
    val typeface = remember(context) {
        try {
            ResourcesCompat.getFont(context, R.font.outfit) ?: Typeface.DEFAULT
        } catch (_: Exception) {
            Typeface.DEFAULT
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "arc_motion")
    val driftOffset by infiniteTransition.animateFloat(
        initialValue = -14f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12_000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "arc_drift"
    )

    val arcColor = tokens.mintArc
    val textColor = tokens.mintArcText.toArgb()

    Canvas(modifier = modifier) {
        val radius = size.width * 0.56f
        val centerX = size.width * 0.72f
        val centerY = -size.height * 0.14f
        val strokePx = 30.dp.toPx()

        // Draw smooth mint curved ribbon
        drawCircle(
            color = arcColor,
            radius = radius,
            center = Offset(centerX, centerY),
            style = Stroke(width = strokePx, cap = StrokeCap.Round)
        )

        // Draw curved typography along the bottom-left arc of the ribbon
        drawIntoCanvas { canvas ->
            val path = Path().apply {
                val left = centerX - radius
                val top = centerY - radius
                val right = centerX + radius
                val bottom = centerY + radius
                // Counter-clockwise along the bottom arc so text reads naturally left-to-right
                addArc(left, top, right, bottom, 178f, -120f)
            }
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textColor
                textSize = 13.5.sp.toPx()
                this.typeface = typeface
                letterSpacing = 0.04f
                textAlign = Paint.Align.CENTER
            }
            canvas.nativeCanvas.drawTextOnPath(
                text,
                path,
                driftOffset.dp.toPx() * 0.25f,
                5.dp.toPx(),
                paint
            )
        }
    }
}

@Composable
fun OndiSunburstBackground(
    modifier: Modifier = Modifier,
    rayColor: Color = OndiThemeTokens.colors.mintRay
) {
    val infiniteTransition = rememberInfiniteTransition(label = "sunburst_spin")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 70_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ray_angle"
    )

    Canvas(modifier = modifier) {
        val origin = Offset(size.width * 0.62f, size.height * 0.32f)
        val rayCount = 12
        val maxRadius = size.height * 1.15f
        val wedgeAngle = 360f / rayCount

        for (i in 0 until rayCount) {
            val startAngle = rotation + i * wedgeAngle
            val rad1 = (startAngle - wedgeAngle * 0.22f) * PI / 180.0
            val rad2 = (startAngle + wedgeAngle * 0.22f) * PI / 180.0

            val p1 = Offset(
                x = origin.x + (cos(rad1) * maxRadius).toFloat(),
                y = origin.y + (sin(rad1) * maxRadius).toFloat()
            )
            val p2 = Offset(
                x = origin.x + (cos(rad2) * maxRadius).toFloat(),
                y = origin.y + (sin(rad2) * maxRadius).toFloat()
            )

            val rayPath = androidx.compose.ui.graphics.Path().apply {
                moveTo(origin.x, origin.y)
                lineTo(p1.x, p1.y)
                lineTo(p2.x, p2.y)
                close()
            }
            drawPath(path = rayPath, color = rayColor.copy(alpha = 0.55f))
        }

        // Soft glowing core halo
        drawCircle(
            color = rayColor.copy(alpha = 0.35f),
            radius = size.minDimension * 0.24f,
            center = origin
        )
    }
}

@Composable
fun OndiPromptBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    placeholder: String = stringResource(R.string.ask_ondi_placeholder),
    showAttachButton: Boolean = false,
    onAttachClick: (() -> Unit)? = null,
    isSending: Boolean = false,
    modifier: Modifier = Modifier
) {
    val tokens = OndiThemeTokens.colors
    val canSend = value.isNotBlank() && !isSending

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 14.dp,
                shape = RoundedCornerShape(34.dp),
                ambientColor = Color.Black.copy(alpha = 0.14f),
                spotColor = Color.Black.copy(alpha = 0.18f)
            ),
        shape = RoundedCornerShape(34.dp),
        color = tokens.promptBarBg
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = if (showAttachButton) 6.dp else 20.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showAttachButton && onAttachClick != null) {
                IconButton(
                    onClick = onAttachClick,
                    modifier = Modifier.testTag("prompt_attach_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AddPhotoAlternate,
                        contentDescription = stringResource(R.string.cd_attach_image),
                        tint = tokens.promptBarHint,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = tokens.promptBarHint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("prompt_input_field"),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = Color.White
                    ),
                    cursorBrush = SolidColor(tokens.mintSendButton),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = { if (canSend) onSend() }
                    )
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // 48.dp touch target wrapping the 42.dp mint circular button
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(
                        enabled = !isSending,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onSend
                    )
                    .testTag("prompt_send_button"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            if (canSend) tokens.mintSendButton
                            else tokens.mintSendButton.copy(alpha = 0.85f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowUpward,
                        contentDescription = stringResource(R.string.cd_send_message),
                        tint = tokens.mintSendIcon,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun OndiChatRowCard(
    session: ChatSessionEntity,
    onClick: () -> Unit,
    onRename: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = OndiThemeTokens.colors
    var menuExpanded by remember { mutableStateOf(false) }

    val (iconBg, iconTint) = when (session.accent) {
        ChatAccent.MINT.name -> tokens.mintIconBg to tokens.mintIconInk
        ChatAccent.CHARCOAL.name -> tokens.charcoalIconBg to tokens.charcoalIconInk
        else -> tokens.peachIconBg to tokens.peachIconInk
    }

    val leadingIcon = when {
        session.hasImage -> Icons.Outlined.PhotoCamera
        session.isVoice -> Icons.Outlined.Mic
        else -> Icons.Outlined.ChatBubbleOutline
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("chat_row_${session.id}"),
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = tokens.chatRowBg,
        border = BorderStroke(1.dp, tokens.chatRowBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (session.isPinned) {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = "Pinned",
                            tint = tokens.mintSubtleInk,
                            modifier = Modifier
                                .size(13.dp)
                                .padding(end = 3.dp)
                        )
                    }
                    Text(
                        text = session.title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Medium
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.testTag("chat_menu_${session.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreHoriz,
                        contentDescription = stringResource(R.string.cd_more_options),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    DropdownMenuItem(
                        text = { Text("Rename") },
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.DriveFileRenameOutline,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onRename()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(if (session.isPinned) "Unpin" else "Pin chat") },
                        leadingIcon = {
                            Icon(
                                if (session.isPinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onTogglePin()
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                "Delete",
                                color = tokens.badgeNew
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.DeleteOutline,
                                contentDescription = null,
                                tint = tokens.badgeNew,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun OndiRenameDialog(
    initialTitle: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember(initialTitle) { mutableStateOf(initialTitle) }
    val tokens = OndiThemeTokens.colors

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = "Rename chat",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it.take(60) },
                singleLine = true,
                label = { Text("Title") },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("rename_chat_input")
            )
        },
        confirmButton = {
            Button(
                onClick = { if (text.isNotBlank()) onConfirm(text.trim()) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = tokens.promptBarBg,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("rename_confirm_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OndiProfileSheet(
    userName: String,
    selectedModel: OndiModel,
    isDarkTheme: Boolean,
    onDismiss: () -> Unit,
    onSaveName: (String) -> Unit,
    onSelectModel: (OndiModel) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var nameInput by remember(userName) { mutableStateOf(userName) }
    val tokens = OndiThemeTokens.colors

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(tokens.avatarBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = nameInput.trim().firstOrNull()?.uppercase() ?: "Y",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = "Ondi Preferences",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Personalize your companion",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it.take(24) },
                label = { Text("Display name") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_name_input"),
                trailingIcon = {
                    if (nameInput.trim() != userName && nameInput.isNotBlank()) {
                        IconButton(onClick = { onSaveName(nameInput.trim()) }) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Save name",
                                tint = tokens.mintSubtleInk
                            )
                        }
                    }
                }
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Active model",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OndiModel.entries.forEach { model ->
                    val isSelected = model == selectedModel
                    Surface(
                        onClick = { onSelectModel(model) },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) tokens.mintCard else tokens.chatRowBg,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) tokens.mintSubtleInk.copy(alpha = 0.35f) else tokens.chatRowBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = model.displayName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isSelected) tokens.mintCardInk else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = model.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isSelected) tokens.mintSubtleInk else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selected",
                                    tint = tokens.mintCardInk,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = tokens.chatRowBg,
                border = BorderStroke(1.dp, tokens.chatRowBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isDarkTheme) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Dark appearance",
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = isDarkTheme,
                        onCheckedChange = onToggleDarkTheme,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = tokens.mintSendIcon,
                            checkedTrackColor = tokens.mintSendButton
                        ),
                        modifier = Modifier.testTag("theme_toggle_switch")
                    )
                }
            }

            Button(
                onClick = {
                    if (nameInput.trim() != userName && nameInput.isNotBlank()) {
                        onSaveName(nameInput.trim())
                    }
                    onDismiss()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("profile_done_button"),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = tokens.promptBarBg,
                    contentColor = Color.White
                )
            ) {
                Text("Done")
            }
        }
    }
}
