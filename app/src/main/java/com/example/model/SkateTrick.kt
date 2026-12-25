package com.example.model

import kotlin.math.abs

enum class TrickDifficulty {
    BASIC,
    INTER,
    HARD,
    LEGEND
}

enum class TrickAxisTag {
    VERTICAL,
    LATERAL,
    PLANO,
    COMBO
}

enum class SensitivityLevel(val startGyroRadPerSec: Float, val settleGyroRadPerSec: Float, val minAngleFactor: Float) {
    LOW(startGyroRadPerSec = 4.2f, settleGyroRadPerSec = 1.6f, minAngleFactor = 1.05f),
    MEDIUM(startGyroRadPerSec = 3.0f, settleGyroRadPerSec = 1.3f, minAngleFactor = 0.85f),
    HIGH(startGyroRadPerSec = 2.1f, settleGyroRadPerSec = 1.1f, minAngleFactor = 0.72f)
}

data class SkateTrick(
    val id: String,
    val name: String,
    val descriptionEs: String,
    val basePoints: Int,
    val difficulty: TrickDifficulty,
    val axisTag: TrickAxisTag,
    val hintDegrees: String,
    val simPitchDeg: Float = 0f,
    val simRollDeg: Float = 0f,
    val simYawDeg: Float = 0f
)

object TrickCatalog {
    val all: List<SkateTrick> = listOf(
        SkateTrick(
            id = "ollie",
            name = "Ollie",
            descriptionEs = "Salto limpio hacia arriba sin rotación completa y caída clavada.",
            basePoints = 80,
            difficulty = TrickDifficulty.BASIC,
            axisTag = TrickAxisTag.VERTICAL,
            hintDegrees = "Salto",
            simPitchDeg = 35f,
            simRollDeg = 0f,
            simYawDeg = 0f
        ),
        SkateTrick(
            id = "pop_shuvit",
            name = "Pop Shuvit",
            descriptionEs = "Medio giro plano de 180° en el aire manteniendo la pantalla arriba.",
            basePoints = 130,
            difficulty = TrickDifficulty.BASIC,
            axisTag = TrickAxisTag.PLANO,
            hintDegrees = "180° Plano",
            simYawDeg = 180f
        ),
        SkateTrick(
            id = "kickflip",
            name = "Kickflip",
            descriptionEs = "Giro lateral completo de 360° hacia la izquierda como un clásico.",
            basePoints = 200,
            difficulty = TrickDifficulty.BASIC,
            axisTag = TrickAxisTag.LATERAL,
            hintDegrees = "360° Izq",
            simRollDeg = -360f
        ),
        SkateTrick(
            id = "heelflip",
            name = "Heelflip",
            descriptionEs = "Giro lateral completo de 360° hacia la derecha con estilo de talón.",
            basePoints = 220,
            difficulty = TrickDifficulty.BASIC,
            axisTag = TrickAxisTag.LATERAL,
            hintDegrees = "360° Der",
            simRollDeg = 360f
        ),
        SkateTrick(
            id = "shuvit_360",
            name = "360 Shuvit",
            descriptionEs = "Vuelta plana entera de 360° sobre su propio centro sin volcarse.",
            basePoints = 240,
            difficulty = TrickDifficulty.BASIC,
            axisTag = TrickAxisTag.PLANO,
            hintDegrees = "360° Plano",
            simYawDeg = 360f
        ),
        SkateTrick(
            id = "frontflip_360",
            name = "Frontflip 360",
            descriptionEs = "Giro vertical completo de 360° hacia delante. ¡El rey de la pista!",
            basePoints = 260,
            difficulty = TrickDifficulty.INTER,
            axisTag = TrickAxisTag.VERTICAL,
            hintDegrees = "360° Del",
            simPitchDeg = 360f
        ),
        SkateTrick(
            id = "backflip_360",
            name = "Backflip 360",
            descriptionEs = "Mortal vertical completo de 360° hacia atrás clavado boca arriba.",
            basePoints = 290,
            difficulty = TrickDifficulty.INTER,
            axisTag = TrickAxisTag.VERTICAL,
            hintDegrees = "360° Atrás",
            simPitchDeg = -360f
        ),
        SkateTrick(
            id = "varial_kickflip",
            name = "Varial Kickflip",
            descriptionEs = "Combo fluido de medio giro plano (180°) más un kickflip completo.",
            basePoints = 420,
            difficulty = TrickDifficulty.INTER,
            axisTag = TrickAxisTag.COMBO,
            hintDegrees = "180°P + 360°L",
            simYawDeg = 180f,
            simRollDeg = -360f
        ),
        SkateTrick(
            id = "double_kickflip",
            name = "Double Kickflip",
            descriptionEs = "Doble giro lateral rápido de 720° antes de atrapar la tabla.",
            basePoints = 560,
            difficulty = TrickDifficulty.HARD,
            axisTag = TrickAxisTag.LATERAL,
            hintDegrees = "720° Lat",
            simRollDeg = -720f
        ),
        SkateTrick(
            id = "double_frontflip",
            name = "Double Frontflip",
            descriptionEs = "Dos vueltas verticales seguidas de 720° hacia delante.",
            basePoints = 620,
            difficulty = TrickDifficulty.HARD,
            axisTag = TrickAxisTag.VERTICAL,
            hintDegrees = "720° Del",
            simPitchDeg = 720f
        ),
        SkateTrick(
            id = "double_backflip",
            name = "Double Backflip",
            descriptionEs = "Doble mortal vertical hacia atrás de 720° con aterrizaje épico.",
            basePoints = 680,
            difficulty = TrickDifficulty.HARD,
            axisTag = TrickAxisTag.VERTICAL,
            hintDegrees = "720° Atrás",
            simPitchDeg = -720f
        ),
        SkateTrick(
            id = "tre_flip",
            name = "360 Flip (Tre Flip)",
            descriptionEs = "La joya del skate callejero: 360° plano más 360° kickflip a la vez.",
            basePoints = 720,
            difficulty = TrickDifficulty.HARD,
            axisTag = TrickAxisTag.COMBO,
            hintDegrees = "360°P + 360°L",
            simYawDeg = 360f,
            simRollDeg = -360f
        ),
        SkateTrick(
            id = "hardflip",
            name = "Hardflip",
            descriptionEs = "Giro vertical de 360° combinado con rotación diagonal intensa.",
            basePoints = 780,
            difficulty = TrickDifficulty.HARD,
            axisTag = TrickAxisTag.COMBO,
            hintDegrees = "360°V + 180°L",
            simPitchDeg = 360f,
            simRollDeg = 200f
        ),
        SkateTrick(
            id = "impossible",
            name = "Impossible",
            descriptionEs = "Giro vertical envolvente de 540° limpio sin perder el eje.",
            basePoints = 820,
            difficulty = TrickDifficulty.LEGEND,
            axisTag = TrickAxisTag.VERTICAL,
            hintDegrees = "540° Vert",
            simPitchDeg = -540f
        ),
        SkateTrick(
            id = "laser_flip",
            name = "Laser Flip",
            descriptionEs = "360° plano junto con un Heelflip completo de máxima precisión.",
            basePoints = 880,
            difficulty = TrickDifficulty.LEGEND,
            axisTag = TrickAxisTag.COMBO,
            hintDegrees = "360°P + 360°D",
            simYawDeg = -360f,
            simRollDeg = 360f
        ),
        SkateTrick(
            id = "cosmic_900",
            name = "Giro Cósmico 900",
            descriptionEs = "Locura multi-eje de más de 900° totales. ¡Nivel leyenda absoluta!",
            basePoints = 1250,
            difficulty = TrickDifficulty.LEGEND,
            axisTag = TrickAxisTag.COMBO,
            hintDegrees = "900°+ Total",
            simPitchDeg = 360f,
            simRollDeg = 360f,
            simYawDeg = 360f
        )
    )

    private val byId = all.associateBy { it.id }

    fun findById(id: String): SkateTrick? = byId[id]

    /**
     * Classifies integrated gyro angles (degrees) into an authentic skateboard trick.
     * pitchDeg (+ frontflip, - backflip), rollDeg (- kickflip, + heelflip), yawDeg (flat shuvit).
     */
    fun classifyTrick(
        pitchDeg: Float,
        rollDeg: Float,
        yawDeg: Float,
        peakAccelDeltaG: Float,
        sensitivity: SensitivityLevel
    ): SkateTrick? {
        val factor = sensitivity.minAngleFactor
        val ap = abs(pitchDeg)
        val ar = abs(rollDeg)
        val ay = abs(yawDeg)
        val total = ap + ar + ay

        // Extreme multi-axis spin
        if (total >= 860f * factor) {
            return findById("cosmic_900")
        }

        // Double vertical flips
        if (ap >= 620f * factor && ap >= ar * 1.15f && ap >= ay * 1.15f) {
            return if (pitchDeg >= 0f) findById("double_frontflip") else findById("double_backflip")
        }

        // Double lateral kickflip
        if (ar >= 620f * factor && ar >= ap * 1.15f && ar >= ay * 1.15f) {
            return findById("double_kickflip")
        }

        // 360 Flip / Laser Flip (360 yaw + 360 roll)
        if (ay >= 245f * factor && ar >= 245f * factor) {
            return if (rollDeg >= 0f) findById("laser_flip") else findById("tre_flip")
        }

        // Hardflip (vertical + diagonal lateral)
        if (ap >= 245f * factor && (ar >= 135f * factor || ay >= 135f * factor)) {
            return findById("hardflip")
        }

        // Varial Kickflip (180+ yaw + 240+ roll)
        if (ay >= 135f * factor && ar >= 240f * factor) {
            return findById("varial_kickflip")
        }

        // Impossible (clean 540 vertical)
        if (ap >= 460f * factor && ap < 620f * factor) {
            return findById("impossible")
        }

        // Single 360 vertical flip (front/back)
        if (ap >= 245f * factor && ap >= ar && ap >= ay) {
            return if (pitchDeg >= 0f) findById("frontflip_360") else findById("backflip_360")
        }

        // Single 360 lateral flip (kickflip / heelflip)
        if (ar >= 245f * factor && ar >= ap && ar >= ay) {
            return if (rollDeg < 0f) findById("kickflip") else findById("heelflip")
        }

        // Flat shuvits
        if (ay >= 250f * factor && ay >= ap && ay >= ar) {
            return findById("shuvit_360")
        }
        if (ay >= 125f * factor && ay >= ap && ay >= ar) {
            return findById("pop_shuvit")
        }

        // Clean Ollie (decent pop impulse or modest tilt burst)
        if (peakAccelDeltaG >= 0.65f || total >= 65f * factor) {
            return findById("ollie")
        }

        return null
    }
}

data class LandedTrickEvent(
    val id: Long,
    val trick: SkateTrick,
    val totalPoints: Int,
    val basePoints: Int,
    val streakMultiplier: Int,
    val isPerfect: Boolean,
    val isVarietyBonus: Boolean,
    val isNewTrick: Boolean,
    val isNewRecord: Boolean,
    val pitchDeg: Int,
    val rollDeg: Int,
    val yawDeg: Int
)

data class RunSummary(
    val score: Int,
    val tricksLanded: Int,
    val bestStreak: Int,
    val timestampMs: Long
)

enum class GamePhase {
    READY,
    SPINNING,
    BAILED
}

data class PlayerStats(
    val highScore: Int = 0,
    val bestStreak: Int = 0,
    val totalTricks: Int = 0,
    val totalBails: Int = 0,
    val trickCounts: Map<String, Int> = emptyMap(),
    val recentRuns: List<RunSummary> = emptyList(),
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val sensitivity: SensitivityLevel = SensitivityLevel.MEDIUM,
    val safetyTipDismissed: Boolean = false
) {
    val unlockedCount: Int
        get() = trickCounts.count { it.value > 0 }

    val favoriteTrick: Pair<SkateTrick, Int>?
        get() = trickCounts.entries
            .filter { it.value > 0 }
            .maxByOrNull { it.value }
            ?.let { entry ->
                TrickCatalog.findById(entry.key)?.let { it to entry.value }
            }
}
