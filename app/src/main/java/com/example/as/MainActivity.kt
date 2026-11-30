package com.example.`as`

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.SystemClock
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import okhttp3.Call
import okhttp3.Callback
import okhttp3.Response
import org.json.JSONException
import org.json.JSONObject
import ui.feice.mochi.basic.MochiButton
import ui.feice.mochi.basic.MochiButtonColors
import ui.feice.mochi.basic.MochiCheckbox
import ui.feice.mochi.basic.MochiTextField
import ui.feice.mochi.basic.MochiTextFieldDefaults
import ui.feice.mochi.theme.MochiTheme
import java.io.IOException
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.GregorianCalendar
import java.util.Locale

class MainActivity : ComponentActivity() {

    private val WEIURL = "https://wy.llua.cn"
    private val WEIAID = "你的id"
    private val WEIKEY = "软件key"
    private val RC4KEY = "你的rc4key"
    private val DLCODE = "200"
    private val EDITION = "1.0.0"

    private val PREF_NAME = "sp_kami_config"
    private val KEY_REMEMBER_KAMI = "remember_kami"
    private val KEY_SAVED_KAMI = "saved_kami"

    @Volatile private var firstFrame = false

    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        val t0 = SystemClock.uptimeMillis()
        splash.setKeepOnScreenCondition { !firstFrame && SystemClock.uptimeMillis() - t0 < 800 }
        splash.setOnExitAnimationListener { p ->
            p.view.animate().alpha(0f).setDuration(180)
                .setInterpolator(android.view.animation.AccelerateInterpolator())
                .withEndAction { p.remove() }.start()
        }
        enableEdgeToEdge()

        val sp = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val initialRemember = sp.getBoolean(KEY_REMEMBER_KAMI, false)
        val initialKami = if (initialRemember) sp.getString(KEY_SAVED_KAMI, "") ?: "" else ""

        setContent {
            MochiTheme {
                val isDark = isSystemInDarkTheme()

                val bgColor = if (isDark) Color(0xFF141619) else Color(0xFFF2F4F7)
                val titleColor = if (isDark) Color(0xFFFFFFFF) else Color(0xFF1A1C1E)
                val subtitleColor = if (isDark) Color(0xFFA0A6B2) else Color(0xFF757E8A)

                val inputBg = if (isDark) Color(0xFF24282E) else Color(0xFFE4E8ED)
                val inputText = if (isDark) Color(0xFFFFFFFF) else Color(0xFF1C1B1F)
                val inputPlaceholder = if (isDark) Color(0xFF7B8390) else Color(0xFF8A94A0)

                val checkboxTextColor = if (isDark) Color(0xFFFFFFFF) else Color(0xFF1C1B1F)

                val secondaryBtnBg = if (isDark) Color(0xFF2B2F36) else Color(0xFFE1E5EA)
                val secondaryBtnText = if (isDark) Color(0xFFE2E6ED) else Color(0xFF1C2B36)

                val primaryBtnBg = if (isDark) Color(0xFF82B8E5) else Color(0xFF2C5E8A)
                val primaryBtnText = if (isDark) Color(0xFF0F263B) else Color.White

                var kamiText by remember { mutableStateOf(initialKami) }
                var rememberKami by remember { mutableStateOf(initialRemember) }

                var noticeText by remember { mutableStateOf<String?>(null) }
                var updateText by remember { mutableStateOf<String?>(null) }
                var updateUrl by remember { mutableStateOf<String?>(null) }
                var updateMust by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    withFrameNanos { }
                    firstFrame = true

                    fetchNotice { notice -> noticeText = notice }
                    checkUpdate(
                        onLatest = {
                            Toast.makeText(this@MainActivity, "已是最新版本", Toast.LENGTH_SHORT).show()
                            if (initialRemember && initialKami.isNotBlank()) {
                                doLogin(initialKami, isAutoLogin = true)
                            }
                        },
                        onUpdateAvailable = { text, url, must ->
                            updateText = text
                            updateUrl = url
                            updateMust = must
                        }
                    )
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = bgColor
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(bgColor)
                            .padding(horizontal = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(modifier = Modifier.height(80.dp))

                        Text(
                            text = "Om MicTrans",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = titleColor,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "v$EDITION",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = subtitleColor,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(48.dp))

                        MochiTextField(
                            value = kamiText,
                            onValueChange = { kamiText = it },
                            placeholder = "请输入密钥",
                            textStyle = TextStyle(
                                color = inputText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            ),
                            colors = MochiTextFieldDefaults.colors(
                                container = inputBg,
                                content = inputText,
                                placeholder = inputPlaceholder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    rememberKami = !rememberKami
                                    saveRememberPreference(rememberKami, kamiText)
                                }
                                .padding(vertical = 6.dp)
                        ) {
                            MochiCheckbox(
                                checked = rememberKami,
                                onCheckedChange = { checked ->
                                    rememberKami = checked
                                    saveRememberPreference(checked, kamiText)
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "记住密钥",
                                fontSize = 15.sp,
                                color = checkboxTextColor,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            MochiButton(
                                onClick = {
                                    saveRememberPreference(rememberKami, kamiText)
                                    doUnbound(kamiText)
                                },
                                cornerRadius = 12.dp,
                                colors = MochiButtonColors(
                                    container = secondaryBtnBg,
                                    content = secondaryBtnText,
                                    outline = Color.Unspecified,
                                    pressedContainer = secondaryBtnBg.copy(alpha = 0.8f),
                                    glow = Color.Unspecified,
                                    disabledContainer = secondaryBtnBg.copy(alpha = 0.5f),
                                    disabledContent = secondaryBtnText.copy(alpha = 0.5f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text(
                                    text = "解绑",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = secondaryBtnText
                                )
                            }

                            MochiButton(
                                onClick = {
                                    saveRememberPreference(rememberKami, kamiText)
                                    doLogin(kamiText)
                                },
                                cornerRadius = 12.dp,
                                colors = MochiButtonColors(
                                    container = primaryBtnBg,
                                    content = primaryBtnText,
                                    outline = Color.Unspecified,
                                    pressedContainer = primaryBtnBg.copy(alpha = 0.8f),
                                    glow = Color.Unspecified,
                                    disabledContainer = primaryBtnBg.copy(alpha = 0.5f),
                                    disabledContent = primaryBtnText.copy(alpha = 0.5f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text(
                                    text = "登录",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = primaryBtnText
                                )
                            }
                        }

                        Spacer(modifier = Modifier.weight(1f))
                    }

                    noticeText?.let { notice ->
                        AlertDialog(
                            onDismissRequest = { noticeText = null },
                            title = {
                                Text(
                                    text = "公告",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = if (isDark) Color.White else Color(0xFF1A1C1E)
                                )
                            },
                            text = {
                                Text(
                                    text = notice,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = if (isDark) Color(0xFFE2E6ED) else Color(0xFF1C1B1F)
                                )
                            },
                            confirmButton = {
                                TextButton(onClick = { noticeText = null }) {
                                    Text(
                                        text = "朕已阅",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = if (isDark) Color(0xFF82B8E5) else Color(0xFF2C5E8A)
                                    )
                                }
                            },
                            shape = RoundedCornerShape(20.dp),
                            containerColor = if (isDark) Color(0xFF24282E) else Color.White
                        )
                    }

                    updateText?.let { text ->
                        AlertDialog(
                            onDismissRequest = { if (!updateMust) updateText = null },
                            title = {
                                Text(
                                    text = if (updateMust) "有新版本-强制更新" else "有新版本",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = if (isDark) Color.White else Color(0xFF1A1C1E)
                                )
                            },
                            text = {
                                Text(
                                    text = text,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = if (isDark) Color(0xFFE2E6ED) else Color(0xFF1C1B1F)
                                )
                            },
                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        updateUrl?.let { url ->
                                            runCatching {
                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url.trim())).apply {
                                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                }
                                                startActivity(intent)
                                            }.onFailure { e ->
                                                e.printStackTrace()
                                                Toast.makeText(this@MainActivity, "无法调起浏览器，链接：$url", Toast.LENGTH_LONG).show()
                                            }
                                        }
                                    }
                                ) {
                                    Text(
                                        text = "更新",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = if (isDark) Color(0xFF82B8E5) else Color(0xFF2C5E8A)
                                    )
                                }
                            },
                            dismissButton = if (!updateMust) {
                                {
                                    TextButton(onClick = { updateText = null }) {
                                        Text(
                                            text = "取消",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = if (isDark) Color(0xFFA0A6B2) else Color(0xFF757E8A)
                                        )
                                    }
                                }
                            } else null,
                            shape = RoundedCornerShape(20.dp),
                            containerColor = if (isDark) Color(0xFF24282E) else Color.White
                        )
                    }
                }
            }
        }
    }

    private fun saveRememberPreference(isRemember: Boolean, kami: String) {
        val sp = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        if (isRemember) {
            sp.edit().putBoolean(KEY_REMEMBER_KAMI, true).putString(KEY_SAVED_KAMI, kami).apply()
        } else {
            sp.edit().putBoolean(KEY_REMEMBER_KAMI, false).putString(KEY_SAVED_KAMI, "").apply()
        }
    }

    private fun stringToMD5(string: String): String {
        val hash: ByteArray = try {
            MessageDigest.getInstance("MD5").digest(string.toByteArray(StandardCharsets.UTF_8))
        } catch (e: NoSuchAlgorithmException) {
            e.printStackTrace()
            return ""
        }
        val hex = StringBuilder(hash.size * 2)
        for (b in hash) {
            if (b.toInt() and 0xFF < 0x10) hex.append("0")
            hex.append(Integer.toHexString(b.toInt() and 0xFF))
        }
        return hex.toString()
    }

    private fun fetchNotice(onNoticeReceived: (String) -> Unit) {
        Http.get("$WEIURL/api/?id=notice&app=$WEIAID", object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(applicationContext, "数据异常", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val bodyStr = response.body?.string() ?: return
                val WEINotice = Rc4Util.decryRC4(bodyStr, RC4KEY, "UTF-8")
                try {
                    val jsonObject = JSONObject(WEINotice)
                    val code = jsonObject.getString("code")
                    val msg = jsonObject.getString("msg")
                    if (code == "200") {
                        val json = JSONObject(msg)
                        val appGg = json.getString("app_gg")
                        runOnUiThread {
                            onNoticeReceived(appGg)
                        }
                    }
                } catch (e: JSONException) {
                    e.printStackTrace()
                }
            }
        })
    }

    private fun checkUpdate(
        onLatest: () -> Unit,
        onUpdateAvailable: (showText: String, url: String, must: Boolean) -> Unit
    ) {
        Http.get("$WEIURL/api/?id=ini&app=$WEIAID", object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(applicationContext, "数据异常", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val bodyStr = response.body?.string() ?: return
                val WEIINI = Rc4Util.decryRC4(bodyStr, RC4KEY, "UTF-8")
                try {
                    val jsonObject = JSONObject(WEIINI)
                    val code = jsonObject.getString("code")
                    val msg = jsonObject.getString("msg")
                    if (code == "200") {
                        val json = JSONObject(msg)
                        val version = json.getString("version")
                        val appUpdateShow = json.getString("app_update_show")
                        val appUpdateUrl = json.getString("app_update_url")
                        val appUpdateMust = json.getString("app_update_must")
                        runOnUiThread {
                            if (version == EDITION) {
                                onLatest()
                            } else {
                                onUpdateAvailable(appUpdateShow, appUpdateUrl, appUpdateMust == "y")
                            }
                        }
                    }
                } catch (e: JSONException) {
                    e.printStackTrace()
                }
            }
        })
    }

    private fun doUnbound(kami: String) {
        if (kami.isBlank()) {
            Toast.makeText(this, "请输入密钥", Toast.LENGTH_SHORT).show()
            return
        }
        val androidId = Settings.System.getString(contentResolver, Settings.System.ANDROID_ID) ?: ""
        val time = Date().time
        val value = 1 + Math.random() * (10 - 1 + 1) + time
        val sign = stringToMD5("kami=$kami&markcode=$androidId&t=$time&$WEIKEY")
        val dataParam = "data=" + Rc4Util.encryRC4String("kami=$kami&markcode=$androidId&t=$time&sign=$sign&value=$value", RC4KEY, "UTF-8")

        Http.get("$WEIURL/api/?id=kmunmachine&app=$WEIAID&$dataParam", object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(applicationContext, "数据异常", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val bodyStr = response.body?.string() ?: return
                val WEIDATA = Rc4Util.decryRC4(bodyStr, RC4KEY, "UTF-8")
                try {
                    val jsonObject = JSONObject(WEIDATA)
                    val msg = jsonObject.getString("msg")
                    runOnUiThread {
                        Toast.makeText(applicationContext, msg, Toast.LENGTH_SHORT).show()
                    }
                } catch (e: JSONException) {
                    e.printStackTrace()
                }
            }
        })
    }

    private fun doLogin(kami: String, isAutoLogin: Boolean = false) {
        if (kami.isBlank()) {
            if (!isAutoLogin) {
                Toast.makeText(this, "请输入密钥", Toast.LENGTH_SHORT).show()
            }
            return
        }
        val androidId = Settings.System.getString(contentResolver, Settings.System.ANDROID_ID) ?: ""
        val time = Date().time
        val value = 1 + Math.random() * (10 - 1 + 1) + time
        val sign = stringToMD5("kami=$kami&markcode=$androidId&t=$time&$WEIKEY")
        val dataParam = "data=" + Rc4Util.encryRC4String("kami=$kami&markcode=$androidId&t=$time&sign=$sign&value=$value", RC4KEY, "UTF-8")

        Http.get("$WEIURL/api/?id=kmlogon&app=$WEIAID&$dataParam", object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(applicationContext, "数据异常", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val bodyStr = response.body?.string() ?: return
                val WEIDATA = Rc4Util.decryRC4(bodyStr, RC4KEY, "UTF-8")
                try {
                    val jsonObject = JSONObject(WEIDATA)
                    val code = jsonObject.getString("code")
                    val msg = jsonObject.getString("msg")
                    val check = jsonObject.getString("check")
                    val timeStr = jsonObject.getString("time")
                    if (code == DLCODE) {
                        val json = JSONObject(msg)
                        val vip = json.getString("vip")
                        val expectedCheck = stringToMD5(timeStr + WEIKEY + value)
                        if (check == expectedCheck) {
                            runOnUiThread {
                                val intent = Intent(this@MainActivity, com.om.mictrans.MainActivity::class.java)
                                startActivity(intent)
                                finish()

                                val timeVip = GregorianCalendar().apply {
                                    timeInMillis = vip.toLong() * 1000
                                }
                                val TIME_VIP = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                                Toast.makeText(applicationContext, "到期时间：" + TIME_VIP.format(timeVip.time), Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            runOnUiThread {
                                Toast.makeText(applicationContext, "数据异常", Toast.LENGTH_SHORT).show()
                                Log.d("TAG", expectedCheck)
                            }
                        }
                    } else {
                        runOnUiThread {
                            Toast.makeText(applicationContext, msg, Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: JSONException) {
                    runOnUiThread {
                        Toast.makeText(applicationContext, "数据异常", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        })
    }
}
