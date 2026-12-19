package com.notein.notes.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.notein.notes.data.preferences.CardStyle
import com.notein.notes.ui.theme.LocalNoteinTheme
import com.notein.notes.ui.theme.LocalStrings

@Composable
fun GlowingCard(
    modifier: Modifier = Modifier,
    borderColor: Color? = null,
    cornerRadius: Dp? = null,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val theme = LocalNoteinTheme.current
    val activeBorder = borderColor ?: theme.accent
    val radius = cornerRadius ?: theme.cornerRadius
    val shape = RoundedCornerShape(radius)

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.985f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "cardScale"
    )

    val bgBrush = when (theme.cardStyle) {
        CardStyle.GLOW_GRADIENT -> Brush.verticalGradient(
            listOf(theme.cardBackgroundAlt, theme.cardBackground)
        )
        CardStyle.MINIMAL_OUTLINE -> Brush.verticalGradient(
            listOf(theme.cardBackground, theme.cardBackground)
        )
        CardStyle.GLASS_DARK -> Brush.verticalGradient(
            listOf(theme.cardBackgroundAlt.copy(alpha = 0.85f), theme.cardBackground.copy(alpha = 0.92f))
        )
    }

    val borderBrush = Brush.linearGradient(
        listOf(
            activeBorder.copy(alpha = 0.95f),
            activeBorder.copy(alpha = 0.45f),
            activeBorder.copy(alpha = 0.85f)
        )
    )

    Box(
        modifier = modifier
            .scale(scale)
            .drawBehind {
                if (theme.glowIntensity > 0.02f) {
                    val spread = 3.dp.toPx() * theme.glowIntensity
                    drawRoundRect(
                        color = activeBorder.copy(alpha = 0.22f * theme.glowIntensity),
                        topLeft = Offset(-spread, -spread),
                        size = Size(size.width + spread * 2, size.height + spread * 2),
                        cornerRadius = CornerRadius((radius + 3.dp).toPx())
                    )
                }
            }
            .clip(shape)
            .background(bgBrush)
            .border(width = 1.25.dp, brush = borderBrush, shape = shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else Modifier
            )
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

/**
 * Thick glowing horizontal divider with rounded edges, used beneath note titles.
 */
@Composable
fun GlowingDivider(
    modifier: Modifier = Modifier,
    thickness: Dp = 3.5.dp,
    color: Color? = null
) {
    val theme = LocalNoteinTheme.current
    val active = color ?: theme.accent
    val activeBright = if (color != null) color.copy(alpha = 0.9f) else theme.accentBright

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(thickness + 6.dp),
        contentAlignment = Alignment.Center
    ) {
        if (theme.glowIntensity > 0.02f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(thickness + 4.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                active.copy(alpha = 0.45f * theme.glowIntensity),
                                active.copy(alpha = 0.45f * theme.glowIntensity),
                                Color.Transparent
                            )
                        )
                    )
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(thickness)
                .clip(CircleShape)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            active.copy(alpha = 0.35f),
                            activeBright,
                            active,
                            activeBright,
                            active.copy(alpha = 0.35f)
                        )
                    )
                )
        )
    }
}

@Composable
fun GlowingPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    containerColor: Color? = null,
    enabled: Boolean = true
) {
    val theme = LocalNoteinTheme.current
    val bg = containerColor ?: theme.accent
    val shape = RoundedCornerShape(14.dp)

    Button(
        onClick = onClick,
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = bg,
            contentColor = if (theme.isDark) Color(0xFF05070B) else Color.White
        ),
        modifier = modifier
            .height(50.dp)
            .drawBehind {
                if (enabled && theme.glowIntensity > 0.02f) {
                    drawRoundRect(
                        color = bg.copy(alpha = 0.35f * theme.glowIntensity),
                        topLeft = Offset(-2.dp.toPx(), -2.dp.toPx()),
                        size = Size(size.width + 4.dp.toPx(), size.height + 4.dp.toPx()),
                        cornerRadius = CornerRadius(16.dp.toPx())
                    )
                }
            }
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun GlowingOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    borderColor: Color? = null
) {
    val theme = LocalNoteinTheme.current
    val active = borderColor ?: theme.accent
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.2.dp, active),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = theme.cardBackground,
            contentColor = if (borderColor == theme.danger) theme.danger else theme.textPrimary
        ),
        modifier = modifier.height(50.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = active, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun GlowingDialog(
    onDismiss: () -> Unit,
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    val theme = LocalNoteinTheme.current
    Dialog(onDismissRequest = onDismiss) {
        GlowingCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(20.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = theme.accent
            )
            Spacer(Modifier.height(10.dp))
            GlowingDivider(thickness = 2.dp)
            Spacer(Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
fun PinDialog(
    title: String,
    showBiometricButton: Boolean = false,
    onBiometricClick: (() -> Unit)? = null,
    errorMessage: String? = null,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    val theme = LocalNoteinTheme.current
    val strings = LocalStrings.current
    var pin by remember { mutableStateOf("") }

    GlowingDialog(onDismiss = onDismiss, title = title) {
        OutlinedTextField(
            value = pin,
            onValueChange = { if (it.length <= 8 && it.all { ch -> ch.isDigit() }) pin = it },
            label = { Text(strings.enterPin) },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = theme.accent,
                unfocusedBorderColor = theme.accent.copy(alpha = 0.45f),
                focusedLabelColor = theme.accent,
                cursorColor = theme.accent
            ),
            modifier = Modifier.fillMaxWidth()
        )
        if (!errorMessage.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(errorMessage, color = theme.danger, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(16.dp))
        if (showBiometricButton && onBiometricClick != null) {
            GlowingOutlineButton(
                text = strings.useBiometric,
                onClick = onBiometricClick,
                icon = Icons.Rounded.Fingerprint,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel, color = theme.textSecondary)
            }
            Spacer(Modifier.width(8.dp))
            GlowingPrimaryButton(
                text = strings.confirm,
                enabled = pin.length >= 4,
                onClick = { onSubmit(pin) }
            )
        }
    }
}

enum class BottomNavTab { NOTES, ARCHIVE, TASKS, FAVORITES, SETTINGS }

@Composable
fun NoteinBottomBar(
    currentTab: BottomNavTab,
    onSelectTab: (BottomNavTab) -> Unit
) {
    val theme = LocalNoteinTheme.current
    val strings = LocalStrings.current

    val items = listOf(
        Triple(BottomNavTab.NOTES, strings.navNotes, Icons.Rounded.Description),
        Triple(BottomNavTab.ARCHIVE, strings.navArchive, Icons.Rounded.Archive),
        Triple(BottomNavTab.TASKS, strings.navTasks, Icons.Rounded.CheckCircle),
        Triple(BottomNavTab.FAVORITES, strings.navFavorites, Icons.Rounded.Star),
        Triple(BottomNavTab.SETTINGS, strings.navSettings, Icons.Rounded.Settings)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = theme.navBarBackground,
            border = BorderStroke(1.2.dp, theme.accent.copy(alpha = 0.65f)),
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    if (theme.glowIntensity > 0.02f) {
                        drawRoundRect(
                            color = theme.glowColor.copy(alpha = 0.25f * theme.glowIntensity),
                            topLeft = Offset(-2.dp.toPx(), -2.dp.toPx()),
                            size = Size(size.width + 4.dp.toPx(), size.height + 4.dp.toPx()),
                            cornerRadius = CornerRadius(24.dp.toPx())
                        )
                    }
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { (tab, label, icon) ->
                    val selected = tab == currentTab
                    val itemColor by animateColorAsState(
                        targetValue = if (selected) theme.accent else theme.textSecondary,
                        animationSpec = tween(220),
                        label = "navColor"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected) 1.15f else 1f,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "navScale"
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (selected) theme.accent.copy(alpha = 0.14f) else Color.Transparent
                            )
                            .clickable { onSelectTab(tab) }
                            .padding(vertical = 6.dp, horizontal = 2.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = itemColor,
                            modifier = Modifier
                                .size(22.dp)
                                .scale(iconScale)
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = label,
                            color = itemColor,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
