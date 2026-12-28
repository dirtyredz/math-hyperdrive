package com.dirtyredz.astromath.board

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dirtyredz.astromath.drawing.INK
import com.dirtyredz.astromath.drawing.MINT

@Composable
internal fun BoardChrome(modifier: Modifier, exit: () -> Unit, content: @Composable () -> Unit) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.weight(1f).fillMaxWidth().clipToBounds()) { content() }
        Button(
            onClick = exit,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                .widthIn(max = 412.dp).fillMaxWidth().heightIn(min = 58.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(MINT), contentColor = Color(INK)),
        ) {
            Text("Back to Family HQ", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}
