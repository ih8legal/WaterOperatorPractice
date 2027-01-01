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
    /** The lowest distribution class that asks this, or null if none does. */
    private val level: Int? = 1,
    /** The area of the treatment exam that asks this, or null if that exam doesn't. */
    private val plant: Area? = null,
    private val plantLevel: Int = 1,
    private val make: (Random) -> Problem,
) : Item {
    override val topic = "Math"

    /** The part of this exam that the problem belongs to, or null if the exam doesn't ask it. */
    fun areaFor(cert: Cert): Area? =
        when (cert.kind) {
            Kind.Distribution, Kind.Small -> area.takeIf { level != null && level <= cert.level }
            Kind.Treatment -> plant.takeIf { plantLevel <= cert.level }
            Kind.Specialist, Kind.Tester -> null
        }

    fun problem(random: Random = Random.Default) = make(random)
}

object MathProblems {
    private fun s(value: Double) = Problem.show(value)

    private fun s(value: Int) = String.format(Locale.US, "%,d", value)

    private fun Random.step(from: Int, to: Int, by: Int) = from + by * nextInt((to - from) / by + 1)

    val all: List<MathItem> =
        listOf(
            MathItem("m-tank", Area.Components, "Round tank volume", plant = Area.Process) { r ->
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
            MathItem("m-box", Area.Components, "Rectangular tank volume", plant = Area.Process) { r ->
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
            MathItem("m-detention", Area.Components, "Detention time", plant = Area.Process) { r ->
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
            MathItem("m-drawdown", Area.Components, "Drawdown", onSheet = false, plant = Area.SourceWater) { r ->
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
            MathItem("m-capacity", Area.Components, "Specific capacity", onSheet = false, plant = Area.SourceWater) { r ->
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
            MathItem("m-mgd", Area.Components, "MGD to gpm", plant = Area.Machinery) { r ->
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
            MathItem("m-water-hp", Area.Equipment, "Water horsepower", plant = Area.Machinery) { r ->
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
            MathItem("m-brake-hp", Area.Equipment, "Brake horsepower", plant = Area.Machinery, plantLevel = 2) { r ->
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
            MathItem("m-loss", Area.Safety, "Percent water loss", onSheet = false, plant = Area.Safety) { r ->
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
            MathItem("m-dose", Area.Quality, "Chlorine dose", onSheet = false, plant = Area.Process) { r ->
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
            // From here on, for treatment and the higher distribution classes.
            MathItem("m-feed", Area.Quality, "Chemical per day", level = 2, plant = Area.Process) { r ->
                val flow = r.step(5, 60, 1) / 10.0
                val dose = r.step(8, 60, 1) / 10.0
                val answer = flow * dose * 8.34
                Problem(
                    "A plant treats $flow MGD with a chlorine dose of $dose mg/L. How many pounds of chlorine gas does it use per day?",
                    "Pounds per day = MGD × mg/L × 8.34",
                    listOf("$flow × $dose × 8.34 = ${s(answer)} lb/day"),
                    answer,
                    "lb/day",
                    listOf(
                        flow * dose to "This leaves out 8.34 pounds per gallon.",
                        flow * dose * 7.48 to "This uses 7.48, which is gallons per cubic foot.",
                        dose * 8.34 / flow to "This divides by the flow. More water needs more chemical.",
                    ),
                )
            },
            MathItem("m-feed-pure", Area.Quality, "Chemical per day, weaker product", level = 3, plant = Area.Process, plantLevel = 2) { r ->
                val flow = r.step(5, 40, 1) / 10.0
                val dose = r.step(10, 50, 1) / 10.0
                val percent = listOf(25, 48, 65).random(r)
                val pure = flow * dose * 8.34
                val answer = pure / (percent / 100.0)
                Problem(
                    "A plant treats $flow MGD and needs a dose of $dose mg/L. The chemical is $percent% pure. How many pounds of it are needed per day?",
                    "Pounds per day = MGD × mg/L × 8.34 ÷ purity as a decimal",
                    listOf("$flow × $dose × 8.34 = ${s(pure)} lb/day if it were pure", "${s(pure)} ÷ ${percent / 100.0} = ${s(answer)} lb/day"),
                    answer,
                    "lb/day",
                    listOf(
                        pure to "This is for a pure chemical. Divide by the purity.",
                        pure * percent / 100 to "This multiplies by the purity. A weaker product needs more, not less.",
                        flow * dose / (percent / 100.0) to "This leaves out 8.34 pounds per gallon.",
                    ),
                )
            },
            MathItem("m-actual-dose", Area.Quality, "Dose from pounds used", level = 2, plant = Area.Process) { r ->
                val flow = r.step(4, 50, 1) / 10.0
                val pounds = r.step(20, 180, 5)
                val answer = pounds / (flow * 8.34)
                Problem(
                    "The scale shows that $pounds pounds of chlorine gas went into $flow million gallons of water. What was the dose?",
                    "Dose, mg/L = pounds ÷ (million gallons × 8.34)",
                    listOf("$flow × 8.34 = ${s(flow * 8.34)}", "$pounds ÷ ${s(flow * 8.34)} = ${s(answer)} mg/L"),
                    answer,
                    "mg/L",
                    listOf(
                        pounds / flow to "This leaves out 8.34 pounds per gallon.",
                        pounds * 8.34 / flow to "This multiplies by 8.34. Here you divide by it.",
                        flow * 8.34 / pounds * 100 to "This is upside down.",
                    ),
                )
            },
            MathItem("m-ct", Area.Quality, "CT", level = 2, plant = Area.Process) { r ->
                val residual = r.step(4, 30, 1) / 10.0
                val time = r.step(20, 150, 5)
                val answer = residual * time
                Problem(
                    "Water leaves the clearwell with a free chlorine residual of $residual mg/L after an effective contact time of $time minutes. What CT was reached?",
                    "CT = residual, mg/L × contact time, minutes",
                    listOf("$residual × $time = ${s(answer)} mg/L·min"),
                    answer,
                    "mg/L·min",
                    listOf(
                        time / residual to "This divides. C and T are multiplied.",
                        residual * time / 60 to "This uses hours. CT is in minutes.",
                        residual + time to "This adds them. C and T are multiplied.",
                    ),
                )
            },
            MathItem("m-ct-baffle", Area.Quality, "CT with a baffling factor", onSheet = false, level = 4, plant = Area.Process, plantLevel = 2) { r ->
                val gallons = r.step(40, 300, 10) * 1000
                val flow = r.step(300, 1500, 50)
                val factor = listOf(0.3, 0.5, 0.7).random(r)
                val residual = r.step(6, 20, 1) / 10.0
                val time = gallons / flow.toDouble()
                val answer = time * factor * residual
                Problem(
                    "A clearwell holds ${s(gallons)} gallons and ${s(flow)} gpm flow through it. Its baffling factor is $factor and the chlorine residual at the outlet is $residual mg/L. What CT is reached?",
                    "CT = residual × (volume ÷ flow) × baffling factor",
                    listOf(
                        "${s(gallons)} ÷ ${s(flow)} = ${s(time)} min in theory",
                        "${s(time)} × $factor = ${s(time * factor)} min that count",
                        "${s(time * factor)} × $residual = ${s(answer)} mg/L·min",
                    ),
                    answer,
                    "mg/L·min",
                    listOf(
                        time * residual to "This leaves out the baffling factor. Some water takes a shortcut through the tank.",
                        time / factor * residual to "This divides by the baffling factor. It makes the time shorter.",
                        time * factor to "This is only the time. Multiply by the residual.",
                    ),
                )
            },
            MathItem("m-blend", Area.Quality, "Blending two sources", level = 3, plant = Area.Process, plantLevel = 3) { r ->
                val high = r.step(8, 20, 1)
                val low = r.step(1, 4, 1)
                val highFlow = r.step(100, 400, 50)
                val lowFlow = r.step(500, 1200, 50)
                val total = highFlow + lowFlow
                val answer = (high * highFlow + low * lowFlow) / total.toDouble()
                Problem(
                    "A well with $high mg/L nitrate pumps $highFlow gpm. It is blended with ${s(lowFlow)} gpm from a well with $low mg/L. What is the nitrate in the blend?",
                    "C₁ × Q₁ + C₂ × Q₂ = C₃ × Q₃",
                    listOf(
                        "$high × $highFlow + $low × ${s(lowFlow)} = ${s(high * highFlow + low * lowFlow)}",
                        "$highFlow + ${s(lowFlow)} = ${s(total)} gpm in all",
                        "${s(high * highFlow + low * lowFlow)} ÷ ${s(total)} = ${s(answer)} mg/L",
                    ),
                    answer,
                    "mg/L",
                    listOf(
                        (high + low) / 2.0 to "This is a plain average. The bigger flow counts for more.",
                        (high * lowFlow + low * highFlow) / total.toDouble() to "This mixes up which flow belongs to which well.",
                        high * highFlow / lowFlow.toDouble() to "This leaves out the second well's nitrate and the total flow.",
                    ),
                )
            },
            MathItem("m-dilute", Area.Quality, "Diluting a solution", level = 2, plant = Area.Laboratory, plantLevel = 2) { r ->
                val strong = listOf(10, 12, 15).random(r)
                val weak = listOf(1, 2, 3, 4).random(r)
                val gallons = r.step(20, 100, 5)
                val answer = weak * gallons / strong.toDouble()
                Problem(
                    "You need $gallons gallons of a $weak% hypochlorite solution and have $strong% on hand. How many gallons of the strong one do you need?",
                    "C₁ × V₁ = C₂ × V₂",
                    listOf("$weak × $gallons = ${s(weak * gallons)}", "${s(weak * gallons)} ÷ $strong = ${s(answer)} gal, then fill up with water"),
                    answer,
                    "gal",
                    listOf(
                        strong * gallons / weak.toDouble() to "This is upside down. You need less of the strong one.",
                        gallons - answer to "This is the water to add, not the strong solution.",
                        gallons / strong.toDouble() to "This leaves out the strength that you want.",
                    ),
                )
            },
            MathItem("m-pump-ml", Area.Equipment, "Feed pump setting", level = 2, plant = Area.Machinery) { r ->
                val flow = r.step(2, 30, 1) / 10.0
                val dose = r.step(8, 40, 1) / 10.0
                val strength = listOf(50, 100, 120, 125).random(r)
                val top = flow * dose * 3.785 * 1_000_000
                val answer = top / (strength * 1440.0)
                Problem(
                    "A pump feeds hypochlorite with $strength mg of chlorine per mL. The plant treats $flow MGD and needs $dose mg/L. How many mL per minute should the pump give?",
                    "mL/min = MGD × mg/L × 3.785 × 1,000,000 ÷ (mg/mL × 1,440)",
                    listOf("$flow × $dose × 3.785 × 1,000,000 = ${s(top)} mg/day", "${s(top)} ÷ ($strength × 1,440) = ${s(answer)} mL/min"),
                    answer,
                    "mL/min",
                    listOf(
                        top / (strength * 24.0) to "This is mL per hour. Divide by 1,440 minutes per day.",
                        answer / 3.785 to "This leaves out 3.785 liters per gallon.",
                        top / 1440 / 100 to "Divide by the strength that the bottle really has.",
                    ),
                )
            },
            MathItem("m-stroke", Area.Equipment, "Feed pump percent", level = 2, plant = Area.Machinery) { r ->
                val most = r.step(20, 100, 5)
                val wanted = most * r.step(15, 90, 5) / 100.0
                val answer = wanted / most * 100
                Problem(
                    "A feed pump gives at most $most gallons per day. You need ${s(wanted)} gallons per day. What percent should it be set to?",
                    "Percent = wanted flow ÷ highest flow × 100",
                    listOf("${s(wanted)} ÷ $most × 100 = ${s(answer)}%"),
                    answer,
                    "%",
                    listOf(
                        (most - wanted) / most * 100 to "This is how far to turn it down, not the setting.",
                        most / wanted * 10 to "This is upside down.",
                        wanted to "This is gallons per day, not percent.",
                    ),
                )
            },
            MathItem("m-motor-hp", Area.Equipment, "Motor horsepower", level = 3, plant = Area.Machinery, plantLevel = 3) { r ->
                val flow = r.step(200, 1500, 50)
                val head = r.step(80, 300, 10)
                val pump = r.step(65, 85, 5)
                val motor = r.step(86, 94, 2)
                val water = flow * head / 3960.0
                val answer = water / (pump / 100.0) / (motor / 100.0)
                Problem(
                    "A pump moves ${s(flow)} gpm against $head feet of head. The pump is $pump% efficient and the motor $motor%. What motor horsepower does it take?",
                    "Motor hp = gpm × feet of head ÷ (3,960 × pump efficiency × motor efficiency)",
                    listOf("${s(flow)} × $head ÷ 3,960 = ${s(water)} water hp", "${s(water)} ÷ ${pump / 100.0} ÷ ${motor / 100.0} = ${s(answer)} hp"),
                    answer,
                    "hp",
                    listOf(
                        water to "This is water horsepower. Both efficiencies still have to go in.",
                        water / (pump / 100.0) to "This is brake horsepower. It leaves out the motor's losses.",
                        water * pump / 100 * motor / 100 to "This multiplies by the efficiencies. Losses mean more power, not less.",
                    ),
                )
            },
            MathItem("m-wire", Area.Equipment, "Wire-to-water efficiency", level = 3, plant = Area.Machinery, plantLevel = 3) { r ->
                val flow = r.step(300, 1500, 50)
                val head = r.step(100, 300, 10)
                val water = flow * head / 3960.0
                val power = Math.round(water * 0.746 / (r.step(50, 78, 2) / 100.0)).toInt()
                val answer = water * 0.746 / power * 100
                Problem(
                    "A pump moves ${s(flow)} gpm against $head feet of head while its motor draws $power kW. What is the wire-to-water efficiency?",
                    "Efficiency = gpm × feet of head × 0.746 ÷ (3,960 × kW) × 100",
                    listOf("${s(flow)} × $head ÷ 3,960 = ${s(water)} water hp", "${s(water)} × 0.746 = ${s(water * 0.746)} kW", "${s(water * 0.746)} ÷ $power × 100 = ${s(answer)}%"),
                    answer,
                    "%",
                    listOf(
                        water / power * 100 to "This compares horsepower with kilowatts. Multiply horsepower by 0.746 first.",
                        100 - answer to "This is the part that is lost.",
                        answer * 0.746 to "This uses 0.746 twice.",
                    ),
                )
            },
            MathItem("m-energy", Area.Equipment, "Cost of pumping", onSheet = false, level = 2, plant = Area.Machinery, plantLevel = 2) { r ->
                val power = r.step(15, 100, 5)
                val hours = r.step(6, 20, 1)
                val cents = r.step(8, 16, 1)
                val answer = power * 0.746 * hours * 30 * cents / 100
                Problem(
                    "A motor uses $power hp for $hours hours a day. Power costs $cents cents per kWh. What does it cost for 30 days?",
                    "Cost = hp × 0.746 × hours × price per kWh",
                    listOf(
                        "$power × 0.746 = ${s(power * 0.746)} kW",
                        "${s(power * 0.746)} × $hours × 30 = ${s(power * 0.746 * hours * 30)} kWh",
                        "${s(power * 0.746 * hours * 30)} × ${s(cents / 100.0)} = ${s(answer)} dollars",
                    ),
                    answer,
                    "dollars",
                    listOf(
                        answer / 0.746 to "This treats horsepower as kilowatts. Multiply by 0.746.",
                        answer / 30 to "This is for one day.",
                        answer / hours * 24 to "This runs the pump all day.",
                    ),
                )
            },
            MathItem("m-chem-cost", Area.Safety, "Cost of a chemical", onSheet = false, level = 2, plant = Area.Safety, plantLevel = 2) { r ->
                val flow = r.step(5, 40, 1) / 10.0
                val dose = r.step(10, 40, 1) / 10.0
                val price = r.step(60, 240, 10) / 100.0
                val pounds = flow * dose * 8.34
                val answer = pounds * 30 * price
                Problem(
                    "A plant treats $flow MGD at a dose of $dose mg/L. The chemical costs ${s(price)} dollars per pound. What should you budget for 30 days?",
                    "Cost = MGD × mg/L × 8.34 × days × price per pound",
                    listOf("$flow × $dose × 8.34 = ${s(pounds)} lb/day", "${s(pounds)} × 30 = ${s(pounds * 30)} lb", "${s(pounds * 30)} × ${s(price)} = ${s(answer)} dollars"),
                    answer,
                    "dollars",
                    listOf(
                        pounds * price to "This is for one day.",
                        answer / 8.34 to "This leaves out 8.34 pounds per gallon.",
                        pounds * 30 / price to "This divides by the price.",
                    ),
                )
            },
            MathItem("m-overtime", Area.Safety, "Labor in a budget", onSheet = false, level = 4, plant = Area.Safety, plantLevel = 3) { r ->
                val people = r.step(2, 5, 1)
                val hours = r.step(4, 12, 2)
                val wage = r.step(24, 44, 2)
                val answer = people * hours * wage * 1.5
                Problem(
                    "A crew of $people works $hours hours of overtime each at a main break. Their wage is $wage dollars per hour, and overtime pays one and a half times that. What does the overtime cost?",
                    "Cost = people × hours × wage × 1.5",
                    listOf("$wage × 1.5 = ${s(wage * 1.5)} dollars per hour", "$people × $hours × ${s(wage * 1.5)} = ${s(answer)} dollars"),
                    answer,
                    "dollars",
                    listOf(
                        answer / 1.5 to "This uses the normal wage.",
                        answer / people to "This is for one person.",
                        answer / 3 to "This counts only the extra half.",
                    ),
                )
            },
            MathItem("m-filter-rate", Area.Process, "Filtration rate", level = null, plant = Area.Process) { r ->
                val l = r.step(12, 30, 2)
                val w = r.step(10, 20, 2)
                val area = l * w
                val flow = area * r.step(20, 60, 1) / 10
                val answer = flow / area.toDouble()
                Problem(
                    "A filter is $l ft by $w ft and treats ${s(flow)} gpm. What is its filtration rate?",
                    "Filtration rate = gpm ÷ filter area, ft²",
                    listOf("$l × $w = ${s(area)} ft²", "${s(flow)} ÷ ${s(area)} = ${s(answer)} gpm/ft²"),
                    answer,
                    "gpm/ft²",
                    listOf(
                        flow / (l + w).toDouble() to "This adds the sides. Multiply them for the area.",
                        area / flow.toDouble() * 10 to "This is upside down.",
                        answer * 7.48 to "7.48 doesn't belong here. The flow is already in gallons.",
                    ),
                )
            },
            MathItem("m-backwash", Area.Process, "Backwash water", onSheet = false, level = null, plant = Area.Process) { r ->
                val area = r.step(100, 400, 20)
                val rate = r.step(12, 20, 1)
                val minutes = r.step(6, 15, 1)
                val answer = area * rate * minutes.toDouble()
                Problem(
                    "A filter with $area ft² is backwashed at $rate gpm/ft² for $minutes minutes. How many gallons does that use?",
                    "Gallons = area × rate × minutes",
                    listOf("$area × $rate = ${s(area * rate)} gpm", "${s(area * rate)} × $minutes = ${s(answer)} gal"),
                    answer,
                    "gal",
                    listOf(
                        answer / minutes to "This is the flow for one minute.",
                        answer * 7.48 to "The rate is already in gallons, so 7.48 doesn't belong here.",
                        answer / rate to "This leaves out the backwash rate.",
                    ),
                )
            },
            MathItem("m-rise", Area.Process, "Backwash rise rate", level = null, plant = Area.Process, plantLevel = 2) { r ->
                val rate = r.step(10, 24, 1)
                val answer = rate * 12 / 7.48
                Problem(
                    "A filter is backwashed at $rate gpm/ft². How many inches does the water rise per minute?",
                    "Rise, in/min = gpm/ft² × 12 ÷ 7.48",
                    listOf("$rate × 12 = ${s(rate * 12)}", "${s(rate * 12)} ÷ 7.48 = ${s(answer)} in/min"),
                    answer,
                    "in/min",
                    listOf(
                        rate / 7.48 to "This is feet per minute. Multiply by 12 for inches.",
                        rate * 7.48 / 12 to "This is upside down.",
                        rate * 12.0 to "This leaves out 7.48 gallons per cubic foot.",
                    ),
                )
            },
            MathItem("m-drop", Area.Process, "Filter drop test", level = null, plant = Area.Process, plantLevel = 3) { r ->
                val inches = r.step(6, 24, 1)
                val minutes = r.step(2, 8, 1)
                val feet = inches / 12.0
                val answer = feet / minutes * 7.48
                Problem(
                    "With the inlet closed, the water over a filter drops $inches inches in $minutes minutes. What is the filtration rate?",
                    "Rate, gpm/ft² = feet of drop ÷ minutes × 7.48",
                    listOf("$inches ÷ 12 = ${s(feet)} ft", "${s(feet)} ÷ $minutes = ${s(feet / minutes)} ft/min", "${s(feet / minutes)} × 7.48 = ${s(answer)} gpm/ft²"),
                    answer,
                    "gpm/ft²",
                    listOf(
                        feet / minutes to "This is feet per minute. Multiply by 7.48 for gallons.",
                        inches / minutes * 7.48 to "This uses inches. Change them to feet first.",
                        feet * 7.48 to "This leaves out the time.",
                    ),
                )
            },
            MathItem("m-overflow", Area.Process, "Surface overflow rate", level = null, plant = Area.Process) { r ->
                val l = r.step(40, 120, 10)
                val w = r.step(15, 40, 5)
                val flow = r.step(5, 40, 1) / 10.0
                val area = l * w
                val answer = flow * 1_000_000 / area
                Problem(
                    "A settling basin is $l ft long, $w ft wide and 12 ft deep. It treats $flow MGD. What is its surface overflow rate?",
                    "Surface overflow rate = gallons per day ÷ surface area, ft²",
                    listOf("$l × $w = ${s(area)} ft²", "${s(flow * 1_000_000)} ÷ ${s(area)} = ${s(answer)} gpd/ft²"),
                    answer,
                    "gpd/ft²",
                    listOf(
                        answer / 12 to "This uses the volume. Only the surface counts, not the depth.",
                        answer / 1440 to "This is per minute. The rate is per day.",
                        flow * 1_000_000 / (l + w) to "This adds the sides. Multiply them for the area.",
                    ),
                )
            },
            MathItem("m-weir", Area.Process, "Weir overflow rate", level = null, plant = Area.Process, plantLevel = 2) { r ->
                val d = r.step(30, 90, 5)
                val flow = r.step(5, 40, 1) / 10.0
                val length = 3.14 * d
                val answer = flow * 1_000_000 / length
                Problem(
                    "A round clarifier is $d ft across with a weir along its whole edge. It treats $flow MGD. What is the weir overflow rate?",
                    "Weir overflow rate = gallons per day ÷ feet of weir",
                    listOf("3.14 × $d = ${s(length)} ft of weir", "${s(flow * 1_000_000)} ÷ ${s(length)} = ${s(answer)} gpd/ft"),
                    answer,
                    "gpd/ft",
                    listOf(
                        flow * 1_000_000 / (0.785 * d * d) to "This uses the surface. A weir is a length.",
                        flow * 1_000_000 / d to "This uses the diameter. The weir goes around the edge, so multiply by 3.14.",
                        answer / 1440 to "This is per minute. The rate is per day.",
                    ),
                )
            },
            MathItem("m-removal", Area.Process, "Percent removal", level = null, plant = Area.Process) { r ->
                val before = r.step(30, 180, 1) / 10.0
                val after = r.step(4, 25, 1) / 10.0
                val answer = (before - after) / before * 100
                Problem(
                    "Raw water has $before NTU and settled water has $after NTU. What percent of the turbidity was removed?",
                    "Removal = (in − out) ÷ in × 100",
                    listOf("$before − $after = ${s(before - after)}", "${s(before - after)} ÷ $before × 100 = ${s(answer)}%"),
                    answer,
                    "%",
                    listOf(
                        after / before * 100 to "This is the percent that is left.",
                        (before - after) / after * 10 to "This divides by what came out. Divide by what went in.",
                        before - after to "This is in NTU, not percent.",
                    ),
                )
            },
            MathItem("m-average", Area.Laboratory, "Average of readings", level = null, plant = Area.Laboratory, plantLevel = 2) { r ->
                val values = List(5) { r.step(5, 30, 1) / 100.0 }
                val sum = values.sum()
                val answer = sum / 5
                Problem(
                    "Five filtered water readings are ${values.joinToString(", ") { s(it) }} NTU. What is the average?",
                    "Average = sum ÷ number of readings",
                    listOf("${values.joinToString(" + ") { s(it) }} = ${s(sum)}", "${s(sum)} ÷ 5 = ${s(answer)} NTU"),
                    answer,
                    "NTU",
                    listOf(
                        sum to "This is the sum. Divide by the number of readings.",
                        sum / 4 to "There are five readings, not four.",
                        sum / 2 to "Divide by the number of readings, not by two.",
                    ),
                )
            },
            MathItem("m-alkalinity", Area.Laboratory, "Alkalinity from titration", level = null, plant = Area.Laboratory, plantLevel = 3) { r ->
                val acid = r.step(20, 180, 2) / 10.0
                val answer = acid * 0.02 * 50_000 / 100
                Problem(
                    "It takes $acid mL of 0.02 N acid to titrate a 100 mL sample. What is the alkalinity as calcium carbonate?",
                    "Alkalinity = mL of acid × normality × 50,000 ÷ mL of sample",
                    listOf("$acid × 0.02 × 50,000 = ${s(acid * 1000)}", "${s(acid * 1000)} ÷ 100 = ${s(answer)} mg/L"),
                    answer,
                    "mg/L",
                    listOf(
                        acid to "These are the mL of acid. The formula still has to be used.",
                        acid * 0.02 * 50_000 / 50 to "The sample was 100 mL, not 50.",
                        acid * 50 to "This leaves out part of the formula. Check the normality and the sample size.",
                    ),
                )
            },
            MathItem("m-dry-feed", Area.Machinery, "Dry feeder check", onSheet = false, level = null, plant = Area.Machinery, plantLevel = 2) { r ->
                val grams = r.step(60, 400, 10)
                val minutes = r.step(2, 5, 1)
                val daily = grams / minutes.toDouble() * 1440
                val answer = daily / 454
                Problem(
                    "You catch $grams grams from a dry feeder in $minutes minutes. How many pounds per day does it feed?",
                    "Pounds per day = grams per minute × 1,440 ÷ 454",
                    listOf("$grams ÷ $minutes = ${s(grams / minutes.toDouble())} g/min", "${s(grams / minutes.toDouble())} × 1,440 = ${s(daily)} g/day", "${s(daily)} ÷ 454 = ${s(answer)} lb/day"),
                    answer,
                    "lb/day",
                    listOf(
                        answer * minutes to "This leaves out how long you caught it.",
                        answer / 24 to "This is pounds per hour.",
                        grams / minutes.toDouble() * 24 / 454 * 10 to "A day has 1,440 minutes.",
                    ),
                )
            },
            MathItem("m-acre-foot", Area.SourceWater, "Water in a reservoir", level = null, plant = Area.SourceWater, plantLevel = 2) { r ->
                val acres = r.step(5, 60, 1)
                val depth = r.step(4, 20, 1)
                val answer = acres * depth * 0.326
                Problem(
                    "A reservoir covers $acres acres and is $depth ft deep on average. How many million gallons does it hold?",
                    "Acre-feet = acres × feet, and 1 acre-foot = 326,000 gal",
                    listOf("$acres × $depth = ${s(acres * depth)} acre-feet", "${s(acres * depth)} × 0.326 = ${s(answer)} million gallons"),
                    answer,
                    "million gallons",
                    listOf(
                        (acres * depth).toDouble() to "These are acre-feet. Multiply by 0.326 for million gallons.",
                        acres * 0.326 to "This leaves out the depth.",
                        acres * depth * 0.0436 to "This is million cubic feet.",
                    ),
                )
            },
        )
}
