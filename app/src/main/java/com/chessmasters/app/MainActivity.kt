package com.chessmasters.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF211F1E)
private val Panel = Color(0xFF302E2C)
private val Panel2 = Color(0xFF3A3835)
private val Green = Color(0xFF83C64D)
private val GreenDark = Color(0xFF568F36)
private val Cream = Color(0xFFF3F0E9)
private val Muted = Color(0xFFB9B6B0)
private val LightSquare = Color(0xFFE9DDC7)
private val DarkSquare = Color(0xFF718477)

internal data class Bot(val name: String, val rating: Int, val intro: String, val mark: String, val style: String)
private data class BotGroup(val title: String, val bots: List<Bot>)

private val groups = listOf(
    BotGroup("New to Chess", listOf(
        Bot("Zach",100,"Hi, I'm Zach! Let's play!","🙂","Friendly beginner"),
        Bot("Mia",150,"Let's learn one move at a time.","👩🏻","Patient learner"),
        Bot("Oliver",200,"I might surprise you!","🧑🏻","Curious beginner"),
        Bot("Nora",250,"Ready for a relaxed game?","👩🏽","Calm beginner"),
        Bot("Mittens",1,"Meow. You brought a queen? Adorable.","🐱","Playful cat • deliberately tricky")
    )),
    BotGroup("Beginner", listOf(
        Bot("Theo",350,"I am still learning the basics.","🧔🏻","Learning"),
        Bot("Ava",450,"Let's see what you have!","👩🏼","Steady"),
        Bot("Rex",500,"No blunders. Probably.","🧔🏽","Cheerful"),
        Bot("Luna",550,"Think before you move.","👩🏾","Thoughtful")
    )),
    BotGroup("Intermediate", listOf(
        Bot("Kai",800,"I like active positions.","🧑🏻","Tactical"),
        Bot("Sofia",1000,"Let's build a plan.","👩🏻","Positional"),
        Bot("Dante",1200,"I see a few ideas here.","🧔🏾","Attacking"),
        Bot("Iris",1400,"Patience wins games.","👩🏽","Defensive")
    )),
    BotGroup("Master", listOf(
        Bot("Viktor",1700,"Every square has a purpose.","🧔🏻","Strategic"),
        Bot("Elena",1900,"Let's test your calculation.","👩🏻","Tactical"),
        Bot("Arjun",2000,"I prefer precise chess.","🧑🏽","Technical")
    )),
    BotGroup("Adaptive", listOf(
        Bot("Mirror",900,"I'll adjust to your level.","🪞","Adaptive"),
        Bot("Coach Nova",1200,"I'll challenge and teach you.","🎓","Teaching"),
        Bot("Wildcard",1500,"Can you read my style?","🎭","Mixed")
    )),
    BotGroup("Athletes", listOf(
        Bot("The Sprinter",900,"Fast decisions. Let's go!","🏃","Fast and tactical"),
        Bot("The Captain",1400,"Discipline wins matches.","🏅","Solid"),
        Bot("The Champion",1800,"Play your best game.","🏆","Competitive")
    )),
    BotGroup("Musicians", listOf(
        Bot("Rhythm",700,"Let's find the right tempo.","🎸","Creative"),
        Bot("Maestro",1300,"A beautiful combination awaits.","🎼","Positional"),
        Bot("Encore",1600,"One more game?","🎹","Tactical")
    )),
    BotGroup("Creators", listOf(
        Bot("The Streamer",1100,"Welcome to the board!","🎥","Entertaining"),
        Bot("The Analyst",1500,"Let's review every detail.","📊","Analytical"),
        Bot("The Storyteller",1000,"Every game tells a story.","✍️","Explanatory")
    )),
    BotGroup("Personalities", listOf(
        Bot("The Professor",1600,"Show me your candidate moves.","🧑‍🏫","Educational"),
        Bot("The Trickster",1300,"Watch out for tactics.","🃏","Tricky"),
        Bot("The Wall",1750,"You will have to break through.","🛡️","Defensive"),
        Bot("The Storm",1850,"I play for the initiative.","🌩️","Aggressive")
    )),
    BotGroup("Visualization", listOf(
        Bot("Blindfold",1200,"Picture the board in your mind.","👁️","Visualization"),
        Bot("Pattern Pro",1500,"Recognize the pattern.","🧩","Pattern training")
    )),
    BotGroup("Top Players", listOf(
        Bot("The World Champion",2800,"A calm, precise challenge.","♛","Champion-inspired"),
        Bot("The Speed Specialist",2700,"No time to waste!","⚡","Speed-chess-inspired"),
        Bot("The Stream Coach",2200,"I'll explain the ideas after the game.","🎙️","Creator-inspired")
    )),
    BotGroup("Engine", listOf(
        Bot("Stockfish Engine",3000,"Engine analysis mode selected.","♟","Configurable engine strength")
    ))
)

private val lessonNames = listOf(
    "Learn the value of the chess pieces",
    "How each piece moves",
    "Control the centre",
    "Check, checkmate and stalemate",
    "Win material with forks",
    "Pin and skewer tactics",
    "Basic checkmates"
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ChessMastersApp(intent?.data?.takeIf { it.scheme == "chessmasters" && it.host == "invite" }?.lastPathSegment) }
    }
}

@Composable
fun ChessMastersApp(initialInviteCode: String? = null) {
    var page by remember { mutableStateOf(if (initialInviteCode.isNullOrBlank()) "Home" else "Online") }
    var selectedBot by remember { mutableStateOf(groups.first().bots.first()) }
    var selectedMode by remember { mutableStateOf("Offline") }
    var chosenLesson by remember { mutableStateOf(lessonNames.first()) }
    var localTwoPlayer by remember { mutableStateOf(false) }
    var engineStrength by remember { mutableIntStateOf(selectedBot.rating.coerceIn(100, 3500)) }
    var onlineSession by remember { mutableStateOf<ChessSession?>(null) }
    var onlineGame by remember { mutableStateOf<RemoteChessGame?>(null) }
    BackHandler(page != "Home") { page = "Home" }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Ink, surface = Panel, primary = Green,
        onBackground = Cream, onSurface = Cream
    )) {
        Column(Modifier.fillMaxSize().background(Ink)) {
            when (page) {
                "Bots" -> BotsScreen(selectedBot, engineStrength, onStrength = { engineStrength = it }, onSelect = { selectedBot = it; engineStrength = it.rating.coerceIn(100, 3500) }, onPlay = { localTwoPlayer = false; page = "Game" }, onBack = { page = "Home" })
                "Learn" -> LearnScreen(chosenLesson, onLesson = { chosenLesson = it }, onBack = { page = "Home" })
                "Game" -> GameScreen(selectedBot, localTwoPlayer, engineStrength, onBack = { page = "Home" })
                "Online" -> OnlineLobbyScreen(initialInviteCode = initialInviteCode, onBack = { page = "Home" }, onGame = { g, s -> onlineGame = g; onlineSession = s; page = "OnlineGame" })
                "OnlineGame" -> { val g = onlineGame; val s = onlineSession; if (g != null && s != null) OnlineGameScreen(g, s, onBack = { page = "Online" }) else OnlineLobbyScreen(onBack = { page = "Home" }, onGame = { ng, ns -> onlineGame = ng; onlineSession = ns; page = "OnlineGame" }) }
                "Puzzles" -> SimpleSection("Puzzles", "Sharpen your tactics", listOf("Daily puzzle", "Forks", "Pins", "Checkmate in one"))
                "Watch" -> SimpleSection("Watch", "Chess study and game review", listOf("Featured games", "Opening ideas", "Endgame technique"))
                "More" -> MoreScreen(onCoach = { page = "Coach" }, onInfo = { page = "Info Bot" }, onChessCom = { page = "Chess.com" }, onBack = { page = "Home" })
                "Chess.com" -> ChessComScreen(onBack = { page = "More" })
                "Coach" -> CoachScreen(onBack = { page = "Home" })
                "Info Bot" -> InfoBotScreen(onBack = { page = "Home" })
                else -> HomeScreen(Modifier.weight(1f), selectedMode, onMode = { if (it == "Online") { selectedMode = it; page = "Online" } else selectedMode = it }, onBots = { page = "Bots" }, onLearn = { page = "Learn" }, onPlay = { localTwoPlayer = false; page = "Game" }, onLocal = { localTwoPlayer = true; page = "Game" })
            }
            if (page != "Game" && page != "Bots" && page != "OnlineGame") BottomNavigation(page, onNavigate = { page = it })
        }
    }
}

@Composable
private fun Header(title: String, subtitle: String? = null, back: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(horizontal=20.dp, vertical=16.dp), verticalAlignment=Alignment.CenterVertically) {
        if (back != null) Text("‹", Modifier.clickable { back() }.padding(end=14.dp), color=Cream, fontSize=34.sp)
        Column(Modifier.weight(1f)) {
            Text(title, color=Cream, fontSize=23.sp, fontWeight=FontWeight.ExtraBold)
            if (subtitle != null) Text(subtitle, color=Muted, fontSize=12.sp)
        }
        Text("♟", color=Green, fontSize=25.sp)
    }
}

@Composable
private fun HomeScreen(modifier: Modifier = Modifier, mode: String, onMode: (String)->Unit, onBots: ()->Unit, onLearn: ()->Unit, onPlay: ()->Unit, onLocal: ()->Unit) {
    LazyColumn(modifier, contentPadding=PaddingValues(bottom=18.dp)) {
        item {
            Header("Chess.Masters", "THINK • PLAY • IMPROVE")
            Row(Modifier.padding(horizontal=18.dp).fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).padding(5.dp)) {
                listOf("Online","Offline").forEach { label ->
                    Box(Modifier.weight(1f).background(if(mode==label) Green else Color.Transparent, RoundedCornerShape(10.dp))
                        .clickable { onMode(label) }.padding(12.dp), contentAlignment=Alignment.Center) {
                        Text(label, color=if(mode==label) Ink else Cream, fontWeight=FontWeight.Bold)
                    }
                }
            }
        }
        item {
            Spacer(Modifier.height(18.dp))
            Text(if(mode=="Offline") "PLAY OFFLINE" else "ONLINE ARENA", Modifier.padding(horizontal=20.dp), color=Green, fontSize=12.sp, fontWeight=FontWeight.Bold)
            Text(if(mode=="Offline") "Your next great game starts here." else "Challenge friends and climb the leaderboard.", Modifier.padding(horizontal=20.dp, vertical=5.dp), color=Cream, fontSize=20.sp, fontWeight=FontWeight.Bold)
        }
        item {
            Surface(Modifier.padding(18.dp).fillMaxWidth(), color=Panel, shape=RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("RECOMMENDED MATCH", color=Green, fontSize=11.sp, fontWeight=FontWeight.Bold)
                            Text(if(mode=="Offline") "Play against a bot" else "Online multiplayer", color=Cream, fontSize=19.sp, fontWeight=FontWeight.Bold)
                            Text(if(mode=="Offline") "Choose a personality and difficulty." else "Friends, private rooms and live ratings are planned.", color=Muted, fontSize=12.sp)
                        }
                        Text(if(mode=="Offline") "🤖" else "🌐", fontSize=35.sp)
                    }
                    Spacer(Modifier.height(14.dp))
                    BigGreenButton(if(mode=="Offline") "Choose a Bot" else "Online play — coming soon", onClick=onBots, enabled=mode=="Offline")
                }
            }
        }
        item {
            Text("Ratings", Modifier.padding(start=20.dp, bottom=10.dp), color=Cream, fontSize=18.sp, fontWeight=FontWeight.Bold)
            Row(Modifier.fillMaxWidth().padding(horizontal=14.dp), horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                listOf("⚡" to "Blitz", "🚀" to "Bullet", "⏱" to "Rapid").forEach { (icon,label) ->
                    Surface(Modifier.weight(1f), color=Panel, shape=RoundedCornerShape(12.dp)) {
                        Column(Modifier.padding(vertical=15.dp), horizontalAlignment=Alignment.CenterHorizontally) {
                            Text(icon, fontSize=24.sp); Text("—", color=Cream, fontWeight=FontWeight.Bold); Text(label, color=Muted, fontSize=12.sp)
                        }
                    }
                }
            }
        }
        item {
            Spacer(Modifier.height(20.dp))
            Text("Improve your game", Modifier.padding(horizontal=20.dp), color=Cream, fontSize=18.sp, fontWeight=FontWeight.Bold)
            Surface(Modifier.padding(18.dp).fillMaxWidth().clickable { onLearn() }, color=Panel, shape=RoundedCornerShape(16.dp)) {
                Row(Modifier.padding(16.dp), verticalAlignment=Alignment.CenterVertically) {
                    Text("🎓", fontSize=30.sp); Column(Modifier.weight(1f).padding(start=12.dp)) {
                        Text("Learn chess", color=Cream, fontWeight=FontWeight.Bold); Text("Lessons, tactics and piece values", color=Muted, fontSize=12.sp)
                    }; Text("›", color=Green, fontSize=28.sp)
                }
            }
        }
        item { Surface(Modifier.padding(horizontal=18.dp, vertical=8.dp).fillMaxWidth().clickable { onLocal() }, color=Panel, shape=RoundedCornerShape(16.dp)) { Column(Modifier.padding(16.dp)) { Text("OFFLINE FRIENDS • 1 PHONE", color=Green, fontWeight=FontWeight.Bold); Text("Play 1v1 locally. Pass the phone after every move.", color=Cream, fontSize=13.sp); Spacer(Modifier.height(10.dp)); BigGreenButton("Start pass-and-play", onClick=onLocal) } } }
        item { Text("Friends  •  Game history  •  Coach  •  Analysis", Modifier.padding(horizontal=20.dp), color=Muted, fontSize=12.sp) }
    }
}

@Composable
private fun BotsScreen(selected: Bot, strength: Int, onStrength: (Int)->Unit, onSelect: (Bot)->Unit, onPlay: ()->Unit, onBack: ()->Unit) {
    val context = LocalContext.current
    val voiceSession = remember { ChessOnline.savedSession(context) }
    LaunchedEffect(selected.name) {
        ChessVoice.speak(context, "Hi, I'm ${selected.name}! ${selected.intro}", ChessVoice.voiceFor(selected), voiceSession)
    }
    Column(Modifier.fillMaxSize().background(Ink)) {
        Header("🤖  Bots", "Choose your opponent", onBack)
        Row(Modifier.padding(horizontal=18.dp, vertical=4.dp), verticalAlignment=Alignment.CenterVertically) {
            Box(Modifier.size(54.dp).background(Color(0xFF536D49), RoundedCornerShape(27.dp)), contentAlignment=Alignment.Center) { Text(selected.name.take(1), color=Color.White, fontSize=26.sp, fontWeight=FontWeight.Bold) }
            Surface(Modifier.weight(1f).padding(start=10.dp), color=Color.White, shape=RoundedCornerShape(16.dp)) {
                Text("Hi, I'm ${selected.name}! ${selected.intro}", Modifier.padding(15.dp), color=Ink, fontSize=14.sp, fontWeight=FontWeight.Medium)
            }
        }
        Row(Modifier.padding(horizontal=20.dp, vertical=12.dp), verticalAlignment=Alignment.CenterVertically) {
            Text(selected.name, color=Cream, fontSize=23.sp, fontWeight=FontWeight.ExtraBold)
            Text("  ${selected.rating}", color=Muted, fontSize=16.sp)
            Spacer(Modifier.width(8.dp))
            Text(selected.style, color=Green, fontSize=11.sp, maxLines=1, overflow=TextOverflow.Ellipsis)
        }
        Column(Modifier.fillMaxWidth().padding(horizontal=20.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Text("ENGINE STRENGTH", color=Green, fontSize=11.sp, fontWeight=FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text("$"+"strength Elo", color=Cream, fontWeight=FontWeight.Bold)
            }
            Slider(value=strength.toFloat(), onValueChange={ onStrength(it.toInt()) }, valueRange=100f..3500f, steps=33)
            Text("100 Beginner  •  1400 Club  •  2200 Master  •  3500 Maximum", color=Muted, fontSize=10.sp)
        }
        LazyColumn(Modifier.weight(1f), contentPadding=PaddingValues(start=18.dp, end=18.dp, bottom=12.dp)) {
            groups.forEach { group ->
                item(key="heading_${group.title}") {
                    Text("${group.title}  ${group.bots.size}", Modifier.padding(top=12.dp, bottom=9.dp), color=Muted, fontSize=14.sp, fontWeight=FontWeight.Bold)
                }
                items(group.bots.chunked(3), key={ row -> row.first().name }) { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                        row.forEach { bot ->
                            val active = bot.name == selected.name
                            Surface(Modifier.weight(1f).clickable { onSelect(bot) }.border(if(active) 2.dp else 0.dp, if(active) Green else Color.Transparent, RoundedCornerShape(8.dp)),
                                color=if(active) Color(0xFF414B39) else Panel, shape=RoundedCornerShape(8.dp)) {
                                Column(Modifier.padding(vertical=12.dp, horizontal=4.dp), horizontalAlignment=Alignment.CenterHorizontally) {
                                    Box(Modifier.size(42.dp).background(Color(0xFF536D49), RoundedCornerShape(21.dp)), contentAlignment=Alignment.Center) { Text(bot.name.take(1), color=Color.White, fontSize=20.sp, fontWeight=FontWeight.Bold) }
                                    Text(bot.name, color=Cream, fontSize=10.sp, fontWeight=FontWeight.Bold, maxLines=1, overflow=TextOverflow.Ellipsis)
                                    Text(bot.rating.toString(), color=Muted, fontSize=10.sp)
                                }
                            }
                        }
                        repeat(3-row.size) { Spacer(Modifier.weight(1f)) }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
        Surface(color=Panel, shape=RoundedCornerShape(topStart=18.dp, topEnd=18.dp)) {
            Column(Modifier.padding(horizontal=18.dp, vertical=12.dp)) {
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Text("◷  Options", Modifier.weight(1f), color=Cream, fontWeight=FontWeight.Bold)
                    Text("♔     ?     ♚", color=Green, fontSize=23.sp)
                }
                Spacer(Modifier.height(10.dp))
                BigGreenButton("Play  •  ${selected.name}", onPlay)
            }
        }
    }
}

@Composable
private fun LearnScreen(current:String,onLesson:(String)->Unit,onBack:()->Unit){
 var opened by remember { mutableStateOf(false) }
 Column(Modifier.fillMaxSize().background(Ink)){
  Header("Learn","Chess lessons",onBack)
  LazyColumn(Modifier.weight(1f),contentPadding=PaddingValues(16.dp)){items(lessonNames){lesson->
   Surface(Modifier.fillMaxWidth().padding(vertical=4.dp).clickable{onLesson(lesson);opened=true},color=if(current==lesson)Color(0xFF34472D)else Panel,shape=RoundedCornerShape(12.dp)){Text(lesson,Modifier.padding(15.dp),color=Cream)}
  }}
  if(opened) Column(Modifier.padding(16.dp)){
   Text(current,color=Green,fontSize=18.sp,fontWeight=FontWeight.Bold)
   Text(when(current){
    "Learn the value of the chess pieces"->"Pawn = 1, knight = 3, bishop = 3, rook = 5, queen = 9. The king is priceless."
    "How each piece moves"->"Rooks move straight, bishops diagonally, queens in both directions, knights in an L, kings one square and pawns forward."
    "Control the centre"->"Fight for the four central squares: e4, d4, e5 and d5. Develop your pieces and castle."
    "Check, checkmate and stalemate"->"When checked, move the king, block the attack or capture the attacker. Checkmate has no escape; stalemate has no legal move but the king is not checked."
    "Win material with forks"->"A fork attacks two or more pieces at once. Knights are especially effective at forking a king and queen."
    else->"A pin restricts a piece because moving it exposes a more valuable piece or king. A skewer attacks the valuable target first."
   },color=Cream,fontSize=14.sp)
  }
  Column(Modifier.padding(16.dp)){BigGreenButton(if(opened)"Back to lesson list" else "Open selected lesson", onClick = { opened=!opened })}
 }
}

private fun destinations(pieces: List<String>, from: Int): List<Int> {
 val p=pieces[from]; if(p.isEmpty()) return emptyList()
 val white=p in listOf("♙","♖","♘","♗","♕","♔"); val r=from/8; val c=from%8
 val out=mutableListOf<Int>()
 fun add(rr:Int,cc:Int):Boolean {
  if(rr !in 0..7 || cc !in 0..7) return false
  val t=rr*8+cc; val q=pieces[t]; val qw=q in listOf("♙","♖","♘","♗","♕","♔")
  if(q.isEmpty()){out.add(t);return true}; if(qw!=white) out.add(t); return false
 }
 when(p) {
  "♙","♟" -> { val d=if(white)-1 else 1; val nr=r+d; val start=if(white)6 else 1
   if(nr in 0..7 && pieces[nr*8+c].isEmpty()){out.add(nr*8+c);if(r==start && pieces[(r+2*d)*8+c].isEmpty())out.add((r+2*d)*8+c)}
   for(dc in listOf(-1,1)) if(nr in 0..7 && c+dc in 0..7){val q=pieces[nr*8+c+dc];if(q.isNotEmpty() && (q in listOf("♙","♖","♘","♗","♕","♔"))!=white)out.add(nr*8+c+dc)}
  }
  "♘","♞" -> for((dr,dc) in listOf(-2 to -1,-2 to 1,-1 to -2,-1 to 2,1 to -2,1 to 2,2 to -1,2 to 1)) add(r+dr,c+dc)
  "♔","♚" -> for(dr in -1..1)for(dc in -1..1)if(dr!=0||dc!=0)add(r+dr,c+dc)
  else -> {val dirs=when(p){"♖","♜"->listOf(-1 to 0,1 to 0,0 to -1,0 to 1);"♗","♝"->listOf(-1 to -1,-1 to 1,1 to -1,1 to 1);else->listOf(-1 to 0,1 to 0,0 to -1,0 to 1,-1 to -1,-1 to 1,1 to -1,1 to 1)}
   for((dr,dc) in dirs){var rr=r+dr;var cc=c+dc;while(add(rr,cc)){rr+=dr;cc+=dc}}
  }
 }
 return out
}

@Composable
private fun GameScreen(bot: Bot, localTwoPlayer: Boolean, engineStrength: Int, onBack: ()->Unit) {
    val rules = remember { ChessRules() }
    val context = LocalContext.current
    val voiceSession = remember { ChessOnline.savedSession(context) }
    val engine = remember { StockfishEngine(context) }
    LaunchedEffect(Unit) { ChessSound.play(context, "game_start") }
    var revision by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<String?>(null) }
    var lastMove by remember { mutableStateOf<Pair<String, String>?>(null) }
    var promotionChoices by remember { mutableStateOf<List<String>>(emptyList()) }
    var message by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    var hintBusy by remember { mutableStateOf(false) }
    val moveHistory = remember { mutableStateListOf<String>() }
    val fen = rules.fen()
    val side = rules.sideToMove()
    val gameOver = rules.isGameOver()
    val targets = remember(selected, revision) {
        selected?.let { from -> rules.legalMoves().filter { it.startsWith(from) }.mapNotNull { it.substring(2,4) }.toSet() } ?: emptySet()
    }

    LaunchedEffect(revision, localTwoPlayer) {
        if (!localTwoPlayer && !gameOver && rules.sideToMove() == "BLACK") {
            message = "${bot.name} is thinking with Stockfish at $"+"engineStrength Elo…"
            val candidates = engine.candidateMoves(rules.fen(), engineStrength, 1000)
            val move = BotPersonality.choose(candidates, bot)
            if (move != null) {
                val san = rules.sanFor(move)
                val sound = ChessSound.classify(rules, move)
                if (rules.playUci(move)) {
                    ChessSound.playAfterMove(context, rules, sound)
                    moveHistory.add(san)
                    lastMove = move.substring(0,2) to move.substring(2,4)
                    revision++
                    val dialogue = BotPersonality.line(bot, move.uppercase())
                    message = dialogue
                    ChessVoice.speak(context, dialogue, ChessVoice.voiceFor(bot), voiceSession)
                }
            } else {
                message = "Stockfish could not start. Rebuild with the official engine package; no random move was substituted."
            }
        }
    }

    fun squareAt(index: Int): String {
        val file = "abcdefgh"[index % 8]
        val rank = 8 - index / 8
        return "$file$rank"
    }
    fun isWhitePiece(piece: String) = piece in listOf("♔","♕","♖","♗","♘","♙")

    Column(Modifier.fillMaxSize().background(Ink).padding(14.dp)) {
        Header(if (localTwoPlayer) "Offline 1v1" else "Game vs ${bot.name}",
            "Full legal chess rules • local game", onBack)
        Text(
            when {
                rules.isCheckmate() -> "CHECKMATE • ${if (side == "WHITE") "BLACK" else "WHITE"} WINS"
                rules.isStalemate() -> "DRAW • STALEMATE"
                rules.isDraw() -> "DRAW"
                rules.isCheck() -> "$side TO MOVE • CHECK"
                else -> "$side TO MOVE"
            },
            Modifier.align(Alignment.CenterHorizontally).padding(vertical = 8.dp),
            color = Green, fontWeight = FontWeight.Bold, fontSize = 13.sp
        )
        Column(Modifier.fillMaxWidth().aspectRatio(1f).border(2.dp, Color(0xFFB58A48), RoundedCornerShape(4.dp))) {
            for (row in 0..7) Row(Modifier.weight(1f)) {
                for (col in 0..7) {
                    val index = row * 8 + col
                    val square = squareAt(index)
                    val piece = rules.pieceAt(square)
                    Box(
                        Modifier.weight(1f).fillMaxHeight()
                            .background(if (lastMove?.first == square || lastMove?.second == square) Color(0xFFC5A66A) else if ((row + col) % 2 == 0) LightSquare else DarkSquare)
                            .clickable {
                                if (gameOver || promotionChoices.isNotEmpty() || (!localTwoPlayer && side == "BLACK")) return@clickable
                                val ownPiece = piece.isNotEmpty() && (isWhitePiece(piece) == (side == "WHITE"))
                                if (ownPiece) {
                                    selected = if (selected == square) null else square
                                    message = ""
                                } else if (selected != null) {
                                    val candidates = rules.legalMoves().filter { it.startsWith(selected!! + square) }
                                    if (candidates.size > 1 && candidates.any { it.length > 4 }) {
                                        promotionChoices = candidates
                                    } else if (candidates.isNotEmpty()) {
                                        val move = candidates.first()
                                        val san = rules.sanFor(move)
                                        val sound = ChessSound.classify(rules, move)
                                        if (rules.playUci(move)) {
                                            ChessSound.playAfterMove(context, rules, sound)
                                            moveHistory.add(san)
                                            lastMove = candidates.first().substring(0,2) to candidates.first().substring(2,4)
                                            revision++
                                            selected = null
                                            message = ""
                                        }
                                    } else {
                                        selected = null
                                        message = "That move is not legal."
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (piece.isNotEmpty()) ChessPieceView(piece)
                        if (selected == square) Box(Modifier.fillMaxSize().border(3.dp, Green))
                        if (square in targets) Box(Modifier.size(10.dp).background(Green, RoundedCornerShape(50)))
                        if (col == 0) Text((8-row).toString(), Modifier.align(Alignment.TopStart).padding(2.dp), color=if ((row + col) % 2 == 0) Ink else Cream, fontSize=9.sp)
                        if (row == 7) Text("abcdefgh"[col].toString(), Modifier.align(Alignment.BottomEnd).padding(2.dp), color=Ink, fontSize=9.sp)
                    }
                }
            }
        }
        if (promotionChoices.isNotEmpty()) {
            Text("Choose promotion", color=Green, modifier=Modifier.padding(top=8.dp))
            Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                promotionChoices.forEach { move ->
                    val label = when (move.last().lowercaseChar()) {
                        'q' -> "Queen"; 'r' -> "Rook"; 'b' -> "Bishop"; else -> "Knight"
                    }
                    TextButton(onClick = {
                        val san = rules.sanFor(move)
                        val sound = ChessSound.classify(rules, move)
                        if (rules.playUci(move)) { ChessSound.playAfterMove(context, rules, sound); moveHistory.add(san); lastMove = move.substring(0,2) to move.substring(2,4); revision++ }
                        promotionChoices = emptyList()
                        selected = null
                    }) { Text(label, color=Cream) }
                }
            }
        }
        Text(message.ifBlank { if (localTwoPlayer) "Pass the phone after each move." else "Offline Stockfish • $engineStrength Elo" },
            Modifier.padding(top=8.dp), color=Muted, fontSize=12.sp)
        Text("MOVE HISTORY", Modifier.padding(top=12.dp, bottom=5.dp), color=Green, fontSize=10.sp, fontWeight=FontWeight.Bold)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).background(Panel, RoundedCornerShape(10.dp)).padding(horizontal=10.dp, vertical=8.dp), horizontalArrangement=Arrangement.spacedBy(14.dp)) {
            if (moveHistory.isEmpty()) Text("Moves will appear here: 1. e4 e5", color=Muted, fontSize=12.sp)
            moveHistory.chunked(2).forEachIndexed { index, pair -> Text("${index + 1}. ${pair.joinToString(" ")}", color=Cream, fontSize=13.sp, fontWeight=FontWeight.SemiBold, maxLines=1) }
        }
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            BigGreenButton("Hint", onClick = {
                if (!hintBusy && !gameOver) scope.launch {
                    hintBusy = true
                    val suggestion = engine.bestMove(rules.fen(), engineStrength, 1200)
                    message = if (suggestion != null) "Stockfish hint: $suggestion — examine why it works." else "Stockfish engine is unavailable in this build."
                    hintBusy = false
                }
            }, enabled = !hintBusy && !gameOver)
            BigGreenButton("Undo", onClick = {
                if (rules.undo()) {
                    if (!localTwoPlayer && rules.sideToMove() == "BLACK") rules.undo()
                    if (moveHistory.isNotEmpty()) moveHistory.removeAt(moveHistory.lastIndex)
                    if (!localTwoPlayer && moveHistory.isNotEmpty() && rules.sideToMove() == "WHITE") moveHistory.removeAt(moveHistory.lastIndex)
                    revision++; selected = null; lastMove = null; message = ""
                }
            })
            BigGreenButton("Restart", onClick = {
                rules.reset(); moveHistory.clear(); revision++; selected = null; lastMove = null; promotionChoices = emptyList(); message = ""
            })
        }
        Spacer(Modifier.height(8.dp))
        BigGreenButton("Back to Chess.Masters home", onBack)
    }
}


private fun chessAnswer(question: String): String {
 val q=question.lowercase()
 return when {
  "castl" in q -> "Castling moves the king two squares toward a rook, then the rook jumps beside it. You cannot castle out of check, through an attacked square, or if the king or chosen rook has moved. The path must be clear."
  "en passant" in q -> "En passant is a special pawn capture: if an enemy pawn advances two squares and lands beside yours, you may capture it as if it moved one square. This must be done immediately on your next move."
  "checkmate" in q || q=="mate" -> "Checkmate means the king is attacked and there is no legal escape, block, or capture. The game ends."
  "stalemate" in q -> "Stalemate is a draw: the player to move is not in check but has no legal move."
  "fork" in q -> "A fork is one move that attacks two or more targets at once. Knights are especially good at forks because their jumps cannot be blocked."
  "pin" in q || "skewer" in q -> "A pin restricts a piece because moving it exposes a more valuable piece or king. A skewer attacks the valuable piece first, then wins the piece behind it."
  "opening" in q || "start" in q -> "Opening checklist: fight for the centre, develop knights and bishops, castle when safe, and avoid moving the same piece repeatedly without a reason."
  "value" in q || "queen" in q -> "Typical values: pawn 1, knight 3, bishop 3, rook 5, queen 9. The king is priceless."
  "knight" in q -> "A knight moves in an L: two squares in one direction and one sideways. It can jump over other pieces."
  "bishop" in q -> "A bishop moves any number of clear squares diagonally and stays on the same square colour throughout the game."
  "rook" in q -> "A rook moves any number of clear squares horizontally or vertically. Rooks are powerful on open files."
  "pawn" in q -> "A pawn normally moves one square forward, may move two squares on its first move if clear, captures diagonally, and promotes on the last rank."
  "king" in q -> "A king moves one square in any direction, but cannot move onto a square attacked by an enemy piece."
  "rating" in q || "elo" in q -> "A rating estimates playing strength and changes with results. Bot ratings shown here are difficulty labels, not official FIDE ratings."
  "improve" in q || "practice" in q -> "After every opponent move ask: what changed, what is attacked, and what is their threat? Before moving, scan checks, captures and threats for both sides."
  else -> "I can explain piece movement, castling, en passant, checkmate, stalemate, forks, pins, openings, piece values and improvement. Ask one specific chess question."
 }
}

@Composable
private fun MoreScreen(onCoach:()->Unit,onInfo:()->Unit,onChessCom:()->Unit,onBack:()->Unit) {
 Column(Modifier.fillMaxSize().background(Ink)) {
  Header("More","Chess tools and help",onBack)
  Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
   Text("Learn with assistance",color=Green,fontSize=12.sp,fontWeight=FontWeight.Bold)
   Surface(Modifier.fillMaxWidth().clickable{onCoach()},color=Panel,shape=RoundedCornerShape(16.dp)) {
    Column(Modifier.padding(18.dp)){Text("Chess Coach",color=Cream,fontSize=19.sp,fontWeight=FontWeight.Bold);Text("Guided thinking, training plans and practical tips.",color=Muted,fontSize=13.sp);Text("OPEN COACH  ›",color=Green,fontWeight=FontWeight.Bold)}
   }
   Surface(Modifier.fillMaxWidth().clickable{onInfo()},color=Panel,shape=RoundedCornerShape(16.dp)) {
    Column(Modifier.padding(18.dp)){Text("Chess Info Bot",color=Cream,fontSize=19.sp,fontWeight=FontWeight.Bold);Text("Ask about rules, tactics and strategy. Works offline.",color=Muted,fontSize=13.sp);Text("ASK A QUESTION  ›",color=Green,fontWeight=FontWeight.Bold)}
   }
   Surface(Modifier.fillMaxWidth().clickable{onChessCom()},color=Panel,shape=RoundedCornerShape(16.dp)) {
    Column(Modifier.padding(18.dp)){Text("Chess.com profile lookup",color=Cream,fontSize=19.sp,fontWeight=FontWeight.Bold);Text("Read public profiles using the official PubAPI.",color=Muted,fontSize=13.sp);Text("CONNECT PROFILE  ›",color=Green,fontWeight=FontWeight.Bold)}
   }
   Text("Online matches and leaderboard need a dedicated Chess.Masters backend.",color=Muted,fontSize=12.sp)
  }
 }
}

@Composable
private fun CoachScreen(onBack:()->Unit) {
 val context = LocalContext.current
 val voiceSession = remember { ChessOnline.savedSession(context) }
 var focus by remember { mutableStateOf("I hang pieces") }
 val plans=mapOf(
  "I hang pieces" to listOf("Before every move, scan enemy checks, captures and threats.","Ask whether your move leaves a piece undefended.","Do a final blunder-check: what can the opponent capture next?"),
  "I struggle in openings" to listOf("Occupy or influence the centre.","Develop knights and bishops before moving the same piece repeatedly.","Castle when safe and connect your rooks."),
  "I miss tactics" to listOf("Look for checks first, then captures, then direct threats.","Search for loose pieces and overloaded defenders.","Forcing moves reduce the opponent's choices."),
  "I want better endgames" to listOf("Activate your king when queens are off the board.","Push passed pawns with king support.","Place rooks behind passed pawns when possible.")
 )
 LaunchedEffect(focus) {
  ChessVoice.speak(context, plans[focus].orEmpty().joinToString(" "), "SAz9YHcvj6GT2YYXdXww", voiceSession)
 }
 Column(Modifier.fillMaxSize().background(Ink)) {
  Header("Chess Coach","Practical offline training",onBack)
  Text("What do you want to improve?",Modifier.padding(horizontal=18.dp),color=Cream,fontWeight=FontWeight.Bold)
  Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
   plans.keys.forEach { option ->
    Surface(Modifier.fillMaxWidth().clickable{focus=option},color=if(focus==option)Color(0xFF3B5031)else Panel,shape=RoundedCornerShape(12.dp)){Text(option,Modifier.padding(14.dp),color=Cream,fontWeight=FontWeight.SemiBold)}
   }
  }
  Surface(Modifier.fillMaxWidth().padding(16.dp),color=Panel,shape=RoundedCornerShape(16.dp)) {
   Column(Modifier.padding(16.dp)) {
    Text("YOUR TRAINING PLAN",color=Green,fontWeight=FontWeight.Bold)
    plans[focus]?.forEachIndexed { idx,tip -> Text((idx+1).toString()+". "+tip,Modifier.padding(top=12.dp),color=Cream,fontSize=14.sp) }
    Text("Coach reminder: choose a candidate move, calculate the opponent's best reply, then compare alternatives.",Modifier.padding(top=16.dp),color=Muted,fontSize=12.sp)
   }
  }
  Spacer(Modifier.weight(1f))
  Column(Modifier.padding(16.dp)){BigGreenButton("Back to Chess.Masters",onBack)}
 }
}

@Composable
private fun InfoBotScreen(onBack:()->Unit) {
 val context = LocalContext.current
 val voiceSession = remember { ChessOnline.savedSession(context) }
 var question by remember { mutableStateOf("") }
 var answer by remember { mutableStateOf("Hello! I'm your offline Chess Info Bot. Ask about chess rules, pieces, tactics, openings or strategy.") }
 LaunchedEffect(answer) {
  ChessVoice.speak(context, answer, "SAz9YHcvj6GT2YYXdXww", voiceSession)
 }
 Column(Modifier.fillMaxSize().background(Ink)) {
  Header("Chess Info Bot","Rules • tactics • strategy • offline",onBack)
  Surface(Modifier.weight(1f).fillMaxWidth().padding(16.dp),color=Panel,shape=RoundedCornerShape(16.dp)) {
   Column(Modifier.padding(16.dp)) {
    Text("CHESS ASSISTANT",color=Green,fontWeight=FontWeight.Bold,fontSize=12.sp)
    Text(answer,Modifier.padding(top=12.dp),color=Cream,fontSize=15.sp)
    Text("Try: How does castling work? • What is a fork? • How do I improve?",Modifier.padding(top=18.dp),color=Muted,fontSize=12.sp)
   }
  }
  OutlinedTextField(value=question,onValueChange={question=it},modifier=Modifier.fillMaxWidth().padding(horizontal=16.dp),label={Text("Ask a chess question")})
  Column(Modifier.padding(16.dp)){BigGreenButton("Ask Info Bot", onClick = { if(question.isNotBlank()){answer=chessAnswer(question);question=""} })}
 }
}

@Composable
private fun ChessComScreen(onBack:()->Unit) {
    var username by remember { mutableStateOf("") }
    var profile by remember { mutableStateOf<ChessComProfile?>(null) }
    var error by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
    Column(Modifier.fillMaxSize().background(Ink)) {
        Header("Chess.com","Official public-data connection • read-only",onBack)
        Column(Modifier.padding(18.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(value=username,onValueChange={username=it;error="";profile=null},modifier=Modifier.fillMaxWidth(),label={Text("Chess.com username")},singleLine=true)
            BigGreenButton(if(loading) "Loading…" else "Find public profile",onClick={
                if(!loading && username.isNotBlank()) scope.launch {
                    loading=true
                    val result=ChessComApi.profile(username)
                    result.onSuccess { profile=it; error="" }.onFailure { error=it.message ?: "Could not load profile." }
                    loading=false
                }
            },enabled=!loading && username.isNotBlank())
            if(error.isNotBlank()) Text(error,color=Color(0xFFFF8A80))
            profile?.let { p ->
                Surface(Modifier.fillMaxWidth(),color=Panel,shape=RoundedCornerShape(16.dp)) {
                    Column(Modifier.padding(18.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        Text(p.title.ifBlank { "CHESS.COM PLAYER" },color=Green,fontWeight=FontWeight.Bold)
                        Text(p.name.ifBlank { p.username },color=Cream,fontSize=22.sp,fontWeight=FontWeight.Bold)
                        Text("@"+p.username,color=Muted)
                        p.fideRating?.let { Text("FIDE rating: $it",color=Cream) }
                        p.followers?.let { Text("Followers: $it",color=Cream) }
                        Text("Public profile data only. This does not control the Chess.com account.",color=Muted,fontSize=12.sp)
                        TextButton(onClick={uriHandler.openUri(p.profileUrl)}) { Text("Open Chess.com profile",color=Green) }
                    }
                }
            }
            Text("Chess.com PubAPI is read-only. Account sign-in and submitting moves require separate official approval.",color=Muted,fontSize=12.sp)
        }
    }
}

@Composable
private fun SimpleSection(title: String, subtitle: String, entries: List<String>) {
    Column(Modifier.fillMaxSize().background(Ink)) {
        Header(title, subtitle)
        entries.forEach { entry ->
            Surface(Modifier.fillMaxWidth().padding(horizontal=18.dp, vertical=6.dp), color=Panel, shape=RoundedCornerShape(12.dp)) {
                Text(entry, Modifier.padding(18.dp), color=Cream, fontWeight=FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun BigGreenButton(label: String, onClick: ()->Unit, enabled: Boolean = true) {
    Surface(Modifier.fillMaxWidth().height(54.dp).clickable(enabled=enabled) { onClick() },
        color=if(enabled) GreenDark else Panel2, shape=RoundedCornerShape(13.dp)) {
        Box(contentAlignment=Alignment.Center) { Text(label, color=Color.White, fontSize=17.sp, fontWeight=FontWeight.ExtraBold) }
    }
}

@Composable
private fun BottomNavigation(current: String, onNavigate: (String)->Unit) {
    val items = listOf("Home" to "♟", "Puzzles" to "◆", "Learn" to "▤", "Coach" to "✦", "More" to "☰")
    Surface(color=Ink, shadowElevation=8.dp) {
        Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(top=8.dp, bottom=5.dp), horizontalArrangement=Arrangement.SpaceEvenly) {
            items.forEach { (name, icon) ->
                Column(Modifier.weight(1f).clickable { onNavigate(name) }.padding(vertical=5.dp), horizontalAlignment=Alignment.CenterHorizontally) {
                    Text(icon, color=if(current==name) Color.White else Muted, fontSize=22.sp)
                    Text(name, color=if(current==name) Color.White else Muted, fontSize=10.sp, fontWeight=if(current==name) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }
    }
}