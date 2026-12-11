package com.chessmasters.app

import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.Square
import com.github.bhlangonijr.chesslib.move.Move

/**
 * Thin application adapter around Chesslib. All move legality and special rules
 * are delegated to the rules library; UI code must never move pieces directly.
 */
class ChessRules {
    private var board = Board()

    fun fen(): String = board.fen

    fun pieceAt(square: String): String {
        val piece = board.getPiece(Square.valueOf(square.uppercase()))
        return when (piece) {
            Piece.WHITE_KING -> "♔"
            Piece.WHITE_QUEEN -> "♕"
            Piece.WHITE_ROOK -> "♖"
            Piece.WHITE_BISHOP -> "♗"
            Piece.WHITE_KNIGHT -> "♘"
            Piece.WHITE_PAWN -> "♙"
            Piece.BLACK_KING -> "♚"
            Piece.BLACK_QUEEN -> "♛"
            Piece.BLACK_ROOK -> "♜"
            Piece.BLACK_BISHOP -> "♝"
            Piece.BLACK_KNIGHT -> "♞"
            Piece.BLACK_PAWN -> "♟"
            else -> ""
        }
    }

    fun legalMovesFrom(square: String): List<String> {
        val from = Square.valueOf(square.uppercase())
        return board.legalMoves()
            .filter { it.from == from }
            .map { it.to.name.lowercase() }
    }

    fun legalMoves(): List<String> = board.legalMoves().map { it.toString() }


    /** Standard algebraic notation for a legal UCI move, calculated from the current position. */
    fun sanFor(uci: String): String {
        val move = board.legalMoves().firstOrNull { it.toString().equals(uci, ignoreCase = true) }
            ?: return uci
        val from = move.from
        val to = move.to
        val moving = board.getPiece(from)
        val target = board.getPiece(to)
        val isPawn = moving == Piece.WHITE_PAWN || moving == Piece.BLACK_PAWN
        val capture = target != Piece.NONE || (isPawn && from.file != to.file)
        val letter = when (moving) {
            Piece.WHITE_KNIGHT, Piece.BLACK_KNIGHT -> "N"
            Piece.WHITE_BISHOP, Piece.BLACK_BISHOP -> "B"
            Piece.WHITE_ROOK, Piece.BLACK_ROOK -> "R"
            Piece.WHITE_QUEEN, Piece.BLACK_QUEEN -> "Q"
            Piece.WHITE_KING, Piece.BLACK_KING -> "K"
            else -> ""
        }
        val prefix = if (isPawn) {
            if (capture) from.file.toString().lowercase() else ""
        } else {
            val rivals = board.legalMoves().filter { candidate ->
                candidate.to == to && candidate.from != from &&
                    board.getPiece(candidate.from).pieceType == moving.pieceType
            }
            if (rivals.isEmpty()) letter else {
                val sameFile = rivals.any { it.from.file == from.file }
                val sameRank = rivals.any { it.from.rank == from.rank }
                letter + when {
                    !sameFile -> from.file.toString().lowercase()
                    !sameRank -> from.rank.toString()
                    else -> from.file.toString().lowercase() + from.rank.toString()
                }
            }
        }
        val castle = when {
            isPawn -> ""
            moving == Piece.WHITE_KING || moving == Piece.BLACK_KING ->
                if (from.file.toString().equals("E", true) && to.file.toString().equals("G", true)) "O-O"
                else if (from.file.toString().equals("E", true) && to.file.toString().equals("C", true)) "O-O-O"
                else ""
            else -> ""
        }
        val promotion = uci.getOrNull(4)?.uppercaseChar()?.let { "=$it" }.orEmpty()
        val san = if (castle.isNotEmpty()) castle else prefix + (if (capture) "x" else "") + to.name.lowercase() + promotion
        val after = Board().apply { loadFromFen(board.fen) }
        after.doMove(move)
        return san + when {
            after.isMated -> "#"
            after.isKingAttacked -> "+"
            else -> ""
        }
    }

    fun playUci(uci: String): Boolean {
        val move = board.legalMoves().firstOrNull { it.toString().equals(uci, ignoreCase = true) }
            ?: return false
        return board.doMove(move)
    }

    fun undo(): Boolean {
        if (board.backup.isEmpty()) return false
        board.undoMove()
        return true
    }

    fun loadFen(fen: String) { board.loadFromFen(fen) }

    fun reset() {
        board = Board()
    }

    fun moveCount(): Int = board.backup.size

    fun isCheck(): Boolean = board.isKingAttacked
    fun isCheckmate(): Boolean = board.isMated
    fun isStalemate(): Boolean = board.isStaleMate
    fun isDraw(): Boolean = board.isDraw
    fun sideToMove(): String = board.sideToMove.name
    fun isGameOver(): Boolean = isCheckmate() || isStalemate() || isDraw()
}
