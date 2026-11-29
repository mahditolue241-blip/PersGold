
package com.persgold.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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

@Composable
fun PersGoldApp() {
    val context = LocalContext.current

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .padding(top = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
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
                colors = CardDefaults.cardColors(
                    containerColor = Pink
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "به پرزگلد خوش آمدید ❤️",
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
                onClick = {
                    // بخش اخبار در مرحله بعد اضافه می‌شود
                }
            )

            HomeCard(
                title = "نتایج و جدول لیگ",
                subtitle = "نتایج مسابقات و جایگاه تیم‌ها",
                icon = Icons.Default.EmojiEvents,
                onClick = {
                    // بخش جدول در مرحله بعد اضافه می‌شود
                }
            )

            HomeCard(
                title = "بازی‌های پیش رو",
                subtitle = "برنامه مسابقات پرسپولیس",
                icon = Icons.Default.CalendarMonth,
                onClick = {
                    // بخش مسابقات در مرحله بعد اضافه می‌شود
                }
            )

            HomeCard(
                title = "کانال رسمی پرزگلد",
                subtitle = "عضویت در کانال روبیکا",
                icon = Icons.Default.Campaign,
                onClick = {
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://rubika.ir/PersGold")
                    )
                    context.startActivity(intent)
                }
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "با عشق به پرسپولیس ❤️",
                color = Red,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 20.dp)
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
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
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
                    .background(
                        Pink,
                        RoundedCornerShape(14.dp)
                    ),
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

            Column(
                modifier = Modifier.weight(1f)
            ) {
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
