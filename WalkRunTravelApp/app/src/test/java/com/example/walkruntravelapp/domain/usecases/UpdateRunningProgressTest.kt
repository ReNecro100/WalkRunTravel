package com.example.walkruntravelapp.domain.usecases

import com.example.walkruntravelapp.domain.FakeUserDataRepo
import com.example.walkruntravelapp.domain.model.UserDataModel
import com.example.walkruntravelapp.domain.usecase.UpdateRunningProgress
import kotlinx.coroutines.runBlocking
import org.junit.Test
import java.util.Date
import java.util.UUID
import org.junit.Assert.assertEquals

class UpdateRunningProgressTest {
    @Test
    fun `Прибавляет ли единицу он`() = runBlocking{
        val fakeUserDataRepo = FakeUserDataRepo()
        var usecase = UpdateRunningProgress(fakeUserDataRepo)

        var result = usecase(UserDataModel(
            uuid = UUID(3, 6),
            login = "ReNecro100",
            name = "Andrzej",
            surname = "Olszewski",
            yandexId = null,
            email = "andrzejolszewski@yandex.ru", //Капец, это ж реально почти моя почта от яндекса
            doesRunningPlan = false,
            runningProgress = 0,
            createdAt = Date(2007, 10, 30)
        ))

        assertEquals(1, result.runningProgress)
    }
}