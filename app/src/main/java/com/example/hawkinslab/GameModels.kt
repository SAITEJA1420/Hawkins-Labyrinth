package com.example.hawkinslab

class GameModels {
    data class Cell(
        val row: Int,
        val col: Int,
        val number: Int,
        val isUpsideDown: Boolean,
        val isExit: Boolean,
        var isPlayerHere: Boolean,
        var isRevealed: Boolean
    )
}