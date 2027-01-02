package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlarmOn
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.permissions.AppPermissionHelper
import com.example.permissions.AppPermissionsStatus

@Composable
fun PermissionsPromptDialog(
    status: AppPermissionsStatus,
    onGrantRuntimePermissions: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                Icons.Rounded.Security,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                "صلاحيات تشغيل نور الإيمان",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "لضمان عمل الأذان والأذكار وتحديد مواقيت الصلاة بدقة، يحتاج التطبيق إلى الصلاحيات التالية:",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    PermissionExplainRow(
                        icon = Icons.Rounded.NotificationsActive,
                        title = "إذن الإشعارات",
                        subtitle = "لإرسال تنبيهات الأذان وأذكار الصباح والمساء وذكر «صلِّ على النبي ﷺ».",
                        granted = status.notificationsGranted
                    )
                }
                PermissionExplainRow(
                    icon = Icons.Rounded.LocationOn,
                    title = "الموقع التقريبي (اختياري)",
                    subtitle = "لتحديد مدينتك ومواقيت الصلاة تلقائياً دون الحاجة لاختيارها يدوياً.",
                    granted = status.coarseLocationGranted
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    PermissionExplainRow(
                        icon = Icons.Rounded.AlarmOn,
                        title = "التنبيه في الوقت الدقيق",
                        subtitle = "لضمان انطلاق تنبيه الأذان في موعده بالضبط.",
                        granted = status.exactAlarmGranted
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (status.missingRuntimePermissions.isNotEmpty()) {
                        onGrantRuntimePermissions()
                    } else if (!status.exactAlarmGranted) {
                        onOpenExactAlarmSettings()
                    } else {
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("grant_permissions_dialog_btn")
            ) {
                Text(
                    if (status.missingRuntimePermissions.isNotEmpty()) "منح الصلاحيات"
                    else if (!status.exactAlarmGranted) "تفعيل المنبه الدقيق"
                    else "تم"
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dismiss_permissions_dialog_btn")
            ) {
                Text("لاحقاً")
            }
        }
    )
}

@Composable
private fun PermissionExplainRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = if (granted) Icons.Rounded.CheckCircle else icon,
            contentDescription = null,
            tint = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(22.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun PermissionsManagementCard(
    onDetectCityFromLocation: () -> String,
    onNotificationsGranted: () -> Unit
) {
    val context = LocalContext.current
    var status by remember { mutableStateOf(AppPermissionHelper.readStatus(context)) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        status = AppPermissionHelper.readStatus(context)
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        status = AppPermissionHelper.readStatus(context)
        if (granted) {
            onNotificationsGranted()
            feedbackMessage = "تم تفعيل إذن الإشعارات بنجاح."
        } else {
            feedbackMessage = "لم يُمنح إذن الإشعارات. يمكنك تفعيله من إعدادات النظام."
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        status = AppPermissionHelper.readStatus(context)
        feedbackMessage = if (granted) {
            onDetectCityFromLocation()
        } else {
            "لم يُمنح إذن الموقع. يمكنك اختيار المدينة يدوياً أدناه."
        }
    }

    val allRuntimeLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        status = AppPermissionHelper.readStatus(context)
        if (results[Manifest.permission.POST_NOTIFICATIONS] == true) {
            onNotificationsGranted()
        }
        val locMsg = if (results[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            onDetectCityFromLocation()
        } else null
        feedbackMessage = locMsg ?: "تم تحديث حالة الصلاحيات."
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Security, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "الصلاحيات اللازمة لعمل التطبيق",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "لضمان دقة مواقيت الصلاة ووصول تنبيهات الأذان والأذكار",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (status.missingRuntimePermissions.isNotEmpty()) {
                Button(
                    onClick = { allRuntimeLauncher.launch(status.missingRuntimePermissions) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("grant_all_permissions_btn")
                ) {
                    Text("طلب ومنح الصلاحيات الناقصة الآن")
                }
            }

            PermissionControlRow(
                icon = Icons.Rounded.NotificationsActive,
                title = "إذن الإشعارات",
                description = "إظهار تنبيهات الأذان والأذكار والصلاة على النبي ﷺ",
                isGranted = status.notificationsGranted,
                actionLabel = if (status.notificationsGranted) "إعدادات" else "تفعيل",
                testTag = "perm_notifications_btn",
                onAction = {
                    if (!status.notificationsGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        runCatching {
                            context.startActivity(AppPermissionHelper.buildAppNotificationSettingsIntent(context))
                        }
                    }
                }
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            PermissionControlRow(
                icon = Icons.Rounded.LocationOn,
                title = "الموقع التقريبي للمواقيت",
                description = "تحديد أقرب مدينة لمواقيت الصلاة تلقائياً",
                isGranted = status.coarseLocationGranted,
                actionLabel = if (status.coarseLocationGranted) "تحديد مدينتي" else "منح الإذن",
                testTag = "perm_location_btn",
                onAction = {
                    if (status.coarseLocationGranted) {
                        feedbackMessage = onDetectCityFromLocation()
                    } else {
                        locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    }
                }
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                PermissionControlRow(
                    icon = Icons.Rounded.AlarmOn,
                    title = "التنبيه في الوقت الدقيق",
                    description = "تشغيل منبه الأذان في نفس الدقيقة دون تأخير",
                    isGranted = status.exactAlarmGranted,
                    actionLabel = if (status.exactAlarmGranted) "مُفعّل" else "السماح",
                    testTag = "perm_exact_alarm_btn",
                    onAction = {
                        runCatching {
                            context.startActivity(AppPermissionHelper.buildExactAlarmSettingsIntent(context))
                        }
                    }
                )
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                PermissionControlRow(
                    icon = Icons.Rounded.BatteryChargingFull,
                    title = "تشغيل الخلفية والبطارية",
                    description = "استمرار التنبيهات عند إغلاق الشاشة وتوفير الطاقة",
                    isGranted = status.batteryOptimizationIgnored,
                    actionLabel = if (status.batteryOptimizationIgnored) "مُستثنى" else "فتح الإعدادات",
                    testTag = "perm_battery_btn",
                    onAction = {
                        runCatching {
                            context.startActivity(AppPermissionHelper.buildBatteryOptimizationSettingsIntent(context))
                        }
                    }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                PermissionControlRow(
                    icon = Icons.Rounded.Security,
                    title = "عرض فوق التطبيقات (شاشة كاملة للأذان)",
                    description = "إظهار شاشة الأذان بالكامل عند وقت الصلاة فوق التطبيقات الأخرى",
                    isGranted = status.systemAlertWindowGranted,
                    actionLabel = if (status.systemAlertWindowGranted) "مُفعّل" else "السماح",
                    testTag = "perm_overlay_btn",
                    onAction = {
                        runCatching {
                            context.startActivity(AppPermissionHelper.buildOverlaySettingsIntent(context))
                        }
                    }
                )
            }

            feedbackMessage?.let { msg ->
                Spacer(Modifier.height(2.dp))
                Text(
                    msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun PermissionControlRow(
    icon: ImageVector,
    title: String,
    description: String,
    isGranted: Boolean,
    actionLabel: String,
    testTag: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isGranted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isGranted) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.errorContainer
                ) {
                    Text(
                        text = if (isGranted) "مفعّلة" else "تحتاج تفعيل",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isGranted) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        OutlinedButton(
            onClick = onAction,
            modifier = Modifier.testTag(testTag)
        ) {
            Text(actionLabel)
        }
    }
}
