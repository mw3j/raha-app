package com.raha.islamic.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.raha.islamic.data.Store
import com.raha.islamic.data.directionNameAr
import com.raha.islamic.data.distanceToMakkahKm
import com.raha.islamic.data.qiblaBearing
import com.raha.islamic.data.toArabicDigits
import com.raha.islamic.ui.LocalRahaPalette
import com.raha.islamic.ui.PrimaryButton
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun QiblaScreen(store: Store, onBack: () -> Unit) {
    val p = LocalRahaPalette.current
    val context = LocalContext.current
    var azimuth by remember { mutableStateOf(0f) }
    var locatedTick by remember { mutableStateOf(0) }
    val locate = rememberLocationFetcher(store) { locatedTick++ }
    @Suppress("UNUSED_EXPRESSION") locatedTick

    DisposableEffect(Unit) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnet = sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasGravity = false
        var hasMagnet = false
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ACCELEROMETER -> { System.arraycopy(event.values, 0, gravity, 0, 3); hasGravity = true }
                    Sensor.TYPE_MAGNETIC_FIELD -> { System.arraycopy(event.values, 0, geomagnetic, 0, 3); hasMagnet = true }
                }
                if (hasGravity && hasMagnet) {
                    val r = FloatArray(9)
                    val i = FloatArray(9)
                    if (SensorManager.getRotationMatrix(r, i, gravity, geomagnetic)) {
                        val orient = FloatArray(3)
                        SensorManager.getOrientation(r, orient)
                        var deg = Math.toDegrees(orient[0].toDouble()).toFloat()
                        if (deg < 0) deg += 360f
                        azimuth = deg
                    }
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        if (accel != null) sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
        if (magnet != null) sm.registerListener(listener, magnet, SensorManager.SENSOR_DELAY_UI)
        onDispose { sm.unregisterListener(listener) }
    }

    val bearing = if (store.hasLocation) qiblaBearing(store.savedLat, store.savedLon) else null
    val distance = if (store.hasLocation) distanceToMakkahKm(store.savedLat, store.savedLon) else null
    val needleAngle = bearing?.let { (it - azimuth).toFloat() }

    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Spacer(Modifier.height(4.dp))
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(29.dp)).background(p.primary).padding(20.dp),
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                        }
                        Column {
                            Text("راحة · الصلاة", color = p.gold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("اتجاه القبلة", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                        }
                        Spacer(Modifier.weight(1f))
                        Box(
                            Modifier.size(48.dp).clip(RoundedCornerShape(14.dp))
                                .border(1.dp, p.gold.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.05f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.Explore, contentDescription = null, tint = p.gold, modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Surface(color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("تحديد موقعك", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = p.foreground)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "نستخدم الموقع لحساب اتجاه القبلة والمسافة فقط، ولا نرسله إلى الخادم",
                        fontSize = 12.sp, color = p.mutedText, lineHeight = 19.sp,
                    )
                    Spacer(Modifier.height(10.dp))
                    PrimaryButton("تحديد الموقع", Modifier.fillMaxWidth()) { locate() }
                    if (store.hasLocation) {
                        Spacer(Modifier.height(8.dp))
                        Text("الموقع الحالي: ${store.savedPlace}", fontSize = 12.sp, color = p.primary, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            if (bearing != null && needleAngle != null && distance != null) {
                // البوصلة
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Box(
                        Modifier.size(256.dp).clip(CircleShape)
                            .background(p.card)
                            .border(2.dp, p.primary.copy(alpha = 0.20f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(Modifier.fillMaxSize()) {
                            val cx = size.width / 2
                            val cy = size.height / 2
                            val r = size.minDimension / 2 - 14.dp.toPx()
                            // علامات الاتجاهات تدور مع سمْت الهاتف
                            val labels = listOf(0f to "شمال", 90f to "شرق", 180f to "جنوب", 270f to "غرب")
                            labels.forEach { (deg, _) ->
                                val ang = Math.toRadians((deg - azimuth).toDouble())
                                val x = cx + (r * sin(ang)).toFloat()
                                val y = cy - (r * cos(ang)).toFloat()
                                drawCircle(color = Color(0xFF9CA3AF), radius = 3.dp.toPx(), center = Offset(x, y))
                            }
                            // إبرة القبلة: النصف العلوي بلون أساسي والسفلي باهت
                            rotate(degrees = needleAngle, pivot = Offset(cx, cy)) {
                                drawLine(
                                    color = Color(0xFF0D2321), start = Offset(cx, cy),
                                    end = Offset(cx, cy - r), strokeWidth = 6.dp.toPx(),
                                )
                                drawLine(
                                    color = Color(0xFF9CA3AF), start = Offset(cx, cy),
                                    end = Offset(cx, cy + r), strokeWidth = 6.dp.toPx(),
                                )
                                drawCircle(color = Color(0xFFD4A373), radius = 10.dp.toPx(), center = Offset(cx, cy - r))
                            }
                            drawCircle(color = Color(0xFFD4A373), radius = 7.dp.toPx(), center = Offset(cx, cy))
                            drawCircle(color = Color(0xFF0D2321), radius = 3.dp.toPx(), center = Offset(cx, cy))
                        }
                        Text(
                            "القبلة", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = p.goldDark,
                            modifier = Modifier.align(Alignment.TopCenter).padding(top = 26.dp)
                                .clip(RoundedCornerShape(50)).background(p.gold.copy(alpha = 0.18f))
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row {
                    Surface(color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp, modifier = Modifier.weight(1f)) {
                        Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("الاتجاه من الشمال", fontSize = 11.sp, color = p.mutedText)
                            Spacer(Modifier.height(4.dp))
                            Text("${bearing.roundToInt().toArabicDigits()}°", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = p.foreground)
                            Text(directionNameAr(bearing), fontSize = 12.sp, color = p.primary, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.size(12.dp))
                    Surface(color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp, modifier = Modifier.weight(1f)) {
                        Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("المسافة إلى مكة", fontSize = 11.sp, color = p.mutedText)
                            Spacer(Modifier.height(4.dp))
                            Text("${distance.roundToInt().toArabicDigits()} كم", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = p.foreground)
                            Text("خط مستقيم", fontSize = 12.sp, color = p.mutedText)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Surface(color = p.card, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text("مستشعر اتجاه الهاتف", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = p.foreground)
                        Text(
                            "حرّك الهاتف على شكل ٨ لمعايرة البوصلة إن بدا الاتجاه غير دقيق.",
                            fontSize = 12.sp, color = p.mutedText, lineHeight = 19.sp,
                        )
                    }
                }
            } else {
                Box(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                        .border(1.dp, p.border, RoundedCornerShape(16.dp))
                        .background(p.surfaceMuted).padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = p.mutedText, modifier = Modifier.size(32.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("حدّد موقعك أولاً لعرض اتجاه القبلة والمسافة.", fontSize = 13.sp, color = p.mutedText)
                    }
                }
            }
            Spacer(Modifier.height(90.dp))
        }
    }
}
