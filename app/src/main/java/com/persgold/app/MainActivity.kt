
package com.persgold.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalLayoutDirection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

private const val SUPABASE_URL =
    "https://arqvymfoprzpwqiacdxl.supabase.co"

private const val SUPABASE_KEY =
    "sb_publishable_wh5nu5QD9T_3dKXMj2JH7w_JjxoayfQ"

private val Red = Color(0xFFC60048)
private val Pink = Color(0xFFFFE8F0)
private val Dark = Color(0xFF30242A)
private val Muted = Color(0xFF887780)
private val White = Color.White

data class MatchResult(
    val id: String,
    val week: Int,
    val home: String,
    val away: String,
    val homeScore: Int,
    val awayScore: Int
)

data class LeagueTeam(
    val id: String,
    val position: Int,
    val name: String,
    val played: Int,
    val wins: Int,
    val draws: Int,
    val losses: Int,
    val goalsFor: Int,
    val goalsAgainst: Int,
    val goalDifference: Int,
    val points: Int
)

data class NextMatch(
    val opponent: String,
    val date: String,
    val time: String,
    val stadium: String
)

private suspend fun fetchTable(
    table: String,
    query: String = ""
): JSONArray = withContext(Dispatchers.IO) {
    val url = URL("$SUPABASE_URL/rest/v1/$table?select=*${query}")
    val connection = url.openConnection() as HttpURLConnection

    try {
        connection.requestMethod = "GET"
        connection.setRequestProperty("apikey", SUPABASE_KEY)
        connection.setRequestProperty(
            "Authorization",
            "Bearer $SUPABASE_KEY"
        )
        connection.setRequestProperty("Accept", "application/json")
        connection.connectTimeout = 15000
        connection.readTimeout = 15000

        val code = connection.responseCode

        val stream = if (code in 200..299) {
            connection.inputStream
        } else {
            connection.errorStream
        }

        val response = stream.bufferedReader().use { it.readText() }

        if (code !in 200..299) {
            throw Exception("خطای سرور: $code")
        }

        JSONArray(response)
    } finally {
        connection.disconnect()
    }
}

private fun JSONArray.stringValue(index: Int, key: String): String {
    val obj = getJSONObject(index)
    return if (obj.isNull(key)) "" else obj.optString(key, "")
}

private fun JSONArray.intValue(index: Int, key: String): Int =
    getJSONObject(index).optInt(key, 0)

private suspend fun loadResults(): List<MatchResult> {
    val data = fetchTable(
        "match_results",
        "&order=week_number.desc,id.desc"
    )

    if (data.length() == 0) return emptyList()

    val latestWeek = data.intValue(0, "week_number")

    return (0 until data.length())
        .map { i ->
            MatchResult(
                id = data.stringValue(i, "id"),
                week = data.intValue(i, "week_number"),
                home = data.stringValue(i, "home_team"),
                away = data.stringValue(i, "away_team"),
                homeScore = data.intValue(i, "home_score"),
                awayScore = data.intValue(i, "away_score")
            )
        }
        .filter { it.week == latestWeek }
}

private suspend fun loadTeams(): List<LeagueTeam> {
    val data = fetchTable(
        "league_teams",
        "&order=position.asc"
    )

    return (0 until data.length()).map { i ->
        LeagueTeam(
            id = data.stringValue(i, "id"),
            position = data.intValue(i, "position"),
            name = data.stringValue(i, "team_name"),
            played = data.intValue(i, "played"),
            wins = data.intValue(i, "wins"),
            draws = data.intValue(i, "draws"),
            losses = data.intValue(i, "losses"),
            goalsFor = data.intValue(i, "goals_for"),
            goalsAgainst = data.intValue(i, "goals_against"),
            goalDifference = data.intValue(i, "goal_difference"),
            points = data.intValue(i, "points")
        )
    }
}

private suspend fun loadNextMatch(): NextMatch? {
    val data = fetchTable(
        "next_match",
        "&order=updated_at.desc&limit=1"
    )

    if (data.length() == 0) return null

    return NextMatch(
        opponent = data.stringValue(0, "opponent"),
        date = data.stringValue(0, "match_date"),
        time = data.stringValue(0, "match_time"),
        stadium = data.stringValue(0, "stadium")
    )
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Rtl
            ) {
                PersGoldApp()
            }
        }
    }
}

@Composable
fun PersGoldApp() {
    var page by remember { mutableStateOf("home") }
    val context = LocalContext.current

    BackHandler(page != "home") {
        page = when (page) {
            "results", "table" -> "league"
            else -> "home"
        }
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Red,
            background = Color(0xFFFFF8FA),
            surface = White
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFFFFF8FA)
        ) {
            when (page) {
                "home" -> HomeScreen(
                    onNews = {
                        context.startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://rubika.ir/PersGold")
                            )
                        )
                    },
                    onLeague = { page = "league" },
                    onFixtures = { page = "fixtures" },
                    onPrize = {
                        context.startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://rubika.ir/PersGold/BJJBACGIFIGBFCFJ")
                            )
                        )
                    },
                    onChannel = {
                        context.startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://rubika.ir/PersGold")
                            )
                        )
                    }
                )

                "league" -> LeagueScreen(
                    onBack = { page = "home" },
                    onResults = { page = "results" },
                    onTable = { page = "table" }
                )

                "results" -> ResultsScreen(
                    onBack = { page = "league" }
                )

                "table" -> TableScreen(
                    onBack = { page = "league" }
                )

                "fixtures" -> FixturesScreen(
                    onBack = { page = "home" }
                )
            }
        }
    }
}

@Composable
fun HomeScreen(
    onNews: () -> Unit,
    onLeague: () -> Unit,
    onFixtures: () -> Unit,
    onChannel: () -> Unit,
    onPrize: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF8FA))
            .padding(horizontal = 20.dp)
            .verticalScroll(
                androidx.compose.foundation.rememberScrollState()
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(35.dp))

        Text(
            "PersGold",
            fontSize = 34.sp,
            color = Red,
            fontWeight = FontWeight.Black
        )

        Text(
            "رسانه خبری هواداران پرسپولیس",
            fontSize = 15.sp,
            color = Dark,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(22.dp))

        Text(
            "به پرس‌گلد خوش آمدید ❤️",
            fontSize = 18.sp,
            color = Red,
            fontWeight = FontWeight.Bold
        )

        Text(
            "همراه همیشگی هواداران سرخ",
            fontSize = 13.sp,
            color = Muted
        )

        Spacer(Modifier.height(25.dp))

        HomeCard(
            "اخبار باشگاه",
            "جدیدترین اخبار پرسپولیس",
            Icons.Default.Newspaper,
            onNews
        )

        HomeCard(
            "نتایج و جدول لیگ",
            "نتایج مسابقات و جایگاه تیم‌ها",
            Icons.Default.EmojiEvents,
            onLeague
        )

        HomeCard(
            "بازی‌های پیش رو",
            "زمان و جزئیات مسابقه بعدی",
            Icons.Default.CalendarMonth,
            onFixtures
        )

        HomeCard(
            "کانال پرس‌گلد در روبیکا",
            "همراه ما در رسانه روبیکا",
            Icons.Default.Send,
            onChannel
        )

        HomeCard(
            "دریافت جایزه",
            "مسابقه با جایزه بلیط بازی های پرسپولیس",
            Icons.Default.CardGiftcard,
            onPrize
        )

        Spacer(Modifier.height(25.dp))

        Text(
            "❤️ پرسپولیس، عشق بی‌پایان",
            color = Red,
            fontSize = 13.sp
        )

        Spacer(Modifier.height(20.dp))
    }
}

@Composable
fun HomeCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                null,
                tint = Red,
                modifier = Modifier.size(34.dp)
            )

            Spacer(Modifier.width(14.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    color = Dark,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    subtitle,
                    color = Muted,
                    fontSize = 12.sp
                )
            }

            Icon(
                Icons.Default.ChevronLeft,
                null,
                tint = Red
            )
        }
    }
}

@Composable
fun PageHeader(
    title: String,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(White)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Default.ArrowForward,
            contentDescription = "بازگشت",
            tint = Red,
            modifier = Modifier
                .clickable { onBack() }
                .size(27.dp)
        )

        Spacer(Modifier.width(12.dp))

        Text(
            title,
            color = Red,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun LeagueScreen(
    onBack: () -> Unit,
    onResults: () -> Unit,
    onTable: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        PageHeader("نتایج و جدول لیگ", onBack)

        Column(Modifier.padding(18.dp)) {
            HomeCard(
                "نتایج مسابقات",
                "نتایج آخرین هفته لیگ برتر",
                Icons.Default.SportsSoccer,
                onResults
            )

            HomeCard(
                "جدول لیگ برتر",
                "مشاهده جایگاه تیم‌ها",
                Icons.Default.Leaderboard,
                onTable
            )
        }
    }
}

@Composable
fun ResultsScreen(onBack: () -> Unit) {
    var results by remember {
        mutableStateOf<List<MatchResult>>(emptyList())
    }

    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()

    suspend fun refresh() {
        loading = true
        error = ""

        try {
            results = loadResults()
        } catch (e: Exception) {
            error = e.message ?: "خطا در دریافت اطلاعات"
        }

        loading = false
    }

    LaunchedEffect(Unit) {
        refresh()
    }

    Column(Modifier.fillMaxSize()) {
        PageHeader("نتایج آخرین هفته", onBack)

        when {
            loading -> LoadingMessage()

            error.isNotEmpty() -> ErrorMessage(error) {
                scope.launch {
                    refresh()
                }
            }

            results.isEmpty() -> EmptyMessage(
                "هنوز نتیجه‌ای ثبت نشده است."
            )

            else -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        "نتایج هفته ${results.first().week}",
                        color = Red,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                }

                items(results) { match ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = White
                        ),
                        shape = RoundedCornerShape(15.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(15.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                match.home,
                                Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                fontSize = 13.sp
                            )

                            Text(
                                "${match.homeScore} - ${match.awayScore}",
                                color = Red,
                                fontWeight = FontWeight.Black,
                                fontSize = 19.sp
                            )

                            Text(
                                match.away,
                                Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

/* جدول فشرده ۱۸ تیمی بدون اسکرول */

@Composable
fun TableScreen(onBack: () -> Unit) {
    var teams by remember {
        mutableStateOf<List<LeagueTeam>>(emptyList())
    }

    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        try {
            teams = loadTeams()
        } catch (e: Exception) {
            error = e.message ?: "خطا در دریافت جدول"
        }

        loading = false
    }

    Column(Modifier.fillMaxSize()) {
        PageHeader("جدول لیگ برتر", onBack)

        when {
            loading -> LoadingMessage()

            error.isNotEmpty() -> Text(
                error,
                color = Red,
                modifier = Modifier.padding(18.dp)
            )

            teams.isEmpty() -> EmptyMessage(
                "هنوز تیمی در جدول ثبت نشده است."
            )

            else -> BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp, vertical = 3.dp)
            ) {
                val rowHeight = ((maxHeight - 42.dp) / 18)
                    .coerceIn(20.dp, 34.dp)

                val weights = listOf(
                    0.55f, 1.85f, 0.65f, 0.58f, 0.72f,
                    0.58f, 0.68f, 0.78f, 0.65f, 0.75f
                )

                val headings = listOf(
                    "رتبه",
                    "تیم",
                    "بازی",
                    "برد",
                    "مساوی",
                    "باخت",
                    "گل‌زده",
                    "گل‌خورده",
                    "تفاضل",
                    "امتیاز"
                )

                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp)
                            .background(
                                Pink,
                                RoundedCornerShape(
                                    topStart = 9.dp,
                                    topEnd = 9.dp
                                )
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        headings.forEachIndexed { index, heading ->
                            CompactTableCell(
                                value = heading,
                                modifier = Modifier.weight(weights[index]),
                                fontSize = 7.sp,
                                color = Red,
                                bold = true,
                                maxLines = 2
                            )
                        }
                    }

                    teams.take(18).forEachIndexed { index, team ->
                        val values = listOf(
                            "${team.position}",
                            team.name,
                            "${team.played}",
                            "${team.wins}",
                            "${team.draws}",
                            "${team.losses}",
                            "${team.goalsFor}",
                            "${team.goalsAgainst}",
                            "${team.goalDifference}",
                            "${team.points}"
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(rowHeight)
                                .background(
                                    if (index % 2 == 0) {
                                        White
                                    } else {
                                        Color(0xFFFFF4F7)
                                    }
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            values.forEachIndexed { cellIndex, value ->
                                CompactTableCell(
                                    value = value,
                                    modifier = Modifier.weight(weights[cellIndex]),
                                    fontSize = if (cellIndex == 1) {
                                        8.sp
                                    } else {
                                        8.sp
                                    },
                                    color = if (cellIndex == 9) Red else Dark,
                                    bold = cellIndex == 9,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CompactTableCell(
    value: String,
    modifier: Modifier = Modifier,
    fontSize: androidx.compose.ui.unit.TextUnit = 8.sp,
    color: Color = Dark,
    bold: Boolean = false,
    maxLines: Int = 2
) {
    Box(
        modifier = modifier.padding(horizontal = 1.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = value,
            color = color,
            fontSize = fontSize,
            fontWeight = if (bold) {
                FontWeight.Bold
            } else {
                FontWeight.Medium
            },
            textAlign = TextAlign.Center,
            maxLines = maxLines,
            softWrap = true,
            overflow = TextOverflow.Clip,
            lineHeight = 9.sp
        )
    }
}

@Composable
fun FixturesScreen(onBack: () -> Unit) {
    var match by remember {
        mutableStateOf<NextMatch?>(null)
    }

    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        try {
            match = loadNextMatch()
        } catch (e: Exception) {
            error = e.message ?: "خطا در دریافت بازی"
        }

        loading = false
    }

    Column(Modifier.fillMaxSize()) {
        PageHeader("بازی پیش رو", onBack)

        when {
            loading -> LoadingMessage()

            error.isNotEmpty() -> Text(
                error,
                color = Red,
                modifier = Modifier.padding(18.dp)
            )

            match == null -> EmptyMessage(
                "هنوز بازی آینده‌ای ثبت نشده است."
            )

            else -> {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = White
                    ),
                    elevation = CardDefaults.cardElevation(3.dp)
                ) {
                    Column(
                        Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "مسابقه بعدی پرسپولیس",
                            color = Red,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(20.dp))

                        Text(
                            "پرسپولیس",
                            fontSize = 23.sp,
                            color = Red,
                            fontWeight = FontWeight.Black
                        )

                        Text("در برابر", color = Muted)

                        Text(
                            match!!.opponent,
                            fontSize = 21.sp,
                            color = Dark,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(22.dp))

                        FixtureInfo("تاریخ", match!!.date)
                        FixtureInfo("ساعت", match!!.time)
                        FixtureInfo("ورزشگاه", match!!.stadium)
                    }
                }
            }
        }
    }
}

@Composable
fun FixtureInfo(label: String, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Muted)

        Text(
            value.ifBlank { "اعلام نشده" },
            color = Dark,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun LoadingMessage() {
    Box(
        Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = Red)
    }
}

@Composable
fun EmptyMessage(message: String) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            message,
            color = Muted,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ErrorMessage(
    message: String,
    retry: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            message,
            color = Red,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = retry,
            colors = ButtonDefaults.buttonColors(
                containerColor = Red
            )
        ) {
            Text("تلاش دوباره")
        }
    }
}
