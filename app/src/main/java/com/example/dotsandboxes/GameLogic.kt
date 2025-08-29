package com.example.dotsandboxes

class GameLogic {
    init {
        System.loadLibrary("game_logic") // must match CMakeLists lib name
    }

    external fun initGame(size: Int)
    external fun getCurrentPlayer(): Int
    external fun drawLine(row: Int, col: Int, horizontal: Boolean): Int
    external fun getBoxOwner(row: Int, col: Int): Int
    external fun getHorizontalLine(row: Int, col: Int): Boolean
    external fun getVerticalLine(row: Int, col: Int): Boolean
    external fun isGameOver(): Boolean
    external fun getScores(): IntArray
    external fun findBestMove(): IntArray
}
