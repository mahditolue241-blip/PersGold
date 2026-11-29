
package com.persgold.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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

private val Red = Color(0xFFCE1744)
private val Pink = Color(0xFFFFE8EF)
private val Dark = Color(0xFF29232A)
private val Background = Color(0xFFFFFAFC)

private val teams = listOf(
    "آلومینیوم اراک",
    "استقلال تهران",
    "استقلال خوزستان",
    "پرسپولیس",
    "پیکان تهران",
    "تراکتور تبریز",
    "چادرملو اردکان",
    "نساجی مازندران",
    "ملوان بندرانزلی",
    "خیبر خرم‌آباد",
    "ذوب‌آهن اصفهان",
    "سپاهان اصفهان",
    "شمس‌آذر قزوین",
    "صنعت نفت آبادان",
    "فجر سپاسی شیراز",
    "فولاد خوزستان",
    "گل‌گهر سیرجان",
    "مس شهربابک"
)

@Composable
fun PersGoldApp() {
    val context = LocalContext.current
    var page by remember { mutableStateOf("home") }

    BackHandler(enabled = page != "home") {
        page = when (page) {
            "league" -> "home"
            "results", "table" -> "league"
            else -> "home"
        }
    }

    fun openRubika() {
        val intent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://rubika.ir/PersGold")
        )
        context.startActivity(intent)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 30.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (page == "home") {
                HomeScreen(
                    onNewsClick = { openRubika() },
                    onLeagueClick = { page = "league" },
                    onFixturesClick = { page = "fixtures" },
                    onChannelClick = { openRubika() }
                )
            } else {
                PageHeader(
                    title = when (page) {
                        "league" -> "نتایج و جدول لیگ"
                        "results" -> "نتایج آخرین هفته"
                        "table" -> "جدول لیگ برتر"
                        "fixtures" -> "بازی‌های پیش رو"
                        else -> "پرس‌گلد"
                    },
                    onBack = {
                        page = when (page) {
                            "results", "table" -> "league"
                            else -> "home"
                        }
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                when (page) {
                    "league" -> LeagueScreen(
                        onResultsClick = { page = "results" },
                        onTableClick = { page = "table" }
                    )
                    "results" -> ResultsScreen()
                    "table" -> TableScreen()
                    "fixtures" -> FixturesScreen()
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "با عشق به پرسپولیس ❤️",
                color = Red,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun HomeScreen(
    onNewsClick: () -> Unit,
    onLeagueClick: () -> Unit,
    onFixturesClick: () -> Unit,
    onChannelClick: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Default.EmojiEvents,
            contentDescription = null,
            tint = Red,
            modifier = Modifier.size(38.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "PersGold",
            fontSize = 30.sp,
            fontWeight = FontWeight.Black,
            color = Red
        )
    }

    Spacer(modifier = Modifier.height(8.dp))

    Text(
        text = "رسانه خبری هواداران پرسپولیس",
        fontSize = 15.sp,
        color = Dark,
        fontWeight = FontWeight.Bold
    )

    Spacer(modifier = Modifier.height(26.dp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Pink)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "به پرس‌گلد خوش آمدید ❤️",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = Red
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "همراه همیشگی هواداران سرخ‌پوش",
                fontSize = 14.sp,
                color = Dark
            )
        }
    }

    Spacer(modifier = Modifier.height(22.dp))

    HomeCard(
        title = "اخبار باشگاه",
        subtitle = "آخرین خبرها و حواشی پرسپولیس",
        icon = Icons.Default.Newspaper,
        onClick = onNewsClick
    )

    HomeCard(
        title = "نتایج و جدول لیگ",
        subtitle = "نتایج مسابقات و جایگاه تیم‌ها",
        icon = Icons.Default.EmojiEvents,
        onClick = onLeagueClick
    )

    HomeCard(
        title = "بازی‌های پیش رو",
        subtitle = "برنامه مسابقات پرسپولیس",
        icon = Icons.Default.CalendarMonth,
        onClick = onFixturesClick
    )

    HomeCard(
        title = "کانال رسمی پرس‌گلد",
        subtitle = "عضویت در کانال روبیکا",
        icon = Icons.Default.Campaign,
        onClick = onChannelClick
    )
}

@Composable
fun PageHeader(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "بازگشت",
                tint = Red
            )
        }
        Text(
            text = title,
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = Red
        )
    }
}

@Composable
fun LeagueScreen(
    onResultsClick: () -> Unit,
    onTableClick: () -> Unit
) {
    HomeCard(
        title = "نتایج مسابقات",
        subtitle = "نتایج کامل آخرین هفته لیگ",
        icon = Icons.Default.SportsScore,
        onClick = onResultsClick
    )

    HomeCard(
        title = "جدول لیگ برتر",
        subtitle = "جدول رده‌بندی ۱۸ تیم لیگ",
        icon = Icons.Default.EmojiEvents,
        onClick = onTableClick
    )
}

@Composable
fun ResultsScreen() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "نتایج آخرین هفته لیگ",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = Red
        )

        Spacer(modifier = Modifier.height(18.dp))

        InfoCard(
            title = "نتایج مسابقات",
            message = "هنوز نتیجه‌ای ثبت نشده است. پس از ثبت نتایج آخرین هفته توسط مدیر، تمام مسابقات این هفته در این قسمت نمایش داده می‌شوند."
        )
    }
}

@Composable
fun TableScreen() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "جدول لیگ برتر ایران",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = Red
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "جدول اختصاصی پرس‌گلد",
            fontSize = 13.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(16.dp))

        val headers = listOf(
            "تیم", "بازی", "برد", "مساوی",
            "باخت", "گل زده", "گل خورده",
            "تفاضل", "امتیاز"
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .background(Pink, RoundedCornerShape(12.dp))
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            headers.forEach { header ->
                Text(
                    text = header,
                    modifier = Modifier.width(
                        if (header == "تیم") 125.dp else 66.dp
                    ),
                    color = Red,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        teams.forEach { team ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 7.dp),
                shape = RoundedCornerShape(13.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (team == "پرسپولیس") Pink
                    else Color.White
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = team,
                        modifier = Modifier.width(125.dp),
                        color = if (team == "پرسپولیس") Red else Dark,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )

                    repeat(8) {
                        Text(
                            text = "—",
                            modifier = Modifier.width(66.dp),
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "آمار و رتبه‌بندی پس از ثبت نتایج مسابقات محاسبه می‌شود.",
            fontSize = 12.sp,
            color = Color.Gray
        )
    }
}

@Composable
fun FixturesScreen() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "بازی بعدی پرسپولیس",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = Red
        )

        Spacer(modifier = Modifier.height(18.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "پرسپولیس",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Red
                    )
                    Text(
                        text = "VS",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Dark
                    )
                    Text(
                        text = "حریف",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Dark
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
                HorizontalDivider(color = Pink)

                MatchInfoRow("تاریخ", "هنوز ثبت نشده")
                MatchInfoRow("ساعت", "هنوز ثبت نشده")
                MatchInfoRow("استادیوم", "هنوز ثبت نشده")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "اطلاعات مسابقه از پنل مدیریت به‌روزرسانی خواهد شد.",
            fontSize = 12.sp,
            color = Color.Gray
        )
    }
}

@Composable
fun MatchInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = Color.Gray, fontSize = 14.sp)
        Text(
            text = value,
            color = Dark,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun InfoCard(title: String, message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Pink)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = Red
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = message,
                fontSize = 14.sp,
                color = Dark,
                lineHeight = 24.sp
            )
        }
    }
}

@Composable
fun HomeCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Pink, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Red,
                    modifier = Modifier.size(27.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Dark
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronLeft,
                contentDescription = null,
                tint = Red
            )
        }
    }
}
