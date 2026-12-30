package com.example.ui.i18n

import com.example.model.AppLanguage

interface AppStrings {
    val headerSubtitle: String
    val familyBadge: String
    val navLabel: String
    val navHistory: String
    val navList: String
    val navAiCenter: String
    val navMeal: String
    val navMarket: String
    val navSettings: String
    val warningBox: String
    // Buttons & common
    val btnCamera: String
    val btnGallery: String
    val btnClearImage: String
    val gramLabel: String
    val gramHintLabel: String
    val gramHintMeal: String
    val gramHelper: String
    // Label Screen
    val labelTitle: String
    val labelDesc: String
    val btnAnalyzeLabel: String
    val labelLoadingTitle: String
    val labelLoadingDesc: String
    val labelPhotoRequired: String
    // New Navigation & Common
    val navToday: String
    val navFitness: String
    val navCoach: String
    val navProgress: String
    val backBtnLabel: String
    val saveBtn: String
    val deleteBtnLabel: String
    val hoursShortLabel: String
    val minutesShortLabel: String
    val streakLabel: (Int) -> String
    val streakDaysLabel: String
    // Quick Add Sheet
    val quickAddTitle: String
    val quickAddPhotoMeal: String
    val quickAddLabel: String
    val quickAddWater: String
    val quickAddFasting: String
    val quickAddWorkout: String
    val quickAddWeight: String
    val quickAddShoppingList: String
    // Today Dashboard
    val calorieEatenLabel: String
    val calorieBurnedLabel: String
    val calorieRemainingLabel: String
    val calorieOverLabel: String
    val calorieGoalPill: (Int) -> String
    val editGoalsDialogTitle: String
    val goalCalorieInput: String
    val goalCarbsInput: String
    val goalProteinInput: String
    val goalFatInput: String
    val goalsSavedToast: String
    val todayMealsTitle: String
    val todayMealsSubtitle: String
    val todayMealsEmptyTitle: String
    val todayMealsEmptyDesc: String
    val btnPhotoMealShort: String
    val mealEatenYes: String
    val mealEatenNo: String
    val manualMealAddTitle: String
    val manualMealNameHint: String
    val mealAddedToTodayToast: String
    // Water Card
    val waterCardTitle: String
    val waterGoalEditTitle: String
    val waterReminderLabel: String
    val waterReminderActive: String
    val waterReminderOff: String
    val waterReminderEveryHours: (Int) -> String
    val waterReminderOnToast: (Int) -> String
    val waterReminderOffToast: String
    val waterReminderDeniedToast: String
    val waterAddedToast: (Int) -> String
    // Fasting Card & Dial Screen
    val fastingCardTitle: String
    val fastingScreenTitle: String
    val fastingScreenSubtitle: String
    val fastingLastMealShort: String
    val fastingFirstMealShort: String
    val fastingEditBtn: String
    val fastingDialBtn: String
    val fastingStartBtn: String
    val fastingStopBtn: String
    val fastingCustomPlan: String
    val fastingCustomDurationLabel: String
    val fastingNightLabel: String
    val fastingDayLabel: String
    val fastingDragHint: String
    val fastingRunningLabel: String
    val fastingPlannedLabel: String
    val fastingLeftLabel: String
    val fastingCompletedText: String
    val fastingRemainingFormat: (Long, Long, Long) -> String
    val fastingSavedToast: String
    val fastingStartedToast: String
    val fastingStoppedToast: String
    // Fitness Screen
    val fitnessTitle: String
    val fitnessSubtitle: String
    val fitnessTodayBurnedLabel: String
    val fitnessActivityCountLabel: String
    val fitnessQuickPresetsTitle: String
    val fitnessAddCustomTitle: String
    val fitnessNameHint: String
    val fitnessMinutesHint: String
    val fitnessKcalHint: String
    val fitnessAddBtn: String
    val fitnessTodayListTitle: String
    val fitnessEmptyList: String
    val fitnessInvalidToast: String
    val workoutAddedToast: (String, Int) -> String
    val presetWalk: String
    val presetRun: String
    val presetCycle: String
    val presetWeights: String
    val presetPilates: String
    val presetSwim: String
    // Progress / Weight Screen
    val progressTitle: String
    val progressSubtitle: String
    val weightCurrentLabel: String
    val weightTargetLabel: String
    val weightEditTargetTitle: String
    val weightGoalReached: String
    val weightRemainingToLose: (Float) -> String
    val weightRemainingToGain: (Float) -> String
    val weightChartTitle: String
    val weightChartEmptyHint: String
    val weightAddTitle: String
    val weightNoteHint: String
    val weightAddBtn: String
    val weightHistoryTitle: String
    val weightEmptyList: String
    val weightInvalidToast: String
    val weightSavedToast: String
    // Settings Market Module Toggle
    val settingsMarketModuleTitle: String
    val settingsMarketModuleDesc: String
    // Meal Screen
    val mealTitle: String
    val mealDesc: String
    val oilToggleTitle: String
    val oilToggleOff: String
    val oilToggleOn: String
    val btnAnalyzeMeal: String
    val mealLoadingTitle: String
    val mealLoadingDesc: String
    val mealPhotoRequired: String
    // Analysis Card
    val tagEstimatedProduct: String
    val tagEstimatedMeal: String
    val metricCalories: String
    val metricProtein: String
    val metricCarbs: String
    val metricFat: String
    val metricSugar: String
    val metricSalt: String
    val scoreTitle: String
    val sectionFeatures: String
    val sectionRisks: String
    val sectionAllergens: String
    val oilAppliedYes: String
    val oilAppliedNo: String
    // AI Chat
    val modeCalorie: String
    val modeRecipe: String
    val modeSwitchedToCalorie: String
    val modeSwitchedToRecipe: String
    val chatHeaderTitle: String
    val chatHeaderDesc: String
    val chatInitialGreeting: String
    val chatChips: List<String>
    val chatHeaderTitleRecipe: String
    val chatHeaderDescRecipe: String
    val chatInitialGreetingRecipe: String
    val chatChipsRecipe: List<String>
    val ttsSpeakLabel: String
    val ttsStopLabel: String
    val ttsUnavailable: String
    val chatInputPlaceholder: String
    val chatPhotoAttached: String
    val chatRemoveAttachment: String
    val chatTyping: String
    val chatPhotoOnlyPrompt: String
    val chatListening: String
    val chatVoiceDone: String
    val chatVoiceError: String
    val chatVoiceUnavailable: String
    // History
    val historyTitle: String
    val historyPrivacyDesc: String
    val historyEmpty: String
    val historyClearNow: String
    val historyClearedToast: String
    val historyBadgeLabel: String
    val historyBadgeMeal: String
    val historyPortion: String
    val historyMacros: String
    val historySummary: String
    val historyRetentionNote: (Int) -> String
    // Settings
    val settingsLangTitle: String
    val settingsPermTitle: String
    val settingsCameraPermTitle: String
    val settingsCameraPermDesc: String
    val settingsMicPermTitle: String
    val settingsMicPermDesc: String
    val settingsRetentionTitle: String
    val settingsRetentionDesc: String
    val settingsFamilyTitle: String
    val settingsFamilyBody: String
    val settingsClearDataBtn: String
    val settingsAllDataCleared: String
    val settingsPermSaved: String
    val settingsRetentionSaved: (Int) -> String
    val retentionOptionLabel: (Int) -> String
    // Permissions / toasts
    val cameraDisabledInSettings: String
    val micDisabledInSettings: String
    val cameraPermissionDenied: String
    val micPermissionDenied: String
    val analysisSavedToast: String
    val imageLoadError: String
    // Shopping List & Pantry
    val listSubTabShopping: String
    val listSubTabPantry: String
    val shoppingDefaultListName: String
    val shoppingTitle: String
    val shoppingSubtitle: String
    val shoppingItemPlaceholder: String
    val shoppingAddItemBtn: String
    val shoppingLimitWarning: String
    val shoppingEmptyItems: String
    val shoppingNoListsTitle: String
    val shoppingNoListsDesc: String
    val shoppingCreateListBtn: String
    val shoppingDeleteListBtn: String
    val shoppingCreateDialogTitle: String
    val shoppingCreateDialogHint: String
    val shoppingCreateConfirm: String
    val shoppingDeleteDialogTitle: String
    val shoppingDeleteDialogDesc: String
    val shoppingDeleteConfirm: String
    val shoppingCancel: String
    val shoppingListCreatedToast: (String) -> String
    val shoppingListDeletedToast: (Int) -> String
    val shoppingListCompletedToast: (String) -> String
    val shoppingCompletedHint: String
    // Completed shopping lists inside History
    val completedListsTitle: String
    val completedListsRetentionNote: String
    val completedListsEmpty: String
    val completedListsClearBtn: String
    val completedListsClearedToast: String
    val completedListsItemCount: (Int) -> String
    val completedListsRemainingHours: (Int) -> String
    val completedListsItemsLabel: String
    // Pantry Inventory
    val pantryTitle: String
    val pantryDesc: String
    val pantryInputPlaceholder: String
    val pantryAddBtn: String
    val pantryEmpty: String
    val pantryAddedToast: (Int) -> String
    val pantryFindRecipeBtn: String
    val pantryFindingRecipe: String
    val pantryNeedIngredientsToast: String
    val pantryImpossibleFallback: String
    val pantryOptionalExtrasTitle: String
    val pantryRecipeResultTag: String
    // Settings shortcut
    val settingsPantryShortcutTitle: String
    val settingsPantryShortcutDesc: String
    val settingsPantryShortcutBtn: String
    val settingsFamilyCardTitle: String
    val settingsFamilyCardBadge: String
    val settingsFamilyCardNote: String
    // Market Finder
    val marketTitle: String
    val marketSubtitle: String
    val marketAllowedBrandsLabel: String
    val marketUseGpsBtn: String
    val marketRefreshLocationBtn: String
    val marketManualToggleBtn: String
    val marketDistrictPlaceholder: String
    val marketSearchDistrictBtn: String
    val marketPermissionNeededDesc: String
    val marketLocating: String
    val marketLoading: String
    val marketResultsHeader: String
    val marketDistanceCol: String
    val marketActionCol: String
    val marketDirectionsBtn: String
    val marketNoResults: String
    val marketMapsError: String
    val marketFilterAll: String
    // Offline overlay
    val offlineTitle: String
    val offlineSubtitle: String
    val offlineRetryBtn: String
    val offlineStillOfflineToast: String
}

private object TurkishStrings : AppStrings {
    override val headerSubtitle = "Akıllı Besin & Etiket Asistanı"
    override val familyBadge = "Aile İçi Sürüm"
    override val navLabel = "Etiket"
    override val navHistory = "Geçmiş"
    override val navList = "Liste"
    override val navAiCenter = "AI"
    override val navMeal = "Foto"
    override val navMarket = "Market"
    override val navSettings = "Ayarlar"
    override val warningBox = "Bu içerik yapay zeka tahminidir, tıbbi tavsiye yerine geçmez. Alerji, diyabet veya özel sağlık durumlarında ürün etiketini ve uzman görüşünü esas alın."
    override val btnCamera = "Kameradan Çek"
    override val btnGallery = "Galeriden Seç"
    override val btnClearImage = "Fotoğrafı Kaldır"
    override val gramLabel = "Gramaj (g) - İsteğe bağlı"
    override val gramHintLabel = "Örn: 45"
    override val gramHintMeal = "Örn: 250"
    override val gramHelper = "Etikette görünüyorsa veya biliyorsanız yazın; boş bırakırsanız tahmin edilir."
    override val labelTitle = "Etiket Okuyucu"
    override val labelDesc = "Paketli gıdanın arkasındaki İçindekiler ve Besin Değerleri fotoğrafını çekin veya galeriden yükleyin."
    override val btnAnalyzeLabel = "Etiketi Analiz Et"
    override val labelLoadingTitle = "Etiket inceleniyor..."
    override val labelLoadingDesc = "İçindekiler, kalori ve tahmini denge skoru hazırlanıyor."
    override val labelPhotoRequired = "Lütfen önce bir etiket fotoğrafı çekin veya galeriden seçin."
    override val navToday = "Beslenme"
    override val navFitness = "Fitness"
    override val navCoach = "Koç"
    override val navProgress = "İlerleme"
    override val backBtnLabel = "Geri"
    override val saveBtn = "Kaydet"
    override val deleteBtnLabel = "Sil"
    override val hoursShortLabel = "saat"
    override val minutesShortLabel = "dk"
    override val streakLabel: (Int) -> String = { n -> "$n gün seri" }
    override val streakDaysLabel = "gün seri"
    override val quickAddTitle = "Hızlı Ekle"
    override val quickAddPhotoMeal = "Fotoğrafla Yemek"
    override val quickAddLabel = "Etiket Okuyucu"
    override val quickAddWater = "Su Ekle +250 ml"
    override val quickAddFasting = "Oruç Kadranı"
    override val quickAddWorkout = "Spor Ekle"
    override val quickAddWeight = "Kilo Ekle"
    override val quickAddShoppingList = "Liste ve Dolap"
    override val calorieEatenLabel = "Yenilen"
    override val calorieBurnedLabel = "Yakılan"
    override val calorieRemainingLabel = "Kalan kcal"
    override val calorieOverLabel = "Hedef aşıldı"
    override val calorieGoalPill: (Int) -> String = { g -> "Hedef: $g kcal" }
    override val editGoalsDialogTitle = "Günlük Hedefler"
    override val goalCalorieInput = "Kalori Hedefi (kcal)"
    override val goalCarbsInput = "Karbonhidrat (g)"
    override val goalProteinInput = "Protein (g)"
    override val goalFatInput = "Yağ (g)"
    override val goalsSavedToast = "Günlük hedefler kaydedildi."
    override val todayMealsTitle = "Günlük Yemek Listesi"
    override val todayMealsSubtitle = "Yedim işaretlenenler üstteki Yenilen toplamına eklenir."
    override val todayMealsEmptyTitle = "Bugün henüz yemek eklenmedi"
    override val todayMealsEmptyDesc = "Fotoğraf çekip okutabilir veya artı ile manuel ekleyebilirsiniz."
    override val btnPhotoMealShort = "Fotoğraf"
    override val mealEatenYes = "Yedim"
    override val mealEatenNo = "Yemedim"
    override val manualMealAddTitle = "Manuel Yemek Ekle"
    override val manualMealNameHint = "Yemek adı"
    override val mealAddedToTodayToast = "Yemek bugünkü listeye eklendi."
    override val waterCardTitle = "Su Takibi"
    override val waterGoalEditTitle = "Günlük Su Hedefi"
    override val waterReminderLabel = "Su hatırlatıcısı"
    override val waterReminderActive = "Hatırlatıcı açık"
    override val waterReminderOff = "Hatırlatıcı kapalı"
    override val waterReminderEveryHours: (Int) -> String = { h -> "Her $h saat" }
    override val waterReminderOnToast: (Int) -> String = { h -> "Su hatırlatıcısı her $h saatte bir olarak ayarlandı." }
    override val waterReminderOffToast = "Su hatırlatıcısı kapatıldı."
    override val waterReminderDeniedToast = "Bildirim izni verilmediği için hatırlatıcı açılamadı."
    override val waterAddedToast: (Int) -> String = { ml -> if (ml >= 0) "$ml ml su eklendi." else "${-ml} ml geri alındı." }
    override val fastingCardTitle = "Aralıklı Oruç"
    override val fastingScreenTitle = "Oruç Kadranı"
    override val fastingScreenSubtitle = "24 saatlik kadranı sürükleyerek veya saat seçerek düzenleyin."
    override val fastingLastMealShort = "Son Yemek"
    override val fastingFirstMealShort = "İlk Yemek"
    override val fastingEditBtn = "Düzenle"
    override val fastingDialBtn = "Kadran"
    override val fastingStartBtn = "Oruca Başla"
    override val fastingStopBtn = "Orucu Bitir"
    override val fastingCustomPlan = "Özel"
    override val fastingCustomDurationLabel = "Özel Oruç Süresi"
    override val fastingNightLabel = "Gece"
    override val fastingDayLabel = "Gündüz"
    override val fastingDragHint = "Son yemeği sürükle"
    override val fastingRunningLabel = "Aktif Oruç"
    override val fastingPlannedLabel = "Planlanan Süre"
    override val fastingLeftLabel = "kaldı"
    override val fastingCompletedText = "Oruç tamamlandı"
    override val fastingRemainingFormat: (Long, Long, Long) -> String = { h, m, s -> String.format(java.util.Locale.US, "Kalan: %02ds %02dd %02dsn", h, m, s) }
    override val fastingSavedToast = "Oruç planı kaydedildi."
    override val fastingStartedToast = "Oruç sayacı başlatıldı."
    override val fastingStoppedToast = "Oruç tamamlandı olarak durduruldu."
    override val fitnessTitle = "Fitness"
    override val fitnessSubtitle = "Girilen spor kalorisi bugünkü Yakılan alanına eklenir."
    override val fitnessTodayBurnedLabel = "Bugün Yakılan Kalori"
    override val fitnessActivityCountLabel = "aktivite"
    override val fitnessQuickPresetsTitle = "Hızlı Aktivite Ekle"
    override val fitnessAddCustomTitle = "Özel Spor Kaydı"
    override val fitnessNameHint = "Spor veya aktivite adı"
    override val fitnessMinutesHint = "Süre (dk)"
    override val fitnessKcalHint = "Yakılan kcal"
    override val fitnessAddBtn = "Spor Kaydı Ekle"
    override val fitnessTodayListTitle = "Bugünkü Aktiviteler"
    override val fitnessEmptyList = "Henüz spor kaydı yok. Yukarıdan hızlıca ekleyebilirsiniz."
    override val fitnessInvalidToast = "Lütfen aktivite adı, süre ve kalori değerlerini doğru girin."
    override val workoutAddedToast: (String, Int) -> String = { n, k -> "$n eklendi, $k kcal yakılanlara yazıldı." }
    override val presetWalk = "Yürüyüş"
    override val presetRun = "Koşu"
    override val presetCycle = "Bisiklet"
    override val presetWeights = "Ağırlık"
    override val presetPilates = "Pilates"
    override val presetSwim = "Yüzme"
    override val progressTitle = "İlerleme ve Kilo"
    override val progressSubtitle = "Mevcut kilonuz, hedefiniz ve günlük seriniz burada takip edilir."
    override val weightCurrentLabel = "Mevcut Kilo"
    override val weightTargetLabel = "Hedef"
    override val weightEditTargetTitle = "Hedef Kiloyu Düzenle"
    override val weightGoalReached = "Hedef kilodasınız"
    override val weightRemainingToLose: (Float) -> String = { d -> String.format(java.util.Locale.US, "Hedefe %.1f kg kaldı", d) }
    override val weightRemainingToGain: (Float) -> String = { d -> String.format(java.util.Locale.US, "Hedefe %.1f kg var", d) }
    override val weightChartTitle = "Kilo Değişim Grafiği"
    override val weightChartEmptyHint = "Grafik için en az iki kilo kaydı ekleyin."
    override val weightAddTitle = "Yeni Kilo Kaydı"
    override val weightNoteHint = "Kısa not (isteğe bağlı)"
    override val weightAddBtn = "Kilo Kaydet"
    override val weightHistoryTitle = "Geçmiş Kilo Kayıtları"
    override val weightEmptyList = "Henüz kilo kaydı bulunmuyor."
    override val weightInvalidToast = "Lütfen geçerli bir kilo değeri girin."
    override val weightSavedToast = "Kilo kaydı kaydedildi."
    override val settingsMarketModuleTitle = "Market Modu"
    override val settingsMarketModuleDesc = "Açık olduğunda Hızlı Ekle menüsünde görünür; kapatıldığında gizlenir."
    override val mealTitle = "Fotoğrafla Kalori"
    override val mealDesc = "Tabağınızdaki yemeğin fotoğrafını çekin veya yükleyin; porsiyon, kalori ve denge skorunu öğrenin."
    override val oilToggleTitle = "İçinde Yağ Var mı?"
    override val oilToggleOff = "Kapalı = Yok (haşlama / yağsız)"
    override val oilToggleOn = "Açık = Var (pişirme yağı / sos)"
    override val btnAnalyzeMeal = "Yemeği Analiz Et"
    override val mealLoadingTitle = "Yemek analiz ediliyor..."
    override val mealLoadingDesc = "Tahmini yemek adı, gramaj, kalori ve denge skoru hesaplanıyor."
    override val mealPhotoRequired = "Lütfen önce bir yemek fotoğrafı çekin veya galeriden seçin."
    override val tagEstimatedProduct = "Ürün Adı / Tahmini Ad"
    override val tagEstimatedMeal = "Tahmini Yemek Adı"
    override val metricCalories = "Kalori"
    override val metricProtein = "Protein"
    override val metricCarbs = "Karb."
    override val metricFat = "Yağ"
    override val metricSugar = "Şeker"
    override val metricSalt = "Tuz"
    override val scoreTitle = "Tahmini Besin Dengesi Skoru"
    override val sectionFeatures = "Özellikleri & İçindekiler Ne İçin Kullanılıyor?"
    override val sectionRisks = "Tüketim Önerisi & Fazla Tüketim Riskleri"
    override val sectionAllergens = "Olası Alerjenler ve Okunamayan Kısımlar"
    override val oilAppliedYes = "Yağ seçimi: Var (+yağ/kalori)"
    override val oilAppliedNo = "Yağ seçimi: Yok (daha hafif)"
    override val modeCalorie = "Kalori"
    override val modeRecipe = "Tarif"
    override val modeSwitchedToCalorie = "Mod: Kalori (kalori, makro ve etiket odaklı)"
    override val modeSwitchedToRecipe = "Mod: Tarif (malzeme, ölçü ve adım adım)"
    override val chatHeaderTitle = "Kilo Verme Koçu • Kalori"
    override val chatHeaderDesc = "Günlük kalori, spor, su, oruç ve kilo hedefinize göre sade Türkçe öneriler alın."
    override val chatInitialGreeting = "Selam. Ben Kilo Verme Koçunuzum. Bugünkü kalori, su, spor ve oruç durumunuza göre size kişisel öneriler verebilirim."
    override val chatChips = listOf(
        "Bugünkü kalori durumum nasıl?",
        "Akşam için hafif ne yiyebilirim?",
        "Su ve oruç düzenimi nasıl iyileştiririm?"
    )
    override val chatHeaderTitleRecipe = "Kilo Verme Koçu • Tarif"
    override val chatHeaderDescRecipe = "Elindeki malzemeleri yaz veya göster; ölçü ve adım adım pratik tarif hazırlayayım."
    override val chatInitialGreetingRecipe = "Selam. Tarif modundayım. Evdeki malzemeleri söyleyin, dengeli ve pratik bir tarif hazırlayayım."
    override val chatChipsRecipe = listOf(
        "Yumurta ve domatesle pratik tarif",
        "15 dakikada proteinli akşam yemeği",
        "Şekersiz ve unsuz tatlı tarifi"
    )
    override val ttsSpeakLabel = "Sesli oku"
    override val ttsStopLabel = "Okumayı durdur"
    override val ttsUnavailable = "Bu cihazda sesli okuma kullanılamıyor."
    override val chatInputPlaceholder = "Bir şey sor veya fotoğraf gönder..."
    override val chatPhotoAttached = "Fotoğraf eklendi"
    override val chatRemoveAttachment = "Kaldır"
    override val chatTyping = "Yanıt hazırlanıyor..."
    override val chatPhotoOnlyPrompt = "Bu fotoğrafı analiz eder misin?"
    override val chatListening = "Dinliyorum... Konuşabilirsiniz."
    override val chatVoiceDone = "Ses yazıya çevrildi."
    override val chatVoiceError = "Ses algılanamadı, tekrar deneyin."
    override val chatVoiceUnavailable = "Bu cihazda ses tanıma servisi kullanılamıyor."
    override val historyTitle = "Geçmiş Taramalar"
    override val historyPrivacyDesc = "Fotoğraf saklanmaz; sadece yazılı özet tutulur."
    override val historyEmpty = "Henüz kayıtlı tarama yok. Etiket veya yemek tarattığınızda özetleri burada görünecektir."
    override val historyClearNow = "Geçmişi Şimdi Temizle"
    override val historyClearedToast = "Tüm geçmiş taramalar temizlendi."
    override val historyBadgeLabel = "Etiket"
    override val historyBadgeMeal = "Yemek"
    override val historyPortion = "Porsiyon"
    override val historyMacros = "Makrolar"
    override val historySummary = "Kısa Sonuç"
    override val historyRetentionNote: (Int) -> String = { d -> "Otomatik silme: $d gün" }
    override val settingsLangTitle = "Dil Seçimi"
    override val settingsPermTitle = "İzinler"
    override val settingsCameraPermTitle = "Kamera İzni"
    override val settingsCameraPermDesc = "Etiket ve yemek fotoğrafı çekmek için"
    override val settingsMicPermTitle = "Mikrofon İzni"
    override val settingsMicPermDesc = "F Kalori AI ile sesli sohbet için"
    override val settingsRetentionTitle = "Geçmiş Saklama Süresi"
    override val settingsRetentionDesc = "Eski tarama özetleri bu süre sonunda otomatik silinir."
    override val settingsFamilyTitle = "Aile İçi Kullanım Bilgisi"
    override val settingsFamilyBody = "F Kalori, yalnızca aile içi kullanım için sade ve gizlilik dostu olarak hazırlanmıştır. Fotoğraflar cihazda saklanmaz; yalnızca yazılı özetler seçtiğiniz süre sonunda otomatik silinir."
    override val settingsClearDataBtn = "Verileri Manuel Temizle"
    override val settingsAllDataCleared = "Geçmiş ve sohbet kayıtları temizlendi."
    override val settingsPermSaved = "İzin tercihi kaydedildi."
    override val settingsRetentionSaved: (Int) -> String = { d -> "Otomatik silme süresi $d gün olarak ayarlandı." }
    override val retentionOptionLabel: (Int) -> String = { d -> if (d == 2) "2 Gün (48s)" else "$d Gün" }
    override val cameraDisabledInSettings = "Kamera izni kapalı. Ayarlar sekmesinden açabilirsiniz."
    override val micDisabledInSettings = "Mikrofon izni kapalı. Ayarlar sekmesinden açabilirsiniz."
    override val cameraPermissionDenied = "Kamera izni verilmedi. Galeriden fotoğraf seçebilirsiniz."
    override val micPermissionDenied = "Mikrofon izni verilmedi. Yazarak sorabilirsiniz."
    override val analysisSavedToast = "Analiz tamamlandı ve geçmişe kaydedildi."
    override val imageLoadError = "Fotoğraf yüklenirken bir hata oluştu."
    override val listSubTabShopping = "Alışveriş Listesi"
    override val listSubTabPantry = "Dolap Envanteri"
    override val shoppingDefaultListName = "Haftalık Alışveriş"
    override val shoppingTitle = "Akıllı Alışveriş Listesi"
    override val shoppingSubtitle = "Ürüne dokunarak mavi çizgiyle tamamlayın; tümü çizilince Geçmiş'e taşınır."
    override val shoppingItemPlaceholder = "Ürün ekle (ör. Süt, Domates)..."
    override val shoppingAddItemBtn = "Ekle"
    override val shoppingLimitWarning = "Bu listede en fazla 60 ürün limitine ulaşıldı (60/60)."
    override val shoppingEmptyItems = "Bu liste henüz boş. Yukarıdan ürün ekleyebilirsiniz."
    override val shoppingNoListsTitle = "Aktif alışveriş listesi yok"
    override val shoppingNoListsDesc = "Alttaki \"Yeni Alışveriş Listesi Oluştur\" butonuyla başlayabilirsiniz."
    override val shoppingCreateListBtn = "Yeni Alışveriş Listesi Oluştur"
    override val shoppingDeleteListBtn = "Liste Sil"
    override val shoppingCreateDialogTitle = "Yeni Alışveriş Listesi"
    override val shoppingCreateDialogHint = "Liste adı (ör. Market, Pazar)"
    override val shoppingCreateConfirm = "Oluştur"
    override val shoppingDeleteDialogTitle = "Liste Sil"
    override val shoppingDeleteDialogDesc = "Silmek istediğiniz listeleri seçin (varsayılan liste dahil):"
    override val shoppingDeleteConfirm = "Seçilenleri Sil"
    override val shoppingCancel = "Vazgeç"
    override val shoppingListCreatedToast: (String) -> String = { name -> "\"$name\" listesi oluşturuldu." }
    override val shoppingListDeletedToast: (Int) -> String = { count -> "$count alışveriş listesi silindi." }
    override val shoppingListCompletedToast: (String) -> String = { name -> "\"$name\" tamamlandı ve Geçmiş'e taşındı (24s saklanır)." }
    override val shoppingCompletedHint = "Tüm ürünler çizilince otomatik tamamlanır ve 24 saat Geçmiş'te kalır."
    override val completedListsTitle = "Tamamlanan Alışveriş Listeleri"
    override val completedListsRetentionNote = "24 saat sonra otomatik silinir"
    override val completedListsEmpty = "Son 24 saatte tamamlanan alışveriş listesi yok."
    override val completedListsClearBtn = "Tamamlananları Temizle"
    override val completedListsClearedToast = "Tamamlanan alışveriş listeleri temizlendi."
    override val completedListsItemCount: (Int) -> String = { n -> "$n ürün" }
    override val completedListsRemainingHours: (Int) -> String = { h -> if (h <= 1) "<1s kaldı" else "${h}s kaldı" }
    override val completedListsItemsLabel = "Ürünler"
    override val pantryTitle = "Dolap Malzeme Envanteri"
    override val pantryDesc = "Dolaptaki malzemeleri ekleyin (virgülle çoklu ekleyebilirsiniz: domates, pancar)."
    override val pantryInputPlaceholder = "Örn: domates, pancar..."
    override val pantryAddBtn = "Ekle"
    override val pantryEmpty = "Henüz malzeme eklenmedi. Evdeki malzemeleri ekleyip AI ile yemek bulun."
    override val pantryAddedToast: (Int) -> String = { n -> if (n == 1) "Malzeme dolaba eklendi." else "$n malzeme dolaba eklendi." }
    override val pantryFindRecipeBtn = "Yemek Bul (AI)"
    override val pantryFindingRecipe = "Malzemeler değerlendiriliyor..."
    override val pantryNeedIngredientsToast = "Önce dolaba en az bir malzeme ekleyin."
    override val pantryImpossibleFallback = "Bu malzemelerle anlamlı bir yemek yapılamıyor maalesef."
    override val pantryOptionalExtrasTitle = "İsteğe bağlı eklenebilecek 1-2 temel malzeme"
    override val pantryRecipeResultTag = "Dolap AI Önerisi"
    override val settingsPantryShortcutTitle = "Dolap Malzeme Envanteri"
    override val settingsPantryShortcutDesc = "Evdeki malzemeleri yönetin ve AI ile yemek bulun."
    override val settingsPantryShortcutBtn = "Dolap Envanterini Aç"
    override val settingsFamilyCardTitle = "Aile"
    override val settingsFamilyCardBadge = "Yakında"
    override val settingsFamilyCardNote = "Yakında aktifleşecek."
    override val marketTitle = "Market Bul"
    override val marketSubtitle = "1500 m içindeki yalnızca 7 zincir marketi en yakından uzağa listeler ve yol tarifi başlatır."
    override val marketAllowedBrandsLabel = "Kabul edilen markalar: BİM, A101, ŞOK, Çağrı, Migros, CarrefourSA, Anpa Gross (≤ 1500 m)"
    override val marketUseGpsBtn = "Konumumu Kullan"
    override val marketRefreshLocationBtn = "Konumu Yenile"
    override val marketManualToggleBtn = "İlçe / Semt Gir"
    override val marketDistrictPlaceholder = "İlçe veya semt (ör. Kadıköy, Beşiktaş)..."
    override val marketSearchDistrictBtn = "Ara"
    override val marketPermissionNeededDesc = "Konum izni verilmedi veya taze konum alınamadı. İlçe/semt yazarak 1500 m içindeki marketleri arayabilirsiniz."
    override val marketLocating = "Taze yüksek doğruluklu konum alınıyor..."
    override val marketLoading = "1500 m içindeki marketler aranıyor..."
    override val marketResultsHeader = "Market / Mesafe"
    override val marketDistanceCol = "Mesafe"
    override val marketActionCol = "Yol"
    override val marketDirectionsBtn = "Yol Tarifi"
    override val marketNoResults = "1500 m içinde uygun zincir market bulunamadı."
    override val marketMapsError = "Google Haritalar açılamadı."
    override val marketFilterAll = "Tümü"
    override val offlineTitle = "Opps! İnternet yok veya çekmiyor."
    override val offlineSubtitle = "Bağlantı geri gelince bu ekran kendiliğinden kapanır. Kayıtlı verilerinize dokunulmaz."
    override val offlineRetryBtn = "Tekrar Dene"
    override val offlineStillOfflineToast = "Hâlâ internet bağlantısı yok."
}

internal object EnglishStrings : AppStrings {
    override val headerSubtitle = "Smart Nutrition & Label Assistant"
    override val familyBadge = "Family Edition"
    override val navLabel = "Label"
    override val navHistory = "History"
    override val navList = "List"
    override val navAiCenter = "AI"
    override val navMeal = "Photo"
    override val navMarket = "Stores"
    override val navSettings = "Settings"
    override val warningBox = "This content is an AI estimate and does not replace medical advice. For allergies, diabetes, or specific health conditions, rely on product labels and professional guidance."
    override val btnCamera = "Take Photo"
    override val btnGallery = "From Gallery"
    override val btnClearImage = "Remove photo"
    override val gramLabel = "Weight (g) - Optional"
    override val gramHintLabel = "e.g. 45"
    override val gramHintMeal = "e.g. 250"
    override val gramHelper = "Enter if printed on the label or known; leave blank to estimate."
    override val labelTitle = "Label Scanner"
    override val labelDesc = "Take or upload a photo of the Ingredients and Nutrition Facts on packaged food."
    override val btnAnalyzeLabel = "Analyze Label"
    override val labelLoadingTitle = "Scanning label..."
    override val labelLoadingDesc = "Preparing ingredients, calories, and estimated balance score."
    override val labelPhotoRequired = "Please take or select a label photo first."
    override val navToday = "Nutrition"
    override val navFitness = "Fitness"
    override val navCoach = "Coach"
    override val navProgress = "Progress"
    override val backBtnLabel = "Back"
    override val saveBtn = "Save"
    override val deleteBtnLabel = "Delete"
    override val hoursShortLabel = "h"
    override val minutesShortLabel = "min"
    override val streakLabel: (Int) -> String = { n -> "$n day streak" }
    override val streakDaysLabel = "day streak"
    override val quickAddTitle = "Quick Add"
    override val quickAddPhotoMeal = "Photo Meal"
    override val quickAddLabel = "Label Scanner"
    override val quickAddWater = "Add Water +250 ml"
    override val quickAddFasting = "Fasting Dial"
    override val quickAddWorkout = "Log Workout"
    override val quickAddWeight = "Log Weight"
    override val quickAddShoppingList = "List & Pantry"
    override val calorieEatenLabel = "Eaten"
    override val calorieBurnedLabel = "Burned"
    override val calorieRemainingLabel = "Remaining kcal"
    override val calorieOverLabel = "Over goal"
    override val calorieGoalPill: (Int) -> String = { g -> "Goal: $g kcal" }
    override val editGoalsDialogTitle = "Daily Goals"
    override val goalCalorieInput = "Calorie Goal (kcal)"
    override val goalCarbsInput = "Carbs (g)"
    override val goalProteinInput = "Protein (g)"
    override val goalFatInput = "Fat (g)"
    override val goalsSavedToast = "Daily goals saved."
    override val todayMealsTitle = "Today's Meals"
    override val todayMealsSubtitle = "Meals marked Eaten count toward your daily total."
    override val todayMealsEmptyTitle = "No meals logged today"
    override val todayMealsEmptyDesc = "Scan a photo or tap plus to log manually."
    override val btnPhotoMealShort = "Photo"
    override val mealEatenYes = "Eaten"
    override val mealEatenNo = "Not yet"
    override val manualMealAddTitle = "Add Meal Manually"
    override val manualMealNameHint = "Meal name"
    override val mealAddedToTodayToast = "Meal added to today's list."
    override val waterCardTitle = "Water Tracker"
    override val waterGoalEditTitle = "Daily Water Goal"
    override val waterReminderLabel = "Water reminder"
    override val waterReminderActive = "Reminder on"
    override val waterReminderOff = "Reminder off"
    override val waterReminderEveryHours: (Int) -> String = { h -> "Every ${h}h" }
    override val waterReminderOnToast: (Int) -> String = { h -> "Water reminder set for every $h hour(s)." }
    override val waterReminderOffToast = "Water reminder turned off."
    override val waterReminderDeniedToast = "Notification permission denied; reminder stays off."
    override val waterAddedToast: (Int) -> String = { ml -> if (ml >= 0) "Added $ml ml water." else "Undid ${-ml} ml." }
    override val fastingCardTitle = "Intermittent Fasting"
    override val fastingScreenTitle = "Fasting Dial"
    override val fastingScreenSubtitle = "Drag the 24-hour dial or use steppers to adjust."
    override val fastingLastMealShort = "Last Meal"
    override val fastingFirstMealShort = "First Meal"
    override val fastingEditBtn = "Edit"
    override val fastingDialBtn = "Dial"
    override val fastingStartBtn = "Start Fast"
    override val fastingStopBtn = "End Fast"
    override val fastingCustomPlan = "Custom"
    override val fastingCustomDurationLabel = "Custom Fasting Hours"
    override val fastingNightLabel = "Night"
    override val fastingDayLabel = "Day"
    override val fastingDragHint = "Drag last meal"
    override val fastingRunningLabel = "Active Fast"
    override val fastingPlannedLabel = "Planned Window"
    override val fastingLeftLabel = "left"
    override val fastingCompletedText = "Fast complete"
    override val fastingRemainingFormat: (Long, Long, Long) -> String = { h, m, s -> String.format(java.util.Locale.US, "Left: %02dh %02dm %02ds", h, m, s) }
    override val fastingSavedToast = "Fasting plan saved."
    override val fastingStartedToast = "Fasting timer started."
    override val fastingStoppedToast = "Fasting stopped."
    override val fitnessTitle = "Fitness"
    override val fitnessSubtitle = "Logged workouts add to today's Burned total."
    override val fitnessTodayBurnedLabel = "Burned Today"
    override val fitnessActivityCountLabel = "activities"
    override val fitnessQuickPresetsTitle = "Quick Add Workout"
    override val fitnessAddCustomTitle = "Custom Workout"
    override val fitnessNameHint = "Activity name"
    override val fitnessMinutesHint = "Minutes"
    override val fitnessKcalHint = "Burned kcal"
    override val fitnessAddBtn = "Add Workout"
    override val fitnessTodayListTitle = "Today's Activities"
    override val fitnessEmptyList = "No workouts logged yet. Tap a preset above."
    override val fitnessInvalidToast = "Please enter valid name, minutes, and calories."
    override val workoutAddedToast: (String, Int) -> String = { n, k -> "$n logged (+$k kcal burned)." }
    override val presetWalk = "Walk"
    override val presetRun = "Run"
    override val presetCycle = "Cycle"
    override val presetWeights = "Weights"
    override val presetPilates = "Pilates"
    override val presetSwim = "Swim"
    override val progressTitle = "Progress & Weight"
    override val progressSubtitle = "Track your current weight, target goal, and daily streak."
    override val weightCurrentLabel = "Current Weight"
    override val weightTargetLabel = "Target"
    override val weightEditTargetTitle = "Edit Target Weight"
    override val weightGoalReached = "Target weight reached"
    override val weightRemainingToLose: (Float) -> String = { d -> String.format(java.util.Locale.US, "%.1f kg to lose", d) }
    override val weightRemainingToGain: (Float) -> String = { d -> String.format(java.util.Locale.US, "%.1f kg to gain", d) }
    override val weightChartTitle = "Weight Progress Chart"
    override val weightChartEmptyHint = "Add at least two weight entries to show the chart."
    override val weightAddTitle = "Log New Weight"
    override val weightNoteHint = "Short note (optional)"
    override val weightAddBtn = "Save Weight"
    override val weightHistoryTitle = "Weight History"
    override val weightEmptyList = "No weight entries yet."
    override val weightInvalidToast = "Please enter a valid weight."
    override val weightSavedToast = "Weight entry saved."
    override val settingsMarketModuleTitle = "Market Mode"
    override val settingsMarketModuleDesc = "When enabled, appears in Quick Add; when disabled, hidden."
    override val mealTitle = "Photo Calorie"
    override val mealDesc = "Take or upload a meal photo to estimate portion, calories, and balance score."
    override val oilToggleTitle = "Contains Oil?"
    override val oilToggleOff = "Off = No oil (boiled / light)"
    override val oilToggleOn = "On = Yes (cooking oil / sauce)"
    override val btnAnalyzeMeal = "Analyze Meal"
    override val mealLoadingTitle = "Analyzing meal..."
    override val mealLoadingDesc = "Estimating dish name, weight, calories, and balance score."
    override val mealPhotoRequired = "Please take or select a meal photo first."
    override val tagEstimatedProduct = "Product Name / Estimate"
    override val tagEstimatedMeal = "Estimated Dish Name"
    override val metricCalories = "Calories"
    override val metricProtein = "Protein"
    override val metricCarbs = "Carbs"
    override val metricFat = "Fat"
    override val metricSugar = "Sugar"
    override val metricSalt = "Salt"
    override val scoreTitle = "Estimated Nutrition Balance Score"
    override val sectionFeatures = "Features & What Ingredients Are Used For"
    override val sectionRisks = "Consumption Advice & Excess Risks"
    override val sectionAllergens = "Possible Allergens & Unreadable Parts"
    override val oilAppliedYes = "Oil toggle: Yes (+oil/calories)"
    override val oilAppliedNo = "Oil toggle: No (lighter)"
    override val modeCalorie = "Calorie"
    override val modeRecipe = "Recipe"
    override val modeSwitchedToCalorie = "Mode: Calorie (calories, macros & labels)"
    override val modeSwitchedToRecipe = "Mode: Recipe (ingredients & step-by-step)"
    override val chatHeaderTitle = "Weight Loss Coach • Calorie"
    override val chatHeaderDesc = "Get personalized coaching from your daily calories, workouts, water, fasting, and weight goal."
    override val chatInitialGreeting = "Hi. I am your Weight Loss Coach. Ask me anything based on your daily calories, water, workouts, and fasting plan."
    override val chatChips = listOf(
        "How is my calorie balance today?",
        "What light dinner should I eat?",
        "How can I improve my fasting and water?"
    )
    override val chatHeaderTitleRecipe = "Weight Loss Coach • Recipe"
    override val chatHeaderDescRecipe = "List or show ingredients on hand; I'll give exact measurements and step by step steps."
    override val chatInitialGreetingRecipe = "Hi. I am in Recipe mode. Tell me what ingredients you have and I will create a balanced recipe."
    override val chatChipsRecipe = listOf(
        "Quick recipe with eggs and tomato",
        "15 min high protein dinner idea",
        "Sugar free healthy dessert recipe"
    )
    override val ttsSpeakLabel = "Read aloud"
    override val ttsStopLabel = "Stop reading"
    override val ttsUnavailable = "Text-to-speech is unavailable on this device."
    override val chatInputPlaceholder = "Ask something or attach a photo..."
    override val chatPhotoAttached = "Photo attached"
    override val chatRemoveAttachment = "Remove"
    override val chatTyping = "Preparing reply..."
    override val chatPhotoOnlyPrompt = "Can you analyze this photo?"
    override val chatListening = "Listening... Go ahead and speak."
    override val chatVoiceDone = "Voice transcribed."
    override val chatVoiceError = "Could not hear clearly, please try again."
    override val chatVoiceUnavailable = "Speech recognition is unavailable on this device."
    override val historyTitle = "Scan History"
    override val historyPrivacyDesc = "No photos are stored; only text summaries are kept."
    override val historyEmpty = "No scans saved yet. Your label and meal summaries will appear here."
    override val historyClearNow = "Clear History Now"
    override val historyClearedToast = "All scan history cleared."
    override val historyBadgeLabel = "Label"
    override val historyBadgeMeal = "Meal"
    override val historyPortion = "Portion"
    override val historyMacros = "Macros"
    override val historySummary = "Summary"
    override val historyRetentionNote: (Int) -> String = { d -> "Auto-delete: $d days" }
    override val settingsLangTitle = "Language"
    override val settingsPermTitle = "Permissions"
    override val settingsCameraPermTitle = "Camera Access"
    override val settingsCameraPermDesc = "For taking label and meal photos"
    override val settingsMicPermTitle = "Microphone Access"
    override val settingsMicPermDesc = "For voice input in F Kalori AI"
    override val settingsRetentionTitle = "History Retention"
    override val settingsRetentionDesc = "Old scan summaries are automatically deleted after this period."
    override val settingsFamilyTitle = "Family Use Info"
    override val settingsFamilyBody = "F Kalori is designed as a simple, privacy-friendly family nutrition companion. Photos are never saved; only text summaries are kept and auto-deleted after your chosen period."
    override val settingsClearDataBtn = "Clear Data Manually"
    override val settingsAllDataCleared = "History and chat data cleared."
    override val settingsPermSaved = "Permission preference saved."
    override val settingsRetentionSaved: (Int) -> String = { d -> "Auto-delete period set to $d days." }
    override val retentionOptionLabel: (Int) -> String = { d -> if (d == 2) "2 Days (48h)" else "$d Days" }
    override val cameraDisabledInSettings = "Camera permission is off. Enable it in Settings."
    override val micDisabledInSettings = "Microphone permission is off. Enable it in Settings."
    override val cameraPermissionDenied = "Camera permission denied. You can pick from gallery instead."
    override val micPermissionDenied = "Microphone permission denied. You can type your question."
    override val analysisSavedToast = "Analysis complete and saved to history."
    override val imageLoadError = "Failed to load image."
    override val listSubTabShopping = "Shopping List"
    override val listSubTabPantry = "Pantry Inventory"
    override val shoppingDefaultListName = "Weekly Shopping"
    override val shoppingTitle = "Smart Shopping List"
    override val shoppingSubtitle = "Tap items for a blue strikethrough; finishing all archives the list to History."
    override val shoppingItemPlaceholder = "Add item (e.g. Milk, Tomatoes)..."
    override val shoppingAddItemBtn = "Add"
    override val shoppingLimitWarning = "Maximum limit of 60 items reached for this list (60/60)."
    override val shoppingEmptyItems = "This list is empty. Add items above to get started."
    override val shoppingNoListsTitle = "No active shopping lists"
    override val shoppingNoListsDesc = "Tap \"Create New Shopping List\" below to start."
    override val shoppingCreateListBtn = "Create New Shopping List"
    override val shoppingDeleteListBtn = "Delete List"
    override val shoppingCreateDialogTitle = "New Shopping List"
    override val shoppingCreateDialogHint = "List name (e.g. Groceries, Market)"
    override val shoppingCreateConfirm = "Create"
    override val shoppingDeleteDialogTitle = "Delete List"
    override val shoppingDeleteDialogDesc = "Select list(s) to delete (default list included):"
    override val shoppingDeleteConfirm = "Delete Selected"
    override val shoppingCancel = "Cancel"
    override val shoppingListCreatedToast: (String) -> String = { name -> "List \"$name\" created." }
    override val shoppingListDeletedToast: (Int) -> String = { count -> "$count shopping list(s) deleted." }
    override val shoppingListCompletedToast: (String) -> String = { name -> "\"$name\" completed and moved to History (kept 24h)." }
    override val shoppingCompletedHint = "Checking off all items completes the list and keeps it in History for 24h."
    override val completedListsTitle = "Completed Shopping Lists"
    override val completedListsRetentionNote = "Auto-deleted after 24 hours"
    override val completedListsEmpty = "No shopping lists completed in the last 24 hours."
    override val completedListsClearBtn = "Clear Completed Lists"
    override val completedListsClearedToast = "Completed shopping lists cleared."
    override val completedListsItemCount: (Int) -> String = { n -> "$n items" }
    override val completedListsRemainingHours: (Int) -> String = { h -> if (h <= 1) "<1h left" else "${h}h left" }
    override val completedListsItemsLabel = "Items"
    override val pantryTitle = "Pantry Ingredient Inventory"
    override val pantryDesc = "Add ingredients on hand (comma-separated works: tomatoes, beets)."
    override val pantryInputPlaceholder = "e.g. tomatoes, beets..."
    override val pantryAddBtn = "Add"
    override val pantryEmpty = "No ingredients added yet. Add what you have to find a recipe with AI."
    override val pantryAddedToast: (Int) -> String = { n -> if (n == 1) "Ingredient added to pantry." else "$n ingredients added to pantry." }
    override val pantryFindRecipeBtn = "Find Recipe (AI)"
    override val pantryFindingRecipe = "Checking pantry ingredients..."
    override val pantryNeedIngredientsToast = "Add at least one ingredient to your pantry first."
    override val pantryImpossibleFallback = "Unfortunately, no meaningful dish can be made with only these ingredients."
    override val pantryOptionalExtrasTitle = "1-2 optional staple ingredients you could add"
    override val pantryRecipeResultTag = "Pantry AI Suggestion"
    override val settingsPantryShortcutTitle = "Pantry Ingredient Inventory"
    override val settingsPantryShortcutDesc = "Manage ingredients on hand and find recipes with AI."
    override val settingsPantryShortcutBtn = "Open Pantry Inventory"
    override val settingsFamilyCardTitle = "Family"
    override val settingsFamilyCardBadge = "Coming soon"
    override val settingsFamilyCardNote = "Will be activated soon."
    override val marketTitle = "Find Market"
    override val marketSubtitle = "Lists only the 7 supported chains within 1500 m from closest to farthest with directions."
    override val marketAllowedBrandsLabel = "Accepted chains: BİM, A101, ŞOK, Çağrı, Migros, CarrefourSA, Anpa Gross (≤ 1500 m)"
    override val marketUseGpsBtn = "Use My Location"
    override val marketRefreshLocationBtn = "Refresh Location"
    override val marketManualToggleBtn = "Enter District"
    override val marketDistrictPlaceholder = "District or neighborhood (e.g. Kadıköy)..."
    override val marketSearchDistrictBtn = "Search"
    override val marketPermissionNeededDesc = "Location permission was denied or a fresh fix could not be obtained. Enter a district or neighborhood to search within 1500 m."
    override val marketLocating = "Getting fresh high-accuracy location..."
    override val marketLoading = "Searching markets within 1500 m..."
    override val marketResultsHeader = "Market / Distance"
    override val marketDistanceCol = "Distance"
    override val marketActionCol = "Route"
    override val marketDirectionsBtn = "Directions"
    override val marketNoResults = "No matching chain market found within 1500 m."
    override val marketMapsError = "Could not open Google Maps."
    override val marketFilterAll = "All"
    override val offlineTitle = "Oops! No internet or weak signal."
    override val offlineSubtitle = "This screen closes automatically once connection returns. Saved local data is untouched."
    override val offlineRetryBtn = "Retry"
    override val offlineStillOfflineToast = "Still no internet connection."
}

fun stringsFor(language: AppLanguage): AppStrings = when (language) {
    AppLanguage.TR -> TurkishStrings
    AppLanguage.EN -> EnglishStrings
    AppLanguage.AR -> ArabicStrings
    AppLanguage.JA -> JapaneseStrings
    AppLanguage.ZH -> ChineseStrings
    AppLanguage.RU -> RussianStrings
}
