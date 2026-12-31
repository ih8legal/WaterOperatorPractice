package io.github.ih8legal.waterprep.study

import java.util.Locale
import kotlin.math.abs
import kotlin.math.pow
import kotlin.random.Random

/** One problem with its numbers filled in. [mistakes] are the answers that common slips lead to, with what went wrong. */
data class Problem(
    val text: String,
    val formula: String,
    val steps: List<String>,
    val answer: Double,
    val unit: String,
    val mistakes: List<Pair<Double, String>>,
) {
    /** Rounding along the way is fine; a wrong formula isn't. */
    fun accepts(value: Double) = abs(value - answer) <= abs(answer) * TOLERANCE + 0.005

    /** The slip that leads to [value], if it is a known one. */
    fun slip(value: Double): String? = mistakes.firstOrNull { abs(value - it.first) <= abs(it.first) * TOLERANCE }?.second

    fun asChoices(): List<Choice> {
        val out = mutableListOf(Choice(show(answer) + " " + unit, steps.last(), right = true))
        val spare = listOf(answer * 2, answer / 2, answer * 1.5, answer * 10).map { it to "This doesn't follow from the formula: $formula" }
        for ((value, why) in mistakes + spare) {
            val text = show(value) + " " + unit
            if (out.size < 4 && !accepts(value) && out.none { it.text == text }) out += Choice(text, why)
        }
        return out
    }

    companion object {
        private const val TOLERANCE = 0.03

        fun show(value: Double): String =
            when {
                abs(value) >= 100 -> String.format(Locale.US, "%,.0f", value)
                abs(value) >= 10 -> String.format(Locale.US, "%.1f", value)
                else -> String.format(Locale.US, "%.2f", value)
            }

        /** Takes "1,250", "1250 gal" and "12.5". */
        fun read(typed: String): Double? = Regex("-?\\d*\\.?\\d+").find(typed.replace(",", ""))?.value?.toDoubleOrNull()
    }
}

/** A kind of problem. Each time it comes up, it has new numbers. */
class MathItem(
    override val id: String,
    override val area: Area,
    val title: String,
    /** Whether the exam's formula sheet has the formula. */
    val onSheet: Boolean = true,
    private val make: (Random) -> Problem,
) : Item {
    override val topic = "Math"

    fun problem(random: Random = Random.Default) = make(random)
}

object MathProblems {
    private fun s(value: Double) = Problem.show(value)

    private fun s(value: Int) = String.format(Locale.US, "%,d", value)

    private fun Random.step(from: Int, to: Int, by: Int) = from + by * nextInt((to - from) / by + 1)

    val all: List<MathItem> =
        listOf(
            MathItem("m-tank", Area.Components, "Round tank volume") { r ->
                val d = r.step(20, 80, 5)
                val h = r.step(10, 40, 2)
                val cubic = 0.785 * d * d * h
                Problem(
                    "A round tank is $d ft across and holds water $h ft deep. How many gallons is that?",
                    "Volume = 0.785 × D² × H, then × 7.48 gal/ft³",
                    listOf("0.785 × $d × $d × $h = ${s(cubic)} ft³", "${s(cubic)} × 7.48 = ${s(cubic * 7.48)} gal"),
                    cubic * 7.48,
                    "gal",
                    listOf(
                        cubic to "This is cubic feet. Multiply by 7.48 for gallons.",
                        d * d * h * 7.48 to "This leaves out 0.785, so it is a square tank.",
                        cubic * 7.48 * 4 to "This uses the diameter as if it were the radius.",
                        cubic * 8.34 to "This uses 8.34, which is pounds per gallon.",
                    ),
                )
            },
            MathItem("m-box", Area.Components, "Rectangular tank volume") { r ->
                val l = r.step(20, 90, 5)
                val b = r.step(10, 40, 5)
                val h = r.step(6, 18, 1)
                val cubic = l.toDouble() * b * h
                Problem(
                    "A rectangular tank is $l ft long and $b ft wide, with water $h ft deep. How many gallons does it hold?",
                    "Volume = L × W × H, then × 7.48 gal/ft³",
                    listOf("$l × $b × $h = ${s(cubic)} ft³", "${s(cubic)} × 7.48 = ${s(cubic * 7.48)} gal"),
                    cubic * 7.48,
                    "gal",
                    listOf(
                        cubic to "This is cubic feet. Multiply by 7.48 for gallons.",
                        cubic * 0.785 * 7.48 to "0.785 is only for round shapes.",
                        cubic * 8.34 to "This uses 8.34, which is pounds per gallon.",
                    ),
                )
            },
            MathItem("m-pipe", Area.Components, "Pipe volume") { r ->
                val d = listOf(4, 6, 8, 10, 12, 16).random(r)
                val l = r.step(300, 3000, 100)
                val ft = d / 12.0
                val cubic = 0.785 * ft * ft * l
                Problem(
                    "How many gallons does it take to fill ${s(l)} ft of $d-inch pipe?",
                    "Volume = 0.785 × D² × L with D in feet, then × 7.48",
                    listOf("$d in ÷ 12 = ${s(ft)} ft", "0.785 × ${s(ft)}² × ${s(l)} = ${s(cubic)} ft³", "${s(cubic)} × 7.48 = ${s(cubic * 7.48)} gal"),
                    cubic * 7.48,
                    "gal",
                    listOf(
                        cubic to "This is cubic feet. Multiply by 7.48 for gallons.",
                        cubic * 7.48 * 144 to "The diameter was left in inches.",
                        ft * ft * l * 7.48 to "This leaves out 0.785.",
                    ),
                )
            },
            MathItem("m-psi", Area.Components, "Feet of head to psi") { r ->
                val h = r.step(40, 260, 5)
                Problem(
                    "The water surface in a tank is $h ft above a closed hydrant. What is the static pressure at the hydrant?",
                    "psi = feet ÷ 2.31",
                    listOf("$h ÷ 2.31 = ${s(h / 2.31)} psi"),
                    h / 2.31,
                    "psi",
                    listOf(
                        h * 2.31 to "This multiplies by 2.31. That turns psi into feet.",
                        h.toDouble() to "This is feet of head, not psi.",
                        h / 7.48 to "7.48 is gallons per cubic foot.",
                    ),
                )
            },
            MathItem("m-head", Area.Components, "Psi to feet of head") { r ->
                val p = r.step(25, 110, 1)
                Problem(
                    "A gauge at the bottom of a standpipe reads $p psi. How deep is the water above the gauge?",
                    "feet = psi × 2.31",
                    listOf("$p × 2.31 = ${s(p * 2.31)} ft"),
                    p * 2.31,
                    "ft",
                    listOf(
                        p / 2.31 to "This divides by 2.31. That turns feet into psi.",
                        p * 8.34 to "8.34 is pounds per gallon.",
                        p * 7.48 to "7.48 is gallons per cubic foot.",
                    ),
                )
            },
            MathItem("m-flow", Area.Components, "Flow from velocity") { r ->
                val d = listOf(6, 8, 10, 12).random(r)
                val v = r.step(10, 60, 5) / 10.0
                val ft = d / 12.0
                val cfs = 0.785 * ft * ft * v
                Problem(
                    "Water moves at $v ft/s in a full $d-inch main. What is the flow in gpm?",
                    "Q = A × V, then × 7.48 gal/ft³ × 60 s/min",
                    listOf("$d in ÷ 12 = ${s(ft)} ft", "0.785 × ${s(ft)}² × $v = ${s(cfs)} ft³/s", "${s(cfs)} × 7.48 × 60 = ${s(cfs * 448.8)} gpm"),
                    cfs * 448.8,
                    "gpm",
                    listOf(
                        cfs * 7.48 to "This is gallons per second. Multiply by 60.",
                        cfs * 60 to "This is cubic feet per minute. Multiply by 7.48.",
                        ft * ft * v * 448.8 to "This leaves out 0.785.",
                    ),
                )
            },
            MathItem("m-velocity", Area.Components, "Velocity from flow") { r ->
                val d = listOf(6, 8, 10, 12).random(r)
                val q = r.step(200, 1500, 50)
                val ft = d / 12.0
                val area = 0.785 * ft * ft
                val cfs = q / 448.8
                Problem(
                    "A full $d-inch main carries ${s(q)} gpm. How fast is the water moving?",
                    "V = Q ÷ A, with Q in ft³/s (gpm ÷ 448.8)",
                    listOf("${s(q)} ÷ 448.8 = ${s(cfs)} ft³/s", "0.785 × ${s(ft)}² = ${s(area)} ft²", "${s(cfs)} ÷ ${s(area)} = ${s(cfs / area)} ft/s"),
                    cfs / area,
                    "ft/s",
                    listOf(
                        cfs * area to "This multiplies by the area. Divide instead.",
                        cfs / (ft * ft) to "This leaves out 0.785.",
                        cfs / area * 7.48 to "Gallons were not turned into cubic feet.",
                    ),
                )
            },
            MathItem("m-detention", Area.Components, "Detention time") { r ->
                val v = r.step(50, 900, 25) * 1000
                val q = r.step(100, 900, 50)
                val hours = v / q.toDouble() / 60
                Problem(
                    "A ${s(v)}-gallon tank has ${s(q)} gpm flowing through it. What is the detention time in hours?",
                    "Time = volume ÷ flow",
                    listOf("${s(v)} ÷ ${s(q)} = ${s(hours * 60)} min", "${s(hours * 60)} ÷ 60 = ${s(hours)} hr"),
                    hours,
                    "hr",
                    listOf(
                        hours * 60 to "This is minutes. Divide by 60.",
                        hours / 24 to "This is days.",
                        hours * 7.48 to "The volume is already in gallons, so leave out 7.48.",
                    ),
                )
            },
            MathItem("m-percapita", Area.Components, "Use per person") { r ->
                val people = r.step(150, 480, 10)
                val each = r.step(65, 160, 1)
                val total = (people * each + 50) / 100 * 100
                val answer = total / people.toDouble()
                Problem(
                    "A town of ${s(people)} people uses ${s(total)} gallons in a day. What is the per capita use?",
                    "gpcd = gallons per day ÷ people",
                    listOf("${s(total)} ÷ ${s(people)} = ${s(answer)} gal per person per day"),
                    answer,
                    "gpcd",
                    listOf(
                        total / 1440.0 to "This is the average flow in gpm.",
                        people * 100.0 / total * 100 to "This divides the wrong way round.",
                        answer * 7.48 to "The use is already in gallons, so leave out 7.48.",
                    ),
                )
            },
            MathItem("m-drawdown", Area.Components, "Drawdown", onSheet = false) { r ->
                val static = r.step(30, 140, 1)
                val down = r.step(12, 75, 1)
                Problem(
                    "A well's static level is $static ft down. While pumping, the level is ${static + down} ft down. What is the drawdown?",
                    "Drawdown = pumping level − static level",
                    listOf("${static + down} − $static = $down ft"),
                    down.toDouble(),
                    "ft",
                    listOf(
                        (2.0 * static + down) to "This adds the levels. Subtract them.",
                        static.toDouble() to "This is the static level.",
                        (static + down).toDouble() to "This is the pumping level.",
                    ),
                )
            },
            MathItem("m-capacity", Area.Components, "Specific capacity", onSheet = false) { r ->
                val q = r.step(100, 900, 10)
                val static = r.step(30, 120, 1)
                val down = r.step(10, 60, 1)
                Problem(
                    "A well pumps $q gpm. Its level drops from $static ft to ${static + down} ft while pumping. What is its specific capacity?",
                    "Specific capacity = gpm ÷ feet of drawdown",
                    listOf("${static + down} − $static = $down ft of drawdown", "$q ÷ $down = ${s(q / down.toDouble())} gpm/ft"),
                    q / down.toDouble(),
                    "gpm/ft",
                    listOf(
                        q / (static + down).toDouble() to "This divides by the pumping level, not the drawdown.",
                        q / static.toDouble() to "This divides by the static level, not the drawdown.",
                        down / q.toDouble() * 100 to "This divides the wrong way round.",
                    ),
                )
            },
            MathItem("m-mgd", Area.Components, "MGD to gpm") { r ->
                val q = r.step(15, 400, 5) / 100.0
                Problem(
                    "A pump station moves $q MGD. What is that in gpm?",
                    "gpm = MGD × 1,000,000 ÷ 1,440 min/day",
                    listOf("$q × 1,000,000 = ${s(q * 1e6)} gal/day", "${s(q * 1e6)} ÷ 1,440 = ${s(q * 1e6 / 1440)} gpm"),
                    q * 1e6 / 1440,
                    "gpm",
                    listOf(
                        q * 1e6 / 24 to "This is gallons per hour. Divide by 60 again.",
                        q * 1.55 * 100 to "1.55 turns MGD into cubic feet per second.",
                        q * 1e6 / 1440 / 60 to "This is gallons per second.",
                    ),
                )
            },
            MathItem("m-pounds", Area.Equipment, "Chlorine for a new main") { r ->
                val gallons = r.step(5, 90, 1) * 1000
                val dose = listOf(25, 50, 100).random(r)
                val lb = gallons / 1e6 * dose * 8.34
                Problem(
                    "A new main holds ${s(gallons)} gallons. How many pounds of chlorine give a dose of $dose mg/L?",
                    "Pounds = million gallons × mg/L × 8.34",
                    listOf("${s(gallons)} ÷ 1,000,000 = ${gallons / 1e6} MG", "${gallons / 1e6} × $dose × 8.34 = ${s(lb)} lb"),
                    lb,
                    "lb",
                    listOf(
                        gallons / 1e6 * dose to "This leaves out 8.34 lb/gal.",
                        gallons / 1e6 * dose * 7.48 to "This uses 7.48 in place of 8.34.",
                        lb * 10 to "The gallons weren't divided by a full million.",
                    ),
                )
            },
            MathItem("m-hypo", Area.Equipment, "Pounds of 65% hypochlorite") { r ->
                val gallons = r.step(5, 90, 1) * 1000
                val dose = listOf(25, 50, 100).random(r)
                val lb = gallons / 1e6 * dose * 8.34
                Problem(
                    "How many pounds of 65% calcium hypochlorite will dose ${s(gallons)} gallons at $dose mg/L?",
                    "Pounds of product = MG × mg/L × 8.34 ÷ strength as a decimal",
                    listOf("${gallons / 1e6} × $dose × 8.34 = ${s(lb)} lb of pure chlorine", "${s(lb)} ÷ 0.65 = ${s(lb / 0.65)} lb"),
                    lb / 0.65,
                    "lb",
                    listOf(
                        lb to "This is pure chlorine. The product is only 65% chlorine, so you need more.",
                        lb * 0.65 to "This multiplies by 0.65. Weaker product means more pounds, so divide.",
                        lb / 0.35 to "This divides by the part that isn't chlorine.",
                    ),
                )
            },
            MathItem("m-water-hp", Area.Equipment, "Water horsepower") { r ->
                val q = r.step(100, 1200, 50)
                val h = r.step(60, 300, 10)
                val hp = q * h / 3960.0
                Problem(
                    "A pump delivers ${s(q)} gpm against $h ft of total head. What is the water horsepower?",
                    "Water hp = gpm × feet of head ÷ 3,960",
                    listOf("${s(q)} × $h ÷ 3,960 = ${s(hp)} hp"),
                    hp,
                    "hp",
                    listOf(
                        hp * 0.746 to "This is kilowatts.",
                        q * h / 2.31 / 3960 to "Head must be in feet, not psi.",
                        hp * 8.34 to "8.34 is already part of the 3,960.",
                    ),
                )
            },
            MathItem("m-brake-hp", Area.Equipment, "Brake horsepower") { r ->
                val q = r.step(100, 1200, 50)
                val h = r.step(60, 300, 10)
                val e = r.step(60, 85, 5)
                val hp = q * h / 3960.0
                Problem(
                    "A pump delivers ${s(q)} gpm against $h ft of total head and is $e% efficient. What brake horsepower does it need?",
                    "Brake hp = gpm × feet of head ÷ (3,960 × pump efficiency)",
                    listOf("${s(q)} × $h ÷ 3,960 = ${s(hp)} water hp", "${s(hp)} ÷ ${e / 100.0} = ${s(hp / e * 100)} hp"),
                    hp / e * 100,
                    "hp",
                    listOf(
                        hp to "This is water horsepower. Losses in the pump need more.",
                        hp * e / 100 to "This multiplies by the efficiency. Divide instead.",
                        hp / e * 100 * 0.746 to "This is kilowatts.",
                    ),
                )
            },
            MathItem("m-trench", Area.Equipment, "Trench volume", onSheet = false) { r ->
                val l = r.step(50, 600, 10)
                val b = r.step(2, 5, 1)
                val h = r.step(3, 8, 1)
                val cubic = l.toDouble() * b * h
                Problem(
                    "A trench is $l ft long, $b ft wide and $h ft deep. How many cubic yards of soil come out of it?",
                    "Cubic yards = L × W × D ÷ 27",
                    listOf("$l × $b × $h = ${s(cubic)} ft³", "${s(cubic)} ÷ 27 = ${s(cubic / 27)} yd³"),
                    cubic / 27,
                    "yd³",
                    listOf(
                        cubic / 9 to "9 is square feet in a square yard. Use 27.",
                        cubic / 3 to "3 is feet in a yard. Use 27.",
                        cubic to "This is cubic feet.",
                    ),
                )
            },
            MathItem("m-loss", Area.Safety, "Percent water loss", onSheet = false) { r ->
                val made = r.step(100, 900, 10) * 10_000
                val lossPercent = r.step(6, 28, 1)
                val billed = made / 100 * (100 - lossPercent)
                Problem(
                    "A system pumped ${s(made)} gallons in a month and billed ${s(billed)} gallons. What percent was lost?",
                    "Percent loss = (pumped − billed) ÷ pumped × 100",
                    listOf("${s(made)} − ${s(billed)} = ${s(made - billed)} gal", "${s(made - billed)} ÷ ${s(made)} × 100 = $lossPercent%"),
                    lossPercent.toDouble(),
                    "%",
                    listOf(
                        100.0 - lossPercent to "This is the part that was billed.",
                        lossPercent * 100.0 / (100 - lossPercent) to "This divides by the billed water. Divide by what was pumped.",
                        lossPercent / 10.0 to "The decimal is one place off.",
                    ),
                )
            },
            MathItem("m-dose", Area.Quality, "Chlorine dose", onSheet = false) { r ->
                val demand = r.step(4, 25, 1) / 10.0
                val residual = r.step(2, 15, 1) / 10.0
                val dose = demand + residual
                Problem(
                    "Water has a chlorine demand of $demand mg/L. You want a residual of $residual mg/L. What dose do you need?",
                    "Dose = demand + residual",
                    listOf("$demand + $residual = ${s(dose)} mg/L"),
                    dose,
                    "mg/L",
                    listOf(
                        abs(demand - residual) to "This subtracts. The dose has to cover both.",
                        demand * residual to "This multiplies. Add them.",
                        dose * 8.34 to "8.34 is for finding pounds, not mg/L.",
                    ),
                )
            },
            MathItem("m-square", Area.Components, "Changing pipe size", onSheet = false) { r ->
                val small = listOf(4, 6, 8).random(r)
                val big = listOf(12, 16, 24).random(r)
                val ratio = (big / small.toDouble()).pow(2)
                Problem(
                    "How many times the area of a $small-inch pipe does a $big-inch pipe have?",
                    "Areas compare as the diameters squared: (D₂ ÷ D₁)²",
                    listOf("$big ÷ $small = ${s(big / small.toDouble())}", "${s(big / small.toDouble())}² = ${s(ratio)} times"),
                    ratio,
                    "times",
                    listOf(
                        big / small.toDouble() to "This compares the diameters. Square it for area.",
                        (big - small).toDouble() to "This subtracts the diameters.",
                        ratio * 0.785 to "0.785 cancels out when you compare two circles.",
                    ),
                )
            },
            MathItem("m-scale", Area.Components, "Map scale", onSheet = false) { r ->
                val scale = listOf(40, 50, 100, 200).random(r)
                val inches = r.step(15, 85, 5) / 10.0
                Problem(
                    "A map's scale is 1 inch = $scale feet. Two valves are $inches inches apart on it. How far apart are they in the ground?",
                    "Real distance = inches on the map × feet per inch",
                    listOf("$inches × $scale = ${s(inches * scale)} ft"),
                    inches * scale,
                    "ft",
                    listOf(
                        scale / inches to "This divides. Multiply by the scale.",
                        scale + inches to "This adds the scale. Multiply by it.",
                        inches * scale / 12 to "The scale already gives feet, so don't divide by 12.",
                    ),
                )
            },
            MathItem("m-reading", Area.Equipment, "Meter reading", onSheet = false) { r ->
                val before = r.step(1200, 8800, 1)
                val used = r.step(35, 190, 1)
                Problem(
                    "A meter reads in hundreds of gallons. Last month it read ${s(before)} and this month ${s(before + used)}. How many gallons were used?",
                    "Use = (this reading − last reading) × the meter's unit",
                    listOf("${s(before + used)} − ${s(before)} = $used", "$used × 100 = ${s(used * 100)} gal"),
                    used * 100.0,
                    "gal",
                    listOf(
                        used.toDouble() to "Multiply by the meter's unit of 100 gallons.",
                        used * 10.0 to "This multiplies by 10. The unit is 100 gallons.",
                        used * 748.0 to "This would be for a meter that reads in hundreds of cubic feet.",
                    ),
                )
            },
        )
}
