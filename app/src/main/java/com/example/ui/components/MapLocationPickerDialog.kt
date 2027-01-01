package com.example.ui.components

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.data.prayer.CityOption
import com.example.data.prayer.IslamicCities
import com.example.data.prayer.PrayerTimeCalculator
import com.example.data.prayer.PrayerType
import com.example.permissions.AppPermissionHelper
import java.util.Locale
import java.util.TimeZone

private class MapJsBridge(
    private val onCoordinatesChanged: (Double, Double) -> Unit
) {
    @JavascriptInterface
    fun onMapTapped(lat: Double, lng: Double) {
        onCoordinatesChanged(lat, lng)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MapLocationPickerDialog(
    initialLatitude: Double,
    initialLongitude: Double,
    initialName: String,
    onDismiss: () -> Unit,
    onSaveLocation: (latitude: Double, longitude: Double, name: String, timeZoneId: String) -> Unit
) {
    val context = LocalContext.current
    var lat by remember { mutableDoubleStateOf(initialLatitude) }
    var lon by remember { mutableDoubleStateOf(initialLongitude) }
    var latInput by remember { mutableStateOf(String.format(Locale.US, "%.5f", initialLatitude)) }
    var lonInput by remember { mutableStateOf(String.format(Locale.US, "%.5f", initialLongitude)) }
    var locName by remember { mutableStateOf(initialName.ifBlank { "موقعي على الخريطة" }) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val previewSchedule = remember(lat, lon, locName) {
        val nearest = IslamicCities.nearestByCoordinates(lat, lon)
        val tempCity = CityOption(
            id = "preview",
            nameAr = locName,
            countryAr = "",
            latitude = lat,
            longitude = lon,
            timeZoneId = TimeZone.getDefault().id,
            defaultMethod = nearest.defaultMethod
        )
        PrayerTimeCalculator.calculateSchedule(tempCity, nearest.defaultMethod)
    }

    LaunchedEffect(lat, lon) {
        latInput = String.format(Locale.US, "%.5f", lat)
        lonInput = String.format(Locale.US, "%.5f", lon)
        webViewRef?.evaluateJavascript("if (window.movePin) window.movePin($lat, $lon);", null)
    }

    val gpsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val coords = AppPermissionHelper.getLastKnownCoordinates(context)
            if (coords != null) {
                lat = coords.first
                lon = coords.second
                val nearest = IslamicCities.nearestByCoordinates(lat, lon)
                locName = "موقعي الدقيق (${nearest.nameAr})"
                statusText = "تم التقاط إحداثيات موقعك الحقيقي بنجاح."
            } else {
                statusText = "تعذر الحصول على إشارة GPS حالياً، اضغط على الخريطة لتحديد موقعك يدوياً."
            }
        } else {
            statusText = "يمكنك النقر مباشرة على الخريطة لتحديد موقعك الدقيق دون إذن GPS."
        }
    }

    val leafletHtml = remember {
        """
        <!DOCTYPE html>
        <html dir="rtl">
        <head>
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no"/>
          <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css"/>
          <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
          <style>
            html, body, #map { height: 100%; width: 100%; margin: 0; padding: 0; background: #e8efe8; }
            .hint { position: fixed; top: 8px; left: 8px; right: 8px; z-index: 999; background: rgba(15, 76, 58, 0.9); color: #fff; padding: 6px 10px; border-radius: 10px; font-size: 12px; text-align: center; font-family: sans-serif; }
          </style>
        </head>
        <body>
          <div class="hint">اضغط أو اسحب المؤشر على الخريطة لتحديد موقع الأذان بدقة</div>
          <div id="map"></div>
          <script>
            var startLat = $initialLatitude;
            var startLon = $initialLongitude;
            var map = L.map('map').setView([startLat, startLon], 11);
            L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
              maxZoom: 19,
              attribution: '© OSM'
            }).addTo(map);
            var marker = L.marker([startLat, startLon], { draggable: true }).addTo(map);
            function notifyAndroid(lt, lg) {
              if (window.AndroidMap && window.AndroidMap.onMapTapped) {
                window.AndroidMap.onMapTapped(lt, lg);
              }
            }
            map.on('click', function(e) {
              marker.setLatLng(e.latlng);
              notifyAndroid(e.latlng.lat, e.latlng.lng);
            });
            marker.on('dragend', function(e) {
              var pos = marker.getLatLng();
              notifyAndroid(pos.lat, pos.lng);
            });
            window.movePin = function(lt, lg) {
              marker.setLatLng([lt, lg]);
              map.panTo([lt, lg]);
            };
          </script>
        </body>
        </html>
        """.trimIndent()
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.destroy()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 20.dp)
                .testTag("map_location_picker_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "تحديد الموقع الدقيق على الخريطة",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "إغلاق")
                    }
                }

                // Interactive OSM Map WebView
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AndroidView(
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                    webViewClient = WebViewClient()
                                    webChromeClient = WebChromeClient()
                                    addJavascriptInterface(
                                        MapJsBridge { newLat, newLng ->
                                            post {
                                                lat = newLat
                                                lon = newLng
                                            }
                                        },
                                        "AndroidMap"
                                    )
                                    loadDataWithBaseURL("https://unpkg.com/", leafletHtml, "text/html", "UTF-8", null)
                                    webViewRef = this
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // GPS Locate Button
                OutlinedButton(
                    onClick = {
                        val hasPerm = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPerm) {
                            val coords = AppPermissionHelper.getLastKnownCoordinates(context)
                            if (coords != null) {
                                lat = coords.first
                                lon = coords.second
                                val nearest = IslamicCities.nearestByCoordinates(lat, lon)
                                locName = "موقعي الدقيق (${nearest.nameAr})"
                                statusText = "تم التقاط إحداثيات موقعك الحقيقي بنجاح."
                            } else {
                                statusText = "تعذر الحصول على إشارة GPS حالياً، يمكنك الضغط على الخريطة."
                            }
                        } else {
                            gpsLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("map_picker_gps_btn")
                ) {
                    Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("التقاط موقعي الحالي عبر GPS")
                }

                statusText?.let { msg ->
                    Text(msg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }

                // Quick Cities Jump Bar
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(IslamicCities.all.take(8), key = { it.id }) { city ->
                        FilterChip(
                            selected = false,
                            onClick = {
                                lat = city.latitude
                                lon = city.longitude
                                locName = city.nameAr
                            },
                            label = { Text(city.nameAr) }
                        )
                    }
                }

                OutlinedTextField(
                    value = locName,
                    onValueChange = { locName = it },
                    label = { Text("اسم الموقع") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = latInput,
                        onValueChange = { txt ->
                            latInput = txt
                            txt.toDoubleOrNull()?.let { parsed ->
                                if (parsed in -89.9..89.9) lat = parsed
                            }
                        },
                        label = { Text("خط العرض (Lat)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = lonInput,
                        onValueChange = { txt ->
                            lonInput = txt
                            txt.toDoubleOrNull()?.let { parsed ->
                                if (parsed in -180.0..180.0) lon = parsed
                            }
                        },
                        label = { Text("خط الطول (Lon)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Live Preview of Recalculated Adhan Times for these Coordinates
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "معاينة مواقيت الأذان الدقيقة لهذا الموقع:",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            previewSchedule.entries.filter { it.type != PrayerType.SUNRISE }.forEach { entry ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(entry.type.nameAr, style = MaterialTheme.typography.labelSmall)
                                    Text(
                                        entry.formattedArabic(),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        onSaveLocation(lat, lon, locName, TimeZone.getDefault().id)
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("map_picker_save_btn")
                ) {
                    Text("حفظ الموقع وحساب مواقيت الأذان")
                }
            }
        }
    }
}
