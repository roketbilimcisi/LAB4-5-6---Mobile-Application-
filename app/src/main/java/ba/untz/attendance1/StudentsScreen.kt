package ba.untz.attendance1

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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

@Composable
fun StudentsRoute(modifier: Modifier = Modifier) {
    val context = LocalContext.current.applicationContext
    val vm: StudentsViewModel = viewModel {
        StudentsViewModel(
            StudentsRepository(Network.api, AppDatabase.get(context).studentDao()),
            SettingsRepository(context.settingsDataStore)
        )
    }
    val state by vm.uiState.collectAsStateWithLifecycle()
    StudentsScreen(state = state, onRefresh = vm::refresh, onSortChange = vm::setSort, modifier = modifier)
}

@Composable
fun StudentsScreen(state: StudentsUiState, onRefresh: () -> Unit, onSortChange: (SortOrder) -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Students (${state.students.size})", Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall)
                    TextButton(onClick = onRefresh, enabled = !state.refreshing) { Text("Refresh") }
                }
                Text(lastSyncLabel(state.lastSync), style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = state.sort == SortOrder.NAME, onClick = { onSortChange(SortOrder.NAME) }, label = { Text("Name") })
                    FilterChip(selected = state.sort == SortOrder.INDEX, onClick = { onSortChange(SortOrder.INDEX) }, label = { Text("Index") })
                }
                if (state.refreshing) LinearProgressIndicator(Modifier.fillMaxWidth())
                state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                if (state.students.isEmpty() && !state.refreshing) Text("No saved students yet. Connect to the internet and tap Refresh.")
            }
        }
        items(state.students, key = { it.id }) { StudentRow(it) }
    }
}

fun lastSyncLabel(lastSync: Long?): String = lastSync?.let {
    "Last sync: ${SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(it))}"
} ?: "Never synced"

@Composable
fun StudentRow(student: StudentDto) {
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(model = student.photoUrl, contentDescription = student.name, placeholder = ColorPainter(Color.LightGray), error = ColorPainter(Color(0xFFE57373)), contentScale = ContentScale.Crop, modifier = Modifier.size(56.dp).clip(CircleShape))
            Column {
                Text(student.name, style = MaterialTheme.typography.titleMedium)
                Text("${student.index} · year ${student.year}", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StudentsScreenPreview() {
    Attendance1Theme { StudentsScreen(StudentsUiState(), onRefresh = {}, onSortChange = {}) }
}
