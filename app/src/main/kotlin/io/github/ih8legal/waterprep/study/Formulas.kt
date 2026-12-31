package io.github.ih8legal.waterprep.study

const val FORMULA_SHEET = "https://doh.wa.gov/sites/default/files/2025-06/WPI-Formula-Conversion-Table-5-29-2025.pdf"

/** The formulas and numbers that the math here needs. All but the last group are on the sheet that comes with the exam. */
object Formulas {
    class Group(val title: String, val lines: List<String>)

    val groups =
        listOf(
            Group(
                "Volume and flow",
                listOf(
                    "Circle area = 0.785 × D²",
                    "Round tank or pipe = 0.785 × D² × height or length",
                    "Rectangular tank = L × W × H",
                    "Flow, ft³/s = area, ft² × velocity, ft/s",
                    "Velocity, ft/s = flow, ft³/s ÷ area, ft²",
                    "Detention time = volume ÷ flow",
                    "Use per person = gallons per day ÷ people",
                ),
            ),
            Group(
                "Chemicals",
                listOf("Pounds = million gallons × mg/L × 8.34", "With a weaker product, also ÷ strength as a decimal"),
            ),
            Group(
                "Pumps",
                listOf("Water hp = gpm × feet of head ÷ 3,960", "Brake hp = gpm × feet of head ÷ (3,960 × pump efficiency)"),
            ),
            Group(
                "Conversions",
                listOf(
                    "1 ft³ = 7.48 gal",
                    "1 gal of water = 8.34 lb",
                    "1 psi = 2.31 ft of water",
                    "1 ft of water = 0.433 psi",
                    "1 ft³/s = 448.8 gpm",
                    "1 MGD = 694 gpm",
                    "1 hp = 0.746 kW",
                ),
            ),
            Group(
                "Not on the sheet, so learn these",
                listOf(
                    "Drawdown = pumping level − static level",
                    "Specific capacity = gpm ÷ feet of drawdown",
                    "Chlorine dose = demand + residual",
                    "Percent loss = (pumped − billed) ÷ pumped × 100",
                    "1 yd³ = 27 ft³",
                ),
            ),
        )
}
