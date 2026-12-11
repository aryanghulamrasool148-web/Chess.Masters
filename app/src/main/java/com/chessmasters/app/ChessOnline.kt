package com.chessmasters.app

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.OkHttpClient
import java.util.UUID

data class ChessSession(val accessToken:String,val refreshToken:String,val userId:String,val email:String)
data class RemoteChessMove(val ply:Int,val uci:String,val playerId:String)
data class RemoteChessGame(
    val id:String,val whitePlayerId:String,val blackPlayerId:String?,val status:String,
    val inviteCode:String,val currentFen:String
)

/**
 * Chess.Masters uses its own Supabase tables only. The publishable key is designed
 * for public clients; no service-role key is embedded in this Android app.
 */
object ChessOnline {
    private const val BASE = "https://rbaapbxwsejffmomiqgl.supabase.co"
    private const val PUBLIC_KEY = "sb_publishable_xAfwG92-iPeYEUONl4Zskw_xnaDo5Zv"
    private const val PREFS = "chessmasters_online_session"
    private val http = OkHttpClient()
    private val jsonType = "application/json; charset=utf-8".toMediaType()

    fun savedSession(context:Context):ChessSession? {
        val p=context.getSharedPreferences(PREFS,Context.MODE_PRIVATE)
        val access=p.getString("access","") ?: ""
        val id=p.getString("id","") ?: ""
        if(access.isBlank() || id.isBlank()) return null
        return ChessSession(access,p.getString("refresh","") ?: "",id,p.getString("email","") ?: "")
    }

    fun saveSession(context:Context,s:ChessSession) {
        context.getSharedPreferences(PREFS,Context.MODE_PRIVATE).edit()
            .putString("access",s.accessToken).putString("refresh",s.refreshToken)
            .putString("id",s.userId).putString("email",s.email).apply()
    }

    fun signOut(context:Context) { context.getSharedPreferences(PREFS,Context.MODE_PRIVATE).edit().clear().apply() }

    suspend fun signIn(email:String,password:String):ChessSession = withContext(Dispatchers.IO) {
        val body=JSONObject().put("email",email.trim()).put("password",password)
        val json=request("POST","/auth/v1/token?grant_type=password",body,null)
        sessionFrom(json,email)
    }

    suspend fun signUp(email:String,password:String):ChessSession = withContext(Dispatchers.IO) {
        val body=JSONObject().put("email",email.trim()).put("password",password)
        val json=request("POST","/auth/v1/signup",body,null)
        if(!json.has("access_token")) throw IllegalStateException("Account created. Check your email for the confirmation link, then sign in.")
        sessionFrom(json,email)
    }

    private fun sessionFrom(j:JSONObject,email:String):ChessSession {
        val user=j.optJSONObject("user") ?: j
        val access=j.optString("access_token")
        val id=user.optString("id")
        if(access.isBlank() || id.isBlank()) throw IllegalStateException("No active session. Confirm your email if required, then sign in.")
        return ChessSession(access,j.optString("refresh_token"),id,email)
    }

    suspend fun ensureProfile(s:ChessSession,displayName:String) = withContext(Dispatchers.IO) {
        val base=displayName.substringBefore("@").lowercase().replace(Regex("[^a-z0-9_]"),"_").take(18).ifBlank { "player" }
        val username=base+"_"+s.userId.take(4)
        val body=JSONObject().put("user_id",s.userId).put("username",username)
            .put("display_name",displayName.substringBefore("@").take(40).ifBlank { "Chess player" })
        request("POST","/rest/v1/chessmasters_profiles",body,s.accessToken,prefer="resolution=merge-duplicates,return=minimal")
        request("POST","/rest/v1/chessmasters_ratings",JSONObject().put("user_id",s.userId),s.accessToken,prefer="resolution=merge-duplicates,return=minimal")
    }

    suspend fun createGame(s:ChessSession):RemoteChessGame = withContext(Dispatchers.IO) {
        val code=UUID.randomUUID().toString().replace("-","").take(7).uppercase()
        val body=JSONObject().put("white_player_id",s.userId).put("status","waiting")
            .put("time_control_seconds",600).put("invite_code",code)
            .put("initial_fen","rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1")
            .put("current_fen","rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1")
        val a=requestArray("POST","/rest/v1/chessmasters_games?select=id,white_player_id,black_player_id,status,invite_code,current_fen",body,s.accessToken,prefer="return=representation")
        if(a.length()==0) throw IllegalStateException("Room was not created.")
        gameFrom(a.getJSONObject(0))
    }

    suspend fun joinGame(s:ChessSession,code:String):RemoteChessGame = withContext(Dispatchers.IO) {
        val safe=code.trim().uppercase()
        val body=JSONObject().put("black_player_id",s.userId).put("status","active")
        val a=requestArray("PATCH","/rest/v1/chessmasters_games?invite_code=eq.${enc(safe)}&status=eq.waiting&black_player_id=is.null&select=id,white_player_id,black_player_id,status,invite_code,current_fen",body,s.accessToken,prefer="return=representation")
        if(a.length()>0) return@withContext gameFrom(a.getJSONObject(0))
        val existing=requestArray("GET","/rest/v1/chessmasters_games?invite_code=eq.${enc(safe)}&select=id,white_player_id,black_player_id,status,invite_code,current_fen",null,s.accessToken)
        if(existing.length()==0) throw IllegalStateException("Invite code not found.")
        val g=gameFrom(existing.getJSONObject(0))
        if(g.blackPlayerId==s.userId && g.status=="active") g else throw IllegalStateException("This invite is already used or unavailable.")
    }

    suspend fun getGame(s:ChessSession,id:String):RemoteChessGame = withContext(Dispatchers.IO) {
        val a=requestArray("GET","/rest/v1/chessmasters_games?id=eq.${enc(id)}&select=id,white_player_id,black_player_id,status,invite_code,current_fen",null,s.accessToken)
        if(a.length()==0) throw IllegalStateException("Game no longer exists.")
        gameFrom(a.getJSONObject(0))
    }

    suspend fun getMoves(s:ChessSession,gameId:String):List<RemoteChessMove> = withContext(Dispatchers.IO) {
        val a=requestArray("GET","/rest/v1/chessmasters_moves?game_id=eq.${enc(gameId)}&select=ply,uci,player_id&order=ply.asc",null,s.accessToken)
        (0 until a.length()).map { i ->
            val item=a.getJSONObject(i)
            RemoteChessMove(item.optInt("ply"),item.optString("uci"),item.optString("player_id"))
        }
    }

    suspend fun sendMove(s:ChessSession,g:RemoteChessGame,uci:String,fen:String) = withContext(Dispatchers.IO) {
        val last=requestArray("GET","/rest/v1/chessmasters_moves?game_id=eq.${enc(g.id)}&select=ply&order=ply.desc&limit=1",null,s.accessToken)
        val ply=if(last.length()==0) 1 else last.getJSONObject(0).optInt("ply",0)+1
        val move=JSONObject().put("game_id",g.id).put("ply",ply).put("player_id",s.userId).put("uci",uci).put("fen_after",fen)
        request("POST","/rest/v1/chessmasters_moves",move,s.accessToken,prefer="return=minimal")
        request("PATCH","/rest/v1/chessmasters_games?id=eq.${enc(g.id)}",JSONObject().put("current_fen",fen),s.accessToken,prefer="return=minimal")
    }

    suspend fun findFriend(s:ChessSession,username:String):JSONObject? = withContext(Dispatchers.IO) {
        val a=requestArray("GET","/rest/v1/chessmasters_profiles?username=ilike.${enc(username.trim())}&select=user_id,username,display_name&limit=1",null,s.accessToken)
        if(a.length()==0) null else a.getJSONObject(0)
    }

    suspend fun addFriend(s:ChessSession,friendId:String) = withContext(Dispatchers.IO) {
        request("POST","/rest/v1/chessmasters_friendships",JSONObject().put("requester_id",s.userId).put("addressee_id",friendId).put("status","pending"),s.accessToken,prefer="return=minimal")
    }

    private fun gameFrom(j:JSONObject)=RemoteChessGame(
        j.getString("id"),j.getString("white_player_id"),
        j.optString("black_player_id").takeIf { it.isNotBlank() && it!="null" },
        j.getString("status"),j.optString("invite_code"),j.optString("current_fen")
    )

    private fun enc(s:String)=java.net.URLEncoder.encode(s,"UTF-8")

    private fun execute(method:String,path:String,body:JSONObject?,token:String?,prefer:String?=null):String {
        val builder=Request.Builder().url(BASE+path)
            .header("apikey",PUBLIC_KEY)
            .header("Accept","application/json")
        if(token!=null) builder.header("Authorization","Bearer $token")
        if(prefer!=null) builder.header("Prefer",prefer)
        val requestBody=body?.toString()?.toRequestBody(jsonType)
        when(method) {
            "GET" -> builder.get()
            "POST" -> builder.post(requestBody ?: "{}".toRequestBody(jsonType))
            "PATCH" -> builder.patch(requestBody ?: "{}".toRequestBody(jsonType))
            "DELETE" -> builder.delete(requestBody)
            else -> builder.method(method,requestBody)
        }
        http.newCall(builder.build()).execute().use { response ->
            val raw=response.body?.string().orEmpty()
            if(!response.isSuccessful) throw IllegalStateException(parseError(raw,response.code))
            return raw
        }
    }

    private fun request(method:String,path:String,body:JSONObject?,token:String?,prefer:String?=null):JSONObject {
        val raw=execute(method,path,body,token,prefer)
        return if(raw.isBlank()) JSONObject() else JSONObject(raw)
    }

    private fun requestArray(method:String,path:String,body:JSONObject?,token:String,prefer:String?=null):JSONArray {
        val raw=execute(method,path,body,token,prefer)
        return if(raw.isBlank()) JSONArray() else JSONArray(raw)
    }

    private fun parseError(raw:String,status:Int):String = try {
        val j=JSONObject(raw);j.optString("msg").ifBlank{j.optString("message").ifBlank{j.optString("error_description").ifBlank{"Server error $status"}}}
    } catch (_:Exception) { "Server error $status. Please try again." }
}
