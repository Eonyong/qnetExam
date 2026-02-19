package com.qnetexam.qnetexan.ui.settings

import android.Manifest
import android.app.Activity
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.qnetexam.qnetexan.data.repository.QuestionRepository
import com.qnetexam.qnetexan.notification.NotificationScheduler
import com.qnetexam.qnetexan.notification.NotificationSettings
import kotlinx.coroutines.flow.flowOf
import java.util.Locale

private data class NotificationMethodOption(
    val mode: String,
    val title: String,
    val description: String
)

private val METHOD_OPTIONS = listOf(
    NotificationMethodOption(
        mode = NotificationSettings.MODE_FAVORITES_FIRST,
        title = "즐겨찾기 우선",
        description = "즐겨찾기 문제를 우선 추천하고 없으면 전체에서 추천합니다."
    ),
    NotificationMethodOption(
        mode = NotificationSettings.MODE_RANDOM_ALL,
        title = "전체 랜덤",
        description = "선택 범위 내 모든 문제에서 랜덤으로 추천합니다."
    ),
    NotificationMethodOption(
        mode = NotificationSettings.MODE_FAVORITES_ONLY,
        title = "즐겨찾기 전용",
        description = "선택 범위 내 즐겨찾기 문제만 추천합니다."
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationSettingsScreen(
    repository: QuestionRepository,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current

    var notificationsEnabled by remember { mutableStateOf(NotificationSettings.isEnabled(context)) }
    var notificationHour by remember { mutableStateOf(NotificationSettings.getHour(context)) }
    var notificationMinute by remember { mutableStateOf(NotificationSettings.getMinute(context)) }
    var notificationMode by remember { mutableStateOf(NotificationSettings.getMode(context)) }
    var notificationSubject by remember { mutableStateOf(NotificationSettings.getSubjectScope(context)) }
    var notificationCategory by remember { mutableStateOf(NotificationSettings.getCategoryScope(context)) }

    var subjectMenuExpanded by remember { mutableStateOf(false) }
    var categoryMenuExpanded by remember { mutableStateOf(false) }

    val subjects by remember(repository) {
        repository.getSubjects()
    }.collectAsState(initial = emptyList())

    val categories by remember(repository, notificationSubject) {
        if (notificationSubject == NotificationSettings.SCOPE_ALL) {
            flowOf(emptyList())
        } else {
            repository.getCategoriesBySubject(notificationSubject)
        }
    }.collectAsState(initial = emptyList())

    fun applySettings() {
        NotificationSettings.save(
            context,
            notificationsEnabled,
            notificationHour,
            notificationMinute,
            notificationMode,
            notificationSubject,
            notificationCategory
        )

        if (notificationsEnabled) {
            NotificationScheduler.scheduleNext(context)
        } else {
            NotificationScheduler.cancel(context)
        }
    }

    val selectedSubjectLabel = if (notificationSubject == NotificationSettings.SCOPE_ALL) {
        "전체 종목"
    } else {
        notificationSubject
    }
    val selectedCategoryLabel = notificationCategory ?: "전체 단원"

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing.only(
            WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
        ),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "알림 설정",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "매일 문제 알림",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "알림을 켜면 설정 시간에 추천 문제가 도착합니다.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = { enabled ->
                            notificationsEnabled = enabled
                            if (enabled) {
                                requestNotificationPermissionIfNeeded(context)
                            }
                            applySettings()
                        }
                    )
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            TimePickerDialog(
                                context,
                                { _, selectedHour, selectedMinute ->
                                    notificationHour = selectedHour
                                    notificationMinute = selectedMinute
                                    applySettings()
                                },
                                notificationHour,
                                notificationMinute,
                                true
                            ).show()
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "알림 시간",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = String.format(Locale.getDefault(), "%02d:%02d", notificationHour, notificationMinute),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.FilterList, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "알림 대상",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("종목", modifier = Modifier.width(64.dp))
                        Box {
                            TextButton(onClick = { subjectMenuExpanded = true }) {
                                Text(selectedSubjectLabel)
                            }
                            DropdownMenu(
                                expanded = subjectMenuExpanded,
                                onDismissRequest = { subjectMenuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("전체 종목") },
                                    onClick = {
                                        notificationSubject = NotificationSettings.SCOPE_ALL
                                        notificationCategory = null
                                        subjectMenuExpanded = false
                                        applySettings()
                                    }
                                )
                                subjects.forEach { subject ->
                                    DropdownMenuItem(
                                        text = { Text(subject) },
                                        onClick = {
                                            notificationSubject = subject
                                            notificationCategory = null
                                            subjectMenuExpanded = false
                                            applySettings()
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (notificationSubject != NotificationSettings.SCOPE_ALL) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("단원", modifier = Modifier.width(64.dp))
                            Box {
                                TextButton(onClick = { categoryMenuExpanded = true }) {
                                    Text(selectedCategoryLabel)
                                }
                                DropdownMenu(
                                    expanded = categoryMenuExpanded,
                                    onDismissRequest = { categoryMenuExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("전체 단원") },
                                        onClick = {
                                            notificationCategory = null
                                            categoryMenuExpanded = false
                                            applySettings()
                                        }
                                    )
                                    categories.forEach { category ->
                                        DropdownMenuItem(
                                            text = { Text(category) },
                                            onClick = {
                                                notificationCategory = category
                                                categoryMenuExpanded = false
                                                applySettings()
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "문제 추천 방식",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    METHOD_OPTIONS.forEach { option ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    notificationMode = option.mode
                                    applySettings()
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = notificationMode == option.mode,
                                onClick = {
                                    notificationMode = option.mode
                                    applySettings()
                                }
                            )
                            Column(modifier = Modifier.padding(start = 8.dp)) {
                                Text(
                                    text = option.title,
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold)
                                )
                                Text(
                                    text = option.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun requestNotificationPermissionIfNeeded(context: android.content.Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        return
    }
    if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
        return
    }
    val activity = context as? Activity ?: return
    ActivityCompat.requestPermissions(
        activity,
        arrayOf(Manifest.permission.POST_NOTIFICATIONS),
        1001
    )
}
