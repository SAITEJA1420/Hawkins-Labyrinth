package com.example.hawkinslab

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun GameScreen(viewModel: GameViewModel) {
    val cells = remember { mutableStateListOf<GameModels.Cell>() }
    var diceNumb by remember { mutableIntStateOf(0) }
    var winner by remember { mutableStateOf("") }
    var isGameOver by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel.playerFirstMove) {
        // Launched effect to increase vecna hp by 1 for every second.
        if(viewModel.playerFirstMove){
            while(!isGameOver){
                viewModel.vecnaHp += 1
                delay(1000)
            }
        }
    }
    fun generateGrid(cells: MutableList<GameModels.Cell>) {
        cells.clear()
        val exitIndex = (1 until 25).filter{ it != 20}.random()
        for (i in 0 until 25) {
            cells.add(
                GameModels.Cell(
                    row = i / 5,
                    col = i % 5,
                    number = (1..10).random(),
                    isUpsideDown = Random.nextBoolean(),
                    isExit = (i == exitIndex),
                    isPlayerHere = (i == 20),
                    isRevealed = (i == 20)
                )
            )

        }
    }
    if (cells.isEmpty()) {
        generateGrid(cells)
        cells[20] = cells[20].copy(isUpsideDown = false)
    }
    val playerCell = cells.find { it.isPlayerHere }
    val playerRow = playerCell?.row ?: 4
    val playerCol = playerCell?.col ?:0
    val upNumb = if (playerRow > 0) cells[(playerRow - 1) * 5 + playerCol].number else null
    val downNumb = if (playerRow < 4) cells[(playerRow + 1) * 5 + playerCol].number else null
    val leftNumb = if (playerCol > 0) cells[playerRow * 5 + (playerCol - 1)].number else null
    val rightNumb = if (playerCol < 4) cells[playerRow * 5 + (playerCol + 1)].number else null

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Column(modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(20.dp))
            Row(modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween, // <-- Adds automatic space between elements
                verticalAlignment = Alignment.CenterVertically){
                Text("Vecna HP:${viewModel.vecnaHp}",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace)
                Text("Your HP:${viewModel.playerHp}",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace)
            }
            Column(
                modifier = Modifier.padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                for (row in 0 until 5) {
                    Row(modifier = Modifier.background(Color(0xFF26B2F5))) {
                        for (col in 0 until 5) {
                            val cell = cells[row * 5 + col]
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .padding(2.dp)
                                    .background(
                                        if (cell.isExit && cell.isRevealed) Color.Red
                                        else if (cell.isUpsideDown && cell.isRevealed) Color(
                                            0xFFFF8B8B
                                        )
                                        else if (cell.isRevealed) Color(0xFF7DE514)
                                        else Color.Black
                                    )
                                    .clickable {
                                        if ((playerCol - col == 1 && playerRow == row) || (playerCol - col == -1 && playerRow == row) || (playerRow - row == 1 && playerCol == col) || (playerRow - row == -1 && playerCol == col))
                                        {
                                            val targetNumber = cells[row * 5 + col].number // the cell being clicked
                                            if(diceNumb >= targetNumber){
                                                // 1. remove player from OLD cell
                                                val oldPlayerIndex = playerRow * 5 + playerCol
                                                cells[oldPlayerIndex] = cells[oldPlayerIndex].copy(isPlayerHere = false)

                                                // 2. place player on NEW cell
                                                val newPlayerIndex = row * 5 + col
                                                cells[newPlayerIndex] = cells[newPlayerIndex].copy(
                                                    isPlayerHere = true,
                                                    isRevealed = true)
                                                if(cells[newPlayerIndex].isUpsideDown){
                                                    viewModel.playerHp -= 10
                                                }
                                                if(viewModel.vecnaHp > viewModel.playerHp || viewModel.playerHp <= 0 || cells[newPlayerIndex].isExit){
                                                    winner = viewModel.winner()
                                                    isGameOver = true
                                                }
                                                diceNumb = (1..10).random()
                                                viewModel.playerFirstMove = true
                                            }

                                        }
                                    }
                            ) {
                                if(cell.isPlayerHere){
                                    Image(
                                        painter = painterResource(id = R.drawable.logo),
                                        contentDescription = "spider",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.45f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.Black)
                ) {
                    if(playerCell?.isUpsideDown == true){
                        Image(
                            painter = painterResource(id = R.drawable.upsidedown),
                            contentDescription = "spider",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    else if(playerCell?.isUpsideDown == false){
                        Image(
                            painter = painterResource(id = R.drawable.normal_world),
                            contentDescription = "spider",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Column(
                        modifier = Modifier.fillMaxSize().padding(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (upNumb != null) "$upNumb" else " ",
                            color = if(playerCell?.isUpsideDown == true) Color(0xFFD50000) else Color(0xFF00E5FF),
                            fontSize = 35.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (leftNumb != null) "$leftNumb" else " ",
                                color = if(playerCell?.isUpsideDown == true) Color(0xFFD50000) else Color(0xFF00E5FF),
                                fontSize = 35.sp,
                            )
                            Text(
                                text = if (rightNumb != null) "$rightNumb" else " ",
                                color = if(playerCell?.isUpsideDown == true) Color(0xFFD50000) else Color(0xFF00E5FF),
                                fontSize = 35.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (downNumb != null) "$downNumb" else " ",
                            color = if(playerCell?.isUpsideDown == true) Color(0xFFD50000) else Color(0xFF00E5FF),
                            fontSize = 35.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Row(modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .wrapContentSize()
                        .background(color = Color.Black, RoundedCornerShape(10.dp))
                        .clickable {
                            diceNumb = (1..10).random()
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        "Roll Dice",
                        color = Color(0xFF26B2F5),
                        fontSize = 29.sp,
                        textAlign = TextAlign.Center,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(Color.Black, RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center

                ){
                    Text(text = if (diceNumb > 0) "$diceNumb" else (" "),
                        color = Color(0xFF26B2F5),
                        fontSize = 50.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        if(isGameOver){
            Box(modifier = Modifier.fillMaxSize().background(Color(0xF2000000)),
            contentAlignment = Alignment.Center){
                Column(horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Vecna HP = ${viewModel.vecnaHp}",
                        style = TextStyle(
                            color = Color(0xFFD9534F),
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "Your HP = ${viewModel.playerHp}",
                        style = TextStyle(
                            color = Color(0xFFD9534F),
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "${winner}",
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    )
                    Spacer(modifier = Modifier.height(56.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(54.dp)
                            .background(Color.White, RoundedCornerShape(4.dp))
                            .clickable{
                                cells.clear()
                                generateGrid(cells)
                                cells[20] = cells[20].copy(isUpsideDown = false)
                                viewModel.playerHp = 150
                                viewModel.vecnaHp = 5
                                viewModel.playerFirstMove = false
                                diceNumb = 0
                                isGameOver = false
                                winner = ""
                            },
                        contentAlignment = Alignment.Center
                    ){
                        Text(
                            text = "PLAY AGAIN",
                            style = TextStyle(
                                color = Color.Black,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                    }
                }
            }
        }
    }
}