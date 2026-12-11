package com.chessmasters.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp

/** Original, lightweight Staunton-inspired piece artwork drawn locally (no emoji/font dependency). */
@Composable
fun ChessPieceView(piece: String, modifier: Modifier = Modifier) {
    val white = piece in setOf("♔", "♕", "♖", "♗", "♘", "♙")
    val kind = when (piece) {
        "♔", "♚" -> "king"
        "♕", "♛" -> "queen"
        "♖", "♜" -> "rook"
        "♗", "♝" -> "bishop"
        "♘", "♞" -> "knight"
        else -> "pawn"
    }
    Canvas(modifier.size(40.dp)) {
        withTransform({ scale(size.width / 100f, size.height / 100f, pivot = Offset.Zero) }) {
            val fill = if (white) Color(0xFFFFF8E9) else Color(0xFF202723)
            val edge = if (white) Color(0xFF354039) else Color(0xFFD8D0BE)
            val gold = Color(0xFFC5A66A)
            fun path(points: List<Pair<Float, Float>>, closed: Boolean = true): Path =
                Path().apply {
                    moveTo(points.first().first, points.first().second)
                    points.drop(1).forEach { lineTo(it.first, it.second) }
                    if (closed) close()
                }
            fun outlined(p: Path) {
                drawPath(p, fill)
                drawPath(p, edge, style = Stroke(3.2f))
            }
            drawRoundRect(edge, Offset(13f, 84f), Size(74f, 10f), CornerRadius(4f))
            drawRoundRect(fill, Offset(17f, 78f), Size(66f, 9f), CornerRadius(3f))
            drawRoundRect(edge, Offset(17f, 78f), Size(66f, 9f), CornerRadius(3f), style = Stroke(2.5f))
            outlined(path(listOf(27f to 77f, 35f to 57f, 40f to 43f, 60f to 43f, 65f to 57f, 73f to 77f)))
            when (kind) {
                "pawn" -> drawCircle(fill, 11f, Offset(50f, 29f))
                "rook" -> {
                    outlined(path(listOf(31f to 43f, 31f to 22f, 39f to 22f, 39f to 29f, 46f to 29f, 46f to 22f, 54f to 22f, 54f to 29f, 61f to 29f, 61f to 22f, 69f to 22f, 69f to 43f)))
                    drawLine(gold, Offset(34f, 47f), Offset(66f, 47f), 2.5f)
                }
                "knight" -> {
                    outlined(path(listOf(30f to 47f, 34f to 34f, 31f to 22f, 44f to 14f, 63f to 18f, 72f to 34f, 63f to 34f, 58f to 44f, 54f to 49f, 44f to 44f, 39f to 50f)))
                    drawCircle(edge, 2.7f, Offset(56f, 25f))
                    drawLine(gold, Offset(39f, 34f), Offset(52f, 38f), 2.2f)
                }
                "bishop" -> {
                    outlined(path(listOf(50f to 12f, 64f to 29f, 60f to 44f, 40f to 44f, 36f to 29f)))
                    drawLine(gold, Offset(43f, 23f), Offset(57f, 36f), 3f)
                    drawCircle(fill, 3f, Offset(50f, 11f))
                }
                "queen" -> {
                    outlined(path(listOf(30f to 43f, 26f to 22f, 40f to 34f, 50f to 14f, 60f to 34f, 74f to 22f, 70f to 43f)))
                    listOf(26f, 50f, 74f).forEach { drawCircle(gold, 4.2f, Offset(it, if (it == 50f) 12f else 20f)) }
                }
                "king" -> {
                    outlined(path(listOf(32f to 43f, 30f to 28f, 42f to 34f, 50f to 18f, 58f to 34f, 70f to 28f, 68f to 43f)))
                    drawRoundRect(gold, Offset(47f, 4f), Size(6f, 19f), CornerRadius(2f))
                    drawRoundRect(gold, Offset(41f, 10f), Size(18f, 5f), CornerRadius(2f))
                }
            }
            drawLine(edge, Offset(35f, 77f), Offset(65f, 77f), 2f)
        }
    }
}
