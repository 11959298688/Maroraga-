package com.mahoraga.ai.ui

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

@Composable fun MahoragaTheme(content:@Composable ()->Unit) {
 MaterialTheme(
  colorScheme=darkColorScheme(
   primary=Color(0xFFE9C875),onPrimary=Color(0xFF211805),
   primaryContainer=Color(0xFF40351F),onPrimaryContainer=Color(0xFFFFE6AD),
   secondary=Color(0xFF7DD8E2),onSecondary=Color(0xFF00363C),
   secondaryContainer=Color(0xFF193841),onSecondaryContainer=Color(0xFFAAEDF3),
   background=Color(0xFF090F18),onBackground=Color(0xFFF1F3F7),
   surface=Color(0xFF101A26),onSurface=Color(0xFFF1F3F7),
   surfaceVariant=Color(0xFF1C2938),onSurfaceVariant=Color(0xFFB8C4D1),
   outline=Color(0xFF617182),outlineVariant=Color(0xFF344253),
   error=Color(0xFFFF9299),onError=Color(0xFF420009)
  ),
  shapes=Shapes(small=RoundedCornerShape(10.dp),medium=RoundedCornerShape(16.dp),large=RoundedCornerShape(24.dp)),
  content=content
 )
}
