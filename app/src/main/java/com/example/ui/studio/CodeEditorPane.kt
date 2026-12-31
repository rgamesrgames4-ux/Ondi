package com.example.ui.studio

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily

@Composable
fun CodeEditorPane(
    activeTemplate: StudioTemplate,
    code: String,
    onSelectTemplate: (StudioTemplate) -> Unit,
    onCodeChange: (String) -> Unit,
    onToggleTheme: () -> Unit,
    onToggleBadgeOrSearch: () -> Unit,
    onResetTemplate: () -> Unit,
    onCopyCode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ideBg = Color(0xFF1E1E1E)
    val tabBarBg = Color(0xFF252526)
    val activeTabBg = Color(0xFF1E1E1E)
    val borderColor = Color(0xFF33363B)
    val lineNumColor = Color(0xFF6B7280)
    val syntaxTransform = remember { CodeSyntaxVisualTransformation() }

    val verticalScroll = rememberScrollState()
    val horizontalScroll = rememberScrollState()
    val lineCount = remember(code) { code.count { it == '\n' } + 1 }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ideBg)
    ) {
        // VS Code-style file tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(tabBarBg)
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StudioTemplate.entries.forEach { tab ->
                val isSelected = tab == activeTemplate
                val dotColor = when (tab) {
                    StudioTemplate.ONDI_HOME -> Color(0xFF42A5F5)
                    StudioTemplate.CHAT_LIST -> Color(0xFF26C6DA)
                    StudioTemplate.WEB_PREVIEW -> Color(0xFFF97316)
                }
                Box(
                    modifier = Modifier
                        .background(if (isSelected) activeTabBg else tabBarBg)
                        .clickable { onSelectTemplate(tab) }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("editor_tab_${tab.name.lowercase()}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                        Text(
                            text = tab.fileName,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            fontSize = 12.sp,
                            color = if (isSelected) Color(0xFFF3F4F6) else Color(0xFF9CA3AF)
                        )
                    }
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth()
                                .height(2.dp)
                                .background(dotColor)
                        )
                    }
                }
            }
        }

        // Breadcrumb + Quick Actions Strip
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1A1C1E))
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                Icon(
                    imageVector = Icons.Rounded.Code,
                    contentDescription = null,
                    tint = Color(0xFF6B7280),
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = activeTemplate.breadcrumb,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    color = Color(0xFF9CA3AF),
                    maxLines = 1
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                if (activeTemplate != StudioTemplate.WEB_PREVIEW) {
                    EditorQuickChip(
                        icon = Icons.Rounded.DarkMode,
                        label = "Theme",
                        onClick = onToggleTheme,
                        testTag = "editor_chip_theme"
                    )
                    EditorQuickChip(
                        icon = Icons.Rounded.NewReleases,
                        label = if (activeTemplate == StudioTemplate.ONDI_HOME) "Badge" else "Search",
                        onClick = onToggleBadgeOrSearch,
                        testTag = "editor_chip_toggle"
                    )
                }
                EditorQuickChip(
                    icon = Icons.Rounded.ContentCopy,
                    label = "Copy",
                    onClick = onCopyCode,
                    testTag = "editor_chip_copy"
                )
                EditorQuickChip(
                    icon = Icons.Rounded.Refresh,
                    label = "Reset",
                    onClick = onResetTemplate,
                    testTag = "editor_chip_reset"
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(borderColor)
        )

        // Editable code canvas with synchronized line numbers gutter
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(verticalScroll)
                .padding(vertical = 8.dp)
        ) {
            // Line numbers column
            Column(
                modifier = Modifier
                    .padding(start = 8.dp, end = 10.dp)
                    .width(28.dp),
                horizontalAlignment = Alignment.End
            ) {
                for (i in 1..lineCount) {
                    Text(
                        text = i.toString(),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 19.sp,
                        color = lineNumColor,
                        textAlign = TextAlign.End
                    )
                }
            }

            // Syntax-highlighted BasicTextField
            Box(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(horizontalScroll)
                    .padding(end = 18.dp)
            ) {
                BasicTextField(
                    value = code,
                    onValueChange = onCodeChange,
                    modifier = Modifier
                        .width(640.dp)
                        .testTag("studio_code_editor_input"),
                    textStyle = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 19.sp,
                        color = Color(0xFFD4D4D4)
                    ),
                    cursorBrush = SolidColor(Color(0xFF6EE7B7)),
                    visualTransformation = syntaxTransform
                )
            }
        }

        // VS Code-style bottom status bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF007ACC))
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "main* · ${lineCount}L",
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 9.5.sp,
                color = Color.White,
                maxLines = 1,
                softWrap = false
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "${activeTemplate.languageLabel} · Live Sync",
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 9.5.sp,
                color = Color.White,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun EditorQuickChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(6.dp),
        color = Color(0xFF2B2F36),
        modifier = Modifier
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color(0xFFD1D5DB),
                modifier = Modifier.size(11.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                color = Color(0xFFD1D5DB)
            )
        }
    }
}
