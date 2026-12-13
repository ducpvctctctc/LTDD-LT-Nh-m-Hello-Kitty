package com.thuvienlasach.khachhang.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thuvienlasach.khachhang.network.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

private val coverCache = object : LruCache<String, Bitmap>(12) {}

@Composable
fun BookCover(path: String?, modifier: Modifier = Modifier) {
    val url = ApiService.imageUrl(path)
    var image by remember(url) { mutableStateOf(url?.let { coverCache.get(it) }) }
    LaunchedEffect(url) {
        if (url != null && image == null) {
            image = withContext(Dispatchers.IO) {
                try {
                    val conn = URL(url).openConnection() as HttpURLConnection
                    try {
                        conn.connectTimeout = 7000
                        conn.readTimeout = 7000
                        if (conn.responseCode !in 200..299) null else {
                            val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
                            conn.inputStream.use { BitmapFactory.decodeStream(it, null, opts) }
                        }
                    } finally { conn.disconnect() }
                } catch (_: Exception) { null }
            }
            image?.let { coverCache.put(url, it) }
        }
    }
    Box(modifier = modifier.clip(RoundedCornerShape(12.dp)).background(Color(0xFF176854)), contentAlignment = Alignment.Center) {
        if (image == null) Icon(Icons.Default.MenuBook, contentDescription = "Ảnh bìa sách", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(32.dp))
        else Image(bitmap = image!!.asImageBitmap(), contentDescription = "Ảnh bìa sách", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
    }
}
