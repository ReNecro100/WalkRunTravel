package com.example.walkruntravelapp.presentation.ui.screens

import android.R.attr.textColor
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.walkruntravelapp.R
import com.example.walkruntravelapp.domain.model.RouteModel
import com.example.walkruntravelapp.domain.model.RoutePoint
import com.example.walkruntravelapp.presentation.ui.components.*
import com.example.walkruntravelapp.presentation.viewmodel.MainViewModel
import com.yandex.mapkit.MapKitFactory
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.geometry.Polyline
import com.yandex.mapkit.map.CameraPosition
import com.yandex.mapkit.map.InputListener
import com.yandex.mapkit.map.Map
import com.yandex.mapkit.map.MapObject
import com.yandex.mapkit.map.MapObjectDragListener
import com.yandex.mapkit.map.MapObjectTapListener
import com.yandex.mapkit.map.PlacemarkMapObject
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

    LaunchedEffect(Unit) {
        viewModel.loadCurrentLocation()
    }

    val mapView = remember { MapView(context) }
    val pinIconProvider = remember {
        ImageProvider.fromBitmap(createPinBitmap(android.graphics.Color.parseColor("#F5B800")))
    }

    fun checkLocationGranted(ctx: android.content.Context): Boolean {
        val fine = androidx.core.content.ContextCompat.checkSelfPermission(
            ctx, android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        val coarse = androidx.core.content.ContextCompat.checkSelfPermission(
            ctx, android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    var hasLocationPermission by remember { mutableStateOf(checkLocationGranted(context)) }
    var showLocationRationale by remember { mutableStateOf(false) }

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
                Lifecycle.Event.ON_RESUME -> {
                    val granted = checkLocationGranted(context)
                    hasLocationPermission = granted
                    if (granted) {
                        showLocationRationale = false
                        viewModel.loadCurrentLocation()
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val currentOverlay by rememberUpdatedState(activeOverlay)

    val mapInputListener = remember {
        object : InputListener {
            override fun onMapTap(map: Map, point: Point) {
                if (currentOverlay == MainOverlayType.PLACE_PIN || currentOverlay == MainOverlayType.SETUP_PIN) {
                    viewModel.addPin(point.latitude, point.longitude)
                    selectedPinIndex = viewModel.uiState.value.pins.lastIndex
                    activeOverlay = MainOverlayType.SETUP_PIN
                }
            }

            override fun onMapLongTap(map: Map, point: Point) = Unit
        }
    }
    val weakMapInputListener = remember {
        WeakReference<InputListener>(mapInputListener)
    }

    val startDragListener = remember {
        object : MapObjectDragListener {
            override fun onMapObjectDragStart(mapObject: MapObject) = Unit
            override fun onMapObjectDrag(mapObject: MapObject, point: Point) = Unit
            override fun onMapObjectDragEnd(mapObject: MapObject) {
                val placemark = mapObject as? PlacemarkMapObject ?: return
                val newPos = placemark.geometry
                viewModel.setCustomStartPoint(
                    RoutePoint(
                        lat = newPos.latitude,
                        lon = newPos.longitude,
                        name = "Старт",
                        duration = 0
                    )
                )
            }
        }
    }

    val weakStartDragListener = remember {
        WeakReference<MapObjectDragListener>(startDragListener)
    }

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
    val weakPlacemarkTapListener = remember(placemarkTapListener) {
        WeakReference<MapObjectTapListener>(placemarkTapListener)
    }


    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[android.Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasLocationPermission = granted
        if (granted) {
            showLocationRationale = false
            viewModel.loadCurrentLocation()
        } else {
            showLocationRationale = true
        }
    }

    LaunchedEffect(Unit) {
        if (checkLocationGranted(context)) {
            hasLocationPermission = true
            showLocationRationale = false
            viewModel.loadCurrentLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                    android.Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    LaunchedEffect(state.currentLocation) {
        val targetPoint = state.currentLocation?.let {
            Point(it.latitude, it.longitude)
        } ?: Point(56.326887, 44.005986)

        mapView.mapWindow.map.move(
            CameraPosition(targetPoint, 15.0f, 0.0f, 0.0f)
        )
    }

    LaunchedEffect(state.pins, state.currentRoute, state.customStartPoint) {
        val mapObjects = mapView.mapWindow.map.mapObjects
        mapObjects.clear()

        val routePoints = state.currentRoute?.path
            ?.map { Point(it.lat, it.lon) }
            .orEmpty()

        if (routePoints.size >= 2) {
            mapObjects.addPolyline(Polyline(routePoints)).apply {
                setStrokeColor(android.graphics.Color.parseColor("#F5B800"))
                strokeWidth = 5f
            }
        }
        state.customStartPoint?.let { start ->
            mapObjects.addPlacemark().apply {
                geometry = Point(start.lat, start.lon)
                isDraggable = true
                setDragListener(weakStartDragListener)
                setIcon(ImageProvider.fromBitmap(createPinBitmap(android.graphics.Color.parseColor("#F5B800"))))
                setText(
                    start.name ?: "Старт",
                    TextStyle().apply {
                        size = 11f
                        color = textColor
                        outlineColor = Color.BLACK
                        placement = TextStyle.Placement.BOTTOM
                    }
                )
            }
        }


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
                    onBackClick = {
                        selectedPinIndex = null
                        activeOverlay = MainOverlayType.NONE
                    },
                    onDeleteAllClick = {
                        viewModel.clearAllPins()
                        selectedPinIndex = null
                        activeOverlay = MainOverlayType.PLACE_PIN
                    },
                    onDeleteSelectedClick = {
                        val idx = selectedPinIndex
                        if (idx != null) {
                            viewModel.removePin(idx)
                            selectedPinIndex = null
                            activeOverlay = MainOverlayType.PLACE_PIN
                        }
                    }
                )
            } else {
                MainBottomBar(
                    selectedMovementType = state.selectedMovementType,
                    isTracking = state.isTracking,
                    isBackActionLeft = (activeOverlay == MainOverlayType.RANGE_TIME),
                    onLeftClick = {
                        activeOverlay = when (activeOverlay) {
                            MainOverlayType.RANGE_TIME -> MainOverlayType.OPTIONS_MENU
                            MainOverlayType.OPTIONS_MENU -> MainOverlayType.NONE
                            else -> MainOverlayType.OPTIONS_MENU
                        }
                    },
                    onGoClick = {
                        if (activeOverlay == MainOverlayType.RANGE_TIME) {
                            activeOverlay = MainOverlayType.NONE
                            viewModel.generateRoute()
                        } else if (state.currentRoute == null) {
                            viewModel.generateRoute()
                        } else {
                            viewModel.toggleTracking()
                        }
                    },
                    onModeClick = {
                        activeOverlay = if (activeOverlay == MainOverlayType.MODE_SELECT) {
                            MainOverlayType.NONE
                        } else {
                            MainOverlayType.MODE_SELECT
                        }
                    },
                    goEnabled = hasLocationPermission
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
// 1. Карта Yandex MapKit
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
// 2. Кнопки сверху ("Сбросить" и "Обсудить"), когда маршрут построен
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
                        ),
                        shape = RoundedCornerShape(6.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                        modifier = Modifier.defaultMinSize(minHeight = 42.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.action_reset),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    if (state.selectedMovementType == 3) {
                        Button(
                            onClick = { state.currentRoute?.let(onDiscussRouteClick) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(6.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                            modifier = Modifier.defaultMinSize(minHeight = 42.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.action_discuss),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
// 3. Плашка "Тапните чтобы разместить метку" (PlacePin page)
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
                        text = stringResource(R.string.map_tap_to_place_pin),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
// 4. Позиционирование оверлеев строго по макету
            when (activeOverlay) {
                MainOverlayType.MODE_SELECT -> {
                    ModeSelectOverlay(
                        selectedType = state.selectedMovementType,
                        onSelectType = { type ->
                            viewModel.selectMovementType(type)
                            activeOverlay = MainOverlayType.NONE
                        },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 16.dp, bottom = 12.dp)
                    )
                }
                MainOverlayType.OPTIONS_MENU -> {
                    ModeOptionsOverlay(
                        selectedMovementType = state.selectedMovementType,
                        onPlanClick = {
                            activeOverlay = MainOverlayType.NONE
                            onPlanClick()
                        },
                        onRangeTimeClick = { activeOverlay = MainOverlayType.RANGE_TIME },
                        onPinsClick = { activeOverlay = MainOverlayType.PLACE_PIN },
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 16.dp, bottom = 12.dp)
                    )
                }
                MainOverlayType.RANGE_TIME -> {
                    RangeTimeOverlay(
                        state = state,
                        viewModel = viewModel,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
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
                            },
                            onSetAsStartClick = {
                                viewModel.setCustomStartPoint(pin.copy(name = "Старт"))
                                viewModel.removePin(idx)
                                selectedPinIndex = null
                                activeOverlay = MainOverlayType.PLACE_PIN
                            },
                                    modifier = Modifier
                                .align(Alignment.Center)
                                .offset(y = (-65).dp)
                        )
                    }
                }
                else -> Unit
            }
// 5. Индикатор загрузки или ошибки
            if (state.isLoading || state.errorMessage != null) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (state.isLoading) {
                            LoadingContent(text = stringResource(R.string.map_building_route))
                        } else if (state.errorMessage != null) {
                            ErrorContent(
                                message = state.errorMessage!!,
                                onRetryClick = { viewModel.clearError() }
                            )
                        }
                    }
                }
            }
            if (showLocationRationale) {
                AlertDialog(
                    onDismissRequest = { showLocationRationale = false },
                    title = { Text(stringResource(R.string.location_rationale_title)) },
                    text = { Text(stringResource(R.string.location_rationale_text)) },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                val intent = android.content.Intent(
                                    android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    android.net.Uri.fromParts("package", context.packageName, null)
                                )
                                context.startActivity(intent)
                            }
                        ) {
                            Text(stringResource(R.string.action_open_settings))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showLocationRationale = false }) {
                            Text(stringResource(R.string.action_later))
                        }
                    }
                )
            }
        }
    }
}
@Composable
private fun MainBottomBar(
    selectedMovementType: Int,
    isTracking: Boolean,
    isBackActionLeft: Boolean,
    onLeftClick: () -> Unit,
    onGoClick: () -> Unit,
    onModeClick: () -> Unit,
    goEnabled: Boolean = true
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
                icon = if (isBackActionLeft) Icons.AutoMirrored.Filled.ArrowBack else Icons.Default.Menu,
                label = if (isBackActionLeft) {
                    stringResource(R.string.action_back)
                } else {
                    stringResource(R.string.action_menu)
                },
                onClick = onLeftClick
            )
            Button(
                onClick = onGoClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isTracking) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    contentColor = if (isTracking) {
                        MaterialTheme.colorScheme.onError
                    } else {
                        MaterialTheme.colorScheme.onPrimary
                    }
                ),
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(horizontal = 28.dp, vertical = 8.dp),
                modifier = Modifier.defaultMinSize(minHeight = 42.dp),
                enabled = goEnabled
            ) {
                Text(
                    text = if (isTracking) {
                        stringResource(R.string.action_stop)
                    } else {
                        stringResource(R.string.action_go)
                    },
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                )
            }
            BottomCircleButton(
                icon = painterResource(modeIconRes),
                label = stringResource(R.string.action_mode),
                onClick = onModeClick
            )
        }
    }
}
private fun createPinBitmap(parseColor: Int): Bitmap {
    val size = 54
    val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.BLACK
        style = Paint.Style.FILL
    }
    val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.FILL
    }
    canvas.drawCircle(size / 2f, size / 2f, size / 2f - 4f, fillPaint)
    canvas.drawCircle(size / 2f, size / 2f, size / 5f, innerPaint)
    return bitmap
}