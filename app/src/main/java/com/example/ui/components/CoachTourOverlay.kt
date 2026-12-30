package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GeminiApiService
import com.example.model.AppLanguage
import com.example.model.AppTab
import com.example.model.DailyGoals
import com.example.model.GoalCalculator
import com.example.model.UserProfile
import com.example.ui.theme.LocalFKaloriPalette
import kotlin.math.roundToInt

enum class CoachTourStep(
    val targetTab: AppTab,
    val isBottomTarget: Boolean = false
) {
    STREAK(AppTab.TODAY),
    WEATHER_HEADER(AppTab.TODAY),
    CALORIE_RING(AppTab.TODAY),
    WATER(AppTab.TODAY),
    SCAN_PHOTO(AppTab.TODAY, isBottomTarget = true),
    WEIGHT_ANALYSIS(AppTab.PROGRESS),
    FITNESS_3D(AppTab.FITNESS),
    COACH_AI(AppTab.AI_CHAT),
    PROGRAM_TABLE(AppTab.PROGRAM),
    BADGES_60(AppTab.BADGES)
}

class CoachTourAnchorRegistry {
    val anchors = mutableStateMapOf<CoachTourStep, Rect>()

    fun update(step: CoachTourStep, rect: Rect) {
        if (rect.width > 4f && rect.height > 4f) {
            anchors[step] = rect
        }
    }
}

val LocalCoachTourAnchors = compositionLocalOf<CoachTourAnchorRegistry?> { null }

fun Modifier.coachTourAnchor(step: CoachTourStep): Modifier = this.then(
    Modifier.onGloballyPositioned { coords ->
        // Bounds are registered via composable wrapper when registry is present
        coords.boundsInRoot()
    }
)

@Composable
fun CoachTourAnchorBox(
    step: CoachTourStep,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val registry = LocalCoachTourAnchors.current
    Box(
        modifier = modifier.onGloballyPositioned { coords ->
            registry?.update(step, coords.boundsInRoot())
        }
    ) {
        content()
    }
}

data class CoachTourCopy(
    val title: String,
    val body: String,
    val highlightChip: String? = null
)

data class CoachTourUiLabels(
    val alreadyKnowBtn: String,
    val dontListenBtn: String,
    val backBtn: String,
    val nextBtn: String,
    val finishBtn: String,
    val stepPrefix: String,
    val eatenLabel: String,
    val burnedLabel: String,
    val remainingLabel: String,
    val labelScanChip: String,
    val mealPhotoChip: String,
    val tickLabel: String,
    val lockedXLabel: String,
    val emptyLabel: String,
    val coachExamplePrompt: String
)

fun coachTourLabelsFor(language: AppLanguage): CoachTourUiLabels {
    val labels = when (language) {
        AppLanguage.TR -> CoachTourUiLabels(
            alreadyKnowBtn = "Zaten biliyorum",
            dontListenBtn = "Dinlemek istemiyorum",
            backBtn = "Geri",
            nextBtn = "İleri",
            finishBtn = "Başla",
            stepPrefix = "Adım",
            eatenLabel = "Alınan",
            burnedLabel = "Yakılan",
            remainingLabel = "Kalan",
            labelScanChip = "Barkod ve Etiket Okuma",
            mealPhotoChip = "Yemek Fotoğrafı ile Kayıt",
            tickLabel = "Tamamlandı",
            lockedXLabel = "Kilitli X",
            emptyLabel = "Gelecek gün",
            coachExamplePrompt = "Bugün akşam dengeli ne yemeliyim"
        )
        AppLanguage.AR -> CoachTourUiLabels(
            alreadyKnowBtn = "أعرف بالفعل",
            dontListenBtn = "لا أريد الاستماع",
            backBtn = "السابق",
            nextBtn = "التالي",
            finishBtn = "ابدأ",
            stepPrefix = "خطوة",
            eatenLabel = "المتناول",
            burnedLabel = "المحروق",
            remainingLabel = "المتبقي",
            labelScanChip = "قراءة الملصق والباركود",
            mealPhotoChip = "تسجيل بصورة الوجبة",
            tickLabel = "مكتمل",
            lockedXLabel = "مغلق X",
            emptyLabel = "يوم قادم",
            coachExamplePrompt = "ماذا آكل مساء اليوم بتوازن"
        )
        AppLanguage.JA -> CoachTourUiLabels(
            alreadyKnowBtn = "もう知っています",
            dontListenBtn = "説明を聞く必要はありません",
            backBtn = "戻る",
            nextBtn = "次へ",
            finishBtn = "開始",
            stepPrefix = "ステップ",
            eatenLabel = "摂取",
            burnedLabel = "消費",
            remainingLabel = "残り",
            labelScanChip = "ラベルとバーコード読取",
            mealPhotoChip = "料理写真で記録",
            tickLabel = "完了",
            lockedXLabel = "固定 X",
            emptyLabel = "予定日",
            coachExamplePrompt = "今日の夕食におすすめの献立は"
        )
        AppLanguage.ZH -> CoachTourUiLabels(
            alreadyKnowBtn = "我已经知道了",
            dontListenBtn = "不想继续听",
            backBtn = "上一步",
            nextBtn = "下一步",
            finishBtn = "开始",
            stepPrefix = "步骤",
            eatenLabel = "摄入",
            burnedLabel = "消耗",
            remainingLabel = "剩余",
            labelScanChip = "标签和条码识别",
            mealPhotoChip = "拍照记录餐食",
            tickLabel = "已完成",
            lockedXLabel = "锁定 X",
            emptyLabel = "未来日期",
            coachExamplePrompt = "今天晚餐吃什么更均衡"
        )
        AppLanguage.RU -> CoachTourUiLabels(
            alreadyKnowBtn = "Я уже знаю",
            dontListenBtn = "Не хочу слушать",
            backBtn = "Назад",
            nextBtn = "Далее",
            finishBtn = "Начать",
            stepPrefix = "Шаг",
            eatenLabel = "Съедено",
            burnedLabel = "Сожжено",
            remainingLabel = "Осталось",
            labelScanChip = "Сканер этикетки и кода",
            mealPhotoChip = "Запись по фото еды",
            tickLabel = "Готово",
            lockedXLabel = "Замок X",
            emptyLabel = "Будущий день",
            coachExamplePrompt = "Что сбалансированно съесть на ужин"
        )
        else -> CoachTourUiLabels(
            alreadyKnowBtn = "I already know",
            dontListenBtn = "Skip guide",
            backBtn = "Back",
            nextBtn = "Next",
            finishBtn = "Start",
            stepPrefix = "Step",
            eatenLabel = "Eaten",
            burnedLabel = "Burned",
            remainingLabel = "Remaining",
            labelScanChip = "Label and Barcode Scan",
            mealPhotoChip = "Log with Meal Photo",
            tickLabel = "Completed",
            lockedXLabel = "Locked X",
            emptyLabel = "Upcoming",
            coachExamplePrompt = "What should I eat for a balanced dinner"
        )
    }
    return labels.copy(
        alreadyKnowBtn = GeminiApiService.cleanForTts(labels.alreadyKnowBtn),
        dontListenBtn = GeminiApiService.cleanForTts(labels.dontListenBtn),
        coachExamplePrompt = GeminiApiService.cleanForTts(labels.coachExamplePrompt),
        labelScanChip = GeminiApiService.cleanForTts(labels.labelScanChip),
        mealPhotoChip = GeminiApiService.cleanForTts(labels.mealPhotoChip)
    )
}

fun coachTourCopyFor(
    step: CoachTourStep,
    language: AppLanguage,
    streakDays: Int,
    goals: DailyGoals,
    profile: UserProfile,
    eatenKcal: Int,
    burnedKcal: Int,
    estimatedDays: Int
): CoachTourCopy {
    val currentW = profile.weightKg.roundToInt()
    val targetW = profile.targetWeightKg.roundToInt()
    val remaining = (goals.calorieGoal - eatenKcal + burnedKcal).coerceAtLeast(0)
    val raw = when (language) {
        AppLanguage.TR -> when (step) {
            CoachTourStep.STREAK -> CoachTourCopy(
                title = "Aktif seri sayacı",
                body = "Bugün aktif serin $streakDays gün. Her gün uygulamayı açıp kayıt yaptıkça bu sayı artar ve motivasyonun canlı kalır.",
                highlightChip = "$streakDays gün aktif"
            )
            CoachTourStep.WEATHER_HEADER -> CoachTourCopy(
                title = "Üst bilgi ve hava durumu",
                body = "Bu şeritte selamlama, anlık hava durumu özeti ile liste ve ayarlar kısayollarını tek yerde görürsün."
            )
            CoachTourStep.CALORIE_RING -> CoachTourCopy(
                title = "Canlı kalori halkası",
                body = "Halka yemek yedikçe dolar, spor yapıp kalori yaktıkça sana yeniden alan açar. Hedef ${goals.calorieGoal}, kalan $remaining kilokaloridir.",
                highlightChip = "Kalan $remaining kcal"
            )
            CoachTourStep.WATER -> CoachTourCopy(
                title = "Tek dokunuşla su ekleme",
                body = "Bu karttan bardaklara dokunarak saniyeler içinde su ekleyebilirsin. Üst sınır yoktur, dilediğin kadar su kaydedebilirsin.",
                highlightChip = "Hedef ${goals.waterGoalMl} ml"
            )
            CoachTourStep.SCAN_PHOTO -> CoachTourCopy(
                title = "Etiket tarayıcı ve yemek fotoğrafı",
                body = "Ortadaki artı düğmesine dokunarak gıda etiketi veya barkod okuyabilir, yemek fotoğrafı çekip kaloriyi hızlıca kaydedebilirsin."
            )
            CoachTourStep.WEIGHT_ANALYSIS -> CoachTourCopy(
                title = "Kilo ve süre analizi",
                body = "Burada mevcut kilon $currentW kilogram, hedef kilon $targetW kilogram ve tahmini hedefin yaklaşık $estimatedDays gün olarak izlenir.",
                highlightChip = "$currentW den $targetW kg"
            )
            CoachTourStep.FITNESS_3D -> CoachTourCopy(
                title = "Ev sporları ve 3B manken",
                body = "Aşağı kaydırarak ev sporları kütüphanesine ulaş. Set, tekrar ve süreyi ayarla, ters kontrastlı kapalı 3B mankenle hareketi canlı izle. Aktif sporda alt menü gizlenir."
            )
            CoachTourStep.COACH_AI -> CoachTourCopy(
                title = "Yapay zeka koça soru sor",
                body = "Buradan beslenme ve tarif sorabilirsin. API anahtarın olmasa bile yerel planlayıcı anında yardımcı olur.",
                highlightChip = "Bugün akşam dengeli ne yemeliyim"
            )
            CoachTourStep.PROGRAM_TABLE -> CoachTourCopy(
                title = "Ayın günleri tamamlama tablosu",
                body = "Hedefler dolduğunda tik otomatik konur. Geçen ve kaçırılan günlerin X işareti kalıcı olarak kilitlenir, manuel oynanamaz."
            )
            CoachTourStep.BADGES_60 -> CoachTourCopy(
                title = "60 rozetlik başarı galerisi",
                body = "Kazanılan rozetler renkli, kilitli olanlar gri görünür. Seri, spor, su, oruç ve yedekleme görevleriyle 60 rozetin tamamını açabilirsin.",
                highlightChip = "60 özel rozet"
            )
        }
        AppLanguage.AR -> when (step) {
            CoachTourStep.STREAK -> CoachTourCopy(
                title = "عداد الأيام المتتالية",
                body = "سلسلتك النشطة الآن $streakDays يوم. كل يوم تفتح فيه التطبيق وتسجل تقدمك يرتفع هذا الرقم.",
                highlightChip = "$streakDays يوم"
            )
            CoachTourStep.WEATHER_HEADER -> CoachTourCopy(
                title = "معلومات الطقس والأعلى",
                body = "هنا ترى التحية وملخص الطقس مع اختصارات القائمة والإعدادات."
            )
            CoachTourStep.CALORIE_RING -> CoachTourCopy(
                title = "حلقة السعرات الحية",
                body = "تمتلئ الحلقة مع الطعام وتمنحك مساحة إضافية عند ممارسة الرياضة. الهدف ${goals.calorieGoal} والمتبقي $remaining سعرة.",
                highlightChip = "$remaining kcal"
            )
            CoachTourStep.WATER -> CoachTourCopy(
                title = "إضافة الماء بلمسة واحدة",
                body = "اضغط على الأكواب لتسجيل الماء فورا بدون حد أقصى يومي.",
                highlightChip = "${goals.waterGoalMl} ml"
            )
            CoachTourStep.SCAN_PHOTO -> CoachTourCopy(
                title = "ماسح الملصقات وتصوير الوجبات",
                body = "اضغط على زر الإضافة بالمنتصف لقراءة الملصقات والباركود أو تصوير الوجبات لحساب السعرات."
            )
            CoachTourStep.WEIGHT_ANALYSIS -> CoachTourCopy(
                title = "تحليل الوزن والمدة",
                body = "وزنك الحالي $currentW كجم والهدف $targetW كجم والمدة التقديرية نحو $estimatedDays يوم.",
                highlightChip = "$estimatedDays يوم"
            )
            CoachTourStep.FITNESS_3D -> CoachTourCopy(
                title = "التمارين المنزلية والمجسم ثلاثي الأبعاد",
                body = "مرر للأسفل للوصول إلى مكتبة التمارين واضبط الجولات والمدة وافتح المجسم ثلاثي الأبعاد."
            )
            CoachTourStep.COACH_AI -> CoachTourCopy(
                title = "اسأل المدرب الذكي",
                body = "يمكنك طرح أسئلة التغذية والوصفات هنا ويعمل المخطط المحلي تلقائيا بدون مفتاح.",
                highlightChip = "ماذا آكل مساء اليوم بتوازن"
            )
            CoachTourStep.PROGRAM_TABLE -> CoachTourCopy(
                title = "جدول أيام الشهر",
                body = "تظهر علامة الصح عند إتمام الهدف وتبقى علامة X مغلقة نهائيا للأيام الفائتة."
            )
            CoachTourStep.BADGES_60 -> CoachTourCopy(
                title = "معرض 60 شارة",
                body = "الشارات المفتوحة ملونة والمغلقة رمادية. أكمل المهام لفتح جميع الشارات الستين.",
                highlightChip = "60 شارة"
            )
        }
        AppLanguage.JA -> when (step) {
            CoachTourStep.STREAK -> CoachTourCopy(
                title = "連続利用カウント",
                body = "現在の連続日数は $streakDays 日です。毎日記録するとこの数字が増えていきます。",
                highlightChip = "$streakDays 日"
            )
            CoachTourStep.WEATHER_HEADER -> CoachTourCopy(
                title = "上部情報と天気",
                body = "あいさつと天気の概要、リストや設定へのショートカットがまとまっています。"
            )
            CoachTourStep.CALORIE_RING -> CoachTourCopy(
                title = "カロリーリングの動き",
                body = "食事でリングが満たされ、運動で消費すると余裕が戻ります。目標 ${goals.calorieGoal}、残り $remaining です。",
                highlightChip = "$remaining kcal"
            )
            CoachTourStep.WATER -> CoachTourCopy(
                title = "ワンタップで水分記録",
                body = "グラスをタップするだけで簡単に水を追加できます。上限はありません。",
                highlightChip = "${goals.waterGoalMl} ml"
            )
            CoachTourStep.SCAN_PHOTO -> CoachTourCopy(
                title = "ラベル読取と料理写真",
                body = "中央のプラスボタンから食品ラベルやバーコード読取、料理写真の記録ができます。"
            )
            CoachTourStep.WEIGHT_ANALYSIS -> CoachTourCopy(
                title = "体重分析と予測日数",
                body = "現在体重 $currentW kg、目標体重 $targetW kg、達成目安は約 $estimatedDays 日です。",
                highlightChip = "$estimatedDays 日"
            )
            CoachTourStep.FITNESS_3D -> CoachTourCopy(
                title = "自宅運動と3Dマネキン",
                body = "下にスクロールして種目を選び、セット数と時間を調整して3Dマネキンで確認できます。"
            )
            CoachTourStep.COACH_AI -> CoachTourCopy(
                title = "AIコーチに質問",
                body = "栄養やレシピを気軽に質問できます。キーがなくてもローカル案がすぐ届きます。",
                highlightChip = "今日の夕食におすすめの献立は"
            )
            CoachTourStep.PROGRAM_TABLE -> CoachTourCopy(
                title = "月間達成カレンダー",
                body = "達成日は自動でチェックが付き、過ぎた未達成日の X は固定されます。"
            )
            CoachTourStep.BADGES_60 -> CoachTourCopy(
                title = "60個のバッジギャラリー",
                body = "獲得済みはカラー、未獲得はグレー表示です。60個すべての達成を目指しましょう。",
                highlightChip = "60 バッジ"
            )
        }
        AppLanguage.ZH -> when (step) {
            CoachTourStep.STREAK -> CoachTourCopy(
                title = "连续使用天数",
                body = "你已连续活跃 $streakDays 天。每天记录都会让这个数字稳步增长。",
                highlightChip = "$streakDays 天"
            )
            CoachTourStep.WEATHER_HEADER -> CoachTourCopy(
                title = "顶部信息与天气",
                body = "这里显示问候语、天气摘要以及清单和设置的快捷入口。"
            )
            CoachTourStep.CALORIE_RING -> CoachTourCopy(
                title = "动态热量圆环",
                body = "进食会让圆环逐渐填满，运动消耗会重新腾出空间。目标 ${goals.calorieGoal}，剩余 $remaining 千卡。",
                highlightChip = "$remaining kcal"
            )
            CoachTourStep.WATER -> CoachTourCopy(
                title = "一键饮水记录",
                body = "点击水杯即可快速加水量，不设上限，随时自由记录。",
                highlightChip = "${goals.waterGoalMl} ml"
            )
            CoachTourStep.SCAN_PHOTO -> CoachTourCopy(
                title = "标签扫描与拍照记餐",
                body = "点击底部中间加号即可识别食品标签或条码，也能拍照快速记录餐食热量。"
            )
            CoachTourStep.WEIGHT_ANALYSIS -> CoachTourCopy(
                title = "体重分析与预计周期",
                body = "当前体重 $currentW 公斤，目标 $targetW 公斤，预计需要约 $estimatedDays 天。",
                highlightChip = "$estimatedDays 天"
            )
            CoachTourStep.FITNESS_3D -> CoachTourCopy(
                title = "居家运动与3D模型",
                body = "向下滑动浏览运动库，调整组数和时长，打开3D模型跟练，训练时底部栏自动隐藏。"
            )
            CoachTourStep.COACH_AI -> CoachTourCopy(
                title = "向智能教练提问",
                body = "在这里询问饮食与食谱。即使没有密钥，本地规则引擎也会立即给出建议。",
                highlightChip = "今天晚餐吃什么更均衡"
            )
            CoachTourStep.PROGRAM_TABLE -> CoachTourCopy(
                title = "月度完成表格",
                body = "完成目标自动打勾，过去未完成日期的 X 标记会永久锁定。"
            )
            CoachTourStep.BADGES_60 -> CoachTourCopy(
                title = "60枚徽章成就馆",
                body = "已解锁徽章为彩色，未解锁为灰色。完成各项任务集齐全部60枚徽章。",
                highlightChip = "60 徽章"
            )
        }
        AppLanguage.RU -> when (step) {
            CoachTourStep.STREAK -> CoachTourCopy(
                title = "Счетчик серии дней",
                body = "Ваша активная серия составляет $streakDays дн. Открывайте приложение и отмечайте прогресс каждый день.",
                highlightChip = "$streakDays дн"
            )
            CoachTourStep.WEATHER_HEADER -> CoachTourCopy(
                title = "Верхняя панель и погода",
                body = "Здесь отображаются приветствие, краткая погода и быстрые кнопки списка и настроек."
            )
            CoachTourStep.CALORIE_RING -> CoachTourCopy(
                title = "Живое кольцо калорий",
                body = "Кольцо заполняется при еде и освобождается при тренировках. Цель ${goals.calorieGoal}, осталось $remaining ккал.",
                highlightChip = "$remaining kcal"
            )
            CoachTourStep.WATER -> CoachTourCopy(
                title = "Вода одним нажатием",
                body = "Нажимайте на стаканы, чтобы сразу добавить воду без верхнего лимита.",
                highlightChip = "${goals.waterGoalMl} ml"
            )
            CoachTourStep.SCAN_PHOTO -> CoachTourCopy(
                title = "Сканер этикеток и фото еды",
                body = "Нажмите кнопку плюс в центре, чтобы сканировать этикетки и штрихкоды или записывать блюда по фото."
            )
            CoachTourStep.WEIGHT_ANALYSIS -> CoachTourCopy(
                title = "Анализ веса и срока",
                body = "Текущий вес $currentW кг, цель $targetW кг, расчетный срок около $estimatedDays дн.",
                highlightChip = "$estimatedDays дн"
            )
            CoachTourStep.FITNESS_3D -> CoachTourCopy(
                title = "Домашний спорт и 3D манекен",
                body = "Прокрутите вниз к списку упражнений, задайте подходы и время и откройте 3D манекен."
            )
            CoachTourStep.COACH_AI -> CoachTourCopy(
                title = "Задайте вопрос тренеру",
                body = "Спрашивайте о питании и рецептах. Без ключа работает локальный планировщик.",
                highlightChip = "Что сбалансированно съесть на ужин"
            )
            CoachTourStep.PROGRAM_TABLE -> CoachTourCopy(
                title = "Таблица выполнения по дням",
                body = "Галочка ставится автоматически при выполнении цели, а прошлый знак X навсегда заблокирован."
            )
            CoachTourStep.BADGES_60 -> CoachTourCopy(
                title = "Галерея из 60 значков",
                body = "Открытые значки цветные, закрытые серые. Выполняйте задания и откройте все 60 наград.",
                highlightChip = "60 значков"
            )
        }
        else -> when (step) {
            CoachTourStep.STREAK -> CoachTourCopy(
                title = "Active streak counter",
                body = "Your active streak is $streakDays days. Check in and log daily to keep this momentum growing.",
                highlightChip = "$streakDays days active"
            )
            CoachTourStep.WEATHER_HEADER -> CoachTourCopy(
                title = "Header info and weather",
                body = "See your greeting, quick weather snapshot, list shortcut, and settings button in one place."
            )
            CoachTourStep.CALORIE_RING -> CoachTourCopy(
                title = "Live calorie ring",
                body = "The ring fills as you eat and opens room back up when you burn energy. Goal ${goals.calorieGoal}, remaining $remaining kcal.",
                highlightChip = "Remaining $remaining kcal"
            )
            CoachTourStep.WATER -> CoachTourCopy(
                title = "One tap water logging",
                body = "Tap the glasses to add water quickly. Tracking is completely uncapped so you can log as much as you drink.",
                highlightChip = "Goal ${goals.waterGoalMl} ml"
            )
            CoachTourStep.SCAN_PHOTO -> CoachTourCopy(
                title = "Label scanner and meal photo",
                body = "Tap the center plus button to scan food labels or barcodes and log meals from a photo."
            )
            CoachTourStep.WEIGHT_ANALYSIS -> CoachTourCopy(
                title = "Weight and timeline analysis",
                body = "Track your current weight $currentW kg, target weight $targetW kg, and estimated timeline of about $estimatedDays days.",
                highlightChip = "$currentW to $targetW kg"
            )
            CoachTourStep.FITNESS_3D -> CoachTourCopy(
                title = "Home workouts and 3D mannequin",
                body = "Scroll down to browse home exercises, set your sets and duration, and open the modest 3D mannequin. Bottom menu hides during workouts."
            )
            CoachTourStep.COACH_AI -> CoachTourCopy(
                title = "Ask the coach",
                body = "Ask nutrition and recipe questions here. Even without an API key, the local planner replies immediately.",
                highlightChip = "What should I eat for a balanced dinner"
            )
            CoachTourStep.PROGRAM_TABLE -> CoachTourCopy(
                title = "Monthly completion calendar",
                body = "Ticks appear automatically once targets are met. Missed past days lock permanently with X."
            )
            CoachTourStep.BADGES_60 -> CoachTourCopy(
                title = "60 badge gallery",
                body = "Earned badges shine in color while locked badges stay monochrome. Complete goals to unlock all 60.",
                highlightChip = "60 unique badges"
            )
        }
    }
    return raw.copy(
        title = GeminiApiService.cleanForTts(raw.title),
        body = GeminiApiService.cleanForTts(raw.body),
        highlightChip = raw.highlightChip?.let { GeminiApiService.cleanForTts(it) }
    )
}

@Composable
fun CoachTourOverlay(
    visible: Boolean,
    step: CoachTourStep,
    stepIndex: Int,
    totalSteps: Int,
    language: AppLanguage,
    streakDays: Int,
    goals: DailyGoals,
    profile: UserProfile,
    eatenKcal: Int,
    burnedKcal: Int,
    anchors: CoachTourAnchorRegistry,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(240)),
        exit = fadeOut(tween(200)),
        modifier = modifier
    ) {
        val palette = LocalFKaloriPalette.current
        val density = LocalDensity.current
        val labels = remember(language) { coachTourLabelsFor(language) }
        val estimatedDays = remember(profile) { GoalCalculator.calculate(profile).estimatedDays }
        val copy = remember(step, language, streakDays, goals, profile, eatenKcal, burnedKcal, estimatedDays) {
            coachTourCopyFor(step, language, streakDays, goals, profile, eatenKcal, burnedKcal, estimatedDays)
        }

        val inf = rememberInfiniteTransition(label = "coach_tour_pulse")
        val pulse by inf.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "tour_pulse"
        )
        val arrowBounceDp by inf.animateFloat(
            initialValue = 0f,
            targetValue = 7f,
            animationSpec = infiniteRepeatable(
                animation = tween(720, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "tour_arrow_bounce"
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .testTag("coach_tour_overlay")
        ) {
            val maxWidthPx = with(density) { maxWidth.toPx() }
            val maxHeightPx = with(density) { maxHeight.toPx() }

            // Real measured target rect or clean sensible fallback rect for the active step
            val rawAnchor = anchors.anchors[step]
            val targetRect = remember(step, rawAnchor, maxWidthPx, maxHeightPx) {
                val valid = rawAnchor != null &&
                    rawAnchor.width > 8f &&
                    rawAnchor.height > 8f &&
                    rawAnchor.bottom > 0f &&
                    rawAnchor.top < maxHeightPx
                if (valid && rawAnchor != null) {
                    val pad = 10f
                    Rect(
                        left = (rawAnchor.left - pad).coerceAtLeast(8f),
                        top = (rawAnchor.top - pad).coerceAtLeast(8f),
                        right = (rawAnchor.right + pad).coerceAtMost(maxWidthPx - 8f),
                        bottom = (rawAnchor.bottom + pad).coerceAtMost(maxHeightPx - 8f)
                    )
                } else {
                    fallbackRectFor(step, maxWidthPx, maxHeightPx)
                }
            }

            // Place the bubble cleanly below upper targets or above lower targets
            val showBubbleAboveTarget = targetRect.center.y > maxHeightPx * 0.56f
            val arrowPointsUp = !showBubbleAboveTarget

            // Dimmed spotlight backdrop with rounded cutout around the live target
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            ) {
                drawRect(
                    color = if (palette.isDark) Color(0xBD040806) else Color(0x9C0A150F)
                )
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = Offset(targetRect.left, targetRect.top),
                    size = Size(targetRect.width, targetRect.height),
                    cornerRadius = CornerRadius(32f, 32f),
                    blendMode = BlendMode.Clear
                )
                val ringStroke = 4f + pulse * 3f
                drawRoundRect(
                    color = palette.accent.copy(alpha = 0.72f + pulse * 0.28f),
                    topLeft = Offset(targetRect.left - 2f, targetRect.top - 2f),
                    size = Size(targetRect.width + 4f, targetRect.height + 4f),
                    cornerRadius = CornerRadius(34f, 34f),
                    style = Stroke(width = ringStroke)
                )
            }

            // Speech bubble with green "F" circular coach badge & animated pointer arrow
            val bubbleAlignment = if (showBubbleAboveTarget) Alignment.BottomCenter else Alignment.TopCenter
            val bubblePaddingModifier = if (showBubbleAboveTarget) {
                val targetFromBottom = ((maxHeightPx - targetRect.top).coerceAtLeast(180f) / density.density).dp
                Modifier
                    .align(bubbleAlignment)
                    .navigationBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, bottom = (targetFromBottom + 6.dp).coerceIn(138.dp, 310.dp))
            } else {
                val targetFromTop = (targetRect.bottom.coerceAtLeast(80f) / density.density).dp
                Modifier
                    .align(bubbleAlignment)
                    .padding(start = 16.dp, end = 16.dp, top = (targetFromTop + 8.dp).coerceIn(88.dp, 360.dp))
            }

            val arrowXFraction = (targetRect.center.x / maxWidthPx).coerceIn(0.18f, 0.82f)

            Column(
                modifier = bubblePaddingModifier.widthIn(max = 460.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (arrowPointsUp) {
                    TourArrowTriangle(
                        pointUp = true,
                        xFraction = arrowXFraction,
                        color = palette.surface,
                        borderColor = palette.accent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .offset(y = (-arrowBounceDp).dp)
                    )
                }

                AnimatedContent(
                    targetState = step,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                    label = "coach_tour_bubble_content"
                ) { activeStep ->
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = palette.surface,
                        border = BorderStroke(1.5.dp, palette.accent.copy(alpha = 0.7f)),
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("coach_tour_bubble_${activeStep.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Green circle coach badge with crisp white "F"
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(CircleShape)
                                        .background(palette.accent.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp + (pulse * 2f).dp)
                                            .clip(CircleShape)
                                            .background(palette.accent),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "F",
                                            color = Color.White,
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = copy.title,
                                            fontSize = 15.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = palette.ink,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Surface(
                                            shape = CircleShape,
                                            color = palette.accentContainer
                                        ) {
                                            Text(
                                                text = "${labels.stepPrefix} ${stepIndex + 1} / $totalSteps".let {
                                                    GeminiApiService.cleanForTts(it)
                                                },
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.accentStrong,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = copy.body,
                                        fontSize = 12.8.sp,
                                        lineHeight = 18.sp,
                                        color = palette.textSecondary
                                    )
                                }
                            }

                            // Step-specific live interactive visual demo
                            when (activeStep) {
                                CoachTourStep.CALORIE_RING -> AnimatedCalorieRingDemo(
                                    calorieGoal = goals.calorieGoal,
                                    eatenKcal = eatenKcal,
                                    burnedKcal = burnedKcal,
                                    labels = labels
                                )

                                CoachTourStep.SCAN_PHOTO -> Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    TourMiniPill(
                                        icon = Icons.Filled.QrCodeScanner,
                                        text = labels.labelScanChip,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TourMiniPill(
                                        icon = Icons.Filled.CameraAlt,
                                        text = labels.mealPhotoChip,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                CoachTourStep.WATER -> TourMiniPill(
                                    icon = Icons.Filled.WaterDrop,
                                    text = copy.highlightChip.orEmpty(),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                CoachTourStep.FITNESS_3D -> TourMiniPill(
                                    icon = Icons.Filled.FitnessCenter,
                                    text = if (language == AppLanguage.TR) {
                                        "Beyaz temada koyu, siyah temada açık 3B manken"
                                    } else {
                                        "High contrast modest 3D mannequin"
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )

                                CoachTourStep.PROGRAM_TABLE -> Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    TourCalendarLegendCell(
                                        symbol = "✓",
                                        label = labels.tickLabel,
                                        tint = palette.accent,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TourCalendarLegendCell(
                                        symbol = "X",
                                        label = labels.lockedXLabel,
                                        tint = palette.textSecondary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TourCalendarLegendCell(
                                        symbol = "○",
                                        label = labels.emptyLabel,
                                        tint = palette.textMuted,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                CoachTourStep.BADGES_60 -> TourMiniPill(
                                    icon = Icons.Filled.EmojiEvents,
                                    text = copy.highlightChip.orEmpty(),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                else -> if (!copy.highlightChip.isNullOrBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = palette.accentContainer,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = copy.highlightChip,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.accentStrong,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }

                            // Navigation controls inside bubble (dots + Back / Next or Finish)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (stepIndex > 0) {
                                    OutlinedButton(
                                        onClick = onPrev,
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, palette.border),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("coach_tour_prev_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = labels.backBtn,
                                            tint = palette.ink,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = labels.backBtn,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.ink
                                        )
                                    }
                                } else {
                                    Spacer(Modifier.width(48.dp))
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    repeat(totalSteps) { idx ->
                                        Box(
                                            modifier = Modifier
                                                .size(
                                                    width = if (idx == stepIndex) 14.dp else 6.dp,
                                                    height = 6.dp
                                                )
                                                .clip(CircleShape)
                                                .background(
                                                    if (idx == stepIndex) palette.accent else palette.border
                                                )
                                        )
                                    }
                                }

                                Button(
                                    onClick = onNext,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.accent,
                                        contentColor = if (palette.isDark) Color(0xFF0A1410) else Color.White
                                    ),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("coach_tour_next_btn")
                                ) {
                                    Text(
                                        text = if (stepIndex == totalSteps - 1) labels.finishBtn else labels.nextBtn,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        imageVector = if (stepIndex == totalSteps - 1) {
                                            Icons.Filled.Check
                                        } else {
                                            Icons.AutoMirrored.Filled.ArrowForward
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (!arrowPointsUp) {
                    TourArrowTriangle(
                        pointUp = false,
                        xFraction = arrowXFraction,
                        color = palette.surface,
                        borderColor = palette.accent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .offset(y = arrowBounceDp.dp)
                    )
                }
            }

            // Fixed Bottom Skip Bar ("Zaten biliyorum" / "Dinlemek istemiyorum")
            Surface(
                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                color = palette.surface.copy(alpha = 0.96f),
                border = BorderStroke(1.dp, palette.border),
                shadowElevation = 12.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .testTag("coach_tour_skip_bar")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("coach_tour_skip_know_btn")
                    ) {
                        Text(
                            text = labels.alreadyKnowBtn,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.ink,
                            maxLines = 1
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(22.dp)
                            .background(palette.border)
                    )
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("coach_tour_skip_listen_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = null,
                            tint = palette.textSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = labels.dontListenBtn,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimatedCalorieRingDemo(
    calorieGoal: Int,
    eatenKcal: Int,
    burnedKcal: Int,
    labels: CoachTourUiLabels
) {
    val palette = LocalFKaloriPalette.current
    val safeGoal = calorieGoal.coerceAtLeast(1000)
    // Smooth live animation showing ring filling up then adjusting for burned calories
    val demoEaten = if (eatenKcal > 0) eatenKcal else (safeGoal * 0.58f).roundToInt()
    val demoBurned = if (burnedKcal > 0) burnedKcal else 240
    val demoRemaining = (safeGoal - demoEaten + demoBurned).coerceAtLeast(0)

    var targetProgress by remember { mutableFloatStateOf(0.06f) }
    LaunchedEffect(Unit) {
        targetProgress = ((demoEaten - demoBurned).coerceAtLeast(120).toFloat() / safeGoal.toFloat()).coerceIn(0.18f, 0.88f)
    }
    val animatedSweep by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 1250, easing = FastOutSlowInEasing),
        label = "demo_cal_ring_sweep"
    )
    val animatedBurnRatio = (demoBurned.toFloat() / safeGoal.toFloat()).coerceIn(0.06f, 0.28f)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surfaceCard,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("coach_tour_calorie_ring_demo")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(68.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stroke = 8.dp.toPx()
                    val inset = stroke / 2f
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    drawArc(
                        color = palette.border,
                        startAngle = 140f,
                        sweepAngle = 260f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = palette.accent,
                        startAngle = 140f,
                        sweepAngle = 260f * animatedSweep,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = Color(0xFFC9A66B),
                        startAngle = 140f + 260f * animatedSweep,
                        sweepAngle = 260f * animatedBurnRatio,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = stroke, cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = "${(animatedSweep * 100).roundToInt()}%",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.ink
                )
            }
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TourMetricColumn(labels.eatenLabel, "$demoEaten", palette.accentStrong)
                TourMetricColumn(labels.burnedLabel, "+$demoBurned", Color(0xFFC9A66B))
                TourMetricColumn(labels.remainingLabel, "$demoRemaining", palette.ink)
            }
        }
    }
}

@Composable
private fun TourMetricColumn(label: String, value: String, valueColor: Color) {
    val palette = LocalFKaloriPalette.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = valueColor
        )
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = palette.textSecondary
        )
    }
}

@Composable
private fun TourMiniPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalFKaloriPalette.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.accentContainer,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.accentStrong,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = text,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = palette.accentStrong,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun TourCalendarLegendCell(
    symbol: String,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    val palette = LocalFKaloriPalette.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.surfaceCard,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = symbol,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                color = tint
            )
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.textSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun TourArrowTriangle(
    pointUp: Boolean,
    xFraction: Float,
    color: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = (size.width * xFraction).coerceIn(28f, size.width - 28f)
        val halfW = 14.dp.toPx()
        val path = Path().apply {
            if (pointUp) {
                moveTo(cx - halfW, size.height)
                lineTo(cx, 0f)
                lineTo(cx + halfW, size.height)
            } else {
                moveTo(cx - halfW, 0f)
                lineTo(cx, size.height)
                lineTo(cx + halfW, 0f)
            }
            close()
        }
        drawPath(path = path, color = color)
        drawPath(
            path = path,
            color = borderColor,
            style = Stroke(width = 1.5.dp.toPx())
        )
    }
}

private fun fallbackRectFor(step: CoachTourStep, w: Float, h: Float): Rect = when (step) {
    CoachTourStep.STREAK -> Rect(w * 0.62f, h * 0.05f, w * 0.84f, h * 0.12f)
    CoachTourStep.WEATHER_HEADER -> Rect(w * 0.05f, h * 0.12f, w * 0.95f, h * 0.19f)
    CoachTourStep.CALORIE_RING -> Rect(w * 0.05f, h * 0.24f, w * 0.95f, h * 0.48f)
    CoachTourStep.WATER -> Rect(w * 0.05f, h * 0.34f, w * 0.95f, h * 0.56f)
    CoachTourStep.SCAN_PHOTO -> Rect(w * 0.72f, h * 0.85f, w * 0.95f, h * 0.95f)
    CoachTourStep.WEIGHT_ANALYSIS -> Rect(w * 0.05f, h * 0.22f, w * 0.95f, h * 0.46f)
    CoachTourStep.FITNESS_3D -> Rect(w * 0.05f, h * 0.22f, w * 0.95f, h * 0.52f)
    CoachTourStep.COACH_AI -> Rect(w * 0.05f, h * 0.68f, w * 0.95f, h * 0.84f)
    CoachTourStep.PROGRAM_TABLE -> Rect(w * 0.05f, h * 0.22f, w * 0.95f, h * 0.54f)
    CoachTourStep.BADGES_60 -> Rect(w * 0.05f, h * 0.20f, w * 0.95f, h * 0.50f)
}
