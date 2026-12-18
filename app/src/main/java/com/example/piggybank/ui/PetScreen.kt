package com.example.piggybank.ui
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun <Coins, Feed, Owned> PetScreen(coins: Coins, feedCount: Feed, owned: Owned, onFeed: () -> Unit, onBuy: (String, Int) -> Unit, onBack: () -> Unit) {
    val items = listOf(Triple("hat","Цилиндр","🎩" to 35),Triple("glasses","Очки","🕶️" to 25),Triple("bow","Бантик","🎀" to 20),Triple("crown","Корона","👑" to 60))
    Column(Modifier.fillMaxSize().background(Color(0xFFF3F7FF)).verticalScroll(rememberScrollState()).padding(horizontal=18.dp,vertical=12.dp),horizontalAlignment=Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween) {
            TextButton(onClick=onBack) { Text("← Назад",color=Color(0xFF3478F6),fontSize=17.sp) }
            Text("🪙  $coins",color=Color(0xFF3478F6),fontWeight=FontWeight.Bold,fontSize=19.sp)
        }
        Card(Modifier.fillMaxWidth().padding(top=8.dp),shape=RoundedCornerShape(30.dp),colors=CardDefaults.cardColors(containerColor=Color(0xFF4D91F4))) {
            Column(Modifier.fillMaxWidth().padding(horizontal=18.dp,vertical=20.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                Text("ТВОЙ ВИРТУАЛЬНЫЙ ДРУГ",color=Color.White.copy(alpha=.9f),fontSize=13.sp,fontWeight=FontWeight.Bold,letterSpacing=2.sp)
                PiggyCharacter(Modifier.fillMaxWidth().height(270.dp).padding(top=4.dp))
                Text("Пинки",color=Color.White,fontSize=34.sp,fontWeight=FontWeight.ExtraBold)
                Text("Уровень 1 · Лучший друг накоплений",color=Color.White.copy(alpha=.92f),fontSize=15.sp)
                Spacer(Modifier.height(18.dp))
                LinearProgressIndicator(progress={0f},modifier=Modifier.fillMaxWidth().height(9.dp),color=Color(0xFFFFA99D),trackColor=Color.White.copy(alpha=.35f))
                Text("$feedCount / 5 кормлений до следующего уровня",color=Color.White.copy(alpha=.9f),modifier=Modifier.padding(top=8.dp),fontSize=14.sp)
            }
        }
        Card(Modifier.fillMaxWidth().padding(top=16.dp),shape=RoundedCornerShape(26.dp),colors=CardDefaults.cardColors(containerColor=Color.White)) {
            Column(Modifier.padding(20.dp)) {
                Text("🍎 Пора перекусить!",color=Color(0xFF18304F),fontSize=23.sp,fontWeight=FontWeight.Bold)
                Text("Покорми Пинки за 10 игровых монет. Монеты можно получать за пополнения и выполнение заданий.",color=Color(0xFF7C899B),fontSize=15.sp,modifier=Modifier.padding(top=10.dp,bottom=16.dp),lineHeight=22.sp)
                Button(onClick=onFeed,modifier=Modifier.fillMaxWidth().height(58.dp),shape=RoundedCornerShape(18.dp)) { Text("🍎 Покормить · 10 монет",fontSize=17.sp,fontWeight=FontWeight.Bold) }
                Text("Пинки уже съел угощений: $feedCount",color=Color(0xFF7C899B),modifier=Modifier.padding(top=14.dp))
            }
        }
        Row(Modifier.fillMaxWidth().padding(top=22.dp,bottom=10.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween) {
            Text("Магазин Пинки",color=Color(0xFF18304F),fontSize=25.sp,fontWeight=FontWeight.ExtraBold); Text("🎁",fontSize=28.sp)
        }
        Text("Украшения покупаются за игровые монеты",color=Color(0xFF7C899B),modifier=Modifier.fillMaxWidth().padding(bottom=10.dp))
        items.forEach { item ->
            Card(Modifier.fillMaxWidth().padding(vertical=6.dp),shape=RoundedCornerShape(22.dp),colors=CardDefaults.cardColors(containerColor=Color.White)) {
                Row(Modifier.fillMaxWidth().padding(15.dp),verticalAlignment=Alignment.CenterVertically) {
                    Text(item.third.first,fontSize=31.sp,modifier=Modifier.padding(end=15.dp))
                    Column(Modifier.weight(1f)) {
                        Text(item.second,color=Color(0xFF18304F),fontWeight=FontWeight.Bold,fontSize=18.sp)
                        Text("Украшение для Пинки",color=Color(0xFF7C899B),fontSize=13.sp)
                        Text("🪙 ${item.third.second}",color=Color(0xFF9B7735),fontWeight=FontWeight.Bold,modifier=Modifier.padding(top=4.dp))
                    }
                    Button(onClick={onBuy(item.first,item.third.second)},shape=RoundedCornerShape(14.dp)) { Text("Купить") }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
