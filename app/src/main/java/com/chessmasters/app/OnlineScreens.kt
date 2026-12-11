package com.chessmasters.app

import android.content.Intent

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val OnlineInk=Color(0xFF211F1E)
private val OnlinePanel=Color(0xFF302E2C)
private val OnlineCream=Color(0xFFF3F0E9)
private val OnlineGreen=Color(0xFF83C64D)
private val OnlineMuted=Color(0xFFB9B6B0)

@Composable
fun OnlineLobbyScreen(initialInviteCode:String?=null,onBack:()->Unit,onGame:(RemoteChessGame,ChessSession)->Unit) {
    val context= LocalContext.current
    val scope= rememberCoroutineScope()
    var session by remember { mutableStateOf(ChessOnline.savedSession(context)) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var invite by remember { mutableStateOf(initialInviteCode.orEmpty()) }
    var friendName by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var signUp by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(OnlineInk).padding(18.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically) {
            Text("‹",Modifier.clickable{onBack()}.padding(end=14.dp),color=OnlineCream,fontSize=34.sp)
            Column(Modifier.weight(1f)) {
                Text("Online Arena",color=OnlineCream,fontSize=23.sp,fontWeight=FontWeight.ExtraBold)
                Text("Chess.Masters • friend matches",color=OnlineMuted,fontSize=12.sp)
            }
            Text("♟",color=OnlineGreen,fontSize=25.sp)
        }
        Spacer(Modifier.height(16.dp))
        if(session==null) {
            Text("PLAY WITH A FRIEND",color=OnlineGreen,fontSize=12.sp,fontWeight=FontWeight.Bold)
            Text("Create your Chess.Masters account or sign in.",color=OnlineCream,fontSize=17.sp,fontWeight=FontWeight.Bold)
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(email,{email=it},Modifier.fillMaxWidth(),label={Text("Email")},singleLine=true)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(password,{password=it},Modifier.fillMaxWidth(),label={Text("Password")},singleLine=true)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment=Alignment.CenterVertically) {
                Text(if(signUp)"Create account" else "Already registered?",color=OnlineMuted,modifier=Modifier.weight(1f))
                TextButton(onClick={signUp=!signUp;message=""}){Text(if(signUp)"Sign in instead" else "Create account",color=OnlineGreen)}
            }
            OnlineButton(if(busy)"Please wait…" else if(signUp)"Create account" else "Sign in",enabled=!busy && email.contains("@") && password.length>=6) {
                scope.launch {
                    busy=true;message=""
                    try {
                        val s=if(signUp) ChessOnline.signUp(email,password) else ChessOnline.signIn(email,password)
                        ChessOnline.saveSession(context,s)
                        ChessOnline.ensureProfile(s,email.substringBefore("@"))
                        session=s
                    } catch(e:Exception) { message=e.message ?: "Could not sign in." }
                    busy=false
                }
            }
            Text("Email confirmation may be required by the project’s Auth settings.",Modifier.padding(top=12.dp),color=OnlineMuted,fontSize=11.sp)
        } else {
            Text("SIGNED IN",color=OnlineGreen,fontSize=11.sp,fontWeight=FontWeight.Bold)
            Text(session!!.email,color=OnlineCream,fontSize=18.sp,fontWeight=FontWeight.Bold)
            TextButton(onClick={ChessOnline.signOut(context);session=null;message=""}){Text("Sign out",color=OnlineMuted)}
            Spacer(Modifier.height(12.dp))
            Surface(Modifier.fillMaxWidth(),color=OnlinePanel,shape=RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("CREATE A PRIVATE MATCH",color=OnlineGreen,fontWeight=FontWeight.Bold)
                    Text("Create a room and send your friend its invite code.",Modifier.padding(top=6.dp),color=OnlineMuted,fontSize=12.sp)
                    Spacer(Modifier.height(12.dp))
                    OnlineButton(if(busy)"Creating…" else "Create invite room",enabled=!busy) {
                        scope.launch {
                            busy=true;message=""
                            try { val g=ChessOnline.createGame(session!!);onGame(g,session!!) }
                            catch(e:Exception){message=e.message ?: "Could not create room."}
                            busy=false
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Surface(Modifier.fillMaxWidth(),color=OnlinePanel,shape=RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("JOIN YOUR FRIEND",color=OnlineGreen,fontWeight=FontWeight.Bold)
                    OutlinedTextField(invite,{invite=it.uppercase();message=""},Modifier.fillMaxWidth(),label={Text("Invite code")},singleLine=true)
                    Spacer(Modifier.height(10.dp))
                    OnlineButton(if(busy)"Joining…" else "Join match",enabled=!busy && invite.trim().length>=6) {
                        scope.launch {
                            busy=true;message=""
                            try { val g=ChessOnline.joinGame(session!!,invite);onGame(g,session!!) }
                            catch(e:Exception){message=e.message ?: "Could not join room."}
                            busy=false
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Surface(Modifier.fillMaxWidth(),color=OnlinePanel,shape=RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("ADD A FRIEND",color=OnlineGreen,fontWeight=FontWeight.Bold)
                    OutlinedTextField(friendName,{friendName=it},Modifier.fillMaxWidth(),label={Text("Friend username")},singleLine=true)
                    Spacer(Modifier.height(8.dp))
                    OnlineButton("Send friend request",enabled=!busy && friendName.isNotBlank()) {
                        scope.launch {
                            busy=true;message=""
                            try {
                                val friend=ChessOnline.findFriend(session!!,friendName)
                                if(friend==null) message="No player found with that username."
                                else if(friend.optString("user_id")==session!!.userId) message="That is your own account."
                                else {ChessOnline.addFriend(session!!,friend.getString("user_id"));message="Friend request sent to ${friend.optString("display_name")}."}
                            } catch(e:Exception){message=e.message ?: "Could not send request."}
                            busy=false
                        }
                    }
                }
            }
        }
        if(message.isNotBlank()) Text(message,Modifier.padding(top=12.dp),color=Color(0xFFFFC36B),fontSize=12.sp)
        Spacer(Modifier.weight(1f))
        Text("Chess.Masters uses its own chessmasters_* tables. Sonicly data is not modified.",color=OnlineMuted,fontSize=10.sp)
    }
}

@Composable
fun OnlineGameScreen(game:RemoteChessGame,session:ChessSession,onBack:()->Unit) {
    val context= LocalContext.current
    val rules= remember { ChessRules() }
    val scope= rememberCoroutineScope()
    val clipboard= LocalClipboardManager.current
    var remote by remember { mutableStateOf(game) }
    var revision by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<String?>(null) }
    var lastMove by remember { mutableStateOf<Pair<String,String>?>(null) }
    var promotion by remember { mutableStateOf<List<String>>(emptyList()) }
    var message by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val moveHistory = remember { mutableStateListOf<String>() }
    val white=remote.whitePlayerId==session.userId
    val mySide=if(white)"WHITE" else "BLACK"
    val side=rules.sideToMove()
    val canPlay=remote.status=="active" && remote.blackPlayerId!=null && side==mySide && !rules.isGameOver() && !busy

    LaunchedEffect(remote.id) {
        while(true) {
            delay(1400)
            try {
                val fresh=ChessOnline.getGame(session,remote.id)
                remote=fresh
                val savedMoves=ChessOnline.getMoves(session,remote.id)
                val replay=ChessRules()
                val sanMoves=mutableListOf<String>()
                savedMoves.forEach { item ->
                    if (item.uci.isNotBlank()) {
                        val san=replay.sanFor(item.uci)
                        if (replay.playUci(item.uci)) sanMoves.add(san)
                    }
                }
                val notation=sanMoves.chunked(2).mapIndexed { index, pair ->
                    "${index + 1}. ${pair.joinToString(" ")}"
                }
                if (notation != moveHistory.toList()) { moveHistory.clear(); moveHistory.addAll(notation) }
                if(fresh.currentFen.isNotBlank() && fresh.currentFen!=rules.fen()) {
                    rules.loadFen(fresh.currentFen);revision++;selected=null;lastMove=null;message=""
                }
            } catch(_:Exception) { message="Reconnecting to match…" }
        }
    }

    fun squareAt(index:Int):String="${"abcdefgh"[index%8]}${8-index/8}"
    fun commitMove(uci:String) {
        if(!canPlay)return
        busy=true
        if(rules.playUci(uci)) {
            revision++;selected=null;promotion=emptyList()
            val newFen=rules.fen();message="Move sent. Waiting for your opponent…"
            scope.launch {
                try { ChessOnline.sendMove(session,remote,uci,newFen);remote=remote.copy(currentFen=newFen) }
                catch(e:Exception){rules.undo();revision++;message=e.message ?: "Move could not sync. Please retry."}
                busy=false
            }
        } else busy=false
    }

    Column(Modifier.fillMaxSize().background(OnlineInk).padding(12.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically) {
            Text("‹",Modifier.clickable{onBack()}.padding(end=12.dp),color=OnlineCream,fontSize=32.sp)
            Column(Modifier.weight(1f)) {
                Text("Live friend match",color=OnlineCream,fontSize=21.sp,fontWeight=FontWeight.ExtraBold)
                Text(if(remote.status=="waiting")"Waiting for opponent to join" else "You are playing ${if(white)"White" else "Black"}",color=OnlineMuted,fontSize=11.sp)
            }
            Text(remote.inviteCode,color=OnlineGreen,fontWeight=FontWeight.Bold)
        }
        if(remote.status=="waiting") {
            Text("Send this invite code to your friend:",Modifier.padding(top=22.dp),color=OnlineCream)
            Text(remote.inviteCode,Modifier.padding(vertical=12.dp).align(Alignment.CenterHorizontally).clickable { clipboard.setText(AnnotatedString(remote.inviteCode)) },color=OnlineGreen,fontSize=32.sp,fontWeight=FontWeight.ExtraBold)
            Text("Tap the code to copy it.",Modifier.align(Alignment.CenterHorizontally),color=OnlineMuted,fontSize=11.sp)
            Text("Your friend enters this code in Online Arena. This screen checks for them automatically.",color=OnlineMuted,fontSize=12.sp)
            Spacer(Modifier.height(14.dp))
            OnlineButton("Share invite link") {
                val share=Intent(Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT,"Join my Chess.Masters game: chessmasters://invite/${remote.inviteCode}")
                context.startActivity(Intent.createChooser(share,"Share Chess.Masters invite"))
            }
        } else {
            Text(if(rules.isCheckmate())"CHECKMATE" else if(rules.isStalemate()||rules.isDraw())"DRAW" else if(rules.isCheck())"$side TO MOVE • CHECK" else "$side TO MOVE",
                Modifier.align(Alignment.CenterHorizontally).padding(vertical=10.dp),color=OnlineGreen,fontWeight=FontWeight.Bold)
            Column(Modifier.fillMaxWidth().aspectRatio(1f).border(2.dp,Color(0xFFB58A48),RoundedCornerShape(4.dp))) {
                for(row in 0..7) Row(Modifier.weight(1f)) {
                    for(col in 0..7) {
                        val sq=squareAt(row*8+col);val piece=rules.pieceAt(sq)
                        Box(Modifier.weight(1f).fillMaxHeight()
                            .background(if(lastMove?.first==sq||lastMove?.second==sq)Color(0xFFC5A66A) else if((row+col)%2==0)Color(0xFFE9DDC7)else Color(0xFF718477))
                            .clickable {
                                if(!canPlay || promotion.isNotEmpty())return@clickable
                                val own=piece.isNotEmpty() && ((piece in listOf("♔","♕","♖","♗","♘","♙"))==(side=="WHITE"))
                                if(own)selected=if(selected==sq)null else sq
                                else if(selected!=null) {
                                    val candidates=rules.legalMoves().filter{it.startsWith(selected!!+sq)}
                                    if(candidates.size>1 && candidates.any{it.length>4})promotion=candidates
                                    else if(candidates.isNotEmpty())commitMove(candidates.first())
                                    else selected=null
                                }
                            },contentAlignment=Alignment.Center) {
                            if(piece.isNotEmpty()) ChessPieceView(piece)
                            if(selected==sq)Box(Modifier.fillMaxSize().border(3.dp,OnlineGreen))
                            if(col==0)Text((8-row).toString(),Modifier.align(Alignment.TopStart).padding(2.dp),color=if((row+col)%2==0)OnlineInk else OnlineCream,fontSize=9.sp)
                            if(row==7)Text("abcdefgh"[col].toString(),Modifier.align(Alignment.BottomEnd).padding(2.dp),color=OnlineInk,fontSize=9.sp)
                        }
                    }
                }
            }
            if(promotion.isNotEmpty()) Row(horizontalArrangement=Arrangement.spacedBy(5.dp)) {
                promotion.forEach { move -> TextButton(onClick={commitMove(move)}){Text(when(move.last()){'q'->"Queen";'r'->"Rook";'b'->"Bishop";else->"Knight"},color=OnlineCream)} }
            }
            Text(message.ifBlank{if(canPlay)"Your turn — make a move." else "Waiting for your opponent…"},Modifier.padding(top=10.dp),color=OnlineMuted,fontSize=12.sp)
            Text("MOVE HISTORY", Modifier.padding(top=12.dp, bottom=5.dp), color=OnlineGreen, fontSize=10.sp, fontWeight=FontWeight.Bold)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).background(OnlinePanel, RoundedCornerShape(10.dp)).padding(horizontal=10.dp, vertical=8.dp), horizontalArrangement=Arrangement.spacedBy(14.dp)) {
                if (moveHistory.isEmpty()) Text("Moves will appear here: 1. e4 e5", color=OnlineMuted, fontSize=12.sp)
                moveHistory.forEach { san -> Text(san, color=OnlineCream, fontSize=13.sp, fontWeight=FontWeight.SemiBold, maxLines=1) }
            }
        }
        Spacer(Modifier.weight(1f))
        OnlineButton("Back to Online Arena",onClick=onBack)
    }
}

@Composable
private fun OnlineButton(label:String,enabled:Boolean=true,onClick:()->Unit) {
    Surface(Modifier.fillMaxWidth().height(50.dp).clickable(enabled=enabled){onClick()},color=if(enabled)Color(0xFF568F36)else OnlinePanel,shape=RoundedCornerShape(12.dp)) {
        Box(contentAlignment=Alignment.Center){Text(label,color=Color.White,fontSize=15.sp,fontWeight=FontWeight.Bold)}
    }
}
