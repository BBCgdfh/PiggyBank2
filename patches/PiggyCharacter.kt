package com.example.piggybank.ui
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
internal fun PiggyCharacter(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val sx = size.width / 300f
        val sy = size.height / 330f
        fun oval(brush: Brush, x:Float,y:Float,w:Float,h:Float) =
            drawOval(brush, Offset(x*sx,y*sy), Size(w*sx,h*sy))
        fun round(x:Float,y:Float,w:Float,h:Float, brush:Brush) =
            drawRoundRect(brush, Offset(x*sx,y*sy), Size(w*sx,h*sy), androidx.compose.ui.geometry.CornerRadius(22f*sx))
        oval(Brush.radialGradient(listOf(Color(0x557A3C3C),Color.Transparent),Offset(150f*sx,307f*sy),118f*sx),35f,285f,230f,40f)
        round(91f,265f,48f,53f,Brush.verticalGradient(listOf(Color(0xFFFFD8CF),Color(0xFFE9A69D))))
        round(162f,265f,48f,53f,Brush.verticalGradient(listOf(Color(0xFFFFE0D7),Color(0xFFE9A69D))))
        val le=Path().apply { moveTo(76f*sx,103f*sy); quadraticTo(35f*sx,22f*sy,65f*sx,12f*sy); quadraticTo(112f*sx,4f*sy,126f*sx,80f*sy); close() }
        val re=Path().apply { moveTo(174f*sx,80f*sy); quadraticTo(190f*sx,4f*sy,235f*sx,13f*sy); quadraticTo(269f*sx,24f*sy,224f*sx,104f*sy); close() }
        drawPath(le,Brush.linearGradient(listOf(Color(0xFFFFF0E9),Color(0xFFE9B6AD)),Offset(55f*sx,15f*sy),Offset(120f*sx,115f*sy)))
        drawPath(re,Brush.linearGradient(listOf(Color(0xFFFFF0E9),Color(0xFFE9B6AD)),Offset(185f*sx,15f*sy),Offset(245f*sx,115f*sy)))
        oval(Brush.radialGradient(listOf(Color(0xFFE96C68),Color(0xFFCE5556)),Offset(85f*sx,68f*sy),48f*sx),54f,35f,57f,69f)
        oval(Brush.radialGradient(listOf(Color(0xFFE96C68),Color(0xFFCE5556)),Offset(216f*sx,68f*sy),48f*sx),190f,35f,57f,69f)
        round(28f,190f,68f,34f,Brush.linearGradient(listOf(Color(0xFFFFE6DE),Color(0xFFE9AAA1))))
        round(204f,190f,68f,34f,Brush.linearGradient(listOf(Color(0xFFFFE6DE),Color(0xFFE9AAA1))))
        oval(Brush.radialGradient(listOf(Color(0xFFFFF1EB),Color(0xFFFFD9D0),Color(0xFFE7A39A)),Offset(115f*sx,123f*sy),210f*sx),28f,54f,244f,234f)
        oval(Brush.linearGradient(listOf(Color(0x55FFFFFF),Color(0x00FFFFFF))),57f,75f,88f,125f)
        oval(Brush.radialGradient(listOf(Color(0x66F17B82),Color.Transparent),Offset(73f*sx,204f*sy),48f*sx),34f,168f,78f,70f)
        oval(Brush.radialGradient(listOf(Color(0x55F17B82),Color.Transparent),Offset(229f*sx,204f*sy),48f*sx),188f,168f,78f,70f)
        drawCircle(Brush.radialGradient(listOf(Color(0xFF36404A),Color(0xFF101820)),Offset(101f*sx,151f*sy),28f*sx),18f*sx,Offset(101f*sx,151f*sy))
        drawCircle(Brush.radialGradient(listOf(Color(0xFF36404A),Color(0xFF101820)),Offset(199f*sx,151f*sy),28f*sx),18f*sx,Offset(199f*sx,151f*sy))
        drawCircle(Color(0xFFFFF5F0),6f*sx,Offset(107f*sx,145f*sy))
        drawCircle(Color(0xFFFFF5F0),6f*sx,Offset(205f*sx,145f*sy))
        oval(Brush.radialGradient(listOf(Color(0xFFFFC2B9),Color(0xFFE98E8D),Color(0xFFD87579)),Offset(139f*sx,178f*sy),82f*sx),89f,158f,122f,82f)
        oval(Brush.linearGradient(listOf(Color(0xFFB9434D),Color(0xFF9E3543))),113f,181f,13f,27f)
        oval(Brush.linearGradient(listOf(Color(0xFFB9434D),Color(0xFF9E3543))),174f,181f,13f,27f)
        oval(Brush.linearGradient(listOf(Color(0x55FFFFFF),Color.Transparent)),103f,164f,48f,16f)
        val smile=Path().apply { moveTo(126f*sx,244f*sy); quadraticTo(150f*sx,270f*sy,174f*sx,244f*sy) }
        drawPath(smile,Color(0xFF563B3B),style=Stroke(width=5f*sx,cap=StrokeCap.Round))
    }
}
