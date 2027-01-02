package io.github.ih8legal.waterprep.study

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
    val canadian: Boolean = false,
) {
    val summary: String
        get() =
            when (uses) {
                Uses.Yes -> if (canadian) "Uses the WPI exam" else "Uses the national exam"
                Uses.Own -> "Gives its own exam"
                Uses.Unsure -> "Check which exam it gives"
            }

    val explanation: String
        get() =
            when (uses) {
                Uses.Yes -> "$name uses the standardized ${if (canadian) "WPI" else "national"} exams, so this app matches their topics. For Distribution Class I, the mock exam follows the ${outline.label} outline. The other exams follow the 2025 ones." +
                    if (canadian) " Canadian exams come with a metric formula table, but the math here uses US units, and questions about rules follow US law." else ""
                Uses.Own -> "$name gives its own exam. Most of what's here is the same trade knowledge, but the topics and the split of the mock exam may differ."
                Uses.Unsure -> "It isn't clear from $name's public pages which exam it gives. Ask the certification office if it's the WPI (ABC) exam."
            }

    companion object {
        const val EVERY_STATE = "https://www.epa.gov/system/files/documents/2025-01/summary_of_state_operator_certification_programs.pdf"

        /** As of January 2027, from the states' own pages and a public comparison of them. States change this. */
        val states: List<Place> =
            listOf(
                Place("AL", "Alabama", Uses.Yes, note = "Alabama's grade numbers may not match the national class numbers. Ask which exam your grade uses.", url = "https://adem.alabama.gov/water/opcert/exam-resources"),
                Place("AK", "Alaska", Uses.Yes, url = "https://dec.alaska.gov/water/operator-certification/info-for-written-and-proctored-online-exams/"),
                Place("AZ", "Arizona", Uses.Yes, url = "https://air.azdeq.gov/node/643"),
                Place("AR", "Arkansas", Uses.Yes, outline = Outline.Edition2017, url = "https://healthy.arkansas.gov/programs-services/licensing-military-member-licensure-permits-plan-reviews/drinking-water-operator-certification/obtaining-a-license/"),
                Place("CA", "California", Uses.Own),
                Place("CO", "Colorado", Uses.Yes, outline = Outline.Edition2017, url = "https://cdphe.colorado.gov/ccwp-need-to-know-criteria-and-study-resources"),
                Place("CT", "Connecticut", Uses.Yes, note = "Connecticut's Distribution Class I matches the national Class II, so choose Distribution Class II here.", url = "https://portal.ct.gov/dph/drinking-water/dws/operator-certification-examination-dates-applications-and-reference--materials"),
                Place("DE", "Delaware", Uses.Unsure),
                Place("DC", "District of Columbia", Uses.Unsure),
                Place("FL", "Florida", Uses.Own, url = "https://floridadep.gov/water/certification-restoration/content/examination-application-overview"),
                Place("GA", "Georgia", Uses.Own, note = "WPI makes Georgia's exams too, but to Georgia's own outlines, and distribution is a single exam instead of four classes.", url = "https://sos.ga.gov/page/georgia-board-examiners-certification-water-wastewater-treatment-plant-operators-and"),
                Place("HI", "Hawaii", Uses.Yes, note = "Hawaii points to WPI's study material and formula table. It calls the exams DSO for distribution and WTPO for treatment.", url = "https://health.hawaii.gov/sdwb/operatorcert/"),
                Place("ID", "Idaho", Uses.Yes, url = "https://dopl.idaho.gov/wwp/"),
                Place("IL", "Illinois", Uses.Own),
                Place("IN", "Indiana", Uses.Own),
                Place("IA", "Iowa", Uses.Yes, url = "https://www.iowadnr.gov/environmental-protection/water-quality/certification-licensing-programs/drinking-water-wastewater-operator-certification"),
                Place("KS", "Kansas", Uses.Own, url = "https://www.kdhe.ks.gov/638/Water-Wastewater-Operator-Certification"),
                Place("KY", "Kentucky", Uses.Own),
                Place("LA", "Louisiana", Uses.Own),
                Place("ME", "Maine", Uses.Yes, url = "https://www.maine.gov/dhhs/mecdc/healthy-living/health-and-safety/drinking-water-safety/drinking-water-professionals/Become-a-WO"),
                Place("MD", "Maryland", Uses.Unsure, note = "Maryland runs its exams through WPI, but its page doesn't say whether they are the standard ones.", url = "https://mde.maryland.gov/programs/Water/water_supply/Pages/OperatorTrainingandExaminations.aspx"),
                Place("MA", "Massachusetts", Uses.Yes, url = "https://www.mass.gov/info-details/frequently-asked-questions-about-board-of-certification-of-operators-of-drinking-water-operator-exam-information"),
                Place("MI", "Michigan", Uses.Own),
                Place("MN", "Minnesota", Uses.Own, note = "Minnesota gives one water supply exam for each of its classes, A to E, with study guides of its own.", url = "https://www.health.mn.gov/communities/environment/water/wateroperator/infoexam.html"),
                Place("MS", "Mississippi", Uses.Unsure, url = "https://msdh.ms.gov/page/30,0,76,138.html"),
                Place("MO", "Missouri", Uses.Yes, note = "Missouri switches to the national exams in January 2027. Its lowest level, Distribution System 1, matches the national Class II, so choose Distribution Class II here.", url = "https://dnr.mo.gov/water/business-industry-other-entities/professional-certifications-training/drinking-wastewater-operator/exams"),
                Place("MT", "Montana", Uses.Yes, note = "Montana calls this level Class 3A.", url = "https://deq.mt.gov/water/programs/operator"),
                Place("NE", "Nebraska", Uses.Own),
                Place("NV", "Nevada", Uses.Yes, url = "https://ndep.nv.gov/water/operator-certification/drinking-water"),
                Place("NH", "New Hampshire", Uses.Own),
                Place("NJ", "New Jersey", Uses.Yes, note = "New Jersey calls distribution licenses W and treatment licenses T.", url = "https://www.nj.gov/dep/watersupply/pdf/faq_opcert.pdf"),
                Place("NM", "New Mexico", Uses.Own, url = "https://www.env.nm.gov/drinking_water/utility-operator-certification-program/"),
                Place("NY", "New York", Uses.Own),
                Place("NC", "North Carolina", Uses.Own, url = "https://www.deq.nc.gov/about/divisions/water-resources/operator-certification/drinking-water-operator-certification/dw-operator-certification-exams"),
                Place("ND", "North Dakota", Uses.Own),
                Place("OH", "Ohio", Uses.Yes, note = "Ohio calls this level Water Distribution 1. Its chart matches each Ohio certificate with a WPI exam.", url = "https://dam.assets.ohio.gov/image/upload/epa.ohio.gov/Portals/28/documents/opcert/ABC-EEC.pdf"),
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

        /** Only the provinces whose own pages say that they use WPI's exams. */
        val provinces: List<Place> =
            listOf(
                Place("AB", "Alberta", Uses.Yes, url = "https://www.alberta.ca/water-wastewater-operator-certification.aspx", canadian = true),
                Place("BC", "British Columbia", Uses.Yes, url = "https://eocp.ca/certified-operators/preparing-for-your-exam/", canadian = true),
                Place("MB", "Manitoba", Uses.Yes, url = "https://www.gov.mb.ca/sd/waste_management/wastewater/wastewater_certification_program/", canadian = true),
                Place("NL", "Newfoundland and Labrador", Uses.Yes, note = "It also gives the Very Small Water System exam.", url = "https://www.gov.nl.ca/ecc/waterres/regulations/policies/operator-certification/", canadian = true),
                Place("NS", "Nova Scotia", Uses.Yes, url = "https://novascotia.ca/nse/water.operator.certification/examinations.asp", canadian = true),
            )

        val all = states + provinces

        fun of(code: String?): Place? = all.find { it.code == code }
    }
}
