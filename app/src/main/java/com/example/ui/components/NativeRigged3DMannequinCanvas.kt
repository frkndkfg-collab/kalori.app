package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ExercisePoseType
import com.example.model.GenderOption
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private data class Vec3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(o: Vec3) = Vec3(x + o.x, y + o.y, z + o.z)
}

private data class PoseAngles(
    val rootX: Float = 0f,
    val rootY: Float = 0f,
    val rootZ: Float = 0f,
    val rootRotX: Float = 0f,
    val rootRotZ: Float = 0f,
    val spineX: Float = 0f,
    val spineZ: Float = 0f,
    val chestX: Float = 0f,
    val headX: Float = 0f,
    val lShX: Float = 0f,
    val lShZ: Float = 0.16f,
    val lElX: Float = -0.18f,
    val rShX: Float = 0f,
    val rShZ: Float = -0.16f,
    val rElX: Float = -0.18f,
    val lHipX: Float = 0f,
    val lHipZ: Float = 0.06f,
    val lKneeX: Float = 0.04f,
    val rHipX: Float = 0f,
    val rHipZ: Float = -0.06f,
    val rKneeX: Float = 0.04f,
    val showMat: Boolean = false,
    val showBench: Boolean = false,
    val showBarbell: Boolean = false,
    val barYOffset: Float = 0f,
    val barZOffset: Float = 0f
)

private data class CapsuleDrawItem(
    val a: Vec3,
    val b: Vec3,
    val radius: Float,
    val fill: Color,
    val highlight: Color,
    val outline: Color,
    val depth: Float = 0f
)

/**
 * Lightweight, crash-proof stylized cartoon 3D capsule mannequin renderer.
 * - ZERO WebGL/Chromium crash risk (pure hardware-accelerated Compose Canvas).
 * - Reverse contrast rule:
 *     WHITE (Light) theme -> DARK/BLACK character silhouette.
 *     BLACK (Dark) theme  -> LIGHT/WHITE character silhouette (never blends into dark bg).
 * - Smooth faceless mannequin head, clearly separated hands, feet, arms, legs.
 * - True 360-degree touch orbit (horizontal yaw + vertical pitch) + quick angle chips.
 * - Non-overlapping bench, mat, and barbell props clearly separated from body & feet.
 */
@Composable
fun NativeRigged3DMannequinCanvas(
    poseType: ExercisePoseType,
    exerciseId: String,
    gender: GenderOption,
    isDarkTheme: Boolean,
    isAnimating: Boolean,
    isResting: Boolean,
    modifier: Modifier = Modifier
) {
    val emerald = Color(0xFF3A8F6E)
    val stageBg = if (isDarkTheme) Color(0xFF101612) else Color(0xFFF1F5F1)
    val floorColor = if (isDarkTheme) Color(0xFF1A241E) else Color(0xFFE0E8E2)
    val floorRing = if (isDarkTheme) Color(0xFF28372E) else Color(0xFFC8D6CC)

    // Reverse contrast palette (ZERO red anywhere!)
    val topFill: Color
    val topHi: Color
    val bottomFill: Color
    val bottomHi: Color
    val skinFill: Color
    val skinHi: Color
    val outlineColor: Color
    val shoeFill: Color
    if (isDarkTheme) {
        // Dark theme -> Crisp LIGHT / WHITE character
        topFill = if (gender == GenderOption.FEMALE) Color(0xFFE5ECE7) else Color(0xFFF0F5F1)
        topHi = Color(0xFFFFFFFF)
        bottomFill = if (gender == GenderOption.FEMALE) Color(0xFFD2DDD5) else Color(0xFFCBD7CE)
        bottomHi = Color(0xFFEDF3EE)
        skinFill = Color(0xFFF3F6F3)
        skinHi = Color(0xFFFFFFFF)
        outlineColor = Color(0xFF203028)
        shoeFill = Color(0xFFD8E4DC)
    } else {
        // Light theme -> Crisp DARK / BLACK character
        topFill = if (gender == GenderOption.FEMALE) Color(0xFF141A17) else Color(0xFF1C2520)
        topHi = Color(0xFF3B4C43)
        bottomFill = Color(0xFF0D120F)
        bottomHi = Color(0xFF2A362F)
        skinFill = Color(0xFF2B352F)
        skinHi = Color(0xFF516359)
        outlineColor = Color(0xFF080B09)
        shoeFill = Color(0xFF1E2823)
    }

    var yaw by remember { mutableFloatStateOf(0.58f) }
    var pitch by remember { mutableFloatStateOf(0.16f) }

    val cycleDurationMs = remember(poseType) {
        when (poseType) {
            ExercisePoseType.JUMPING_JACK, ExercisePoseType.MOUNTAIN_CLIMBER -> 1050
            ExercisePoseType.STANDING_CARDIO -> 950
            ExercisePoseType.PLANK, ExercisePoseType.STRETCH -> 2500
            ExercisePoseType.PILATES -> 2200
            else -> 1850
        }
    }

    val infinite = rememberInfiniteTransition(label = "cartoon_rig_3d")
    val animT by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = cycleDurationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cartoon_cycle_t"
    )
    val t = if (isAnimating && !isResting) animT else 0.16f

    Box(
        modifier = modifier
            .background(stageBg)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    yaw -= dragAmount.x * 0.012f
                    pitch = (pitch + dragAmount.y * 0.006f).coerceIn(-0.28f, 0.72f)
                }
            }
            .testTag("cartoon_3d_stage")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 1f || h <= 1f) return@Canvas

            val pose = computeCartoonPose(poseType, exerciseId, t)

            val cosY = cos(-yaw)
            val sinY = sin(-yaw)
            val cosP = cos(pitch)
            val sinP = sin(pitch)

            fun rotX(v: Vec3, a: Float): Vec3 {
                val c = cos(a); val s = sin(a)
                return Vec3(v.x, v.y * c - v.z * s, v.y * s + v.z * c)
            }
            fun rotZ(v: Vec3, a: Float): Vec3 {
                val c = cos(a); val s = sin(a)
                return Vec3(v.x * c - v.y * s, v.x * s + v.y * c, v.z)
            }
            fun xform(local: Vec3, rx: Float, rz: Float, origin: Vec3): Vec3 =
                origin + rotZ(rotX(local, rx), rz)

            val camCenterY = when (poseType) {
                ExercisePoseType.PUSH_UP, ExercisePoseType.PLANK, ExercisePoseType.GLUTE_BRIDGE,
                ExercisePoseType.CORE_CRUNCH, ExercisePoseType.PILATES, ExercisePoseType.MOUNTAIN_CLIMBER -> -0.50f
                ExercisePoseType.BENCH_PRESS -> -0.44f
                else -> -0.18f
            }

            fun project(pt: Vec3): Triple<Offset, Float, Float> {
                val ry = Vec3(pt.x * cosY + pt.z * sinY, pt.y - camCenterY, -pt.x * sinY + pt.z * cosY)
                val rp = Vec3(ry.x, ry.y * cosP - ry.z * sinP, ry.y * sinP + ry.z * cosP)
                val z = 3.70f - rp.z
                val scale = min(w, h) * 0.94f / max(0.85f, z)
                return Triple(Offset(w * 0.5f + rp.x * scale, h * 0.52f - rp.y * scale), z, scale)
            }

            // Clean studio floor disc + ring
            val floorC = project(Vec3(0f, -0.96f, 0f))
            val rxFloor = floorC.third * 1.48f
            val ryFloor = floorC.third * (0.28f + abs(pitch) * 0.25f)
            drawOval(floorColor, Offset(floorC.first.x - rxFloor, floorC.first.y - ryFloor), Size(rxFloor * 2f, ryFloor * 2f))
            drawOval(floorRing, Offset(floorC.first.x - rxFloor, floorC.first.y - ryFloor), Size(rxFloor * 2f, ryFloor * 2f), style = Stroke(2.2f))

            // Ground shadow
            drawOval(
                color = if (isDarkTheme) Color.Black.copy(alpha = 0.42f) else Color(0xFF0E1812).copy(alpha = 0.14f),
                topLeft = Offset(floorC.first.x - floorC.third * 0.65f, floorC.first.y - floorC.third * 0.12f),
                size = Size(floorC.third * 1.30f, floorC.third * 0.24f)
            )

            // Exercise Mat prop
            if (pose.showMat) {
                val m1 = project(Vec3(-0.56f, -0.95f, -1.08f)).first
                val m2 = project(Vec3(0.56f, -0.95f, -1.08f)).first
                val m3 = project(Vec3(0.56f, -0.95f, 1.08f)).first
                val m4 = project(Vec3(-0.56f, -0.95f, 1.08f)).first
                val matPath = Path().apply { moveTo(m1.x, m1.y); lineTo(m2.x, m2.y); lineTo(m3.x, m3.y); lineTo(m4.x, m4.y); close() }
                drawPath(matPath, color = emerald.copy(alpha = if (isDarkTheme) 0.50f else 0.34f))
                drawPath(matPath, color = emerald, style = Stroke(2.5f))
            }

            // Non-overlapping 3D Weight Bench prop (clearly beneath the supine torso!)
            val benchPadColor = if (isDarkTheme) Color(0xFF28352E) else Color(0xFF3D4B43)
            val benchLegColor = if (isDarkTheme) Color(0xFF495A51) else Color(0xFF6B7B72)
            if (pose.showBench) {
                // Steel support legs firmly down to floor -0.96
                listOf(-0.46f, 0.46f).forEach { zLeg ->
                    val top = project(Vec3(0f, -0.60f, zLeg)).first
                    val bot = project(Vec3(0f, -0.95f, zLeg)).first
                    drawLine(benchLegColor, top, bot, strokeWidth = 11f, cap = StrokeCap.Round)
                    val fL = project(Vec3(-0.22f, -0.95f, zLeg)).first
                    val fR = project(Vec3(0.22f, -0.95f, zLeg)).first
                    drawLine(benchLegColor, fL, fR, strokeWidth = 9f, cap = StrokeCap.Round)
                }
                // Padded mattress surface strictly at y = -0.60 (body lies cleanly above at y = -0.43!)
                val b1 = project(Vec3(-0.22f, -0.60f, -0.66f)).first
                val b2 = project(Vec3(0.22f, -0.60f, -0.66f)).first
                val b3 = project(Vec3(0.22f, -0.60f, 0.66f)).first
                val b4 = project(Vec3(-0.22f, -0.60f, 0.66f)).first
                val padPath = Path().apply { moveTo(b1.x, b1.y); lineTo(b2.x, b2.y); lineTo(b3.x, b3.y); lineTo(b4.x, b4.y); close() }
                drawPath(padPath, color = benchPadColor)
                drawPath(padPath, color = emerald, style = Stroke(2.2f))
            }

            // === HIERARCHICAL BONE/JOINT RIG ===
            val pelv = Vec3(pose.rootX, pose.rootY, pose.rootZ)
            val bRx = pose.rootRotX
            val bRz = pose.rootRotZ
            val spine = pelv + rotZ(rotX(Vec3(0f, 0.12f, 0f), bRx), bRz)
            val chest = spine + rotZ(rotX(Vec3(0f, 0.25f, 0f), bRx + pose.spineX), bRz + pose.spineZ)
            val head = chest + rotZ(rotX(Vec3(0f, 0.37f, 0f), bRx + pose.spineX + pose.chestX + pose.headX), bRz + pose.spineZ)

            val shoulderHalf = if (gender == GenderOption.MALE) 0.245f else if (gender == GenderOption.FEMALE) 0.205f else 0.22f
            val hipHalf = if (gender == GenderOption.FEMALE) 0.135f else 0.118f
            val torsoR = if (gender == GenderOption.MALE) 0.145f else if (gender == GenderOption.FEMALE) 0.126f else 0.136f

            val lSh = chest + rotZ(rotX(Vec3(shoulderHalf, 0.16f, 0f), bRx + pose.spineX), bRz + pose.spineZ)
            val rSh = chest + rotZ(rotX(Vec3(-shoulderHalf, 0.16f, 0f), bRx + pose.spineX), bRz + pose.spineZ)
            val lHp = pelv + rotZ(rotX(Vec3(hipHalf, -0.05f, 0f), bRx), bRz)
            val rHp = pelv + rotZ(rotX(Vec3(-hipHalf, -0.05f, 0f), bRx), bRz)

            val lEl = xform(Vec3(0f, -0.30f, 0f), bRx + pose.spineX + pose.lShX, bRz + pose.spineZ + pose.lShZ, lSh)
            val lHa = xform(Vec3(0f, -0.28f, 0f), bRx + pose.spineX + pose.lShX + pose.lElX, bRz + pose.spineZ + pose.lShZ, lEl)
            val rEl = xform(Vec3(0f, -0.30f, 0f), bRx + pose.spineX + pose.rShX, bRz + pose.spineZ + pose.rShZ, rSh)
            val rHa = xform(Vec3(0f, -0.28f, 0f), bRx + pose.spineX + pose.rShX + pose.rElX, bRz + pose.spineZ + pose.rShZ, rEl)

            val lKn = xform(Vec3(0f, -0.43f, 0f), bRx + pose.lHipX, bRz + pose.lHipZ, lHp)
            val lAn = xform(Vec3(0f, -0.41f, 0f), bRx + pose.lHipX + pose.lKneeX, bRz + pose.lHipZ, lKn)
            val rKn = xform(Vec3(0f, -0.43f, 0f), bRx + pose.rHipX, bRz + pose.rHipZ, rHp)
            val rAn = xform(Vec3(0f, -0.41f, 0f), bRx + pose.rHipX + pose.rKneeX, bRz + pose.rHipZ, rKn)

            // Stylized cartoon clothing coverage (long sleeve for unspecified, modest athletic top for F/M)
            val upperArmFill = if (gender == GenderOption.UNSPECIFIED) topFill else topFill
            val forearmFill = if (gender == GenderOption.UNSPECIFIED) topFill else skinFill

            val items = listOf(
                CapsuleDrawItem(pelv, chest, torsoR, topFill, topHi, outlineColor),
                CapsuleDrawItem(lHp, rHp, 0.095f, bottomFill, bottomHi, outlineColor),
                CapsuleDrawItem(lSh, rSh, 0.078f, topFill, topHi, outlineColor),
                // Arms clearly separated from torso
                CapsuleDrawItem(lSh, lEl, 0.056f, upperArmFill, topHi, outlineColor),
                CapsuleDrawItem(lEl, lHa, 0.044f, forearmFill, skinHi, outlineColor),
                CapsuleDrawItem(rSh, rEl, 0.056f, upperArmFill, topHi, outlineColor),
                CapsuleDrawItem(rEl, rHa, 0.044f, forearmFill, skinHi, outlineColor),
                // Legs clearly separated with modest full-length athletic bottoms
                CapsuleDrawItem(lHp, lKn, 0.074f, bottomFill, bottomHi, outlineColor),
                CapsuleDrawItem(lKn, lAn, 0.054f, bottomFill, bottomHi, outlineColor),
                CapsuleDrawItem(rHp, rKn, 0.074f, bottomFill, bottomHi, outlineColor),
                CapsuleDrawItem(rKn, rAn, 0.054f, bottomFill, bottomHi, outlineColor)
            ).map { seg ->
                seg.copy(depth = (project(seg.a).second + project(seg.b).second) * 0.5f)
            }.sortedByDescending { it.depth }

            // Draw cartoon-outlined shaded capsules
            items.forEach { seg ->
                val p1 = project(seg.a)
                val p2 = project(seg.b)
                val widthPx = seg.radius * 2f * ((p1.third + p2.third) * 0.5f)
                // Clean outer cartoon contour stroke
                drawLine(seg.outline, p1.first, p2.first, strokeWidth = widthPx + 5f, cap = StrokeCap.Round)
                // Inner reverse-contrast volumetric fill
                drawLine(
                    brush = Brush.linearGradient(listOf(seg.highlight, seg.fill), start = p1.first, end = p2.first),
                    start = p1.first,
                    end = p2.first,
                    strokeWidth = widthPx,
                    cap = StrokeCap.Round
                )
            }

            // Emerald waistband stripe
            val wb = project(pelv + rotZ(rotX(Vec3(0f, 0.08f, 0f), bRx), bRz))
            drawCircle(emerald, radius = 0.046f * wb.third, center = wb.first)

            // Distinct rounded hands (clearly separated from forearms)
            listOf(lHa, rHa).forEach { hand ->
                val hp = project(hand)
                val hr = 0.052f * hp.third
                drawCircle(outlineColor, radius = hr + 2.5f, center = hp.first)
                drawCircle(skinFill, radius = hr, center = hp.first)
                drawCircle(emerald, radius = hr * 0.36f, center = hp.first)
            }

            // Distinct athletic sneakers (clearly separated from calves)
            listOf(lAn, rAn).forEach { ank ->
                val fp = project(ank)
                val fr = 0.070f * fp.third
                drawOval(
                    color = outlineColor,
                    topLeft = Offset(fp.first.x - fr * 1.15f - 2f, fp.first.y - fr * 0.65f - 2f),
                    size = Size(fr * 2.3f + 4f, fr * 1.3f + 4f)
                )
                drawOval(
                    color = shoeFill,
                    topLeft = Offset(fp.first.x - fr * 1.15f, fp.first.y - fr * 0.65f),
                    size = Size(fr * 2.3f, fr * 1.3f)
                )
                drawLine(
                    emerald,
                    Offset(fp.first.x - fr * 0.9f, fp.first.y + fr * 0.42f),
                    Offset(fp.first.x + fr * 0.9f, fp.first.y + fr * 0.42f),
                    strokeWidth = 5f,
                    cap = StrokeCap.Round
                )
            }

            // Smooth faceless mannequin head (ZERO facial details!)
            val hd = project(head)
            val headR = 0.128f * hd.third
            drawCircle(outlineColor, radius = headR + 3f, center = hd.first)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(skinHi, skinFill),
                    center = Offset(hd.first.x - headR * 0.25f, hd.first.y - headR * 0.25f),
                    radius = headR * 1.35f
                ),
                radius = headR,
                center = hd.first
            )

            // Barbell prop connected directly through hands when doing Bench Press!
            if (pose.showBarbell) {
                val barY = (lHa.y + rHa.y) * 0.5f + pose.barYOffset
                val barZ = (lHa.z + rHa.z) * 0.5f + pose.barZOffset
                val bLeft = project(Vec3(-0.68f, barY, barZ))
                val bRight = project(Vec3(0.68f, barY, barZ))
                val barShaftColor = if (isDarkTheme) Color(0xFFB5C4BA) else Color(0xFF5D6C63)
                drawLine(outlineColor, bLeft.first, bRight.first, strokeWidth = 12f, cap = StrokeCap.Round)
                drawLine(barShaftColor, bLeft.first, bRight.first, strokeWidth = 7f, cap = StrokeCap.Round)
                listOf(bLeft, bRight).forEach { endPt ->
                    val pr = 0.135f * endPt.third
                    drawCircle(outlineColor, radius = pr + 3f, center = endPt.first)
                    drawCircle(if (isDarkTheme) Color(0xFF23302A) else Color(0xFF1A221E), radius = pr, center = endPt.first)
                    drawCircle(emerald, radius = pr * 0.62f, center = endPt.first, style = Stroke(4.5f))
                }
            }
        }

        // Quick 360-degree camera angle chips
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                Triple("Ön", 0.0f, 0.12f),
                Triple("Yan", 1.57f, 0.10f),
                Triple("3/4", 0.62f, 0.22f),
                Triple("Arka", 3.14f, 0.14f)
            ).forEach { (label, targetYaw, targetPitch) ->
                val active = abs((yaw - targetYaw) % (2f * PI.toFloat())) < 0.35f
                Surface(
                    onClick = {
                        yaw = targetYaw
                        pitch = targetPitch
                    },
                    shape = CircleShape,
                    color = if (active) emerald else stageBg.copy(alpha = 0.86f),
                    border = BorderStroke(1.dp, emerald.copy(alpha = if (active) 1f else 0.45f)),
                    modifier = Modifier
                        .height(34.dp)
                        .testTag("camera_angle_$label")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                        Text(
                            text = label,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (active) Color.White else (if (isDarkTheme) Color(0xFFCDE2D5) else Color(0xFF1F4536))
                        )
                    }
                }
            }
        }
    }
}

private fun lerpC(a: Float, b: Float, t: Float): Float = a + (b - a) * t
private fun smoothC(t: Float): Float = 0.5f - 0.5f * cos(t * 2f * PI.toFloat())

private fun computeCartoonPose(pose: ExercisePoseType, exId: String, t: Float): PoseAngles {
    val id = exId.lowercase()
    val w = smoothC(t)
    val s = sin(t * 2f * PI.toFloat())
    val pi = PI.toFloat()

    return when (pose) {
        ExercisePoseType.SQUAT -> {
            val depth = if ("wall_sit" in id) 0.90f else w
            val lift = if ("jump_squat" in id && t > 0.72f) sin(((t - 0.72f) / 0.28f) * pi) * 0.20f else 0f
            val hipA = lerpC(-0.10f, -1.25f, depth)
            val kneeA = lerpC(0.10f, 1.48f, depth)
            val drop = 0.43f * (1f - cos(hipA)) + 0.41f * (1f - cos(max(0f, kneeA + hipA)))
            PoseAngles(
                rootY = -drop * 0.88f + lift,
                rootZ = -depth * 0.14f,
                spineX = lerpC(0.02f, 0.34f, depth),
                headX = -lerpC(0.02f, 0.18f, depth),
                lHipX = hipA, rHipX = hipA, lHipZ = 0.10f, rHipZ = -0.10f,
                lKneeX = kneeA, rKneeX = kneeA,
                lShX = lerpC(-0.15f, -1.48f, depth), rShX = lerpC(-0.15f, -1.48f, depth),
                lShZ = 0.14f, rShZ = -0.14f, lElX = -0.12f, rElX = -0.12f
            )
        }
        ExercisePoseType.PUSH_UP -> {
            val kneePush = "knee" in id
            val spread = if ("diamond" in id) 0.06f else if ("wide" in id) 0.50f else 0.24f
            PoseAngles(
                showMat = true,
                rootY = -0.58f - w * 0.14f,
                rootRotX = pi * 0.5f + lerpC(-0.24f, -0.02f, w),
                headX = -0.42f,
                lShX = lerpC(-1.32f, -1.96f, w), rShX = lerpC(-1.32f, -1.96f, w),
                lShZ = lerpC(spread, spread + 0.38f, w), rShZ = -lerpC(spread, spread + 0.38f, w),
                lElX = lerpC(-0.16f, -1.56f, w), rElX = lerpC(-0.16f, -1.56f, w),
                lHipX = if (kneePush) 0.12f else 0.02f, rHipX = if (kneePush) 0.12f else 0.02f,
                lKneeX = if (kneePush) 1.42f else 0.04f, rKneeX = if (kneePush) 1.42f else 0.04f
            )
        }
        ExercisePoseType.PLANK -> {
            if ("side" in id) {
                PoseAngles(
                    showMat = true, rootRotX = pi * 0.5f - 0.10f, rootRotZ = pi * 0.42f,
                    rootY = -0.58f + w * 0.015f,
                    lShX = -1.50f, lShZ = 0.14f, lElX = -1.42f,
                    rShX = -0.10f, rShZ = -1.42f, rElX = -0.05f
                )
            } else {
                PoseAngles(
                    showMat = true, rootRotX = pi * 0.5f - 0.10f,
                    rootY = -0.62f + w * 0.014f, headX = -0.35f,
                    lShX = -1.42f, rShX = -1.42f, lElX = -1.46f, rElX = -1.46f,
                    lShZ = 0.12f, rShZ = -0.12f
                )
            }
        }
        ExercisePoseType.BENCH_PRESS -> {
            val isFloor = "floor_press" in id
            val isDips = "dips" in id
            if (isDips) {
                PoseAngles(
                    showBench = true, rootY = lerpC(-0.14f, -0.36f, w), rootZ = 0.50f, spineX = 0.14f,
                    lShX = 0.62f, rShX = 0.62f, lElX = lerpC(-0.45f, -1.45f, w), rElX = lerpC(-0.45f, -1.45f, w),
                    lHipX = -1.10f, rHipX = -1.10f, lKneeX = 0.95f, rKneeX = 0.95f
                )
            } else {
                // Clean separation: bench mattress at y = -0.60, torso lies cleanly at y = -0.43, feet planted on floor!
                PoseAngles(
                    showMat = isFloor, showBench = !isFloor, showBarbell = true,
                    rootRotX = -pi * 0.5f,
                    rootY = if (isFloor) -0.78f else -0.42f,
                    rootZ = -0.16f,
                    lShX = lerpC(1.56f, 0.96f, w), rShX = lerpC(1.56f, 0.96f, w),
                    lShZ = lerpC(0.22f, 0.52f, w), rShZ = -lerpC(0.22f, 0.52f, w),
                    lElX = lerpC(-0.08f, -1.48f, w), rElX = lerpC(-0.08f, -1.48f, w),
                    lHipX = -0.92f, rHipX = -0.92f, lKneeX = 1.56f, rKneeX = 1.56f,
                    lHipZ = 0.18f, rHipZ = -0.18f
                )
            }
        }
        ExercisePoseType.LUNGE -> {
            val l = abs(s); val leftFwd = s >= 0f
            PoseAngles(
                rootY = -l * 0.25f, spineX = lerpC(0.02f, 0.08f, l),
                lHipX = if (leftFwd) lerpC(0f, -1.22f, l) else lerpC(0f, 0.55f, l),
                lKneeX = if (leftFwd) lerpC(0.05f, 1.36f, l) else lerpC(0.05f, 1.24f, l),
                rHipX = if (leftFwd) lerpC(0f, 0.55f, l) else lerpC(0f, -1.22f, l),
                rKneeX = if (leftFwd) lerpC(0.05f, 1.24f, l) else lerpC(0.05f, 1.36f, l),
                lShX = lerpC(0f, if (leftFwd) 0.45f else -0.55f, l),
                rShX = lerpC(0f, if (leftFwd) -0.55f else 0.45f, l),
                lElX = -0.55f, rElX = -0.55f
            )
        }
        ExercisePoseType.GLUTE_BRIDGE -> PoseAngles(
            showMat = true, rootRotX = -pi * 0.5f, rootY = -0.82f + w * 0.20f,
            spineX = lerpC(0.04f, 0.26f, w),
            lHipX = lerpC(-1.15f, -0.35f, w), rHipX = lerpC(-1.15f, -0.35f, w),
            lKneeX = lerpC(1.85f, 1.55f, w), rKneeX = lerpC(1.85f, 1.55f, w),
            lShZ = 0.26f, rShZ = -0.26f
        )
        ExercisePoseType.JUMPING_JACK -> PoseAngles(
            rootY = w * 0.14f,
            lShZ = lerpC(0.18f, 2.75f, w), rShZ = -lerpC(0.18f, 2.75f, w),
            lHipZ = lerpC(0.06f, 0.40f, w), rHipZ = -lerpC(0.06f, 0.40f, w),
            lKneeX = lerpC(0.02f, 0.14f, w), rKneeX = lerpC(0.02f, 0.14f, w)
        )
        ExercisePoseType.MOUNTAIN_CLIMBER -> {
            val dL = if (s > 0f) s else 0f; val dR = if (s < 0f) -s else 0f
            PoseAngles(
                showMat = true, rootRotX = pi * 0.5f - 0.22f, rootY = -0.54f,
                lShX = -1.35f, rShX = -1.35f, lElX = -0.12f, rElX = -0.12f,
                lHipX = lerpC(0.04f, -1.55f, dL), lKneeX = lerpC(0.06f, 1.65f, dL),
                rHipX = lerpC(0.04f, -1.55f, dR), rKneeX = lerpC(0.06f, 1.65f, dR)
            )
        }
        ExercisePoseType.PILATES -> PoseAngles(
            showMat = true, rootRotX = -0.52f, rootY = -0.68f,
            spineX = 0.20f + sin(t * 8f * pi) * 0.02f, headX = 0.16f,
            lHipX = -1.18f + s * 0.16f, rHipX = -1.18f - s * 0.16f,
            lKneeX = 0.16f, rKneeX = 0.16f,
            lShX = -0.82f + sin(t * 8f * pi) * 0.12f, rShX = -0.82f + sin(t * 8f * pi) * 0.12f,
            lShZ = 0.16f, rShZ = -0.16f, lElX = -0.06f, rElX = -0.06f
        )
        ExercisePoseType.CORE_CRUNCH -> PoseAngles(
            showMat = true, rootRotX = -pi * 0.5f, rootY = -0.82f,
            spineX = lerpC(0.06f, 0.72f, w), chestX = lerpC(0.04f, 0.35f, w),
            lShX = 1.95f, rShX = 1.95f, lShZ = 0.45f, rShZ = -0.45f,
            lElX = -2.05f, rElX = -2.05f,
            lHipX = -0.95f, rHipX = -0.95f, lKneeX = 1.65f, rKneeX = 1.65f
        )
        ExercisePoseType.STRETCH -> PoseAngles(
            showMat = true, spineZ = s * 0.26f,
            lShZ = lerpC(0.22f, 2.75f, max(0f, s)), rShZ = -lerpC(0.22f, 2.75f, max(0f, -s)),
            lShX = -0.25f, rShX = -0.25f, lHipZ = 0.12f, rHipZ = -0.12f
        )
        ExercisePoseType.STANDING_CARDIO -> PoseAngles(
            rootY = abs(s) * 0.05f,
            lHipX = s * 0.65f, lKneeX = max(0f, -s) * 0.55f,
            rHipX = -s * 0.65f, rKneeX = max(0f, s) * 0.55f,
            lShX = -s * 0.75f, rShX = s * 0.75f, lElX = -0.95f, rElX = -0.95f
        )
    }
}
