package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun UciEmptyState(
    title: String,
    explanation: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    primaryButtonText: String? = null,
    onPrimaryAction: (() -> Unit)? = null,
    secondaryButtonText: String? = null,
    onSecondaryAction: (() -> Unit)? = null
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(UciSecondary.copy(alpha = 0.08f), RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = UciSecondary,
                        modifier = Modifier.size(40.dp)
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
            }

            Text(
                text = title,
                style = UciTypography.CardTitle,
                color = UciPrimary,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = explanation,
                style = UciTypography.BodyMedium,
                color = UciTextSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            if (primaryButtonText != null && onPrimaryAction != null) {
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onPrimaryAction,
                    colors = ButtonDefaults.buttonColors(containerColor = UciSecondary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(48.dp)
                ) {
                    Text(
                        text = primaryButtonText,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = UciTypography.BodyMedium
                    )
                }
            }

            if (secondaryButtonText != null && onSecondaryAction != null) {
                Spacer(modifier = if (primaryButtonText != null) Modifier.height(10.dp) else Modifier.height(24.dp))
                OutlinedButton(
                    onClick = onSecondaryAction,
                    border = androidx.compose.foundation.BorderStroke(1.dp, UciBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(48.dp)
                ) {
                    Text(
                        text = secondaryButtonText,
                        color = UciSecondary,
                        fontWeight = FontWeight.Bold,
                        style = UciTypography.BodyMedium
                    )
                }
            }
        }
    }
}
