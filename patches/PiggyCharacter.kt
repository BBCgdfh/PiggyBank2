package com.example.piggybank.ui
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
internal fun PiggyCharacter(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val sx = size.width / 300f
        val sy = size.height / 330f
        fun p(x: Float, y: Float) = Offset(x * sx, y * sy)
        fun rect(x: Float, y: Float, w: Float, h: Float) =
            androidx.compose.ui.geometry.Rect(x*sx, y*sy, (x+w)*sx, (y+h)*sy)
        fun round(x:Float,y:Float,w:Float,h:Float, color:Brush) =
            drawRoundRect(color, rect(x,y,w,h), androidx.compose.ui.geometry.CornerRadius(22f*sx))
        drawOval(Brush.radialGradient(listOf(Color(0x557A3C3C), Color.Transparent), p(150f,307f),118f*sx),rect(35f,285f,230f,40f))
        round(91f,265f,48f,53f,Brush.verticalGradient(listOf(Color(0xFFFFD8CF),Color(0xFFE9A69D))))
        round(162f,265f,48f,53f,Brush.verticalGradient(listOf(Color(0xFFFFE0D7),Color(0xFFE9A69D))))
        val le=Path().apply { moveTo(p(76f,103f)); quadraticTo(p(35f,22f),p(65f,12f)); quadraticTo(p(112f,4f),p(126f,80f)); close() }
        val re=Path().apply { moveTo(p(174f,80f)); quadraticTo(p(190f,4f),p(235f,13f)); quadraticTo(p(269f,24f),p(224f,104f)); close() }
        drawPath(le,Brush.linearGradient(listOf(Color(0xFFFFF0E9),Color(0xFFE9B6AD)),p(55f,15f),p(120f,115f)))
        drawPath(re,Brush.linearGradient(listOf(Color(0xFFFFF0E9),Color(0xFFE9B6AD)),p(185f,15f),p(245f,115f)))
        drawOval(Brush.radialGradient(listOf(Color(0xFFE96C68),Color(0xFFCE5556)),p(85f,68f),48f*sx),rect(54f,35f,57f,69f))
        drawOval(Brush.radialGradient(listOf(Color(0xFFE96C68),Color(0xFFCE5556)),p(216f,68f),48f*sx),rect(190f,35f,57f,69f))
        round(28f,190f,68f,34f,Brush.linearGradient(listOf(Color(0xFFFFE6DE),Color(0xFFE9AAA1))))
        round(204f,190f,68f,34f,Brush.linearGradient(listOf(Color(0xFFFFE6DE),Color(0xFFE9AAA1))))
        drawOval(Brush.radialGradient(listOf(Color(0xFFFFF1EB),Color(0xFFFFD9D0),Color(0xFFE7A39A)),p(115f,123f),210f*sx),rect(28f,54f,244f,234f))
        drawOval(Color(0x33FFFFFF),rect(57f,75f,88f,125f))
        drawOval(Brush.radialGradient(listOf(Color(0x66F17B82),Color.Transparent),p(73f,204f),48f*sx),rect(34f,168f,78f,70f))
        drawOval(Brush.radialGradient(listOf(Color(0x55F17B82),Color.Transparent),p(229f,204f),48f*sx),rect(188f,168f,78f,70f))
        drawCircle(Brush.radialGradient(listOf(Color(0xFF36404A),Color(0xFF101820)),p(101f,151f),28f*sx),18f*sx,p(101f,151f))
        drawCircle(Brush.radialGradient(listOf(Color(0xFF36404A),Color(0xFF101820)),p(199f,151f),28f*sx),18f*sx,p(199f,151f))
        drawCircle(Color(0xFFFFF5F0),6f*sx,p(107f,145f)); drawCircle(Color(0xFFFFF5F0),6f*sx,p(205f,145f))
        drawOval(Brush.radialGradient(listOf(Color(0xFFFFC2B9),Color(0xFFE98E8D),Color(0xFFD87579)),p(139f,178f),82f*sx),rect(89f,158f,122f,82f))
        drawOval(Color(0xFFB9434D),rect(113f,181f,13f,27f)); drawOval(Color(0xFFB9434D),rect(174f,181f,13f,27f))
        drawOval(Color(0x55FFFFFF),rect(103f,164f,48f,16f))
        val smile=Path().apply { moveTo(p(126f,244f)); quadraticTo(p(150f,270f),p(174f,244f)) }
        drawPath(smile,Color(0xFF563B3B),style=Stroke(width=5f*sx,cap=StrokeCap.Round))
    }
}
