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
                listOf(
                    "Pounds = million gallons × mg/L × 8.34",
                    "With a weaker product, also ÷ strength as a decimal",
                    "Dose, mg/L = pounds ÷ (million gallons × 8.34)",
                    "CT = residual, mg/L × minutes",
                    "Diluting: C₁ × V₁ = C₂ × V₂",
                    "Blending: C₁ × Q₁ + C₂ × Q₂ = C₃ × Q₃",
                    "Feed pump, mL/min = MGD × mg/L × 3.785 × 1,000,000 ÷ (mg/mL × 1,440)",
                    "Feed pump, percent = wanted flow ÷ highest flow × 100",
                ),
            ),
            Group(
                "Treatment",
                listOf(
                    "Filtration rate = gpm ÷ filter area, ft²",
                    "Backwash rise, in/min = gpm/ft² × 12 ÷ 7.48",
                    "Drop test, ft/min = feet of drop ÷ minutes",
                    "Surface overflow rate = gallons per day ÷ surface, ft²",
                    "Weir overflow rate = gallons per day ÷ feet of weir",
                    "Percent removal = (in − out) ÷ in × 100",
                    "Alkalinity = mL of acid × normality × 50,000 ÷ mL of sample",
                ),
            ),
            Group(
                "Pumps",
                listOf(
                    "Water hp = gpm × feet of head ÷ 3,960",
                    "Brake hp = gpm × feet of head ÷ (3,960 × pump efficiency)",
                    "Motor hp = brake hp ÷ motor efficiency",
                    "Wire-to-water efficiency = water hp × 0.746 ÷ kW × 100",
                ),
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
                    "1 acre-foot = 326,000 gal",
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
                    "Backwash water = filter area × gpm/ft² × minutes",
                    "CT in a real tank = residual × (volume ÷ flow) × baffling factor",
                    "Dry feeder, pounds per day = grams per minute × 1,440 ÷ 454",
                    "Cost of pumping = hp × 0.746 × hours × price per kWh",
                ),
            ),
        )
}
