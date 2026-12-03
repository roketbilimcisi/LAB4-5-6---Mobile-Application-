package ba.untz.attendance1

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable

@Serializable
data object LectureList : NavKey

@Serializable
data class LectureDetail(val lectureId: String) : NavKey

@Serializable
data object Students : NavKey

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(LectureList)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        modifier = modifier,
        // Predict: Before adding entryDecorators, opening RMAS-4 after RMAS-5 reuses the single Activity-scoped ViewModel—showing RMAS-5's title, open middle window, Tarik's check-in, and no new "ViewModel created" log.
        // Check: With rememberViewModelStoreNavEntryDecorator(), each back stack entry gets its own ViewModelStore. Navigating Back clears RMAS-5's ViewModel, so opening RMAS-5 again creates a fresh ViewModel without Tarik or the open window. Data must live in a database (Room, P8/P9) to survive navigation and app restarts.
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<LectureList> {
                LectureListScreen(
                    lectures = sampleLectures,
                    onOpen = { id -> backStack.add(LectureDetail(id)) },
                    onStudents = { backStack.add(Students) }
                )
            }
            entry<LectureDetail> { key ->
                ProfessorRoute(lectureId = key.lectureId)
            }
            entry<Students> {
                StudentsRoute()
            }
        }
    )
}

@Composable
fun LectureListScreen(
    lectures: List<Lecture>,
    onOpen: (String) -> Unit,
    onStudents: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("RMAS · Lectures", style = MaterialTheme.typography.headlineSmall)
        OutlinedButton(onClick = onStudents) { Text("Students") }
        lectures.forEach { lecture ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onOpen(lecture.id) }
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Lecture ${lecture.number}", style = MaterialTheme.typography.titleMedium)
                    Text(lecture.title, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
