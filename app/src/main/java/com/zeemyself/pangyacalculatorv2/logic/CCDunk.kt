package com.zeemyself.pangyacalculatorv2.logic

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.round
import kotlin.math.sin

class CCDunk(
    distanceStr: String,
    heightStr: String,
    windStr: String,
    angleStr: String,
    terrainStr: String,
    slopeStr: String
) {
    // Constants
    private val oneW100force = 249.4
    private val oneW100hwi = 1.051
    private val oneW90force = 215.85
    private val oneW90hwi = 0.703
    private val oneW80force = 183.9
    private val oneW80hwi = 0.486
    private val Hfront = 0.73
    private val Hback = 0.68
    private val Variancefront = 1.0134
    private val Varianceback = 1.0114
    private val ToCalibate = doubleArrayOf(
        196.0, 196.8, 197.6, 198.3, 199.1, 199.9, 200.7, 201.4, 202.2, 203.0,
        203.8, 204.6, 205.3, 206.1, 206.9, 207.7, 208.4, 209.2, 210.0, 210.8,
        211.6, 212.3, 213.1, 213.9, 214.7, 215.4, 216.2, 217.0, 217.8, 218.6,
        219.3, 220.1, 220.9, 221.7, 222.4, 223.2, 224.0, 224.8, 225.6, 226.3,
        227.1, 227.9, 228.7, 229.4, 230.2, 231.0, 231.8, 232.6, 233.3, 234.1,
        234.9, 235.7, 236.4, 237.2, 238.0, 238.8, 239.6, 240.3, 241.1, 241.9,
        242.7, 243.4, 244.2, 245.0, 245.8, 246.6, 247.3, 248.1, 248.9, 249.7,
        250.4, 251.2, 252.0, 252.8, 253.6, 254.3, 255.1, 255.9, 256.7, 257.4,
        258.2, 259.0, 259.8, 260.6, 261.3, 262.1, 262.9, 263.7, 264.4, 265.2,
        266.0, 266.8, 267.6, 268.3, 269.1, 269.9, 270.7, 271.4, 272.2, 273.0,
        273.8, 274.6, 275.3, 276.1, 276.9, 277.7, 278.4, 279.2, 280.0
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
    
    // Spin/Extra calcs
    private val NF1: Double
    private val NF2: Double
    private val NF3: Double
    private val NB1: Double
    private val NB2: Double
    private val NB3: Double
    private val SF1: Double
    private val SF2: Double
    private val SB1: Double
    private val SB2: Double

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
        
        NF1 = calcNF1()
        NF2 = calcNF2()
        NF3 = calcNF3()
        NB1 = calcNB1()
        NB2 = calcNB2()
        NB3 = calcNB3()
        
        SF2 = calcSF2()
        SF1 = calcSF1()
        SB2 = calcSB2()
        SB1 = calcSB1()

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
            98 -> distance + 1.5
            97 -> distance + 2.1
            95 -> distance + 3.7
            85 -> distance + 11.75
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
        return InfFront
    }

    private fun calcInfFront(): Double {
        return 3.6 * (calcDistance - oneW90force) * (calcDistance - oneW80force) / ((oneW100force - oneW90force) * (oneW100force - oneW80force)) + 4 * (calcDistance - oneW100force) * (calcDistance - oneW80force) / ((oneW90force - oneW100force) * (oneW90force - oneW80force)) + 3.6 * (calcDistance - oneW100force) * (calcDistance - oneW90force) / ((oneW80force - oneW100force) * (oneW80force - oneW90force))
    }

    private fun calcInfBack(): Double {
        return 2.8 * (calcDistance - oneW90force) * (calcDistance - oneW80force) / ((oneW100force - oneW90force) * (oneW100force - oneW80force)) + 2.3 * (calcDistance - oneW100force) * (calcDistance - oneW80force) / ((oneW90force - oneW100force) * (oneW90force - oneW80force)) + 1.8 * (calcDistance - oneW100force) * (calcDistance - oneW90force) / ((oneW80force - oneW100force) * (oneW80force - oneW90force))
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
        return cos(Math.toRadians(angle.toDouble())) * wind * pureHWI * 1 * (1 - (actualDistance * 0.016))
    }

    private fun calcWindMinusInfH(): Double {
        return cos(Math.toRadians(angle.toDouble())) * wind * pureHWI * 1.3 * (1 - (actualDistance * 0.016))
    }

    private fun calcWindPercentPlus(): Double {
        return (100 + (windPlusInfH * 2.75) / -4) / 100.00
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
        return if (NF3 == 0.0)
            floor(((forceFrontPer - 70) / (20.0 / 72.0)) + 1).toInt()
        else
            ceil(((forceFrontPer - 70) / (20.0 / 72.0)) + 1).toInt()
    }

    private fun calcBack(): Int {
        return if (NB3 == 0.0)
            floor(((forceBackPer - 70) / (20.0 / 72.0)) + 1).toInt()
        else
            ceil(((forceBackPer - 70) / (20.0 / 72.0)) + 1).toInt()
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
    
    // Spin Calcs
    private fun calcNF1(): Double {
        return forceFrontPer % (20.0 / 72.0)
    }

    private fun calcNF2(): Double {
        return NF1 / (20.0 / 72.0)
    }

    private fun calcNF3(): Double {
        return if (NF2 < 0.288)
            floor(NF2)
        else
            ceil(NF2)
    }

    private fun calcNB1(): Double {
        return forceBackPer % (20.0 / 72.0)
    }

    private fun calcNB2(): Double {
        return NB1 / (20.0 / 72.0)
    }

    private fun calcNB3(): Double {
        return if (NB2 < 0.288)
            floor(NB2)
        else
            ceil(NB2)
    }

    private fun calcSF1(): Double {
        return if (NF1 < 0.08)
            9.0
        else
            SF2
    }

    private fun calcSF2(): Double {
        return if (NF1 > ((20.0 / 72.0) - 0.08))
            9.0
        else
            8.0
    }

    private fun calcSB1(): Double {
        return if (NB1 < 0.08)
            9.0
        else
            SB2
    }

    private fun calcSB2(): Double {
        return if (NB1 > (20.0 / 72.0) - 0.08)
            9.0
        else
            8.0
    }

    fun getSpinFront(): Int {
        return SF1.toInt()
    }

    fun getSpinBack(): Int {
        return SB1.toInt()
    }
}
