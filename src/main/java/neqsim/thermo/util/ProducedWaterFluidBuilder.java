package neqsim.thermo.util;

import java.util.LinkedHashMap;
import java.util.Map;
import neqsim.thermo.system.SystemElectrolyteCPAstatoil;
import neqsim.thermo.system.SystemInterface;

/**
 * Factory class for creating produced water thermodynamic systems with the Electrolyte-CPA EOS.
 *
 * <p>
 * This builder eliminates common user errors when configuring electrolyte CPA systems:
 * </p>
 * <ul>
 * <li>Automatically selects SystemElectrolyteCPAstatoil with mixing rule 10</li>
 * <li>Automatically calls chemicalReactionInit() — prevents silently wrong results</li>
 * <li>Provides preset produced water compositions (seawater, formation water, etc.)</li>
 * <li>Converts TDS (mg/L) to component mole fractions</li>
 * <li>Validates ion charge balance</li>
 * </ul>
 *
 * @author Copilot
 * @version 1.0
 */
public class ProducedWaterFluidBuilder {

    /**
     * Molar mass of NaCl in g/mol.
     */
    private static final double MW_NACL = 58.44;

    /**
     * Molar mass of Na+ in g/mol.
     */
    private static final double MW_NA = 22.99;

    /**
     * Molar mass of Cl- in g/mol.
     */
    private static final double MW_CL = 35.45;

    /**
     * Molar mass of Ca++ in g/mol.
     */
    private static final double MW_CA = 40.08;

    /**
     * Molar mass of Mg++ in g/mol.
     */
    private static final double MW_MG = 24.31;

    /**
     * Molar mass of HCO3- in g/mol.
     */
    private static final double MW_HCO3 = 61.02;

    /**
     * Molar mass of SO4-- in g/mol.
     */
    private static final double MW_SO4 = 96.07;

    /**
     * Molar mass of K+ (approximated as Na+ for simplicity).
     */
    private static final double MW_K = 39.10;

    /**
     * Molar mass of water in g/mol.
     */
    private static final double MW_WATER = 18.015;

    /**
     * Density of water at standard conditions in g/L.
     */
    private static final double WATER_DENSITY_G_PER_L = 1000.0;

    /**
     * Private constructor to prevent instantiation.
     */
    private ProducedWaterFluidBuilder() {
    }

    public static SystemInterface createFromTDS(double temperatureK, double pressureBara, double tds, double waterMoleFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static SystemInterface createFromType(double temperatureK, double pressureBara, String waterType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static SystemInterface createFromIons(double temperatureK, double pressureBara, Map<String, Double> ionConcentrations) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static SystemInterface addGasToWater(SystemInterface system, Map<String, Double> gasComposition, double gasToWaterMoleRatio) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Configures the system with the correct mixing rule, database, and chemical reactions.
     *
     * @param system the system to configure
     */
    private static void configureSystem(SystemInterface system) {
        system.setMultiPhaseCheck(true);
        system.chemicalReactionInit();
        system.createDatabase(true);
        system.setMixingRule(10);
        system.init(0);
    }

    /**
     * Returns the preset ionic composition for a given water type as mole fractions.
     *
     * @param waterType the water type identifier
     * @return map of component name to mole fraction
     * @throws IllegalArgumentException if waterType is not recognized
     */
    private static Map<String, Double> getPresetComposition(String waterType) {
        Map<String, Double> comp = new LinkedHashMap<String, Double>();
        if ("condensed_water".equals(waterType)) {
            comp.put("water", 1.0);
        } else if ("brackish".equals(waterType)) {
            // ~5000 mg/L NaCl
            comp.put("water", 0.997);
            comp.put("Na+", 0.0015);
            comp.put("Cl-", 0.0015);
        } else if ("seawater".equals(waterType)) {
            // ~35000 mg/L: Na+ 10770, Cl- 19350, Mg++ 1290, Ca++ 412, SO4-- 2710, HCO3- 142
            // ~55.5
            double waterMoles = WATER_DENSITY_G_PER_L / MW_WATER;
            // g/L to mol/L
            double naMoles = 10.770 / MW_NA;
            double clMoles = 19.350 / MW_CL;
            double mgMoles = 1.290 / MW_MG;
            double caMoles = 0.412 / MW_CA;
            double so4Moles = 2.710 / MW_SO4;
            double hco3Moles = 0.142 / MW_HCO3;
            double total = waterMoles + naMoles + clMoles + mgMoles + caMoles + so4Moles + hco3Moles;
            comp.put("water", waterMoles / total);
            comp.put("Na+", naMoles / total);
            comp.put("Cl-", clMoles / total);
            comp.put("Mg++", mgMoles / total);
            comp.put("Ca++", caMoles / total);
            comp.put("SO4--", so4Moles / total);
            comp.put("HCO3-", hco3Moles / total);
        } else if ("formation_low".equals(waterType)) {
            // ~50000 mg/L NaCl-dominated
            double waterMoles = WATER_DENSITY_G_PER_L / MW_WATER;
            // 50 g/L
            double naclMoles = 50.0 / MW_NACL;
            double total = waterMoles + 2.0 * naclMoles;
            comp.put("water", waterMoles / total);
            comp.put("Na+", naclMoles / total);
            comp.put("Cl-", naclMoles / total);
        } else if ("formation_high".equals(waterType)) {
            // ~150000 mg/L NaCl-dominated
            double waterMoles = WATER_DENSITY_G_PER_L / MW_WATER;
            // 150 g/L
            double naclMoles = 150.0 / MW_NACL;
            double total = waterMoles + 2.0 * naclMoles;
            comp.put("water", waterMoles / total);
            comp.put("Na+", naclMoles / total);
            comp.put("Cl-", naclMoles / total);
        } else {
            throw new IllegalArgumentException("Unknown water type: " + waterType + ". Valid types: condensed_water, brackish, seawater, formation_low, formation_high");
        }
        return comp;
    }

    /**
     * Returns the molar mass of a given ion in g/mol.
     *
     * @param ionName the ion name (e.g., "Na+", "Cl-", "Ca++")
     * @return molar mass in g/mol
     * @throws IllegalArgumentException if ion is not recognized
     */
    private static double getIonMolarMass(String ionName) {
        if ("Na+".equals(ionName)) {
            return MW_NA;
        }
        if ("Cl-".equals(ionName)) {
            return MW_CL;
        }
        if ("Ca++".equals(ionName)) {
            return MW_CA;
        }
        if ("Mg++".equals(ionName)) {
            return MW_MG;
        }
        if ("HCO3-".equals(ionName)) {
            return MW_HCO3;
        }
        if ("SO4--".equals(ionName)) {
            return MW_SO4;
        }
        if ("K+".equals(ionName)) {
            return MW_K;
        }
        if ("Sr++".equals(ionName)) {
            return 87.62;
        }
        if ("Ba++".equals(ionName)) {
            return 137.33;
        }
        if ("Fe++".equals(ionName)) {
            return 55.845;
        }
        throw new IllegalArgumentException("Unknown ion: " + ionName + ". Supported: Na+, Cl-, Ca++, Mg++, HCO3-, SO4--, K+, Sr++, Ba++, Fe++");
    }
}
