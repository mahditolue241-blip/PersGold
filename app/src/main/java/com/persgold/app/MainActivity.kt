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
