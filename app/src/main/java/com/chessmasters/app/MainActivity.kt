package com.chessmasters.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
private val LightSquare = Color(0xFFE9DDC8)
private val DarkSquare = Color(0xFF77917D)

private data class Bot(val name: String, val rating: Int, val intro: String, val mark: String, val style: String)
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
        setContent { ChessMastersApp() }
    }
}

@Composable
fun ChessMastersApp() {
    var page by remember { mutableStateOf("Home") }
    var selectedBot by remember { mutableStateOf(groups.first().bots.first()) }
    var selectedMode by remember { mutableStateOf("Offline") }
    var chosenLesson by remember { mutableStateOf(lessonNames.first()) }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Ink, surface = Panel, primary = Green,
        onBackground = Cream, onSurface = Cream
    )) {
        Column(Modifier.fillMaxSize().background(Ink)) {
            when (page) {
                "Bots" -> BotsScreen(selectedBot, onSelect = { selectedBot = it }, onPlay = { page = "Game" }, onBack = { page = "Home" })
                "Learn" -> LearnScreen(chosenLesson, onLesson = { chosenLesson = it })
                "Game" -> GameScreen(selectedBot, onBack = { page = "Bots" })
                "Puzzles" -> SimpleSection("Puzzles", "Sharpen your tactics", listOf("Daily puzzle", "Forks", "Pins", "Checkmate in one"))
                "Watch" -> SimpleSection("Watch", "Chess study and game review", listOf("Featured games", "Opening ideas", "Endgame technique"))
                "More" -> SimpleSection("More", "Your chess tools", listOf("Profile and rating", "Game history", "Friends", "Settings", "About Chess.Masters"))
                else -> HomeScreen(Modifier.weight(1f), selectedMode, onMode = { selectedMode = it }, onBots = { page = "Bots" }, onLearn = { page = "Learn" }, onPlay = { page = "Game" })
            }
            if (page != "Game" && page != "Bots") BottomNavigation(page, onNavigate = { page = it })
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
private fun HomeScreen(modifier: Modifier = Modifier, mode: String, onMode: (String)->Unit, onBots: ()->Unit, onLearn: ()->Unit, onPlay: ()->Unit) {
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
        item { Text("Friends  •  Game history  •  Coach  •  Analysis", Modifier.padding(horizontal=20.dp), color=Muted, fontSize=12.sp) }
    }
}

@Composable
private fun BotsScreen(selected: Bot, onSelect: (Bot)->Unit, onPlay: ()->Unit, onBack: ()->Unit) {
    Column(Modifier.fillMaxSize().background(Ink)) {
        Header("🤖  Bots", "Choose your opponent", onBack)
        Row(Modifier.padding(horizontal=18.dp, vertical=4.dp), verticalAlignment=Alignment.CenterVertically) {
            Text(selected.mark, fontSize=46.sp)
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
                                    Text(bot.mark, fontSize=31.sp)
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
private fun LearnScreen(current: String, onLesson: (String)->Unit) {
    Column(Modifier.fillMaxSize().background(Ink)) {
        Header("🎓  Learn", "Build your chess skills")
        LazyColumn(Modifier.weight(1f), contentPadding=PaddingValues(horizontal=18.dp, vertical=8.dp)) {
            item {
                Surface(color=Panel, shape=RoundedCornerShape(18.dp)) {
                    Column(Modifier.padding(18.dp)) {
                        Text("YOUR LEARNING PATH", color=Green, fontSize=11.sp, fontWeight=FontWeight.Bold)
                        Text("Playing The Game", color=Cream, fontSize=22.sp, fontWeight=FontWeight.ExtraBold)
                        Spacer(Modifier.height(8.dp))
                        Text("Follow short lessons and practise each idea on the board.", color=Muted, fontSize=13.sp)
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
            items(lessonNames) { lesson ->
                val active = lesson == current
                Surface(Modifier.fillMaxWidth().padding(vertical=5.dp).clickable { onLesson(lesson) }, color=if(active) Color(0xFF34472D) else Panel, shape=RoundedCornerShape(14.dp)) {
                    Row(Modifier.padding(15.dp), verticalAlignment=Alignment.CenterVertically) {
                        Text(if(active) "♟" else "◇", color=Green, fontSize=24.sp)
                        Text(lesson, Modifier.weight(1f).padding(horizontal=12.dp), color=Cream, fontWeight=FontWeight.SemiBold, fontSize=14.sp)
                        Text("›", color=Green, fontSize=24.sp)
                    }
                }
            }
        }
        Column(Modifier.padding(18.dp)) { BigGreenButton("Next Lesson", onClick={}) }
    }
}

@Composable
private fun GameScreen(bot: Bot, onBack: ()->Unit) {
    var selected by remember { mutableIntStateOf(-1) }
    val pieces = remember { mutableStateListOf(
        "♜","♞","♝","♛","♚","♝","♞","♜",
        "♟","♟","♟","♟","♟","♟","♟","♟",
        "","","","","","","","",
        "","","","","","","","",
        "","","","","","","","",
        "","","","","","","","",
        "♙","♙","♙","♙","♙","♙","♙","♙",
        "♖","♘","♗","♕","♔","♗","♘","♖"
    ) }
    Column(Modifier.fillMaxSize().background(Ink).padding(16.dp)) {
        Header("Game", "vs ${bot.name}  •  ${bot.rating}", onBack)
        Text("10:00", Modifier.align(Alignment.CenterHorizontally).padding(12.dp), color=Cream, fontSize=24.sp, fontWeight=FontWeight.Bold)
        Column(Modifier.fillMaxWidth().aspectRatio(1f).border(2.dp, Green)) {
            for (r in 0..7) Row(Modifier.weight(1f)) {
                for (c in 0..7) {
                    val i=r*8+c
                    Box(Modifier.weight(1f).fillMaxHeight().background(if((r+c)%2==0) LightSquare else DarkSquare)
                        .clickable {
                            if(selected<0 && pieces[i].isNotEmpty()) selected=i
                            else if(selected>=0) { val p=pieces[selected]; pieces[selected]=pieces[i]; pieces[i]=p; selected=-1 }
                        }, contentAlignment=Alignment.Center) {
                        Text(pieces[i], fontSize=30.sp, color=if(i<16) Ink else Color.White)
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("Game board preview. Full legal-move rules and engine play are still under development.", color=Muted, fontSize=12.sp)
        Spacer(Modifier.weight(1f))
        BigGreenButton("Resign / End preview", onBack)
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
    val items = listOf("Home" to "♟", "Puzzles" to "◆", "Learn" to "🎓", "Watch" to "◉", "More" to "☰")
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
