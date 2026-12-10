package com.chessmasters.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF10151D)
private val Panel = Color(0xFF1B2430)
private val Gold = Color(0xFFD9AE62)
private val LightSquare = Color(0xFFE8DCC7)
private val DarkSquare = Color(0xFF77917D)
private val initial = listOf(
    "♜","♞","♝","♛","♚","♝","♞","♜",
    "♟","♟","♟","♟","♟","♟","♟","♟",
    "","","","","","","","",
    "","","","","","","","",
    "","","","","","","","",
    "","","","","","","","",
    "♙","♙","♙","♙","♙","♙","♙","♙",
    "♖","♘","♗","♕","♔","♗","♘","♖"
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ChessMastersApp() }
    }
}

@Composable
fun ChessMastersApp() {
    var mode by remember { mutableStateOf("Offline") }
    var selected by remember { mutableIntStateOf(-1) }
    var board by remember { mutableStateOf(initial) }
    var message by remember { mutableStateOf("Your chess journey starts here.") }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Night, surface = Panel, primary = Gold,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Column(
            Modifier.fillMaxSize().background(Night).padding(horizontal = 18.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("CHESS", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                    Text("MASTERS", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                }
                Surface(color = Panel, shape = RoundedCornerShape(50), border = androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha=.5f))) {
                    Text("BETA", Modifier.padding(horizontal=13.dp, vertical=7.dp), color=Gold, fontSize=11.sp, fontWeight=FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(24.dp))
            Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).padding(5.dp)) {
                listOf("Online", "Offline").forEach { item ->
                    val active = mode == item
                    Box(Modifier.weight(1f).background(if(active) Gold else Color.Transparent, RoundedCornerShape(10.dp))
                        .clickable { mode = item }.padding(vertical=12.dp), contentAlignment=Alignment.Center) {
                        Text(item, color=if(active) Night else Color.LightGray, fontWeight=FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment=Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(if(mode=="Offline") "LOCAL PLAY" else "ONLINE ARENA", color=Gold, fontSize=11.sp, fontWeight=FontWeight.Bold, letterSpacing=2.sp)
                    Text(if(mode=="Offline") "Play at your pace" else "Coming in a later build", color=Color.White, fontSize=19.sp, fontWeight=FontWeight.SemiBold)
                }
                Text("10:00", color=Color.White, fontSize=20.sp, fontWeight=FontWeight.Bold)
            }
            Spacer(Modifier.height(14.dp))
            Column(Modifier.fillMaxWidth().aspectRatio(1f).border(2.dp, Color(0xFF3C4A46))) {
                for (row in 0..7) {
                    Row(Modifier.weight(1f)) {
                        for (col in 0..7) {
                            val index = row*8+col
                            Box(Modifier.weight(1f).fillMaxHeight()
                                .background(if((row+col)%2==0) LightSquare else DarkSquare)
                                .then(if(selected==index) Modifier.border(3.dp, Gold) else Modifier)
                                .clickable {
                                    if(selected<0 && board[index].isNotEmpty()) selected=index
                                    else if(selected>=0) {
                                        val copy=board.toMutableList()
                                        copy[index]=copy[selected]
                                        copy[selected]=""
                                        board=copy
                                        selected=-1
                                        message="Board preview only — full legal-move validation is being added."
                                    }
                                }, contentAlignment=Alignment.Center) {
                                Text(board[index], fontSize=if(board[index].isEmpty()) 8.sp else 31.sp, color=if(index<16) Color(0xFF20252B) else Color(0xFFFFF8E9))
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(message, color=Color(0xFFB8C1CC), fontSize=12.sp)
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                ActionTile("PLAY VS BOT", "Offline engine", Modifier.weight(1f))
                ActionTile("PASS & PLAY", "Two players", Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                ActionTile("COACH", "Move explanations", Modifier.weight(1f))
                ActionTile("ANALYSIS", "Review games", Modifier.weight(1f))
            }
            Spacer(Modifier.weight(1f))
            Text("CHESS.MASTERS  •  BUILD 0.1.0", color=Color(0xFF687482), fontSize=10.sp, letterSpacing=1.5.sp)
        }
    }
}

@Composable
private fun ActionTile(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Surface(modifier=modifier, color=Panel, shape=RoundedCornerShape(14.dp), border=androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF303D4C))) {
        Column(Modifier.padding(13.dp)) {
            Text(title, color=Gold, fontSize=11.sp, fontWeight=FontWeight.Bold, letterSpacing=1.sp)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, color=Color(0xFFB8C1CC), fontSize=11.sp)
        }
    }
}
