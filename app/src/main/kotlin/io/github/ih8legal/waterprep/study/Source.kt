package io.github.ih8legal.waterprep.study

/** Something that a question points to. [url] is null for standards that are only sold. */
data class Source(val title: String, val url: String? = null, val covers: String = "")

/** Where one question can be looked up. */
data class Reference(val source: Source, val page: Int?) {
    val text get() = if (page == null) source.title else "${source.title}, page $page of the PDF"
}

object Sources {
    /** Stands for general knowledge of the trade that no free source was found for. */
    private const val GENERAL = "GENERAL"

    private const val PA = "https://files.dep.state.pa.us/water/BSDW/OperatorCertification/TrainingModules"
    private const val AK = "https://dec.alaska.gov/media"

    /** Free manuals that questions were compared with, page by page. */
    val manuals: Map<String, Source> =
        linkedMapOf(
            "IN" to Source("Indiana Transmission and Distribution Manual", "https://in.gov/idem/cleanwater/files/dw_ops_idwot_dist_manual.pdf", "The newest and closest to this exam, from 2025"),
            "PA8" to Source("Pennsylvania Module 8: Distribution Systems", "$PA/dw-08_distribution_sys_wb.pdf", "Mains, valves, hydrants, storage, flushing"),
            "PA9" to Source("Pennsylvania Module 9: Cross-Connection Control", "$PA/dw-09_cross_conn_wb_final.pdf", "Backflow and how to prevent it"),
            "PA10" to Source("Pennsylvania Module 10: General Maintenance", "$PA/dw-10_maintenance_wb_final.pdf", "Pumps, motors and maintenance plans"),
            "PADC1" to Source("Pennsylvania Class Dc, volume 1", "$PA/dw-wdc_drinking_water_plant_wb_1.pdf", "Wells, sampling and rules"),
            "PADC2" to Source("Pennsylvania Class Dc, volume 2", "$PA/dw-wdc_drinking_water_plant_wb_2.pdf", "Pumps, system basics and safety"),
            "PA1C" to Source("Pennsylvania Module 1, volume 3", "$PA/dw-01c_vol_3_gen_overview_wb.pdf", "Disinfection and math"),
            "NM" to Source("New Mexico Water Systems Operator Study Manual", "https://www.env.nm.gov/wp-content/uploads/sites/5/2016/07/NMWaterSysOperStudyMan.-Update-11-2016.pdf", "Written for the Class 1 and 2 distribution exams"),
            "WI" to Source("Wisconsin Small Water System Operator Manual", "https://dnr.wisconsin.gov/sites/default/files/topic/DrinkingWater/Publications/DG068.pdf", "Wells, sampling, water chemistry"),
            "AK5" to Source("Alaska Introduction to Small Water Systems, chapter 5", "$AK/11476/chapter-5-intro-to-water-distribution.pdf", "Distribution"),
            "AK6" to Source("Alaska Introduction to Small Water Systems, chapter 6", "$AK/11463/chapter-6-intro-to-pumping-systems.pdf", "Pumps"),
            "AK3" to Source("Alaska Introduction to Small Water Systems, chapter 3", "$AK/11474/chapter-3-intro-to-water-sources.pdf", "Water sources"),
            "AKG" to Source("Alaska Operator's Guide for Small Systems", "$AK/cnvl0wlh/small-treated-untreated-manual.pdf", "Chlorine, pumps, motors"),
            "MIL" to Source("US military manual UFM 3-230-02, Water Supply Systems", "https://www.wbdg.org/FFC/DOD/UFC/ufm_3_230_02_2026.pdf", "Operation and maintenance"),
            "TS" to Source("Ten States Standards for Water Works, 2012", "https://www.health.state.mn.us/communities/environment/water/docs/tenstates/waterrev2012.pdf", "Design rules for mains, tanks and pumps"),
        )

    /** Official pages and rules that questions were compared with. */
    val rules: Map<String, Source> =
        linkedMapOf(
            "SHEET" to Source("Official exam formula sheet", FORMULA_SHEET, "Formulas and conversions that you are given"),
            "EPA" to Source("EPA drinking water regulations", "https://www.epa.gov/ground-water-and-drinking-water/national-primary-drinking-water-regulations", "Limits for chlorine, byproducts, nitrate, lead and copper"),
            "EPABOIL" to Source("EPA emergency disinfection", "https://www.epa.gov/ground-water-and-drinking-water/emergency-disinfection-drinking-water", "Boiling water"),
            "RTCR" to Source("Revised Total Coliform Rule, 40 CFR 141 subpart Y", "https://www.law.cornell.edu/cfr/text/40/141.858", "Coliform samples"),
            "SDWA" to Source("Safe Drinking Water Act rules, 40 CFR 141", "https://www.law.cornell.edu/cfr/text/40/141.2", "Definitions, limits and public notice"),
            "OSHA-P" to Source("OSHA 1926.651 and subpart P", "https://www.osha.gov/laws-regs/regulations/standardnumber/1926/1926.651", "Trenches"),
            "OSHA-146" to Source("OSHA 1910.146", "https://www.osha.gov/laws-regs/regulations/standardnumber/1910/1910.146", "Confined spaces"),
            "OSHA-H2S" to Source("OSHA hydrogen sulfide hazards", "https://www.osha.gov/hydrogen-sulfide/hazards", "The gas in vaults and manholes"),
            "DOE" to Source("US Department of Energy safety bulletin 2005-12", "https://ehss.energy.gov/SESA/Files/corporatesafety/safety_bulletins/2005-12.pdf", "Handling acids and splashes"),
            "UIUC" to Source("University of Illinois, mineral acids", "https://www.drs.illinois.edu/Page/SafetyLibrary/MineralAcids", "Bleach mixed with acid"),
            "APWA" to Source("APWA Uniform Color Code", "https://www.apwa.org/wp-content/uploads/Uniform-Color-Code-1.pdf", "Utility marking colors"),
            "NFPA291" to Source("NFPA 291, as summarized by Pennsylvania DEP", "https://www.dep.state.pa.us/dep/deputate/waterops/redesign/TablesNFormulas/Pages/firehydrantcolor.htm", "Hydrant colors"),
            "WISHA" to Source("Washington rule WAC 296-155-657", "https://app.leg.wa.gov/WAC/default.aspx?cite=296-155-657", "Trench protection"),
            "WAC230" to Source("Washington rule WAC 246-290-230", "https://app.leg.wa.gov/WAC/default.aspx?cite=246-290-230", "Pressure and main sizes"),
            "WAC490" to Source("Washington rule WAC 246-290-490", "https://app.leg.wa.gov/WAC/default.aspx?cite=246-290-490", "Cross-connection control"),
        )

    /** Named so that they can be looked up, but not read for this app. */
    val named: Map<String, Source> =
        linkedMapOf(
            "C600" to Source("ANSI/AWWA C600 (ductile iron main installation)"),
            "C651" to Source("ANSI/AWWA C651 (disinfecting water mains)"),
            "C652" to Source("ANSI/AWWA C652 (disinfecting storage facilities)"),
            "C654" to Source("ANSI/AWWA C654 (disinfecting wells)"),
            "NSF61" to Source("NSF/ANSI/CAN 61"),
            "811" to Source("Call 811 and your state's dig law"),
            "MUTCD" to Source("Manual on Uniform Traffic Control Devices, Part 6"),
            "LCR" to Source("Lead and Copper Rule, 40 CFR 141 subpart I"),
            "AWIA" to Source("America's Water Infrastructure Act of 2018, section 2013"),
            "OSHA" to Source("OSHA 29 CFR 1910 and 1926"),
            "OSHA-147" to Source("OSHA 29 CFR 1910.147 (lockout/tagout)"),
            "OSHA-HAZ" to Source("OSHA 29 CFR 1910.1200 (hazard communication)"),
        )

    /** Rules of one state, which are only asked there. */
    private val stateOnly = mapOf("WISHA" to "WA", "WAC230" to "WA", "WAC490" to "WA")

    /** Reads "IN 62", "RTCR" or "GENERAL", which gives null. */
    fun reference(code: String): Reference? {
        if (code == GENERAL) return null
        val parts = code.split(" ")
        val source = manuals[parts[0]] ?: rules[parts[0]] ?: named[parts[0]]
        require(source != null && parts.size <= 2) { "Unknown source $code" }
        return Reference(source, parts.getOrNull(1)?.toInt())
    }

    fun stateOf(code: String): String? = stateOnly[code]
}
