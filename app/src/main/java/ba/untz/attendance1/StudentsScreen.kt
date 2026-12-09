package ba.untz.attendance1


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ba.untz.attendance1.ui.theme.Attendance1Theme
import coil3.compose.AsyncImage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// minSdk is 24, and java.time only works from 26, hence SimpleDateFormat
fun lastSyncLabel(time: Long?): String =
    if (time == null) "Never synced"
    else "Last sync: " + SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(time))

@Composable
fun StudentsRoute(modifier: Modifier = Modifier) {
    val context = LocalContext.current.applicationContext
    val vm: StudentsViewModel = viewModel {
        StudentsViewModel(
            repository = StudentsRepository(Network.api, AppDatabase.get(context).studentDao()),
            settings = SettingsRepository(context.settingsDataStore)
        )
    }
    val state by vm.uiState.collectAsStateWithLifecycle()
    StudentsScreen(
        state = state,
        onRefresh = vm::refresh,
        onSortChange = vm::setSort,
        modifier = modifier
    )
}

@Composable
fun StudentsScreen(
    state: StudentsUiState,
    onRefresh: () -> Unit,
    onSortChange: (SortOrder) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Students (${state.students.size})",
                style = MaterialTheme.typography.headlineSmall
            )
            TextButton(
                onClick = onRefresh,
                enabled = !state.refreshing
            ) {
                Text("Refresh")
            }
        }

        Text(
            text = lastSyncLabel(state.lastSync),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = state.sort == SortOrder.NAME,
                onClick = { onSortChange(SortOrder.NAME) },
                label = { Text("Name") }
            )
            FilterChip(
                selected = state.sort == SortOrder.INDEX,
                onClick = { onSortChange(SortOrder.INDEX) },
                label = { Text("Index") }
            )
        }

        if (state.refreshing) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        state.error?.let { errorMessage ->
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        if (state.students.isEmpty() && !state.refreshing) {
            Text(
                text = "No saved students yet. Connect to the internet and tap Refresh.",
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = state.students,
                    key = { it.id }
                ) { student ->
                    StudentRow(student = student)
                }
            }
        }
    }
}

@Composable
fun StudentRow(
    student: StudentDto,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = student.photoUrl,
                contentDescription = student.name,
                placeholder = ColorPainter(Color.LightGray),
                error = ColorPainter(Color(0xFFE57373)),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = student.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${student.index} · year ${student.year}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StudentsPreview() {
    Attendance1Theme {
        StudentsScreen(
            state = StudentsUiState(
                students = listOf(
                    StudentDto(1, "Amina Bajrektarević", "IB101", 2, ""),
                    StudentDto(2, "Amir Imširović", "IB102", 2, ""),
                    StudentDto(3, "Faris Ćosić", "IB103", 2, "")
                ),
                error = "Offline. Showing saved students."
            ),
            onRefresh = {},
            onSortChange = {}
        )
    }
}