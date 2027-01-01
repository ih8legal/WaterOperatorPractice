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
    private const val DOH = "https://doh.wa.gov/sites/default/files"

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
            "PA14" to Source("Pennsylvania Module 14: Conventional Filtration", "$PA/dw-14_conv_filtration_wb_final.pdf", "Coagulation, settling, filters"),
            "PA15" to Source("Pennsylvania Module 15: Direct Filtration", "$PA/dw-15_direct_fil_wb_final.pdf", "Mixing, filters, instruments"),
            "PA16" to Source("Pennsylvania Module 16: Diatomaceous Earth Filtration", "$PA/dw-16_de_filtratrion_wb_final.pdf", "Pumps and speed control"),
            "PA17" to Source("Pennsylvania Module 17: Slow Sand Filtration", "$PA/dw-17_slow_sand_wb.pdf", "The living layer on the sand"),
            "PA18" to Source("Pennsylvania Module 18: Bag and Cartridge Filtration", "$PA/dw-18_bag_and_cart_wb.pdf", "Small filters and discharge permits"),
            "PA19" to Source("Pennsylvania Module 19: Membrane Filtration", "$PA/dw-19_membrane_wb_10_07.pdf", "Fouling and integrity tests"),
            "PA20" to Source("Pennsylvania Module 20: Corrosion Control", "$PA/dw-20_corrosion_control_and_sequestering_wb.pdf", "pH, phosphate, lead and copper"),
            "PA21" to Source("Pennsylvania Module 21: Chemical Addition", "$PA/dw-21_chem_addition_wb.pdf", "Chemicals, feeders and storage"),
            "PA22" to Source("Pennsylvania Module 22: Inorganics Removal", "$PA/dw-22_inorganics_wb.pdf", "Iron, manganese, softening"),
            "PA23" to Source("Pennsylvania Module 23: Organics Removal", "$PA/dw-23_organics_wb.pdf", "Carbon, algae, taste and odor"),
            "PA25" to Source("Pennsylvania Module 25: Hypochlorite", "$PA/dw-25_hypochlorite_wb.pdf", "Chlorine and contact time"),
            "PA26" to Source("Pennsylvania Module 26: UV Disinfection", "$PA/dw-26_uv_wb.pdf", "UV dose and upkeep"),
            "PA27" to Source("Pennsylvania Module 27: Ozone", "$PA/dw-27_ozone_wb.pdf", "Making and using ozone"),
            "PA29" to Source("Pennsylvania Module 29: Chemistry", "$PA/both29_Chemistry_WB_Final_Updated042513.pdf", "Solutions and standards"),
            "PA31" to Source("Pennsylvania Module 31: Laboratory Highlights", "$PA/both31_LabSupervisorHighlights_WB.pdf", "Lab practice"),
            "AK4" to Source("Alaska Introduction to Small Water Systems, chapter 4", "$AK/11475/chapter-4-intro-to-water-treatment.pdf", "Treatment"),
            "EPAX" to Source("EPA Cross-Connection Control Manual, 2003", "https://www.epa.gov/sites/default/files/2015-09/documents/epa816r03002_0.pdf", "Backflow, preventers and field tests"),
            "CCG" to Source("Washington guide 331-234: Cross-Connection Control for Small Water Systems", "$DOH/2026-10/331-234.pdf", "How to run a program in Washington"),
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
            "CCR" to Source("Washington publication 331-355: Cross-Connection Control Rules", "$DOH/legacy/Documents/Pubs/331-355.pdf", "WAC 246-290-490 and its definitions"),
            "WAC292" to Source("Washington rule WAC 246-292, 2024 edition", "https://lawfilesext.leg.wa.gov/Law/WACArchive/2024/pdf/WAC%20246%20-292%20%20CHAPTER/WAC%20246%20-292%20%20COMBINEDCHAPTER.pdf", "Operator certification"),
            "WAC033" to Source("Washington rule WAC 246-292-033", "https://app.leg.wa.gov/WAC/default.aspx?cite=246-292-033", "Duties of a cross-connection specialist"),
            "WAC034" to Source("Washington rule WAC 246-292-034", "https://app.leg.wa.gov/WAC/default.aspx?cite=246-292-034", "Duties of a backflow tester"),
            "WAC036" to Source("Washington rule WAC 246-292-036", "https://app.leg.wa.gov/WAC/default.aspx?cite=246-292-036", "What a test report has to contain"),
            "H2OPS" to Source("Washington H2Ops newsletter, May 2017", "$DOH/2025-08/H2Ops-5-2017.pdf", "Backflow basics and the specialist exam"),
            "USC" to Source("USC field test procedures, 9th and 10th editions compared", "https://wcs.greenriver.edu/forms/bat/USC-Test-Procedure-Comparison.pdf", "The test that Washington's testers use"),
            "BPAT" to Source("WPI outline for backflow assembly testers", "https://cdn.ymaws.com/www.gawp.org/resource/resmgr/backflow/wpi-bpat__ntk.pdf", "What the tester exam covers"),
            "EPA-TURB" to Source("Turbidity limits, 40 CFR 141.173 and 141.174", "https://www.law.cornell.edu/cfr/text/40/141.173", "Filtered water at large conventional plants"),
            "EPA-SWTR" to Source("EPA surface water treatment rules", "https://www.epa.gov/dwreginfo/surface-water-treatment-rules", "Giardia, viruses and Cryptosporidium"),
            "LT2" to Source("Cryptosporidium bins, 40 CFR 141.710", "https://www.law.cornell.edu/cfr/text/40/141.710", "Extra treatment for some sources"),
            "RTCR2" to Source("Coliform assessments, 40 CFR 141.859", "https://www.law.cornell.edu/cfr/text/40/141.859", "Level 1 and Level 2"),
            "PN" to Source("Public notice, 40 CFR 141.203", "https://www.law.cornell.edu/cfr/text/40/141.203", "Tier 2 notices and calling the state"),
            "PFAS" to Source("EPA on removing PFAS", "https://www.epa.gov/sciencematters/reducing-pfas-drinking-water-treatment-technologies", "Carbon, ion exchange, membranes"),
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
    private val stateOnly = listOf("WISHA", "WAC230", "WAC490", "WAC033", "WAC034", "WAC292")

    /** Reads "IN 62", "RTCR" or "GENERAL", which gives null. */
    fun reference(code: String): Reference? {
        if (code == GENERAL) return null
        val parts = code.split(" ")
        val source = manuals[parts[0]] ?: rules[parts[0]] ?: named[parts[0]]
        require(source != null && parts.size <= 2) { "Unknown source $code" }
        return Reference(source, parts.getOrNull(1)?.toInt())
    }

    fun stateOf(code: String): String? = WASHINGTON.takeIf { code.substringBefore(" ") in stateOnly }
}
