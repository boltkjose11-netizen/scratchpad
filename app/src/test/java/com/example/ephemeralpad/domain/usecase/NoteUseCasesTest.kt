package com.example.ephemeralpad.domain.usecase

import app.cash.turbine.test
import com.example.ephemeralpad.domain.model.DurationOption
import com.example.ephemeralpad.fake.FakeNoteRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.concurrent.TimeUnit

class NoteUseCasesTest {

    private var fakeNow = 10_000_000L
    private lateinit var repository: FakeNoteRepository
    private lateinit var addNoteUseCase: AddNoteUseCase
    private lateinit var getActiveNotesUseCase: GetActiveNotesUseCase
    private lateinit var deleteNoteUseCase: DeleteNoteUseCase

    @Before
    fun setup() {
        repository = FakeNoteRepository(clock = { fakeNow })
        addNoteUseCase = AddNoteUseCase(repository)
        getActiveNotesUseCase = GetActiveNotesUseCase(repository)
        deleteNoteUseCase = DeleteNoteUseCase(repository)
    }

    @Test
    fun `addNote trims whitespace and applies selected DurationOption TTL`() = runTest {
        getActiveNotesUseCase().test {
            assertTrue(awaitItem().isEmpty())

            addNoteUseCase("   WiFi: Guest2026   ", DurationOption.ONE_HOUR)

            val items = awaitItem()
            assertEquals(1, items.size)
            assertEquals("WiFi: Guest2026", items.first().content)
            assertEquals(fakeNow + TimeUnit.HOURS.toMillis(1), items.first().expiresAt)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `addNote ignores empty or whitespace-only input`() = runTest {
        addNoteUseCase("")
        addNoteUseCase("    \n\t  ")

        assertEquals(0, repository.storedCount())
    }

    @Test
    fun `getActiveNotes emits newest first and excludes expired notes on re-emission`() = runTest {
        getActiveNotesUseCase().test {
            assertTrue(awaitItem().isEmpty())

            addNoteUseCase("Short note", DurationOption.ONE_HOUR)
            assertEquals(1, awaitItem().size)

            fakeNow += TimeUnit.MINUTES.toMillis(10)
            addNoteUseCase("Long note", DurationOption.TWENTY_FOUR_HOURS)

            val bothActive = awaitItem()
            assertEquals(listOf("Long note", "Short note"), bothActive.map { it.content })

            fakeNow += TimeUnit.MINUTES.toMillis(55)
            repository.purgeExpiredNotes()

            val remaining = awaitItem()
            assertEquals(listOf("Long note"), remaining.map { it.content })

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `deleteNote removes specific note from active stream immediately`() = runTest {
        getActiveNotesUseCase().test {
            assertTrue(awaitItem().isEmpty())

            addNoteUseCase("Temp PIN 9912", DurationOption.SIX_HOURS)
            val added = awaitItem().first()

            deleteNoteUseCase(added.id)
            assertTrue(awaitItem().isEmpty())

            cancelAndIgnoreRemainingEvents()
        }
    }
}
