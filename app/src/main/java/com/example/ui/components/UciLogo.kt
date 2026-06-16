package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.UciPrimary

@Composable
fun UciLogoSymbol(
    modifier: Modifier = Modifier,
    color: Color = Color.White
) {
    // Interlocking U-C-I logo symbol drawn on Canvas for 100% crisp vector fidelity
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = w * 0.16f
        
        // Let's draw the "U" shape in the logo block
        val uPath = Path().apply {
            moveTo(w * 0.15f, h * 0.25f)
            lineTo(w * 0.15f, h * 0.55f)
            quadraticTo(w * 0.15f, h * 0.75f, w * 0.40f, h * 0.75f)
            quadraticTo(w * 0.65f, h * 0.75f, w * 0.65f, h * 0.55f)
            lineTo(w * 0.65f, h * 0.45f)
        }
        drawPath(
            path = uPath,
            color = color,
            style = Stroke(width = strokeWidth)
        )
        
        // Let's draw the interlocking "C" shape next
        val cPath = Path().apply {
            moveTo(w * 0.75f, h * 0.35f)
            lineTo(w * 0.45f, h * 0.35f)
            quadraticTo(w * 0.30f, h * 0.35f, w * 0.30f, h * 0.50f)
            quadraticTo(w * 0.30f, h * 0.65f, w * 0.45f, h * 0.65f)
            lineTo(w * 0.75f, h * 0.65f)
        }
        drawPath(
            path = cPath,
            color = color,
            style = Stroke(width = strokeWidth)
        )
        
        // Draw the vertical trailing marker "I" on the right
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.82f, h * 0.25f),
            size = Size(strokeWidth * 0.9f, h * 0.50f),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }
}

@Composable
fun UciLogoTile(
    modifier: Modifier = Modifier,
    size: Dp = 100.dp,
    logoColor: Color = Color.White,
    backgroundColor: Color = UciPrimary
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.24f))
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        UciLogoSymbol(
            modifier = Modifier.size(size * 0.6f),
            color = logoColor
        )
    }
}

@Composable
fun UciLogoFull(
    modifier: Modifier = Modifier,
    isDarkText: Boolean = false,
    logoSize: Dp = 80.dp
) {
    val textColor = if (isDarkText) UciPrimary else Color.White
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        UciLogoSymbol(
            modifier = Modifier.size(logoSize),
            color = textColor
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "UNIVERSAL COLLEGIATE INDEX",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = textColor.copy(alpha = 0.9f),
            letterSpacing = 4.sp,
            fontFamily = FontFamily.SansSerif,
            textAlign = TextAlign.Center
        )
    }
}
