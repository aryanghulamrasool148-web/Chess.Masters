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
