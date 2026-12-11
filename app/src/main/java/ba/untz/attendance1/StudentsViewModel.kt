package ba.untz.attendance1

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

// PREDICT: In airplane mode after restart, the database still shows 8 students with "Offline. Showing saved students."; Coil shows previously cached images and images not cached before remain unavailable.
data class StudentsUiState(
    val students: List<StudentDto> = emptyList(),
    val sort: SortOrder = SortOrder.NAME,
    val lastSync: Long? = null,
    val refreshing: Boolean = false,
    val error: String? = null
)

private data class RefreshStatus(val refreshing: Boolean = false, val error: String? = null)

class StudentsViewModel(private val repository: StudentsRepository, private val settings: SettingsRepository) : ViewModel() {
    private val status = MutableStateFlow(RefreshStatus())

    val uiState: StateFlow<StudentsUiState> = combine(repository.students, settings.settings, status) { students, sett, refreshStatus ->
        val sortedStudents = when (sett.sort) {
            SortOrder.NAME -> students.sortedBy { it.name }
            SortOrder.INDEX -> students.sortedBy { it.index }
        }
        StudentsUiState(sortedStudents, sett.sort, sett.lastSync, refreshStatus.refreshing, refreshStatus.error)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StudentsUiState())

    init {
        Log.d("Lab8", "StudentsViewModel created")
        refresh()
    }

    fun setSort(sort: SortOrder) {
        viewModelScope.launch { settings.setSort(sort) }
    }

    fun refresh() {
        if (status.value.refreshing) return
        status.value = RefreshStatus(refreshing = true)
        viewModelScope.launch {
            try {
                repository.refresh()
                settings.setLastSync(System.currentTimeMillis())
                status.value = RefreshStatus()
            } catch (e: IOException) {
                Log.d("Lab8", "Refresh failed: ${e.message}")
                status.value = RefreshStatus(error = "Offline. Showing saved students.")
            } catch (e: HttpException) {
                Log.d("Lab8", "Refresh failed: HTTP ${e.code()}")
                status.value = RefreshStatus(error = "Offline. Showing saved students.")
            } catch (e: SerializationException) {
                Log.d("Lab8", "Refresh failed: invalid student data")
                status.value = RefreshStatus(error = "Offline. Showing saved students.")
            }
        }
    }
}
