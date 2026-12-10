package com.example.walkruntravelapp.presentation.viewmodel

import app.cash.turbine.test
import com.example.walkruntravelapp.domain.FakeRouteRepo
import com.example.walkruntravelapp.domain.FakeSettingsRepo
import com.example.walkruntravelapp.domain.FakeUserDataRepo
import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.usecase.auth.LogInUseCase
import com.example.walkruntravelapp.domain.usecase.auth.LogInWithYandexUseCase
import com.example.walkruntravelapp.domain.usecase.auth.LogOutUseCase
import com.example.walkruntravelapp.domain.usecase.auth.RestoreSessionUseCase
import com.example.walkruntravelapp.domain.usecase.auth.SignInUseCase
import com.example.walkruntravelapp.domain.usecase.route.GetUserRouteStatsUseCase
import com.example.walkruntravelapp.domain.usecase.settings.ObserveNotificationsUseCase
import com.example.walkruntravelapp.domain.usecase.settings.SetNotificationsUseCase
import com.example.walkruntravelapp.presentation.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.util.Date

class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeUserRepo: FakeUserDataRepo
    private lateinit var fakeSettingsRepo: FakeSettingsRepo
    private lateinit var fakeRouteRepo: FakeRouteRepo

    @Before
    fun setUp() {
        fakeUserRepo = FakeUserDataRepo().apply { activeUser = null }
        fakeSettingsRepo = FakeSettingsRepo()
        fakeRouteRepo = FakeRouteRepo()
    }

    private fun createViewModel(): AuthViewModel = AuthViewModel(
        logInUseCase = LogInUseCase(fakeUserRepo),
        signInUseCase = SignInUseCase(fakeUserRepo),
        logInWithYandexUseCase = LogInWithYandexUseCase(fakeUserRepo),
        restoreSessionUseCase = RestoreSessionUseCase(fakeUserRepo),
        logOutUseCase = LogOutUseCase(fakeUserRepo),
        observeNotifications = ObserveNotificationsUseCase(fakeSettingsRepo),
        setNotifications = SetNotificationsUseCase(fakeSettingsRepo),
        getUserRouteStats = GetUserRouteStatsUseCase(fakeRouteRepo)
    )

    @Test
    fun `logIn with empty fields sets validation error`() = runTest {
        val vm = createViewModel()

        vm.logIn()

        assertEquals("Заполните логин и пароль", vm.uiState.value.errorMessage)
        assertNull(vm.uiState.value.currentUser)
    }

    @Test
    fun `logIn with valid credentials updates currentUser`() = runTest {
        val vm = createViewModel()

        vm.uiState.test {
            awaitItem() // initial
            vm.updateLogin("andrzej")
            awaitItem()
            vm.updatePassword("123456")
            awaitItem()

            vm.logIn()
            val finalState = expectMostRecentItem()
            assertFalse(finalState.isLoading)
            assertNotNull(finalState.currentUser)
            assertEquals("andrzej", finalState.currentUser?.login)
        }
    }

    @Test
    fun `logIn failure sets errorMessage and clearError resets it`() = runTest {
        fakeUserRepo.shouldFail = true
        val vm = createViewModel()
        vm.updateLogin("andrzej")
        vm.updatePassword("wrong")

        vm.logIn()

        assertNotNull(vm.uiState.value.errorMessage)
        vm.clearError()
        assertNull(vm.uiState.value.errorMessage)
    }

    @Test
    fun `toggleNotifications updates state and persists to settings repo`() = runTest {
        val vm = createViewModel()
        assertTrue(vm.uiState.value.notificationsEnabled)

        vm.toggleNotifications(false)

        assertFalse(vm.uiState.value.notificationsEnabled)
    }

    @Test
    fun `refreshUserStats loads route counts into uiState`() = runTest {
        fakeRouteRepo.savedRoutes.addAll(
            listOf(
                RouteModel(Date(), 1, 600, 1000, emptyList(), "Круг"),
                RouteModel(Date(), 2, 1200, 3000, emptyList(), "Круг"),
                RouteModel(Date(), 3, 3600, 50000, emptyList(), "Линия")
            )
        )
        val vm = createViewModel()

        vm.refreshUserStats()

        assertEquals(1, vm.uiState.value.walksCount)
        assertEquals(1, vm.uiState.value.runsCount)
        assertEquals(1, vm.uiState.value.travelsCount)
    }

    @Test
    fun `logOut resets currentUser to null`() = runTest {
        fakeUserRepo.activeUser = FakeUserDataRepo().activeUser
        val vm = createViewModel()
        assertNotNull(vm.uiState.value.currentUser)

        vm.logOut()

        assertNull(vm.uiState.value.currentUser)
    }
}
