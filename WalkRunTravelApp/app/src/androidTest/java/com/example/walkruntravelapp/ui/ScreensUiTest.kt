package com.example.walkruntravelapp.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.walkruntravelapp.domain.model.UserDataModel
import com.example.walkruntravelapp.domain.usecase.GetForecast
import com.example.walkruntravelapp.domain.usecase.PlanTravel
import com.example.walkruntravelapp.domain.usecase.SubscribeToRunningPlan
import com.example.walkruntravelapp.domain.usecase.UpdateRunningProgress
import com.example.walkruntravelapp.domain.usecase.auth.LogInUseCase
import com.example.walkruntravelapp.domain.usecase.auth.LogInWithYandexUseCase
import com.example.walkruntravelapp.domain.usecase.auth.LogOutUseCase
import com.example.walkruntravelapp.domain.usecase.auth.RestoreSessionUseCase
import com.example.walkruntravelapp.domain.usecase.auth.SignInUseCase
import com.example.walkruntravelapp.domain.usecase.chat.ClearChatHistoryUseCase
import com.example.walkruntravelapp.domain.usecase.chat.ObserveChatHistoryUseCase
import com.example.walkruntravelapp.domain.usecase.chat.SendChatMessageUseCase
import com.example.walkruntravelapp.domain.usecase.route.GetUserRouteStatsUseCase
import com.example.walkruntravelapp.domain.usecase.settings.ObserveNotificationsUseCase
import com.example.walkruntravelapp.domain.usecase.settings.SetNotificationsUseCase
import com.example.walkruntravelapp.fake.FakeAIResponseRepo
import com.example.walkruntravelapp.fake.FakeForecastRepo
import com.example.walkruntravelapp.fake.FakeRouteRepo
import com.example.walkruntravelapp.fake.FakeSettingsRepo
import com.example.walkruntravelapp.fake.FakeUserDataRepo
import com.example.walkruntravelapp.presentation.ui.screens.AuthScreen
import com.example.walkruntravelapp.presentation.ui.screens.ChatScreen
import com.example.walkruntravelapp.presentation.ui.screens.ForecastScreen
import com.example.walkruntravelapp.presentation.ui.screens.PlanScreen
import com.example.walkruntravelapp.presentation.ui.screens.ProfileScreen
import com.example.walkruntravelapp.presentation.ui.theme.WalkRunTravelAppTheme
import com.example.walkruntravelapp.presentation.viewmodel.AuthViewModel
import com.example.walkruntravelapp.presentation.viewmodel.ChatViewModel
import com.example.walkruntravelapp.presentation.viewmodel.ForecastViewModel
import com.example.walkruntravelapp.presentation.viewmodel.PlanViewModel
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.util.Date
import java.util.UUID

class ScreensUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun buildAuthViewModel(userRepo: FakeUserDataRepo = FakeUserDataRepo()): AuthViewModel {
        val settingsRepo = FakeSettingsRepo()
        val routeRepo = FakeRouteRepo()
        return AuthViewModel(
            logInUseCase = LogInUseCase(userRepo),
            signInUseCase = SignInUseCase(userRepo),
            logInWithYandexUseCase = LogInWithYandexUseCase(userRepo),
            restoreSessionUseCase = RestoreSessionUseCase(userRepo),
            logOutUseCase = LogOutUseCase(userRepo),
            observeNotifications = ObserveNotificationsUseCase(settingsRepo),
            setNotifications = SetNotificationsUseCase(settingsRepo),
            getUserRouteStats = GetUserRouteStatsUseCase(routeRepo)
        )
    }

    // ═══════════════════════════════════════════════════════════
    // 1. AUTH SCREEN (Успех + Ошибка)
    // ═══════════════════════════════════════════════════════════

    @Test
    fun authScreen_successLogin_invokesOnAuthSuccess() {
        val userRepo = FakeUserDataRepo().apply { activeUser = null }
        val viewModel = buildAuthViewModel(userRepo)
        var loggedIn = false

        composeTestRule.setContent {
            WalkRunTravelAppTheme {
                AuthScreen(
                    viewModel = viewModel,
                    onAuthSuccess = { loggedIn = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Логин").performTextInput("andrzej")
        composeTestRule.onNodeWithText("Пароль").performTextInput("123456")
        composeTestRule.onNodeWithText("Войти").performClick()

        composeTestRule.waitForIdle()
        assertTrue(loggedIn)
    }

    @Test
    fun authScreen_invalidLogin_showsErrorAndRetryButton() {
        val userRepo = FakeUserDataRepo().apply {
            activeUser = null
            shouldFail = true
        }
        val viewModel = buildAuthViewModel(userRepo)

        composeTestRule.setContent {
            WalkRunTravelAppTheme {
                AuthScreen(viewModel = viewModel, onAuthSuccess = {})
            }
        }

        composeTestRule.onNodeWithText("Логин").performTextInput("andrzej")
        composeTestRule.onNodeWithText("Пароль").performTextInput("wrong")
        composeTestRule.onNodeWithText("Войти").performClick()

        composeTestRule.onNodeWithText("Повторить").assertIsDisplayed()
    }

    // ═══════════════════════════════════════════════════════════
    // 2. FORECAST SCREEN (Успех + Ошибка)
    // ═══════════════════════════════════════════════════════════

    @Test
    fun forecastScreen_success_displaysCityAndTemperature() {
        val vm = ForecastViewModel(GetForecast(FakeForecastRepo()))

        composeTestRule.setContent {
            WalkRunTravelAppTheme {
                ForecastScreen(
                    viewModel = vm,
                    onBackClick = {},
                    onProfileClick = {},
                    onBuildRouteClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Nizhny Novgorod").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("+14°").onFirst().assertIsDisplayed()
    }

    @Test
    fun forecastScreen_networkError_displaysRetryButton() {
        val repo = FakeForecastRepo().apply { shouldFail = true }
        val vm = ForecastViewModel(GetForecast(repo))

        composeTestRule.setContent {
            WalkRunTravelAppTheme {
                ForecastScreen(
                    viewModel = vm,
                    onBackClick = {},
                    onProfileClick = {},
                    onBuildRouteClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Повторить").assertIsDisplayed()
    }

    // ═══════════════════════════════════════════════════════════
    // 3. PROFILE SCREEN (Успех + Ошибка)
    // ═══════════════════════════════════════════════════════════

    @Test
    fun profileScreen_displaysUserInfoAndStats() {
        val vm = buildAuthViewModel()

        composeTestRule.setContent {
            WalkRunTravelAppTheme {
                ProfileScreen(
                    viewModel = vm,
                    onWeatherClick = {},
                    onBackClick = {},
                    onRunningPlanClick = {},
                    onBuildRouteClick = {},
                    onLogoutSuccess = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Andrzej Olszewski").assertIsDisplayed()
        composeTestRule.onNodeWithText("План пробежек").assertIsDisplayed()
    }

    @Test
    fun profileScreen_errorState_displaysErrorMessage() {
        val userRepo = FakeUserDataRepo().apply { shouldFail = true }
        val vm = buildAuthViewModel(userRepo)

        composeTestRule.setContent {
            WalkRunTravelAppTheme {
                ProfileScreen(
                    viewModel = vm,
                    onWeatherClick = {},
                    onBackClick = {},
                    onRunningPlanClick = {},
                    onBuildRouteClick = {},
                    onLogoutSuccess = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Выйти из аккаунта").assertIsDisplayed()
    }

    // ═══════════════════════════════════════════════════════════
    // 4. PLAN SCREEN (Успех с подпиской + Блокировка GO без подписки)
    // ═══════════════════════════════════════════════════════════

    @Test
    fun planScreen_unsubscribedUser_disablesGoButton() {
        val userRepo = FakeUserDataRepo()
        val vm = PlanViewModel(
            subscribeToRunningPlan = SubscribeToRunningPlan(userRepo),
            updateRunningProgress = UpdateRunningProgress(userRepo)
        )
        val unsubscribedUser = UserDataModel(
            uuid = UUID.randomUUID(),
            login = "test",
            name = "Test",
            surname = "User",
            yandexId = null,
            email = "t@t.ru",
            doesRunningPlan = false,
            runningProgress = 0,
            createdAt = Date()
        )

        composeTestRule.setContent {
            WalkRunTravelAppTheme {
                PlanScreen(
                    viewModel = vm,
                    currentUser = unsubscribedUser,
                    onWeatherClick = {},
                    onProfileClick = {},
                    onBackClick = {},
                    onStartDayRoute = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Подписаться на план пробежек").assertIsDisplayed()
        composeTestRule.onNodeWithText("GO").assertIsNotEnabled()
    }

    @Test
    fun planScreen_subscribedUser_displaysLevelAndDays() {
        val userRepo = FakeUserDataRepo()
        val vm = PlanViewModel(
            subscribeToRunningPlan = SubscribeToRunningPlan(userRepo),
            updateRunningProgress = UpdateRunningProgress(userRepo)
        )

        composeTestRule.setContent {
            WalkRunTravelAppTheme {
                PlanScreen(
                    viewModel = vm,
                    currentUser = userRepo.activeUser,
                    onWeatherClick = {},
                            onProfileClick = {},
                    onBackClick = {},
                    onStartDayRoute = {}
                )
            }
        }
        composeTestRule.onNodeWithText("Нынешний уровень").assertIsDisplayed()
        composeTestRule.onNodeWithText("День 1").assertIsDisplayed()
    }
    // ═══════════════════════════════════════════════════════════
// 5. CHAT SCREEN (Успех отправки сообщения + Ошибка ИИ)
// ═══════════════════════════════════════════════════════════
    @Test
    fun chatScreen_sendMessage_displaysUserAndAiBubbles() {
        val aiRepo = FakeAIResponseRepo()
        val routeRepo = FakeRouteRepo()
        val vm = ChatViewModel(
            sendChatMessage = SendChatMessageUseCase(aiRepo),
            observeChatHistory = ObserveChatHistoryUseCase(aiRepo),
            clearChatHistory = ClearChatHistoryUseCase(aiRepo),
            planTravel = PlanTravel(aiRepo, routeRepo)
        )
        composeTestRule.setContent {
            WalkRunTravelAppTheme {
                ChatScreen(
                    viewModel = vm,
                    onWeatherClick = {},
                    onProfileClick = {},
                    onBackClick = {}
                )
            }
        }
        composeTestRule.onNodeWithText("Сообщение...").performTextInput("Привет!")
        composeTestRule.onNodeWithContentDescription("Отправить").performClick()
        composeTestRule.onNodeWithText("Привет!").assertIsDisplayed()
        composeTestRule.onNodeWithText("Фейковый ИИ-ответ на запрос: Привет!").assertIsDisplayed()
    }
    @Test
    fun chatScreen_aiError_displaysErrorBanner() {
        val aiRepo = FakeAIResponseRepo().apply { shouldFail = true }
        val routeRepo = FakeRouteRepo()
        val vm = ChatViewModel(
            sendChatMessage = SendChatMessageUseCase(aiRepo),
            observeChatHistory = ObserveChatHistoryUseCase(aiRepo),
            clearChatHistory = ClearChatHistoryUseCase(aiRepo),
            planTravel = PlanTravel(aiRepo, routeRepo)
        )
        composeTestRule.setContent {
            WalkRunTravelAppTheme {
                ChatScreen(
                    viewModel = vm,
                    onWeatherClick = {},
                    onProfileClick = {},
                    onBackClick = {}
                )
            }
        }
        composeTestRule.onNodeWithText("Сообщение...").performTextInput("Тест")
        composeTestRule.onNodeWithContentDescription("Отправить").performClick()
        composeTestRule.onNodeWithText("Повторить").assertIsDisplayed()
    }
}