package com.example.hawkinslab

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class GameViewModel: ViewModel() {
    var playerHp by mutableIntStateOf(150)
    var vecnaHp by mutableIntStateOf(5)
    var playerFirstMove by mutableStateOf(false)
    fun winner(): String {
        return if (playerHp > vecnaHp) "You killed Vecna!!"
        else if (playerHp < vecnaHp) "Vecna killed You!!"
        else "Tied.Battle Again!!"
    }
}