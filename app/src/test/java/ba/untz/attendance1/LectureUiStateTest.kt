package ba.untz.attendance1

import org.junit.Assert.assertEquals
import org.junit.Test

class LectureUiStateTest {
    @Test
    fun noWindowOpen_showsAllCheckIns() {
        val state = LectureUiState(lecture = sampleLectures.last(), checkIns = sampleCheckIns)

        assertEquals(15, state.shown.size)
    }

    @Test
    fun middleWindow_containsSixCheckIns() {
        val state = LectureUiState(
            lecture = sampleLectures.last(),
            openWindow = Window.MIDDLE,
            checkIns = sampleCheckIns
        )

        assertEquals(6, state.inWindow.size)
    }

    @Test
    fun middleWindow_onlyLate_showsFarisAndSelma() {
        val state = LectureUiState(
            lecture = sampleLectures.last(),
            openWindow = Window.MIDDLE,
            checkIns = sampleCheckIns,
            onlyLate = true
        )

        assertEquals(listOf("Faris Ćosić", "Selma Lugavić"), state.shown.map { it.student.name })
    }

    @Test
    fun middleWindow_queryAmi_showsAminaAndAmir() {
        val state = LectureUiState(
            lecture = sampleLectures.last(),
            openWindow = Window.MIDDLE,
            checkIns = sampleCheckIns,
            query = "ami"
        )

        assertEquals(listOf("Amina Bajrektarević", "Amir Imširović"), state.shown.map { it.student.name })
    }
}

// Predict: If shown were a stored constructor field (val shown: List<CheckIn>) instead of a computed getter, updating query or onlyLate via copy(query = "ami") without manually recomputing shown would leave stale check-ins displayed.
