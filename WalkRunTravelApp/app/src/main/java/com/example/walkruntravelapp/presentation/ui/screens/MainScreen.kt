package com.example.walkruntravelapp.presentation.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.walkruntravelapp.R
import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.presentation.ui.components.*
import com.example.walkruntravelapp.presentation.viewmodel.MainViewModel
import com.yandex.mapkit.MapKitFactory
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.geometry.Polyline
import com.yandex.mapkit.map.CameraPosition
import com.yandex.mapkit.map.InputListener
import com.yandex.mapkit.map.Map
import com.yandex.mapkit.map.MapObjectTapListener
import com.yandex.mapkit.map.TextStyle
import com.yandex.mapkit.mapview.MapView
import com.yandex.runtime.image.ImageProvider
import java.lang.ref.WeakReference

@Composable
fun MainScreen(
    viewModel: MainViewModel,
    onWeatherClick: () -> Unit,
    onProfileClick: () -> Unit,
    onPlanClick: () -> Unit,
    onDiscussRouteClick: (RouteModel) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var activeOverlay by remember { mutableStateOf(MainOverlayType.NONE) }
    var selectedPinIndex by remember { mutableStateOf<Int?>(null) }

    // Запрашиваем текущую локацию при открытии главного экрана
    LaunchedEffect(Unit) {
        viewModel.loadCurrentLocation()
    }

    // Создаём MapView один раз
    val mapView = remember { MapView(context) }

    // Программная иконка для меток на карте (жёлтый круг с чёрной обводкой)
    val pinIconProvider = remember {
        ImageProvider.fromBitmap(createPinBitmap())
    }

    // Управление жизненным циклом MapKit
    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    MapKitFactory.getInstance().onStart()
                    mapView.onStart()
                }
                Lifecycle.Event.ON_STOP -> {
                    mapView.onStop()
                    MapKitFactory.getInstance().onStop()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Сильная ссылка на слушатель тапов по карте
    val mapInputListener = remember(activeOverlay) {
        object : InputListener {
            override fun onMapTap(map: Map, point: Point) {
                if (activeOverlay == MainOverlayType.PLACE_PIN || activeOverlay == MainOverlayType.SETUP_PIN) {
                    viewModel.addPin(point.latitude, point.longitude)
                    selectedPinIndex = viewModel.uiState.value.pins.lastIndex
                    activeOverlay = MainOverlayType.SETUP_PIN
                }
            }

            override fun onMapLongTap(map: Map, point: Point) = Unit
        }
    }
    // Слабая обёртка для MapKit
    val weakMapInputListener = remember(mapInputListener) {
        WeakReference<InputListener>(mapInputListener)
    }

    // Сильная ссылка на слушатель клика по метке
    val placemarkTapListener = remember {
        MapObjectTapListener { mapObject, _ ->
            val index = mapObject.userData as? Int
            if (index != null) {
                selectedPinIndex = index
                activeOverlay = MainOverlayType.SETUP_PIN
            }
            true
        }
    }
    // Слабая обёртка для MapKit
    val weakPlacemarkTapListener = remember(placemarkTapListener) {
        WeakReference<MapObjectTapListener>(placemarkTapListener)
    }

    // Перемещаем камеру при получении локации (по умолчанию центр Нижнего Новгорода)
    LaunchedEffect(state.currentLocation) {
        val targetPoint = state.currentLocation?.let {
            Point(it.latitude, it.longitude)
        } ?: Point(56.326887, 44.005986)

        mapView.mapWindow.map.move(
            CameraPosition(targetPoint, 15.0f, 0.0f, 0.0f)
        )
    }

    // Перерисовываем метки и линию маршрута при изменении стейта
    LaunchedEffect(state.pins, state.currentRoute) {
        val mapObjects = mapView.mapWindow.map.mapObjects
        mapObjects.clear()

        // 1. Рисуем полилинию построенного маршрута
        val routePoints = state.currentRoute?.path
            ?.map { Point(it.lat, it.lon) }
            .orEmpty()

        if (routePoints.size >= 2) {
            mapObjects.addPolyline(Polyline(routePoints)).apply {
                setStrokeColor(android.graphics.Color.parseColor("#F5B800"))
                strokeWidth = 5f
            }
        }

        // 2. Рисуем пользовательские метки
        state.pins.forEachIndexed { index, pin ->
            mapObjects.addPlacemark().apply {
                geometry = Point(pin.lat, pin.lon)
                setIcon(pinIconProvider)
                userData = index
                if (!pin.name.isNullOrBlank()) {
                    setText(
                        pin.name!!,
                        TextStyle().apply {
                            size = 10f
                            placement = TextStyle.Placement.BOTTOM
                        }
                    )
                }
                addTapListener(weakPlacemarkTapListener)
            }
        }
    }

    Scaffold(
        topBar = {
            WalkRunTopBar(
                mode = TopBarMode.WEATHER_PROFILE,
                onWeatherClick = onWeatherClick,
                onProfileClick = onProfileClick
            )
        },
        bottomBar = {
            if (activeOverlay == MainOverlayType.PLACE_PIN || activeOverlay == MainOverlayType.SETUP_PIN) {
                PinsBottomBar(
                    hasSelectedPin = selectedPinIndex != null,
                    onBackClick = {
                        selectedPinIndex = null
                        activeOverlay = MainOverlayType.NONE
                    },
                    onBuildClick = {
                        selectedPinIndex = null
                        activeOverlay = MainOverlayType.NONE
                        viewModel.generateRoute()
                    },
                    onDeleteActionClick = {
                        val idx = selectedPinIndex
                        if (idx != null) {
                            viewModel.removePin(idx)
                            selectedPinIndex = null
                            activeOverlay = MainOverlayType.PLACE_PIN
                        } else {
                            viewModel.clearAllPins()
                        }
                    }
                )
            } else {
                MainBottomBar(
                    selectedMovementType = state.selectedMovementType,
                    isTracking = state.isTracking,
                    onMenuClick = {
                        activeOverlay = if (activeOverlay == MainOverlayType.OPTIONS_MENU) {
                            MainOverlayType.NONE
                        } else {
                            MainOverlayType.OPTIONS_MENU
                        }
                    },
                    onGoClick = { viewModel.toggleTracking() },
                    onModeClick = {
                        activeOverlay = if (activeOverlay == MainOverlayType.MODE_SELECT) {
                            MainOverlayType.NONE
                        } else {
                            MainOverlayType.MODE_SELECT
                        }
                    }
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.surface
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // 1. Карта Yandex MapKit на весь экран
            AndroidView(
                factory = {
                    mapView.apply {
                        mapWindow.map.addInputListener(weakMapInputListener)
                    }
                },
                update = { view ->
                    view.mapWindow.map.removeInputListener(weakMapInputListener)
                    view.mapWindow.map.addInputListener(weakMapInputListener)
                },
                modifier = Modifier.fillMaxSize()
            )

            // 2. Верхние кнопки над картой ("Сбросить" и "Обсудить", когда маршрут готов)
            if (state.currentRoute != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(
                        onClick = { viewModel.resetRoute() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),shape = RoundedCornerShape(6.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        Text(text = "Сбросить", style = MaterialTheme.typography.bodyMedium)
                    }
                    Button(
                        onClick = { state.currentRoute?.let(onDiscussRouteClick) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.secondary
                        ),
                        shape = RoundedCornerShape(6.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        Text(text = "Обсудить", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
// 3. Подсказка сверху при расстановке меток (PlacePin page)
            if (activeOverlay == MainOverlayType.PLACE_PIN) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 12.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 4.dp
                ) {
                    Text(
                        text = "Тапните по карте, чтобы разместить метку",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
// 4. Всплывающие панели настройки маршрута внизу над баром
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp)
            ) {
                when (activeOverlay) {
                    MainOverlayType.MODE_SELECT -> ModeSelectOverlay(
                        selectedType = state.selectedMovementType,
                        onSelectType = { type ->
                            viewModel.selectMovementType(type)
                            activeOverlay = MainOverlayType.NONE
                        },
                        onBackClick = { activeOverlay = MainOverlayType.NONE }
                    )
                    MainOverlayType.OPTIONS_MENU -> ModeOptionsOverlay(
                        selectedMovementType = state.selectedMovementType,
                        onPlanClick = {
                            activeOverlay = MainOverlayType.NONE
                            onPlanClick()
                        },
                        onRangeTimeClick = { activeOverlay = MainOverlayType.RANGE_TIME },
                        onPinsClick = { activeOverlay = MainOverlayType.PLACE_PIN },
                        onBackClick = { activeOverlay = MainOverlayType.NONE }
                    )
                    MainOverlayType.RANGE_TIME -> RangeTimeOverlay(
                        state = state,
                        viewModel = viewModel,
                        onBuildClick = {
                            activeOverlay = MainOverlayType.NONE
                            viewModel.generateRoute()
                        },
                        onBackClick = { activeOverlay = MainOverlayType.OPTIONS_MENU }
                    )
                    MainOverlayType.SETUP_PIN -> {
                        val idx = selectedPinIndex
                        val pin = idx?.let { state.pins.getOrNull(it) }
                        if (idx != null && pin != null) {
                            SetupPinOverlay(
                                pinIndex = idx,
                                pin = pin,
                                onSavePin = { name, duration ->
                                    viewModel.updatePin(idx, name, duration)
                                },
                                onClose = {
                                    selectedPinIndex = null
                                    activeOverlay = MainOverlayType.PLACE_PIN
                                }
                            )
                        }
                    }
                    else -> Unit
                }
            }
// 5. Оверлей загрузки или ошибки поверх карты
            if (state.isLoading || state.errorMessage != null) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (state.isLoading) {
                            LoadingContent(text = "Строим маршрут...")
                        } else if (state.errorMessage != null) {
                            ErrorContent(
                                message = state.errorMessage!!,
                                onRetryClick = { viewModel.clearError() }
                            )
                        }
                    }
                }
            }
        }
    }
}
@Composable
private fun MainBottomBar(
    selectedMovementType: Int,
    isTracking: Boolean,
    onMenuClick: () -> Unit,
    onGoClick: () -> Unit,
    onModeClick: () -> Unit
) {
    val modeIconRes = when (selectedMovementType) {
        2 -> R.drawable.ic_run
        3 -> R.drawable.ic_travel
        else -> R.drawable.ic_walk
    }
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 32.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomCircleButton(
                icon = Icons.Default.Menu,
                label = "Меню",
                onClick = onMenuClick
            )
            Button(
                onClick = onGoClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isTracking) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.secondary
                ),
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(horizontal = 28.dp, vertical = 8.dp),
                modifier = Modifier.height(42.dp)
            ) {
                Text(
                    text = if (isTracking) "СТОП" else "GO",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                )
            }
            BottomCircleButton(
                icon = painterResource(modeIconRes),
                label = "Режим",
                onClick = onModeClick
            )
        }
    }
}
private fun createPinBitmap(): Bitmap {
    val size = 48
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.parseColor("#F5B800")
        style = Paint.Style.FILL
    }
    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.BLACK
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }
    val radius = size / 2f - 4f
    canvas.drawCircle(size / 2f, size / 2f, radius, fillPaint)
    canvas.drawCircle(size / 2f, size / 2f, radius, strokePaint)
    return bitmap
}