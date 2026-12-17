package com.mahoraga.ai.ui
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
@Composable fun MahoragaTheme(content:@Composable ()->Unit){
 MaterialTheme(colorScheme=darkColorScheme(primary=Color(0xFFD4AF37),onPrimary=Color(0xFF211805),secondary=Color(0xFF00E5FF),background=Color(0xFF0A0C10),surface=Color(0xFF131C29),onSurface=Color(0xFFF1F3F7),error=Color(0xFFDC143C)),content=content)
}
