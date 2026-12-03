package ba.untz.attendance1

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ba.untz.attendance1.ui.theme.Attendance1Theme
import coil3.compose.AsyncImage

@Composable
fun StudentsRoute(modifier: Modifier = Modifier) {
    val vm: StudentsViewModel = viewModel()
    val state by vm.uiState.collectAsStateWithLifecycle()
    StudentsScreen(state = state, onRetry = vm::load, modifier = modifier)
}

@Composable
fun StudentsScreen(
    state: StudentsUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (state) {
        StudentsUiState.Loading -> Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }

        is StudentsUiState.Error -> Column(
            modifier = modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(state.message, color = MaterialTheme.colorScheme.error)
            Button(onClick = onRetry) { Text("Try again") }
        }

        is StudentsUiState.Success -> LazyColumn(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    "Students (${state.students.size})",
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    style = MaterialTheme.typography.headlineSmall
                )
            }
            items(state.students, key = { it.id }) { student ->
                StudentRow(student)
            }
        }
    }
}

@Composable
fun StudentRow(student: StudentDto) {
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = student.photoUrl,
                contentDescription = student.name,
                placeholder = ColorPainter(Color.LightGray),
                error = ColorPainter(Color(0xFFE57373)),
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(56.dp).clip(CircleShape)
            )
            Column {
                Text(student.name, style = MaterialTheme.typography.titleMedium)
                Text("${student.index} · year ${student.year}", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Preview(name = "Students loading", showBackground = true)
@Composable
private fun StudentsLoadingPreview() {
    Attendance1Theme { StudentsScreen(state = StudentsUiState.Loading, onRetry = {}) }
}

@Preview(name = "Students success", showBackground = true)
@Composable
private fun StudentsSuccessPreview() {
    Attendance1Theme {
        StudentsScreen(
            state = StudentsUiState.Success(
                listOf(
                    StudentDto(1, "Amina Bajrektarević", "IB101", 1, "https://example.com/amina.png"),
                    StudentDto(2, "Amir Imširović", "IB102", 1, "https://example.com/amir.png")
                )
            ),
            onRetry = {}
        )
    }
}

@Preview(name = "Students error", showBackground = true)
@Composable
private fun StudentsErrorPreview() {
    Attendance1Theme {
        StudentsScreen(state = StudentsUiState.Error("Couldn't connect. Check your internet connection."), onRetry = {})
    }
}

/*
 * Task 11 predictions:
 * a. Rotation keeps the StudentsViewModel alive, so "Loaded N students" is logged only once.
 * b. Back removes the Students entry and clears its ViewModel; reopening Students creates a new instance and reloads the list.
 * c. Airplane mode shows Error; after disabling it, tapping Try again loads the students and shows Success.
 */
