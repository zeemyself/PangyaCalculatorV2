package com.zeemyself.pangyacalculatorv2.logic

import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sin

class CCTo(
    distanceStr: String,
    heightStr: String,
    windStr: String,
    angleStr: String,
    terrainStr: String,
    slopeStr: String
) {
    // Constants
    private val oneW100force = 301.5
    private val oneW100hwi = 1.08
    private val oneW90force = 268.0
    private val oneW90hwi = 0.772
    private val oneW80force = 235.75
    private val oneW80hwi = 0.545
    private val Hfront = 0.675
    private val Hback = 0.615
    private val Variancefront = 1.0112
    private val Varianceback = 1.011
    private val ToCalibate = doubleArrayOf(
        236.8, 237.6, 238.4, 239.3, 240.1, 240.9, 241.7, 242.6, 243.4, 244.2, 
        245.0, 245.8, 246.7, 247.5, 248.3, 249.1, 250.0, 250.8, 251.6, 252.4, 
        253.2, 254.1, 254.9, 255.7, 256.5, 257.4, 258.2, 259.0, 259.8, 260.6, 
        261.5, 262.3, 263.1, 263.9, 264.8, 265.6, 266.4, 267.2, 268.0, 268.9, 
        269.7, 270.5, 271.3, 272.2, 273.0, 273.8, 274.6, 275.4, 276.3, 277.1, 
        277.9, 278.7, 279.6, 280.4, 281.2, 282.0, 282.8, 283.7, 284.5, 285.3, 
        286.1, 287.0, 287.8, 288.6, 289.4, 290.2, 291.1, 291.9, 292.7, 293.5, 
        294.4, 295.2, 296.0
    )

    // Inputs
    private val distance: Double = distanceStr.toDoubleOrNull() ?: 0.0
    private val height: Double = heightStr.toDoubleOrNull() ?: 0.0
    private val wind: Int = windStr.toIntOrNull() ?: 0
    private val angle: Int = angleStr.toIntOrNull() ?: 0
    private val terrain: Int = terrainStr.toIntOrNull() ?: 100
    private val QBall: Double = slopeStr.toDoubleOrNull() ?: 0.0

    // Calculated values
    private val realDistance: Double
    private val pureHWI: Double
    private val HPlus: Double
    private val HMinus: Double
    private val actualDistance: Double
    private val calcDistance: Double
    private val InfFront: Double
    private val InfBack: Double
    private val InfHplus: Double
    private val InfHminus: Double
    private val QRBall: Double
    private val windForce: Double
    private val windPlusInfH: Double
    private val windMinusInfH: Double
    private val windPercentPlus: Double
    private val windPercentMinus: Double
    private val HWICosWind: Double
    private val InfActual: Double
    private val HWIWindPlus: Double
    private val HWIWindMinus: Double
    private val devFront: Double
    private val devBack: Double
    private val forceVPlus: Double
    private val forceVMinus: Double
    private val forceFrontPer: Double
    private val forceBackPer: Double
    private val calibateFront: Double
    private val calibateBack: Double
    private val calibateDisFront: Double
    private val calibateDisBack: Double

    init {
        realDistance = calcRealDistance()
        pureHWI = calcPureHWI()
        HPlus = calcHPlus()
        HMinus = calcHMinus()
        actualDistance = calcActualDistance()
        calcDistance = calcDistance()
        InfFront = calcInfFront()
        InfBack = calcInfBack()
        InfHplus = calcInfHPlus()
        InfHminus = calcInfHMinus()
        QRBall = calcQRBall()
        windForce = calcWindForce()
        windPlusInfH = calcWindPlusInfH()
        windMinusInfH = calcWindMinusInfH()
        windPercentPlus = calcWindPercentPlus()
        windPercentMinus = calcWindPercentMinus()
        HWICosWind = calcHWICosWind()
        InfActual = calcInfActual()
        HWIWindPlus = calcHWIWindPlus()
        HWIWindMinus = calcHWIWindMinus()
        devBack = calcDevBack()
        devFront = calcDevFront()
        forceVMinus = calcForceVMinus()
        forceVPlus = calcForceVPlus()
        forceFrontPer = calcForceFrontPer()
        forceBackPer = calcForceBackPer()
        calibateFront = calcCalibate(calcFront())
        calibateBack = calcCalibate(calcBack())
        calibateDisFront = calcDisFront()
        calibateDisBack = calcDisBack()
    }

    private fun calcPureHWI(): Double {
        val firsttemp = ((oneW100hwi * (realDistance - oneW90force)) * (realDistance - oneW80force)) / ((oneW100force - oneW90force) * (oneW100force - oneW80force))
        val secondtemp = ((oneW90hwi * (realDistance - oneW100force)) * (realDistance - oneW80force)) / ((oneW90force - oneW100force) * (oneW90force - oneW80force))
        val thirdtemp = ((oneW80hwi * (realDistance - oneW100force)) * (realDistance - oneW90force)) / ((oneW80force - oneW100force) * (oneW80force - oneW90force))
        return firsttemp + secondtemp + thirdtemp
    }

    private fun calcRealDistance(): Double {
        return when (terrain) {
            100 -> distance
            98 -> distance + 2
            97 -> distance + 2.35
            95 -> distance + 4
            85 -> distance + 12.75
            else -> distance
        }
    }

    private fun calcHPlus(): Double {
        return Hfront * (Variancefront.pow(oneW100force - realDistance))
    }

    private fun calcHMinus(): Double {
        return Hback * (Varianceback.pow(oneW100force - realDistance))
    }

    private fun calcInfHPlus(): Double {
        return (100 + (actualDistance / -InfFront)) / 100
    }

    private fun calcInfHMinus(): Double {
        return (100 + (actualDistance / -InfBack)) / 100
    }

    fun getHWI(): Double {
        return pureHWI
    }

    private fun calcInfFront(): Double {
        return ((((2.8 * (calcDistance - oneW90force)) * (calcDistance - oneW80force)) / ((oneW100force - oneW90force) * (oneW100force - oneW80force))) + (((3 * (calcDistance - oneW100force)) * (calcDistance - oneW80force)) / ((oneW90force - oneW100force) * (oneW90force - oneW80force)))) + (((3 * (calcDistance - oneW100force)) * (calcDistance - oneW90force)) / ((oneW80force - oneW100force) * (oneW80force - oneW90force)))
    }

    private fun calcInfBack(): Double {
        return ((((4 * (calcDistance - oneW90force)) * (calcDistance - oneW80force)) / ((oneW100force - oneW90force) * (oneW100force - oneW80force))) + (((4 * (calcDistance - oneW100force)) * (calcDistance - oneW80force)) / ((oneW90force - oneW100force) * (oneW90force - oneW80force)))) + (((3 * (calcDistance - oneW100force)) * (calcDistance - oneW90force)) / ((oneW80force - oneW100force) * (oneW80force - oneW90force)))
    }

    private fun calcQRBall(): Double {
        return pureHWI / 4 * QBall
    }

    private fun calcActualDistance(): Double {
        return if (height < 0)
            height * HMinus
        else if (distance == 0.0)
            height
        else
            height * HPlus
    }

    private fun calcDistance(): Double {
        return realDistance + actualDistance
    }

    private fun calcWindForce(): Double {
        return pureHWI * wind * cos(Math.toRadians(angle.toDouble()))
    }

    private fun calcWindPlusInfH(): Double {
        return cos(Math.toRadians(angle.toDouble())) * wind * pureHWI * 0.95 * (1 - (actualDistance * 0.016))
    }

    private fun calcWindMinusInfH(): Double {
        return cos(Math.toRadians(angle.toDouble())) * wind * pureHWI * 1.25 * (1 - (actualDistance * 0.016))
    }

    private fun calcWindPercentPlus(): Double {
        // Actually it might not be 1 excel error?
        return 1.0
    }

    private fun calcWindPercentMinus(): Double {
        return (100 + (windMinusInfH * 4) / -6.25) / 100.00
    }

    private fun calcHWICosWind(): Double {
        return pureHWI * sin(Math.toRadians(angle.toDouble())) * wind
    }

    private fun calcInfActual(): Double {
        return if (actualDistance > 0)
            HWICosWind * InfHplus
        else
            HWICosWind * InfHminus
    }

    private fun calcHWIWindPlus(): Double {
        return InfActual * windPercentPlus
    }

    private fun calcHWIWindMinus(): Double {
        return InfActual / windPercentMinus
    }

    private fun calcDevFront(): Double {
        return QRBall + HWIWindPlus
    }

    private fun calcDevBack(): Double {
        return QRBall + HWIWindMinus
    }

    private fun calcForceVPlus(): Double {
        return realDistance + actualDistance - windPlusInfH
    }

    private fun calcForceVMinus(): Double {
        return realDistance + actualDistance + windMinusInfH
    }

    private fun calcForceFrontPer(): Double {
        return 100 * (forceVPlus - oneW90force) * (forceVPlus - oneW80force) / ((oneW100force - oneW90force) * (oneW100force - oneW80force)) + 90 * (forceVPlus - oneW100force) * (forceVPlus - oneW80force) / ((oneW90force - oneW100force) * (oneW90force - oneW80force)) + 80 * (forceVPlus - oneW100force) * (forceVPlus - oneW90force) / ((oneW80force - oneW100force) * (oneW80force - oneW90force))
    }

    private fun calcForceBackPer(): Double {
        return 100 * (forceVMinus - oneW90force) * (forceVMinus - oneW80force) / ((oneW100force - oneW90force) * (oneW100force - oneW80force)) + 90 * (forceVMinus - oneW100force) * (forceVMinus - oneW80force) / ((oneW90force - oneW100force) * (oneW90force - oneW80force)) + 80 * (forceVMinus - oneW100force) * (forceVMinus - oneW90force) / ((oneW80force - oneW100force) * (oneW80force - oneW90force))
    }

    private fun calcFront(): Int {
        return ceil(((forceFrontPer - 80) / (20.0 / 72.0)) + 2).toInt()
    }

    private fun calcBack(): Int {
        return ceil(((forceBackPer - 80) / (20.0 / 72.0)) + 2).toInt()
    }

    private fun calcCalibate(num: Int): Double {
        return try {
            ToCalibate[num - 1]
        } catch (e: Exception) {
            0.0
        }
    }

    private fun calcDisFront(): Double {
        return devFront / 0.2165
    }

    private fun calcDisBack(): Double {
        return devBack / 0.2165
    }

    fun getForceFront(): Double {
        return calibateFront
    }

    fun getForceBack(): Double {
        return calibateBack
    }

    fun getResultFront(): Double {
        var temp = round(calibateDisFront * 100)
        temp /= 100
        return temp
    }

    fun getResultBack(): Double {
        var temp = round(calibateDisBack * 100)
        temp /= 100
        return temp
    }

    fun getPercentFront(): Double {
        var temp = round(forceFrontPer * 100)
        temp /= 100
        return temp
    }

    fun getPercentBack(): Double {
        var temp = round(forceBackPer * 100)
        temp /= 100
        return temp
    }
}
