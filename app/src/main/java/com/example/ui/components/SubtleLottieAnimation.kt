package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.UciAccent
import com.example.ui.theme.UciPrimary
import com.example.ui.theme.UciSecondary
import kotlin.math.cos
import kotlin.math.sin

/**
 * A beautiful, fluid Lottie-style micro-animation for the Profile Completion screen.
 * Displays a fluid, breathing circular ring, an outer rotating orbital halo with spark particles,
 * and a spring-animated progress percentage that counts up.
 */
@Composable
fun ProfileCompletionLottie(
    percentage: Int,
    modifier: Modifier = Modifier,
    size: Dp = 100.dp
) {
    // 1. Infinite rotation for the outer halo and particles
    val infiniteTransition = rememberInfiniteTransition(label = "LottieRotation")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    // 2. Breathing scale effect for high organic engagement
    val breatheScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe"
    )

    // 3. Spring transition for the target progress arc
    val animatedProgress by animateFloatAsState(
        targetValue = percentage / 100f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "progressPercentage"
    )

    // 4. Spring counter for numerical value
    val animatedTextPercent by animateFloatAsState(
        targetValue = percentage.toFloat(),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessVeryLow
        ),
        label = "textCounter"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.toPx() / 2, size.toPx() / 2)
            val outerRadius = (size.toPx() / 2) * breatheScale
            val strokeWidth = 8.dp.toPx()

            // Draw Background track ring
            drawCircle(
                color = Color(0xFFF0F4F8),
                radius = outerRadius - (strokeWidth / 2),
                center = center,
                style = Stroke(width = strokeWidth)
            )

            // Draw Active Arc with a luxurious gold/teal gradient (UciSecondary/UciAccent)
            val arcSize = Size(
                (outerRadius - (strokeWidth / 2)) * 2,
                (outerRadius - (strokeWidth / 2)) * 2
            )
            val topLeft = Offset(
                center.x - arcSize.width / 2,
                center.y - arcSize.height / 2
            )

            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(UciSecondary, UciAccent, UciSecondary)
                ),
                startAngle = -90f,
                sweepAngle = animatedProgress * 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Draw subtle rotating orbiting dots and sparkles (Subtle Lottie micro-elements)
            withTransform({
                rotate(rotationAngle, center)
            }) {
                // Orbital track
                drawCircle(
                    color = UciSecondary.copy(alpha = 0.12f),
                    radius = outerRadius + 8.dp.toPx(),
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )

                // High accent indicator particle
                val particleRad = (rotationAngle * Math.PI / 180).toFloat()
                val particleX = center.x + (outerRadius + 8.dp.toPx()) * cos(particleRad)
                val particleY = center.y + (outerRadius + 8.dp.toPx()) * sin(particleRad)

                drawCircle(
                    color = UciAccent,
                    radius = 4.dp.toPx(),
                    center = Offset(particleX, particleY)
                )

                // Secondary subtle spark particle
                val sparkX = center.x + (outerRadius + 8.dp.toPx()) * cos(particleRad + Math.PI.toFloat())
                val sparkY = center.y + (outerRadius + 8.dp.toPx()) * sin(particleRad + Math.PI.toFloat())

                drawCircle(
                    color = UciSecondary,
                    radius = 3.dp.toPx(),
                    center = Offset(sparkX, sparkY)
                )
            }
        }

        // Animated percentage text centered precisely
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "${animatedTextPercent.toInt()}%",
                fontSize = (size.value * 0.18f).sp,
                fontWeight = FontWeight.Black,
                color = UciPrimary
            )
            Text(
                text = "MATCH SCORE",
                fontSize = (size.value * 0.08f).sp,
                fontWeight = FontWeight.Bold,
                color = UciSecondary,
                letterSpacing = 0.5.sp
            )
        }
    }
}

/**
 * A beautiful, fluid Lottie-style vertical track particle pulse animation.
 * Ideal for indicating the active stage transitions in the "My Applications Tracker".
 */
@Composable
fun ApplicationTrackerLottie(
    modifier: Modifier = Modifier,
    size: Dp = 16.dp,
    pulseColor: Color = UciAccent
) {
    val infiniteTransition = rememberInfiniteTransition(label = "TrackerPulse")

    // Pulsing expand circle animation
    val pulseRadiusScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 2.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseOutSine),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseScale"
    )

    // Pulsing opacity fading to zero
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseOutSine),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )

    // Breathing inner core
    val coreScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = EaseInOutBack),
            repeatMode = RepeatMode.Reverse
        ),
        label = "coreScale"
    )

    Canvas(modifier = modifier.size(size * 3.5f)) {
        val center = Offset(size.toPx() * 1.75f, size.toPx() * 1.75f)
        val baseRadius = size.toPx() / 2f

        // Draw multiple glowing layers to capture fluid "lottie" aesthetic
        // Layer 1: Animated Pulse Wave
        drawCircle(
            color = pulseColor.copy(alpha = pulseAlpha),
            radius = baseRadius * pulseRadiusScale,
            center = center
        )

        // Layer 2: Soft static background halo
        drawCircle(
            color = pulseColor.copy(alpha = 0.15f),
            radius = baseRadius * 1.6f,
            center = center
        )

        // Layer 3: Breathing Solid Center Bullet
        drawCircle(
            color = pulseColor,
            radius = baseRadius * coreScale,
            center = center
        )

        // Layer 4: Minimal Inner White Core
        drawCircle(
            color = Color.White,
            radius = baseRadius * 0.4f * coreScale,
            center = center
        )
    }
}

/**
 * A beautiful, fluid Lottie-style success and status upgrade animation.
 * Features orbiting sparkles, smooth breathing backplates, and a self-drawing checkmark.
 */
@Composable
fun SuccessLottieAnimation(
    modifier: Modifier = Modifier,
    size: Dp = 80.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "SuccessLottie")
    
    // Rotating sparkle particles
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "SparkleRotation"
    )
    
    // Breathing/scaling effect
    val breatheScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Breathe"
    )

    // Checkmark self-draw/scale transition on launch
    var animateCheck by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        animateCheck = true
    }
    
    val checkProgress by animateFloatAsState(
        targetValue = if (animateCheck) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "CheckProgress"
    )

    Canvas(modifier = modifier.size(size)) {
        val center = Offset(size.toPx() / 2f, size.toPx() / 2f)
        val radius = (size.toPx() / 2f) * breatheScale

        // Layer 1: Outermost glowing halo
        drawCircle(
            color = Color(0xFF10B981).copy(alpha = 0.15f),
            radius = radius * 1.22f,
            center = center
        )

        // Layer 2: Main colored circle backplate
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF34D399), Color(0xFF059669)),
                center = center,
                radius = radius
            ),
            radius = radius,
            center = center
        )

        // Layer 3: Draw rotating sparkles around the border
        withTransform({
            rotate(angle, center)
        }) {
            for (i in 0 until 4) {
                val sparkAngle = (i * 90) * (Math.PI / 180.0)
                val sparkRadius = radius * 1.35f
                val sparkX = center.x + (sparkRadius * cos(sparkAngle)).toFloat()
                val sparkY = center.y + (sparkRadius * sin(sparkAngle)).toFloat()
                drawCircle(
                    color = Color(0xFF34D399).copy(alpha = 0.9f),
                    radius = 3.dp.toPx(),
                    center = Offset(sparkX, sparkY)
                )
            }
        }

        // Layer 4: Draw a sleek white checkmark that animates/scales in
        val pathSize = radius * 0.5f
        val startX = center.x - pathSize * 0.4f
        val startY = center.y + pathSize * 0.12f
        
        val midX = center.x - pathSize * 0.08f
        val midY = center.y + pathSize * 0.4f
        
        val endX = center.x + pathSize * 0.45f
        val endY = center.y - pathSize * 0.35f

        // Let's interpolate based on checkProgress
        if (checkProgress > 0f) {
            val strokeWidth = 5.dp.toPx()
            
            // First segment (from start to mid-point)
            if (checkProgress <= 0.4f) {
                val segmentProgress = checkProgress / 0.4f
                val currentX = startX + (midX - startX) * segmentProgress
                val currentY = startY + (midY - startY) * segmentProgress
                drawLine(
                    color = Color.White,
                    start = Offset(startX, startY),
                    end = Offset(currentX, currentY),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
            } else {
                // First segment complete
                drawLine(
                    color = Color.White,
                    start = Offset(startX, startY),
                    end = Offset(midX, midY),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
                // Second segment (from mid to end-point)
                val segmentProgress = (checkProgress - 0.4f) / 0.6f
                val currentX = midX + (endX - midX) * segmentProgress
                val currentY = midY + (endY - midY) * segmentProgress
                drawLine(
                    color = Color.White,
                    start = Offset(midX, midY),
                    end = Offset(currentX, currentY),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}
