package com.chessmasters.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp

/**
 * Original flat 2D Staunton-inspired artwork. Solid fills and crisp outlines;
 * deliberately no gradients, shadows, emoji glyphs or 3D effects.
 */
@Composable
fun ChessPieceView(piece: String, modifier: Modifier = Modifier) {
    val isWhite = piece in setOf("♔", "♕", "♖", "♗", "♘", "♙")
    val kind = when (piece) {
        "♔", "♚" -> "king"
        "♕", "♛" -> "queen"
        "♖", "♜" -> "rook"
        "♗", "♝" -> "bishop"
        "♘", "♞" -> "knight"
        else -> "pawn"
    }
    Canvas(modifier = modifier.size(40.dp)) {
        val scale = minOf(size.width, size.height) / 100f
        withTransform({ scale(scale, scale, pivot = Offset.Zero) }) {
            val fill = if (isWhite) Color(0xFFFFF8E8) else Color(0xFF252A29)
            val outline = if (isWhite) Color(0xFF5C5142) else Color(0xFFE4D8C1)
            val accent = if (isWhite) Color(0xFFB58A48) else Color(0xFFD4B16E)
            fun shape(points: List<Pair<Float, Float>>, curve: ((Path) -> Unit)? = null): Path =
                Path().apply {
                    moveTo(points.first().first, points.first().second)
                    points.drop(1).forEach { lineTo(it.first, it.second) }
                    curve?.invoke(this)
                    close()
                }
            fun piece(path: Path) {
                drawPath(path, fill)
                drawPath(path, outline, style = Stroke(width = 3.4f))
            }
            fun line(x1: Float, y1: Float, x2: Float, y2: Float, width: Float = 2.5f) {
                drawLine(accent, Offset(x1, y1), Offset(x2, y2), width)
            }
            // Flat, tiered plinth shared by all six silhouettes.
            drawOval(outline, topLeft = Offset(12f, 82f), size = Size(76f, 13f))
            drawOval(fill, topLeft = Offset(16f, 79f), size = Size(68f, 11f))
            drawOval(outline, topLeft = Offset(16f, 79f), size = Size(68f, 11f), style = Stroke(2.5f))
            piece(shape(listOf(25f to 78f, 33f to 62f, 39f to 47f, 61f to 47f, 67f to 62f, 75f to 78f)))
            line(34f, 73f, 66f, 73f, 2f)

            when (kind) {
                "pawn" -> {
                    piece(shape(listOf(37f to 47f, 34f to 57f, 66f to 57f, 63f to 47f)))
                    drawCircle(fill, 12f, Offset(50f, 29f))
                    drawCircle(outline, 12f, Offset(50f, 29f), style = Stroke(3.2f))
                    line(43f, 45f, 57f, 45f)
                }
                "rook" -> {
                    piece(shape(listOf(29f to 47f, 29f to 18f, 39f to 18f, 39f to 26f, 46f to 26f, 46f to 18f, 54f to 18f, 54f to 26f, 61f to 26f, 61f to 18f, 71f to 18f, 71f to 47f)))
                    line(34f, 33f, 66f, 33f)
                    line(35f, 44f, 65f, 44f)
                }
                "knight" -> {
                    val p = Path().apply {
                        moveTo(29f, 52f); lineTo(34f, 39f); lineTo(31f, 27f)
                        quadraticTo(39f, 12f, 57f, 15f)
                        quadraticTo(73f, 18f, 75f, 37f)
                        lineTo(65f, 39f); lineTo(60f, 51f); lineTo(48f, 46f)
                        lineTo(39f, 56f); close()
                    }
                    piece(p)
                    drawCircle(outline, 2.8f, Offset(57f, 25f))
                    line(39f, 35f, 52f, 39f, 2f)
                    line(34f, 50f, 63f, 50f, 2f)
                }
                "bishop" -> {
                    val p = Path().apply {
                        moveTo(50f, 12f)
                        quadraticTo(69f, 28f, 64f, 42f)
                        lineTo(59f, 51f); lineTo(41f, 51f); lineTo(36f, 42f)
                        quadraticTo(31f, 28f, 50f, 12f); close()
                    }
                    piece(p)
                    line(42f, 26f, 58f, 41f, 3f)
                    drawCircle(accent, 3.5f, Offset(50f, 11f))
                    line(40f, 46f, 60f, 46f, 2f)
                }
                "queen" -> {
                    val p = Path().apply {
                        moveTo(29f, 48f); lineTo(25f, 22f); lineTo(40f, 35f)
                        lineTo(50f, 13f); lineTo(60f, 35f); lineTo(75f, 22f)
                        lineTo(71f, 48f); close()
                    }
                    piece(p)
                    listOf(25f, 50f, 75f).forEachIndexed { index, x ->
                        drawCircle(accent, 5f, Offset(x, if (index == 1) 12f else 20f))
                    }
                    line(33f, 42f, 67f, 42f)
                }
                "king" -> {
                    val p = Path().apply {
                        moveTo(31f, 48f); lineTo(29f, 29f); lineTo(42f, 36f)
                        lineTo(50f, 20f); lineTo(58f, 36f); lineTo(71f, 29f)
                        lineTo(69f, 48f); close()
                    }
                    piece(p)
                    drawRect(accent, Offset(47f, 3f), Size(6f, 24f))
                    drawRect(accent, Offset(39f, 10f), Size(22f, 6f))
                    line(36f, 43f, 64f, 43f)
                }
            }
        }
    }
}
