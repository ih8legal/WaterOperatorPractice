package io.github.ih8legal.waterprep.study

/** How many of the 100 questions each area gets, and about how many of those are math. */
enum class Outline(val label: String, val questions: Map<Area, Int>, val math: Map<Area, Int>) {
    Edition2025(
        "2025",
        mapOf(Area.Components to 35, Area.Equipment to 30, Area.Quality to 15, Area.Safety to 20),
        mapOf(Area.Components to 6, Area.Equipment to 3),
    ),

    /** The outline only gives the total of 8 math questions, so their areas are a guess. */
    Edition2017(
        "2017",
        mapOf(Area.Components to 25, Area.Equipment to 24, Area.Quality to 27, Area.Safety to 24),
        mapOf(Area.Components to 5, Area.Equipment to 3),
    ),
}

enum class Uses {
    /** The state gives WPI's standardized exam. */
    Yes,

    /** The state writes or names its own exam. */
    Own,

    /** Its public pages don't say clearly. */
    Unsure,
}

/** Where the user takes the test. */
data class Place(
    val code: String,
    val name: String,
    val uses: Uses,
    val outline: Outline = Outline.Edition2025,
    val note: String? = null,
    val url: String = EVERY_STATE,
) {
    val summary: String
        get() =
            when (uses) {
                Uses.Yes -> "Uses the national exam"
                Uses.Own -> "Gives its own exam"
                Uses.Unsure -> "Check which exam it gives"
            }

    val explanation: String
        get() =
            when (uses) {
                Uses.Yes -> "$name uses the standardized national exam, so this app matches its topics. The mock exam follows the ${outline.label} outline."
                Uses.Own -> "$name gives its own exam. Most of what's here is the same trade knowledge, but the topics and the split of the mock exam may differ."
                Uses.Unsure -> "It isn't clear from $name's public pages which exam it gives. Ask the certification office if it's the WPI (ABC) Water Distribution Class I exam."
            }

    companion object {
        const val EVERY_STATE = "https://www.epa.gov/system/files/documents/2025-01/summary_of_state_operator_certification_programs.pdf"

        /** As of December 2026, from the states' own pages and a public comparison of them. States change this. */
        val all: List<Place> =
            listOf(
                Place("AL", "Alabama", Uses.Yes, note = "Alabama's grade numbers may not match the national class numbers. Ask which exam your grade uses.", url = "https://adem.alabama.gov/water/opcert/exam-resources"),
                Place("AK", "Alaska", Uses.Yes, url = "https://dec.alaska.gov/water/operator-certification/info-for-written-and-proctored-online-exams/"),
                Place("AZ", "Arizona", Uses.Unsure),
                Place("AR", "Arkansas", Uses.Yes, outline = Outline.Edition2017, url = "https://healthy.arkansas.gov/programs-services/licensing-military-member-licensure-permits-plan-reviews/drinking-water-operator-certification/obtaining-a-license/"),
                Place("CA", "California", Uses.Own),
                Place("CO", "Colorado", Uses.Yes, outline = Outline.Edition2017, url = "https://cdphe.colorado.gov/ccwp-need-to-know-criteria-and-study-resources"),
                Place("CT", "Connecticut", Uses.Yes, note = "Connecticut's Distribution Class I matches the national Class II, which is one level above this app.", url = "https://portal.ct.gov/dph/drinking-water/dws/operator-certification-examination-dates-applications-and-reference--materials"),
                Place("DE", "Delaware", Uses.Unsure),
                Place("DC", "District of Columbia", Uses.Unsure),
                Place("FL", "Florida", Uses.Unsure),
                Place("GA", "Georgia", Uses.Unsure),
                Place("HI", "Hawaii", Uses.Unsure, url = "https://health.hawaii.gov/sdwb/operatorcert/"),
                Place("ID", "Idaho", Uses.Yes, url = "https://dopl.idaho.gov/wwp/"),
                Place("IL", "Illinois", Uses.Own),
                Place("IN", "Indiana", Uses.Own),
                Place("IA", "Iowa", Uses.Yes, url = "https://www.iowadnr.gov/environmental-protection/water-quality/certification-licensing-programs/drinking-water-wastewater-operator-certification"),
                Place("KS", "Kansas", Uses.Unsure),
                Place("KY", "Kentucky", Uses.Own),
                Place("LA", "Louisiana", Uses.Own),
                Place("ME", "Maine", Uses.Yes, url = "https://www.maine.gov/dhhs/mecdc/healthy-living/health-and-safety/drinking-water-safety/drinking-water-professionals/Become-a-WO"),
                Place("MD", "Maryland", Uses.Unsure),
                Place("MA", "Massachusetts", Uses.Yes, url = "https://www.mass.gov/info-details/frequently-asked-questions-about-board-of-certification-of-operators-of-drinking-water-operator-exam-information"),
                Place("MI", "Michigan", Uses.Own),
                Place("MN", "Minnesota", Uses.Unsure),
                Place("MS", "Mississippi", Uses.Unsure),
                Place("MO", "Missouri", Uses.Yes, note = "Missouri switches to the national exams in January 2027. Its lowest level, Distribution System 1, matches the national Class 2, which is one level above this app.", url = "https://dnr.mo.gov/water/business-industry-other-entities/professional-certifications-training/drinking-wastewater-operator/exams"),
                Place("MT", "Montana", Uses.Yes, note = "Montana calls this level Class 3A.", url = "https://deq.mt.gov/water/programs/operator"),
                Place("NE", "Nebraska", Uses.Own),
                Place("NV", "Nevada", Uses.Unsure, url = "https://ndep.nv.gov/water/operator-certification/drinking-water"),
                Place("NH", "New Hampshire", Uses.Own),
                Place("NJ", "New Jersey", Uses.Unsure),
                Place("NM", "New Mexico", Uses.Unsure, url = "https://www.env.nm.gov/drinking_water/examination-requirements-for-certification/"),
                Place("NY", "New York", Uses.Own),
                Place("NC", "North Carolina", Uses.Unsure),
                Place("ND", "North Dakota", Uses.Own),
                Place("OH", "Ohio", Uses.Unsure, note = "Ohio calls this level Water Distribution 1.", url = "https://dam.assets.ohio.gov/image/upload/epa.ohio.gov/Portals/28/documents/opcert/ABC-EEC.pdf"),
                Place("OK", "Oklahoma", Uses.Own),
                Place("OR", "Oregon", Uses.Yes, outline = Outline.Edition2017, url = "https://www.oregon.gov/oha/ph/healthyenvironments/drinkingwater/operatorcertification/levels1-4/pages/exams.aspx"),
                Place("PA", "Pennsylvania", Uses.Own),
                Place("RI", "Rhode Island", Uses.Yes, outline = Outline.Edition2017, url = "https://health.ri.gov/licensing/drinking-water-operator"),
                Place("SC", "South Carolina", Uses.Yes, note = "South Carolina calls this level Class D.", url = "https://llr.sc.gov/env/examinfo.aspx"),
                Place("SD", "South Dakota", Uses.Yes, url = "https://danr.sd.gov/OfficeOfWater/OperatorCert/default.aspx"),
                Place("TN", "Tennessee", Uses.Yes, url = "https://www.tn.gov/environment/program-areas/wr-water-resources/fleming-training-center/references.html"),
                Place("TX", "Texas", Uses.Own),
                Place("UT", "Utah", Uses.Own),
                Place("VT", "Vermont", Uses.Yes, url = "https://dec.vermont.gov/water/drinking-water/public-water-system-operator-certification/public-water-system-operator-exams"),
                Place("VA", "Virginia", Uses.Yes, note = "Virginia numbers its classes the other way round: its Class 4 matches the national Class I.", url = "https://www.dpor.virginia.gov/Boards/WWWOOSSP"),
                Place("WA", "Washington", Uses.Yes, url = "https://doh.wa.gov/community-and-environment/drinking-water/regulation-and-compliance/waterworks-operator-certification/exam-resources"),
                Place("WV", "West Virginia", Uses.Own),
                Place("WI", "Wisconsin", Uses.Own),
                Place("WY", "Wyoming", Uses.Yes, url = "https://deq.wyoming.gov/water-quality/water-wastewater/operator-certification/exams/study-materials/water-treatment-exams/"),
            )

        fun of(code: String?): Place? = all.find { it.code == code }
    }
}
