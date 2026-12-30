package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.CachedWeather
import com.example.data.GeminiApiService
import com.example.data.LocationHelper
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.ChatMessage
import com.example.model.ChatMode
import com.example.model.RecipeCatalogItem
import com.example.model.RecipesCatalog
import com.example.ui.components.ApiErrorCard
import com.example.ui.components.FCard
import com.example.ui.components.FCardWhite
import com.example.ui.components.FTextField
import com.example.ui.components.MandatoryWarningBox
import com.example.ui.components.MediaCaptureHelper
import com.example.ui.components.rememberImageBitmap
import com.example.ui.i18n.AppStrings
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.ui.components.VCard
import com.example.ui.components.VGradientCard
import com.example.ui.theme.CornflowerBlue
import com.example.ui.theme.CornflowerLight
import com.example.ui.theme.FBlack
import com.example.ui.theme.FCardBorder
import com.example.ui.theme.FGrayText
import com.example.ui.theme.FInkDark
import com.example.ui.theme.FSurfaceCard
import com.example.ui.theme.FSurfaceWhite
import com.example.ui.theme.FWarningBorder
import com.example.ui.theme.FurkanBlue
import com.example.ui.theme.GlassBarShadow
import com.example.ui.theme.HeartFavoriteRed
import com.example.ui.theme.WaterAzure
import com.example.ui.theme.WaterLight
import java.util.Locale

@Composable
fun AiChatScreen(
    chatMode: ChatMode,
    messages: List<ChatMessage>,
    inputText: String,
    attachmentUri: Uri?,
    isSending: Boolean,
    settings: AppSettings,
    strings: AppStrings,
    greetingText: String,
    cachedWeather: CachedWeather?,
    onRefreshWeather: () -> Unit,
    onModeChange: (ChatMode) -> Unit,
    onInputChange: (String) -> Unit,
    onAttachmentChange: (Uri?) -> Unit,
    onSend: (String?) -> Unit,
    onToast: (String) -> Unit,
    onSaveRecipeFromChat: (String) -> Unit = {},
    onSaveCustomRecipe: (RecipeCatalogItem) -> Boolean = { false },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val density = LocalDensity.current
    val swipeThresholdPx = remember(density) { with(density) { 64.dp.toPx() } }
    val listState = rememberLazyListState()
    var showPhotoSourceDialog by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var isListening by remember { mutableStateOf(false) }
    var dragAccumulatedPx by remember { mutableFloatStateOf(0f) }
    var pendingRecipeDraft by remember { mutableStateOf<RecipesCatalog.ExtractedRecipeDraft?>(null) }
    var textMode by remember { mutableStateOf(false) }

    // Text-to-Speech (tr-TR / en-US) state for AI message bubbles
    var ttsReady by remember { mutableStateOf(false) }
    var speakingMessageId by remember { mutableStateOf<String?>(null) }
    val tts = remember(context) {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val targetLocale = if (settings.language == AppLanguage.TR) Locale("tr", "TR") else Locale.US
                instance?.language = targetLocale
                ttsReady = true
            }
        }
        instance.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                speakingMessageId = utteranceId
            }

            override fun onDone(utteranceId: String?) {
                if (speakingMessageId == utteranceId) speakingMessageId = null
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                if (speakingMessageId == utteranceId) speakingMessageId = null
            }
        })
        instance
    }

    LaunchedEffect(settings.language, ttsReady) {
        if (ttsReady) {
            tts.language = if (settings.language == AppLanguage.TR) Locale("tr", "TR") else Locale.US
        }
    }

    DisposableEffect(tts) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    fun toggleSpeak(message: ChatMessage) {
        if (!ttsReady) {
            onToast(strings.ttsUnavailable)
            return
        }
        if (speakingMessageId == message.id) {
            tts.stop()
            speakingMessageId = null
            return
        }
        tts.stop()
        tts.language = if (settings.language == AppLanguage.TR) Locale("tr", "TR") else Locale.US
        val cleanSpeech = GeminiApiService.cleanForTts(message.text)
        val result = tts.speak(cleanSpeech, TextToSpeech.QUEUE_FLUSH, null, message.id)
        if (result == TextToSpeech.ERROR) {
            speakingMessageId = null
            onToast(strings.ttsUnavailable)
        } else {
            speakingMessageId = message.id
        }
    }

    val speechRecognizer = remember(context) {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else {
            null
        }
    }

    DisposableEffect(speechRecognizer) {
        onDispose {
            speechRecognizer?.destroy()
        }
    }

    LaunchedEffect(messages.size, isSending, chatMode) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onAttachmentChange(uri)
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            onAttachmentChange(uri)
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = MediaCaptureHelper.createTempPhotoUri(context)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            onToast(strings.cameraPermissionDenied)
        }
    }

    fun startSpeechRecognition() {
        val sr = speechRecognizer
        if (sr == null) {
            onToast(strings.chatVoiceUnavailable)
            return
        }
        sr.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                isListening = true
                onToast(strings.chatListening)
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                isListening = false
            }
            override fun onError(error: Int) {
                isListening = false
                onToast(strings.chatVoiceError)
            }
            override fun onResults(results: Bundle?) {
                isListening = false
                val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!text.isNullOrBlank()) {
                    onInputChange(text)
                    onToast(strings.chatVoiceDone)
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE,
                if (settings.language == AppLanguage.TR) "tr-TR" else "en-US"
            )
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        try {
            sr.startListening(intent)
        } catch (_: Exception) {
            isListening = false
            onToast(strings.chatVoiceUnavailable)
        }
    }

    val weatherLocationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            onRefreshWeather()
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startSpeechRecognition()
        } else {
            onToast(strings.micPermissionDenied)
        }
    }

    fun launchCameraWithChecks() {
        if (!settings.cameraEnabled) {
            onToast(strings.cameraDisabledInSettings)
            return
        }
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) {
            val uri = MediaCaptureHelper.createTempPhotoUri(context)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun toggleVoice() {
        if (!settings.micEnabled) {
            onToast(strings.micDisabledInSettings)
            return
        }
        if (isListening) {
            speechRecognizer?.stopListening()
            isListening = false
            return
        }
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) {
            startSpeechRecognition()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val headerTitle = if (chatMode == ChatMode.CALORIE) strings.chatHeaderTitle else strings.chatHeaderTitleRecipe
    val headerDesc = if (chatMode == ChatMode.CALORIE) strings.chatHeaderDesc else strings.chatHeaderDescRecipe
    val activeChips = if (chatMode == ChatMode.CALORIE) strings.chatChips else strings.chatChipsRecipe

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp)
            .pointerInput(chatMode) {
                detectHorizontalDragGestures(
                    onDragStart = { dragAccumulatedPx = 0f },
                    onDragCancel = { dragAccumulatedPx = 0f },
                    onDragEnd = {
                        if (dragAccumulatedPx <= -swipeThresholdPx && chatMode == ChatMode.CALORIE) {
                            onModeChange(ChatMode.RECIPE)
                        } else if (dragAccumulatedPx >= swipeThresholdPx && chatMode == ChatMode.RECIPE) {
                            onModeChange(ChatMode.CALORIE)
                        }
                        dragAccumulatedPx = 0f
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        dragAccumulatedPx += dragAmount
                    }
                )
            }
            .testTag("ai_chat_container"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Spacer(Modifier.height(2.dp))

        // Top Row: Time-based greeting + current weather (temp, rain %, simplified condition word)
        // Symbol-free and TTS-sanitized; tapping refreshes or requests location permission for weather.
        val cleanGreeting = remember(greetingText) { GeminiApiService.cleanForTts(greetingText) }
        val weatherIcon = when (cachedWeather?.conditionWord) {
            "güneşli" -> Icons.Filled.WbSunny
            "bulutlu" -> Icons.Filled.Cloud
            "şimşekli" -> Icons.Filled.Thunderstorm
            "yağmurlu" -> Icons.Filled.WaterDrop
            else -> Icons.Filled.MyLocation
        }
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = FSurfaceWhite,
            shadowElevation = 3.dp,
            border = BorderStroke(0.8.dp, FCardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(18.dp))
                .clickable {
                    if (LocationHelper.hasLocationPermission(context)) {
                        onRefreshWeather()
                    } else {
                        weatherLocationLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                }
                .testTag("ai_greeting_weather_row")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = cleanGreeting,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = FInkDark,
                    maxLines = 1
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = weatherIcon,
                        contentDescription = null,
                        tint = WaterAzure,
                        modifier = Modifier.size(16.dp)
                    )
                    val weatherText = if (cachedWeather != null) {
                        val raw = "${cachedWeather.temperatureC}° yağış %${cachedWeather.rainProbability} ${cachedWeather.conditionWord}"
                        GeminiApiService.cleanForTts(raw)
                    } else {
                        if (settings.language == AppLanguage.TR) "Hava durumu için dokun" else "Tap for weather"
                    }
                    Text(
                        text = weatherText,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (cachedWeather != null) FInkDark else CornflowerBlue,
                        maxLines = 1
                    )
                }
            }
        }

        // Soft Glass Welcome Card matching the rest of the app
        VGradientCard(
            brush = Brush.horizontalGradient(listOf(Color(0xFFEDF6F0), FSurfaceWhite)),
            borderColor = CornflowerBlue.copy(alpha = 0.2f),
            cornerRadius = 20.dp,
            padding = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(CornflowerBlue, WaterAzure))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (chatMode == ChatMode.CALORIE) "AI" else "T",
                        color = FSurfaceWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = headerTitle,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FInkDark
                    )
                    Text(
                        text = headerDesc,
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 15.sp),
                        color = FGrayText
                    )
                }
                Surface(
                    onClick = { textMode = !textMode },
                    shape = CircleShape,
                    color = if (textMode) WaterAzure else CornflowerLight,
                    border = BorderStroke(1.dp, if (textMode) WaterAzure else CornflowerBlue.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("chat_text_mode_toggle")
                ) {
                    Text(
                        text = if (settings.language == AppLanguage.TR) "Metin Modu" else "Text Mode",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (textMode) FSurfaceWhite else CornflowerBlue,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        maxLines = 1
                    )
                }
            }
        }

        // Soft Blue Quick Prompt Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            activeChips.forEachIndexed { idx, chip ->
                Surface(
                    shape = CircleShape,
                    color = CornflowerLight,
                    border = BorderStroke(0.8.dp, CornflowerBlue.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable { onSend(chip) }
                        .testTag("chat_chip_$idx")
                ) {
                    Text(
                        text = chip,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CornflowerBlue,
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                        maxLines = 1
                    )
                }
            }
        }

        // Wide, spacious Chat Messages List (swipe horizontally to switch Kalori / Tarif)
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                ChatBubble(
                    msg = msg,
                    isSpeaking = speakingMessageId == msg.id,
                    strings = strings,
                    isTr = settings.language == AppLanguage.TR,
                    textMode = textMode,
                    onToggleSpeak = { toggleSpeak(msg) },
                    onCopyText = { textToCopy ->
                        val clean = GeminiApiService.cleanForTts(textToCopy)
                        clipboard.setText(AnnotatedString(clean))
                        onToast(if (settings.language == AppLanguage.TR) "Metin kopyalandı." else "Text copied.")
                    },
                    onShareText = { textToShare ->
                        val clean = GeminiApiService.cleanForTts(textToShare)
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, clean)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, headerTitle))
                    },
                    onSaveRecipe = if (!msg.isUser && !msg.isError && RecipesCatalog.looksLikeRecipeMessage(msg.text)) {
                        {
                            val draft = RecipesCatalog.extractRecipeDraft(msg.text)
                            if (draft.needsManualTitle || draft.title.isBlank()) {
                                pendingRecipeDraft = draft
                            } else {
                                onSaveRecipeFromChat(msg.text)
                            }
                        }
                    } else null
                )
            }
            if (isSending) {
                item(key = "typing") {
                    ChatBubble(
                        msg = ChatMessage(
                            id = "typing",
                            isUser = false,
                            text = strings.chatTyping
                        ),
                        isSpeaking = false,
                        strings = strings,
                        isTr = settings.language == AppLanguage.TR,
                        textMode = textMode,
                        onToggleSpeak = null,
                        onSaveRecipe = null
                    )
                }
            }
        }

        // Attachment preview bar
        if (attachmentUri != null) {
            val previewBmp = rememberImageBitmap(attachmentUri, maxDim = 240)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(2.dp, RoundedCornerShape(16.dp), ambientColor = GlassBarShadow)
                    .clip(RoundedCornerShape(16.dp))
                    .background(FSurfaceWhite)
                    .border(0.8.dp, CornflowerBlue.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (previewBmp != null) {
                        Image(
                            bitmap = previewBmp,
                            contentDescription = strings.chatPhotoAttached,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                    }
                    Text(
                        text = strings.chatPhotoAttached,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = FInkDark
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = CornflowerLight,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { onAttachmentChange(null) }
                        .testTag("chat_remove_attachment")
                ) {
                    Text(
                        text = strings.chatRemoveAttachment,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = CornflowerBlue,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // Clean Glass Chat Input Bar (Camera/Gallery + Text + Mic + Send)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(22.dp), ambientColor = GlassBarShadow)
                .clip(RoundedCornerShape(22.dp))
                .background(FSurfaceWhite)
                .border(0.8.dp, FCardBorder, RoundedCornerShape(22.dp))
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(
                onClick = { showPhotoSourceDialog = true },
                modifier = Modifier.testTag("chat_attach_photo_btn")
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(CornflowerLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CameraAlt,
                        contentDescription = strings.btnCamera,
                        tint = CornflowerBlue,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            FTextField(
                value = inputText,
                onValueChange = onInputChange,
                placeholder = strings.chatInputPlaceholder,
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSend(null) }),
                testTag = "chat_input_field",
                modifier = Modifier.weight(1f)
            )

            // Pulsing Microphone button
            val pulseScale by if (isListening) {
                rememberInfiniteTransition(label = "micPulse").animateFloat(
                    initialValue = 1f,
                    targetValue = 1.12f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(550),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "pulseScale"
                )
            } else {
                remember { mutableStateOf(1f) }
            }

            IconButton(
                onClick = { toggleVoice() },
                modifier = Modifier.testTag("chat_mic_btn")
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(if (isListening) FWarningBorder else WaterLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                        contentDescription = strings.settingsMicPermTitle,
                        tint = if (isListening) FSurfaceWhite else WaterAzure,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            IconButton(
                onClick = { onSend(null) },
                enabled = !isSending,
                modifier = Modifier.testTag("chat_send_btn")
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(CornflowerBlue, WaterAzure))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = FSurfaceWhite,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Mandatory Red Warning Box
        MandatoryWarningBox(text = strings.warningBox)
        Spacer(Modifier.height(4.dp))
    }

    if (showPhotoSourceDialog) {
        AlertDialog(
            onDismissRequest = { showPhotoSourceDialog = false },
            containerColor = FSurfaceWhite,
            title = {
                Text(
                    text = strings.chatPhotoAttached.replace(" eklendi", "").replace(" attached", ""),
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CornflowerLight,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clickable {
                                showPhotoSourceDialog = false
                                launchCameraWithChecks()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = CornflowerBlue)
                            Text(strings.btnCamera, fontWeight = FontWeight.Bold, color = FInkDark)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = FSurfaceCard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clickable {
                                showPhotoSourceDialog = false
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = WaterAzure)
                            Text(strings.btnGallery, fontWeight = FontWeight.Bold, color = FInkDark)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPhotoSourceDialog = false }) {
                    Text(strings.btnClearImage.substringBefore(" "), color = FBlack, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    val draftToEdit = pendingRecipeDraft
    if (draftToEdit != null) {
        val isTr = settings.language == AppLanguage.TR
        var editTitle by remember(draftToEdit) { mutableStateOf(draftToEdit.title) }
        var editKcal by remember(draftToEdit) { mutableStateOf(draftToEdit.calories.toString()) }
        var editProtein by remember(draftToEdit) { mutableStateOf(draftToEdit.proteinG.toString()) }
        var editIngredients by remember(draftToEdit) { mutableStateOf(draftToEdit.ingredients) }
        val trimmedTitle = editTitle.trim()

        AlertDialog(
            onDismissRequest = { pendingRecipeDraft = null },
            title = {
                Text(
                    text = if (isTr) "Tarif Adını Onayla" else "Confirm Recipe Name",
                    fontWeight = FontWeight.ExtraBold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isTr) {
                            "İsimsiz kayıt engellendi. Lütfen yemeğin adını girerek favorilere ekle."
                        } else {
                            "Nameless save blocked. Enter the dish name to save to favorites."
                        },
                        fontSize = 12.sp,
                        color = FGrayText
                    )
                    OutlinedTextField(
                        value = editTitle,
                        onValueChange = { editTitle = it },
                        label = { Text(if (isTr) "Yemek Adı (Zorunlu)" else "Dish Name (Required)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("recipe_name_input_dialog")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = editKcal,
                            onValueChange = { editKcal = it.filter { ch -> ch.isDigit() }.take(4) },
                            label = { Text("kcal") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = editProtein,
                            onValueChange = { editProtein = it.filter { ch -> ch.isDigit() }.take(3) },
                            label = { Text("Protein (g)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = editIngredients,
                        onValueChange = { editIngredients = it },
                        label = { Text(if (isTr) "Malzemeler" else "Ingredients") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = trimmedTitle.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HeartFavoriteRed,
                        contentColor = Color.White
                    ),
                    onClick = {
                        val cal = editKcal.toIntOrNull()?.coerceIn(20, 3000) ?: draftToEdit.calories
                        val prot = editProtein.toIntOrNull()?.coerceIn(0, 250) ?: draftToEdit.proteinG
                        val item = RecipeCatalogItem(
                            id = "ai_${System.currentTimeMillis()}",
                            number = 0,
                            title = trimmedTitle,
                            ingredients = editIngredients.trim().ifBlank { "Belirtilmedi" },
                            calories = cal,
                            proteinG = prot,
                            carbsG = draftToEdit.carbsG,
                            fatG = draftToEdit.fatG,
                            aiSteps = draftToEdit.steps,
                            isFromAiChat = true
                        )
                        val saved = onSaveCustomRecipe(item)
                        if (!saved) {
                            onSaveRecipeFromChat("${item.title}\nMalzemeler: ${item.ingredients}\n${item.calories} kcal ${item.proteinG} g protein")
                        }
                        pendingRecipeDraft = null
                    },
                    modifier = Modifier.testTag("recipe_confirm_save_btn")
                ) {
                    Text(if (isTr) "Favoriye Ekle" else "Save Favorite", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRecipeDraft = null }) {
                    Text(if (isTr) "Vazgeç" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun ChatBubble(
    msg: ChatMessage,
    isSpeaking: Boolean,
    strings: AppStrings,
    isTr: Boolean = true,
    textMode: Boolean = false,
    onToggleSpeak: (() -> Unit)?,
    onCopyText: ((String) -> Unit)? = null,
    onShareText: ((String) -> Unit)? = null,
    onSaveRecipe: (() -> Unit)? = null
) {
    if (msg.isUser) {
        val imgBmp = rememberImageBitmap(msg.imageUri, maxDim = 480)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 310.dp)
                    .shadow(3.dp, RoundedCornerShape(18.dp, 6.dp, 18.dp, 18.dp), ambientColor = GlassBarShadow)
                    .clip(RoundedCornerShape(18.dp, 6.dp, 18.dp, 18.dp))
                    .background(Brush.linearGradient(listOf(CornflowerBlue, WaterAzure)))
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (imgBmp != null) {
                    Image(
                        bitmap = imgBmp,
                        contentDescription = "User photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 150.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }
                Text(
                    text = msg.text,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 13.sp,
                        lineHeight = 18.5.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = FSurfaceWhite
                )
            }
        }
    } else if (msg.isError) {
        ApiErrorCard(
            message = msg.text,
            testTag = "chat_error_bubble"
        )
    } else if (textMode) {
        val cleanText = remember(msg.text) { GeminiApiService.cleanForTts(msg.text) }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(FSurfaceWhite)
                .border(0.8.dp, FCardBorder, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("chat_plain_text_row_${msg.id}"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = cleanText,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                ),
                color = FInkDark
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onSaveRecipe != null) {
                    Surface(
                        onClick = onSaveRecipe,
                        shape = RoundedCornerShape(10.dp),
                        color = HeartFavoriteRed.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, HeartFavoriteRed),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("save_recipe_from_chat_${msg.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.Favorite, contentDescription = null, tint = HeartFavoriteRed, modifier = Modifier.size(13.dp))
                            Text(
                                text = if (isTr) "Favoriye Ekle" else "Save Favorite",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFDC2626)
                            )
                        }
                    }
                }
                if (onCopyText != null) {
                    Surface(
                        onClick = { onCopyText(cleanText) },
                        shape = RoundedCornerShape(10.dp),
                        color = CornflowerLight,
                        modifier = Modifier.testTag("chat_copy_btn_${msg.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = CornflowerBlue, modifier = Modifier.size(13.dp))
                            Text(if (isTr) "Kopyala" else "Copy", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = CornflowerBlue)
                        }
                    }
                }
                if (onShareText != null) {
                    Surface(
                        onClick = { onShareText(cleanText) },
                        shape = RoundedCornerShape(10.dp),
                        color = CornflowerLight,
                        modifier = Modifier.testTag("chat_share_btn_${msg.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, tint = CornflowerBlue, modifier = Modifier.size(13.dp))
                            Text(if (isTr) "Paylaş" else "Share", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = CornflowerBlue)
                        }
                    }
                }
                if (onToggleSpeak != null) {
                    Spacer(Modifier.weight(1f))
                    IconButton(
                        onClick = onToggleSpeak,
                        modifier = Modifier.testTag("tts_btn_${msg.id}")
                    ) {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = if (isSpeaking) strings.ttsStopLabel else strings.ttsSpeakLabel,
                            tint = if (isSpeaking) WaterAzure else CornflowerBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(CornflowerBlue, WaterAzure))),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "F",
                    color = FSurfaceWhite,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                VCard(
                    cornerRadius = 18.dp,
                    padding = 13.dp,
                    shadowElevation = 2.dp
                ) {
                    Text(
                        text = msg.text,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        ),
                        color = FInkDark
                    )
                    if (onSaveRecipe != null || onToggleSpeak != null) {
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (onSaveRecipe != null) Arrangement.SpaceBetween else Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (onSaveRecipe != null) {
                                Surface(
                                    onClick = onSaveRecipe,
                                    shape = RoundedCornerShape(12.dp),
                                    color = HeartFavoriteRed.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, HeartFavoriteRed),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("save_recipe_from_chat_${msg.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Favorite,
                                            contentDescription = null,
                                            tint = HeartFavoriteRed,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = if (isTr) "Favoriye Ekle" else "Save Favorite",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFFDC2626)
                                        )
                                    }
                                }
                            }
                            if (onToggleSpeak != null) {
                                IconButton(
                                    onClick = onToggleSpeak,
                                    modifier = Modifier.testTag("tts_btn_${msg.id}")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(if (isSpeaking) WaterAzure else CornflowerLight),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = if (isSpeaking) strings.ttsStopLabel else strings.ttsSpeakLabel,
                                            tint = if (isSpeaking) FSurfaceWhite else CornflowerBlue,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
