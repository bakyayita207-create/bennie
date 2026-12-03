package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AiAssistant
import kotlinx.coroutines.delay

private data class EyeBlinkSpec(
    val leftEyeX: Float,
    val rightEyeX: Float,
    val eyeY: Float,
    val rx: Float,
    val ry: Float,
    val lidLightColor: Color,
    val lidMidColor: Color,
    val lidCreaseColor: Color,
    val lashColor: Color
)

private fun soloEyeSpec(assistant: AiAssistant): EyeBlinkSpec = when (assistant) {
    AiAssistant.MR_BENNIE -> EyeBlinkSpec(
        leftEyeX = 0.420f,
        rightEyeX = 0.580f,
        eyeY = 0.315f,
        rx = 0.041f,
        ry = 0.018f,
        lidLightColor = Color(0xFF7B482D),
        lidMidColor = Color(0xFF5A311C),
        lidCreaseColor = Color(0xFF33180C),
        lashColor = Color(0xFF140804)
    )
    AiAssistant.JANTIE -> EyeBlinkSpec(
        leftEyeX = 0.422f,
        rightEyeX = 0.578f,
        eyeY = 0.338f,
        rx = 0.044f,
        ry = 0.022f,
        lidLightColor = Color(0xFFC2825D),
        lidMidColor = Color(0xFF9C6040),
        lidCreaseColor = Color(0xFF542E1B),
        lashColor = Color(0xFF1A0B06)
    )
    AiAssistant.MR_TOMMIE -> EyeBlinkSpec(
        leftEyeX = 0.424f,
        rightEyeX = 0.576f,
        eyeY = 0.318f,
        rx = 0.041f,
        ry = 0.018f,
        lidLightColor = Color(0xFF7E492D),
        lidMidColor = Color(0xFF5B311B),
        lidCreaseColor = Color(0xFF34180B),
        lashColor = Color(0xFF140804)
    )
    AiAssistant.DANNIELA -> EyeBlinkSpec(
        leftEyeX = 0.422f,
        rightEyeX = 0.578f,
        eyeY = 0.352f,
        rx = 0.042f,
        ry = 0.020f,
        lidLightColor = Color(0xFF7B482D),
        lidMidColor = Color(0xFF5A311C),
        lidCreaseColor = Color(0xFF33180C),
        lashColor = Color(0xFF140804)
    )
}

private val groupEyeSpecs = listOf(
    // Mr. Bennie (far left in 4:3 group pose)
    EyeBlinkSpec(
        leftEyeX = 0.128f,
        rightEyeX = 0.222f,
        eyeY = 0.305f,
        rx = 0.020f,
        ry = 0.012f,
        lidLightColor = Color(0xFF7B482D),
        lidMidColor = Color(0xFF5A311C),
        lidCreaseColor = Color(0xFF33180C),
        lashColor = Color(0xFF140804)
    ),
    // Jantie (second left in 4:3 group pose)
    EyeBlinkSpec(
        leftEyeX = 0.348f,
        rightEyeX = 0.442f,
        eyeY = 0.348f,
        rx = 0.021f,
        ry = 0.013f,
        lidLightColor = Color(0xFFC2825D),
        lidMidColor = Color(0xFF9C6040),
        lidCreaseColor = Color(0xFF542E1B),
        lashColor = Color(0xFF1A0B06)
    ),
    // Danniela (third / center-right in 4:3 group pose)
    EyeBlinkSpec(
        leftEyeX = 0.568f,
        rightEyeX = 0.662f,
        eyeY = 0.365f,
        rx = 0.020f,
        ry = 0.013f,
        lidLightColor = Color(0xFF7B482D),
        lidMidColor = Color(0xFF5A311C),
        lidCreaseColor = Color(0xFF33180C),
        lashColor = Color(0xFF140804)
    ),
    // Mr. Tommie (far right in 4:3 group pose)
    EyeBlinkSpec(
        leftEyeX = 0.785f,
        rightEyeX = 0.880f,
        eyeY = 0.315f,
        rx = 0.020f,
        ry = 0.012f,
        lidLightColor = Color(0xFF7E492D),
        lidMidColor = Color(0xFF5B311B),
        lidCreaseColor = Color(0xFF34180B),
        lashColor = Color(0xFF140804)
    )
)

@Composable
fun AssistantSpotlightOverlay(
    initialAssistant: AiAssistant,
    userName: String,
    onStartChat: (AiAssistant) -> Unit,
    onStartCall: (AiAssistant) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    var activeAssistant by remember(initialAssistant) { mutableStateOf(initialAssistant) }
    val cleanUserName = userName.trim().ifBlank { "Friend" }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A0A0A), Color.Black)
                )
            )
            .safeDrawingPadding()
            .testTag("assistant_spotlight_overlay")
    ) {
        // Key by activeAssistant so switching characters resets every animation cleanly with zero leftover velocity or jump
        key(activeAssistant) {
            AssistantSpotlightStage(
                assistant = activeAssistant,
                cleanUserName = cleanUserName,
                onStartChat = onStartChat,
                onStartCall = onStartCall,
                onDismiss = onDismiss
            )
        }

        // Bottom Character Strip (all 3 characters visible & tappable to replay spotlight)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AiAssistant.entries.forEach { assistant ->
                val isCurrent = assistant == activeAssistant
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { activeAssistant = assistant }
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                        .alpha(if (isCurrent) 1f else 0.65f)
                        .testTag("spotlight_switch_${assistant.name.lowercase()}")
                ) {
                    AssistantAvatar(
                        assistant = assistant,
                        sizeDp = if (isCurrent) 48 else 40,
                        modifier = Modifier.border(
                            width = if (isCurrent) 2.dp else 1.dp,
                            brush = SolidColor(if (isCurrent) Color.White else Color(0xFF666666)),
                            shape = CircleShape
                        )
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = assistant.displayName,
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

@Composable
private fun AssistantSpotlightStage(
    assistant: AiAssistant,
    cleanUserName: String,
    onStartChat: (AiAssistant) -> Unit,
    onStartCall: (AiAssistant) -> Unit,
    onDismiss: () -> Unit
) {
    // Stage 0: Group pose -> Stage 1: Move close to camera -> Stage 2: "Let's go" leftward motion -> Stage 3: Name & greeting
    var stage by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current.density

    // Natural organic blinking (solo + 3 group members)
    val soloBlink = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(500L)
        var cycle = 0
        while (true) {
            soloBlink.animateTo(1f, tween(durationMillis = 75, easing = FastOutSlowInEasing))
            delay(35L)
            soloBlink.animateTo(0f, tween(durationMillis = 120, easing = FastOutSlowInEasing))
            if (cycle % 3 == 1) {
                delay(170L)
                soloBlink.animateTo(1f, tween(durationMillis = 70))
                delay(30L)
                soloBlink.animateTo(0f, tween(durationMillis = 110))
            }
            cycle++
            delay(if (cycle % 2 == 0) 2500L else 1850L)
        }
    }

    val groupBlinks = remember { List(4) { Animatable(0f) } }
    groupBlinks.forEachIndexed { idx, anim ->
        LaunchedEffect(idx) {
            delay(280L + idx * 320L)
            while (true) {
                anim.animateTo(1f, tween(durationMillis = 75, easing = FastOutSlowInEasing))
                delay(35L)
                anim.animateTo(0f, tween(durationMillis = 115, easing = FastOutSlowInEasing))
                delay(1850L + idx * 380L)
            }
        }
    }

    LaunchedEffect(Unit) {
        stage = 0
        delay(1250L)
        stage = 1
        delay(1000L)
        stage = 2
        delay(1200L)
        stage = 3
    }

    // Smooth non-overshooting eased curves (no spring bounce jitter or double-exposure ghosting)
    val groupPivotX = when (assistant) {
        AiAssistant.MR_BENNIE -> 0.17f
        AiAssistant.JANTIE -> 0.39f
        AiAssistant.DANNIELA -> 0.62f
        AiAssistant.MR_TOMMIE -> 0.83f
    }
    val groupScale by animateFloatAsState(
        targetValue = if (stage == 0) 1.0f else 1.85f,
        animationSpec = tween(durationMillis = 560, easing = FastOutSlowInEasing),
        label = "group_zoom"
    )
    val groupAlpha by animateFloatAsState(
        targetValue = if (stage == 0) 1f else 0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "group_alpha"
    )

    val startOffsetDp = when (assistant) {
        AiAssistant.MR_BENNIE -> (-92).dp
        AiAssistant.JANTIE -> (-32).dp
        AiAssistant.DANNIELA -> 32.dp
        AiAssistant.MR_TOMMIE -> 92.dp
    }
    val portraitScale by animateFloatAsState(
        targetValue = when (stage) {
            0 -> 0.88f
            1 -> 1.24f
            2 -> 1.18f
            else -> 1.02f
        },
        animationSpec = tween(durationMillis = 540, easing = FastOutSlowInEasing),
        label = "portrait_scale"
    )
    val portraitOffsetX by animateDpAsState(
        targetValue = when (stage) {
            0 -> startOffsetDp
            1 -> 0.dp
            2 -> (-48).dp
            else -> 0.dp
        },
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "portrait_offset_x"
    )
    val portraitAlpha by animateFloatAsState(
        targetValue = if (stage >= 1) 1f else 0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "portrait_alpha"
    )
    val portraitRotationY by animateFloatAsState(
        targetValue = if (stage == 2) -7f else 0f,
        animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing),
        label = "portrait_tilt"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "living_motion")
    val breathingScale by infiniteTransition.animateFloat(
        initialValue = 0.994f,
        targetValue = 1.008f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathing"
    )
    val microHeadSway by infiniteTransition.animateFloat(
        initialValue = -0.6f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "head_sway"
    )
    val arrowNudgeX by infiniteTransition.animateFloat(
        initialValue = 6f,
        targetValue = -14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 560, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "arrow_nudge"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Top Header Pill + Close Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = Color(0xFF1A1A1A),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.border(1.dp, Color(0xFF3A3A3A), RoundedCornerShape(20.dp))
            ) {
                Text(
                    text = when (stage) {
                        0 -> "All Characters • Group Pose"
                        1 -> "${assistant.displayName} • Stepping closer…"
                        2 -> "← Let's go!"
                        else -> "${assistant.displayName} • Ready"
                    },
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            IconButton(
                onClick = onDismiss,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = Color(0xFF1E1E1E),
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("spotlight_close_button")
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Close character spotlight")
            }
        }

        // Main Stage
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 20.dp, end = 20.dp, top = 62.dp, bottom = 92.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
            ) {
                // Group Pose Layer (always mounted smoothly and faded via graphicsLayer alpha)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            alpha = groupAlpha
                            scaleX = groupScale
                            scaleY = groupScale
                            transformOrigin = TransformOrigin(groupPivotX, 0.34f)
                        }
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color.Black,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                            .border(1.5.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(24.dp))
                    ) {
                        Box {
                            Image(
                                painter = painterResource(id = R.drawable.img_assistants_group),
                                contentDescription = "Mr. Bennie, Jantie, Danniela, and Mr. Tommie group pose",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                groupEyeSpecs.forEachIndexed { idx, spec ->
                                    val b = groupBlinks[idx].value
                                    if (b > 0.01f) {
                                        drawRealisticEyeBlink(spec, b)
                                    }
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color(0x99000000))
                                        )
                                    )
                            )
                            Text(
                                text = "Mr. Bennie • Jantie • Danniela • Mr. Tommie",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(10.dp)
                            )
                        }
                    }
                }

                // Close-Up Solo Portrait Layer (exact matching character stepping forward & blinking)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    val eyeSpec = remember(assistant) { soloEyeSpec(assistant) }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset(x = portraitOffsetX)
                            .graphicsLayer {
                                alpha = portraitAlpha
                                scaleX = portraitScale * breathingScale
                                scaleY = portraitScale * breathingScale
                                rotationY = portraitRotationY
                                rotationZ = microHeadSway
                                cameraDistance = 16f * density
                            }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(196.dp)
                                .clip(CircleShape)
                                .border(2.5.dp, Color.White, CircleShape)
                        ) {
                            Image(
                                painter = painterResource(id = assistantDrawableRes(assistant)),
                                contentDescription = assistant.displayName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val b = soloBlink.value
                                if (b > 0.01f) {
                                    drawRealisticEyeBlink(eyeSpec, b)
                                }
                            }
                        }
                    }

                    // Stage 2: Leftward "Let's go!" sign
                    androidx.compose.animation.AnimatedVisibility(
                        visible = stage == 2,
                        enter = fadeIn(tween(220)),
                        exit = fadeOut(tween(220)),
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 2.dp)
                    ) {
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(24.dp),
                            shadowElevation = 8.dp,
                            modifier = Modifier
                                .graphicsLayer { translationX = arrowNudgeX }
                                .testTag("spotlight_lets_go_sign")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Going left",
                                    tint = Color.Black,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "👈 Let's go!",
                                    color = Color.Black,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Stage 3: AI Name + "How can I help you, [username]?"
            AnimatedVisibility(
                visible = stage >= 3,
                enter = fadeIn(tween(380)) + slideInVertically { it / 4 },
                exit = fadeOut(tween(180))
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = assistant.displayName,
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier.testTag("spotlight_ai_name")
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = assistant.roleTitle,
                        color = Color(0xFFB8B8B8),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        color = Color(0xFF161616),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFF3A3A3A), RoundedCornerShape(20.dp))
                            .testTag("spotlight_greeting_card")
                    ) {
                        Text(
                            text = "How can I help you, $cleanUserName?",
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onStartChat(assistant) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("spotlight_chat_button")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Chat,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Chat Now", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { onStartCall(assistant) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("spotlight_call_button")
                        ) {
                            Icon(
                                Icons.Filled.Call,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Voice Call", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawRealisticEyeBlink(
    spec: EyeBlinkSpec,
    blinkProgress: Float
) {
    drawSoftNaturalEyelid(
        cx = size.width * spec.leftEyeX,
        cy = size.height * spec.eyeY,
        rx = size.width * spec.rx,
        ry = size.height * spec.ry,
        blinkProgress = blinkProgress,
        spec = spec
    )
    drawSoftNaturalEyelid(
        cx = size.width * spec.rightEyeX,
        cy = size.height * spec.eyeY,
        rx = size.width * spec.rx,
        ry = size.height * spec.ry,
        blinkProgress = blinkProgress,
        spec = spec
    )
}

private fun DrawScope.drawSoftNaturalEyelid(
    cx: Float,
    cy: Float,
    rx: Float,
    ry: Float,
    blinkProgress: Float,
    spec: EyeBlinkSpec
) {
    val t = blinkProgress.coerceIn(0f, 1f)
    if (t <= 0.01f) return

    // Smooth feathered upper-eyelid sweep with no hard cutout borders
    val lidHeight = (ry * 2.15f) * t
    val lidTop = cy - ry * 1.15f
    val lidBottom = lidTop + lidHeight

    // Soft radial skin patch blending seamlessly into surrounding skin around eye socket
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                spec.lidLightColor.copy(alpha = 0.96f * t),
                spec.lidMidColor.copy(alpha = 0.92f * t),
                spec.lidCreaseColor.copy(alpha = 0.55f * t),
                Color.Transparent
            ),
            center = Offset(cx, lidTop + lidHeight * 0.45f),
            radius = rx * 1.32f
        ),
        topLeft = Offset(cx - rx * 1.18f, lidTop - ry * 0.15f),
        size = Size(rx * 2.36f, lidHeight + ry * 0.45f)
    )

    // Subtle soft lower-lid skin lift to cover lower sclera cleanly during full blink
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                spec.lidMidColor.copy(alpha = 0.85f * t),
                Color.Transparent
            ),
            center = Offset(cx, cy + ry * 0.72f),
            radius = rx * 1.15f
        ),
        topLeft = Offset(cx - rx * 1.05f, cy + ry * 0.12f),
        size = Size(rx * 2.1f, ry * 1.05f)
    )

    // Delicate natural curved lash line at the lower edge of the descending upper eyelid
    val lashPath = Path().apply {
        moveTo(cx - rx * 0.92f, lidBottom - ry * 0.08f)
        quadraticTo(
            cx,
            lidBottom + ry * 0.34f * t,
            cx + rx * 0.92f,
            lidBottom - ry * 0.08f
        )
    }
    drawPath(
        path = lashPath,
        color = spec.lashColor.copy(alpha = 0.85f * t),
        style = Stroke(width = (ry * 0.22f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
    )
}
