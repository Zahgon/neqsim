package neqsim.thermo.util.amines;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.physicalproperties.system.PhysicalPropertyModel;
import neqsim.thermo.system.SystemElectrolyteCPAstatoil;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * Convenience wrapper for creating and configuring amine thermodynamic systems.
 *
 * <p>
 * Provides a simplified API for setting up MEA, DEA, MDEA, and aMDEA (activated MDEA with piperazine) systems with
 * proper components, reactions, mixing rules, and physical property models. This replaces the simplistic Kent-Eisenberg
 * approach with a rigorous electrolyte-CPA model that supports:
 * </p>
 * <ul>
 * <li>VLE with speciation (molecular and ionic species)</li>
 * <li>Heat of reaction from the thermodynamic model</li>
 * <li>Viscosity via Weiland et al. (1998) correlations for loaded solutions</li>
 * <li>CO2 and H2S acid gas absorption</li>
 * </ul>
 *
 * <p>
 * Supported amine systems and their components:
 * </p>
 *
 * <table>
 * <caption>Amine systems and their required components</caption>
 * <tr>
 * <th>Amine</th>
 * <th>Neutral</th>
 * <th>Protonated</th>
 * <th>Carbamate</th>
 * <th>Max Loading</th>
 * </tr>
 * <tr>
 * <td>MEA</td>
 * <td>MEA</td>
 * <td>MEA+</td>
 * <td>MEACOO-</td>
 * <td>0.5</td>
 * </tr>
 * <tr>
 * <td>DEA</td>
 * <td>DEA</td>
 * <td>DEA+</td>
 * <td>DEACOO-</td>
 * <td>0.5</td>
 * </tr>
 * <tr>
 * <td>MDEA</td>
 * <td>MDEA</td>
 * <td>MDEA+</td>
 * <td>(none)</td>
 * <td>1.0</td>
 * </tr>
 * <tr>
 * <td>aMDEA</td>
 * <td>MDEA, Piperazine</td>
 * <td>MDEA+, Piperazine+</td>
 * <td>PZCOO-</td>
 * <td>1.0</td>
 * </tr>
 * </table>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class AmineSystem implements java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(AmineSystem.class);

    /**
     * Supported amine types.
     */
    public enum AmineType {

        /**
         * Monoethanolamine (primary amine, fast kinetics, high heat of absorption).
         */
        MEA,
        /**
         * Diethanolamine (secondary amine, moderate kinetics).
         */
        DEA,
        /**
         * Methyldiethanolamine (tertiary amine, low heat, high capacity).
         */
        MDEA,
        /**
         * Activated MDEA (MDEA + Piperazine blend, combines fast kinetics with high capacity).
         */
        AMDEA
    }

    /**
     * Common ionic species required for all amine systems.
     */
    private static final List<String> COMMON_IONS = Collections.unmodifiableList(Arrays.asList("H3O+", "OH-", "HCO3-", "CO3--"));

    /**
     * Map of amine type to their required species (neutral amine, ions, carbamate).
     */
    private static final Map<AmineType, List<String>> AMINE_SPECIES;

    static {
        Map<AmineType, List<String>> map = new HashMap<AmineType, List<String>>();
        map.put(AmineType.MEA, Arrays.asList("MEA", "MEA+", "MEACOO-"));
        map.put(AmineType.DEA, Arrays.asList("DEA", "DEA+", "DEACOO-"));
        map.put(AmineType.MDEA, Arrays.asList("MDEA", "MDEA+"));
        map.put(AmineType.AMDEA, Arrays.asList("MDEA", "MDEA+", "Piperazine", "Piperazine+", "PZCOO-"));
        AMINE_SPECIES = Collections.unmodifiableMap(map);
    }

    private SystemInterface system;

    private AmineType amineType;

    // Kelvin
    private double temperature;

    // bara
    private double pressure;

    private double amineMolFraction;

    private double co2MolFraction;

    private double h2sMolFraction;

    private double waterMolFraction;

    private double piperazineMolFraction;

    private double amineMassFraction;

    private double co2Loading;

    private boolean hasH2S = false;

    private boolean initialized = false;

    private AmineHeatOfAbsorption heatCalc;

    /**
     * Creates an amine system with default conditions (40 C, 1.01325 bara).
     *
     * @param amineType the type of amine to use
     */
    public AmineSystem(AmineType amineType) {
        this(amineType, 273.15 + 40.0, 1.01325);
    }

    /**
     * Creates an amine system at specified conditions.
     *
     * @param amineType the type of amine to use
     * @param temperatureK temperature in Kelvin
     * @param pressureBara pressure in bara
     */
    public AmineSystem(AmineType amineType, double temperatureK, double pressureBara) {
        this.amineType = amineType;
        this.temperature = temperatureK;
        this.pressure = pressureBara;
        this.heatCalc = new AmineHeatOfAbsorption();
        configureHeatCalcType();
    }

    /**
     * Configures the AmineHeatOfAbsorption calculator for the current amine type.
     */
    private void configureHeatCalcType() {
        switch(amineType) {
            case MEA:
                heatCalc.setAmineType(AmineHeatOfAbsorption.AmineType.MEA);
                break;
            case DEA:
                heatCalc.setAmineType(AmineHeatOfAbsorption.AmineType.DEA);
                break;
            case MDEA:
                heatCalc.setAmineType(AmineHeatOfAbsorption.AmineType.MDEA);
                break;
            case AMDEA:
                heatCalc.setAmineType(AmineHeatOfAbsorption.AmineType.AMDEA);
                break;
            default:
                heatCalc.setAmineType(AmineHeatOfAbsorption.AmineType.MEA);
        }
    }

    public void setAmineConcentration(double massFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCO2Loading(double loading) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setH2SLoading(double loading) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPiperazineConcentration(double massFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SystemInterface createSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Gets the initial mole fraction for a given component based on the system configuration.
     *
     * @param componentName the name of the component
     * @return the initial mole fraction
     */
    private double getInitialMolFraction(String componentName) {
        switch(amineType) {
            case MEA:
                if ("MEA".equals(componentName)) {
                    return amineMolFraction;
                }
                break;
            case DEA:
                if ("DEA".equals(componentName)) {
                    return amineMolFraction;
                }
                break;
            case MDEA:
                if ("MDEA".equals(componentName)) {
                    return amineMolFraction;
                }
                break;
            case AMDEA:
                if ("MDEA".equals(componentName)) {
                    return amineMolFraction;
                }
                if ("Piperazine".equals(componentName)) {
                    return piperazineMolFraction;
                }
                break;
            default:
                break;
        }
        // Ions start at trace amounts
        return 1.0e-20;
    }

    public SystemInterface runTPflash() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcBubblePointPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCO2PartialPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Maps the configured amine type to the {@link AmineKentEisenberg.AmineType} used by the solubility correlation.
     * Activated MDEA is treated as MDEA for the purpose of the screening correlation (the piperazine kinetic enhancement
     * does not alter the equilibrium solubility floor).
     *
     * @return the corresponding Kent-Eisenberg amine type
     */
    private AmineKentEisenberg.AmineType mapToKentEisenbergType() {
        switch(amineType) {
            case MEA:
                return AmineKentEisenberg.AmineType.MEA;
            case DEA:
                return AmineKentEisenberg.AmineType.DEA;
            case MDEA:
            case AMDEA:
            default:
                return AmineKentEisenberg.AmineType.MDEA;
        }
    }

    public double getCO2PartialPressureRigorous() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getpH() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHeatOfAbsorptionCO2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHeatOfAbsorptionH2S() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalHeatReleased() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SystemInterface getSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AmineType getAmineType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public AmineHeatOfAbsorption getHeatCalculator() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Gets the molar mass of the primary amine.
     *
     * @return molar mass in g/mol
     */
    private double getAmineMolarMass() {
        switch(amineType) {
            case MEA:
                return 61.08;
            case DEA:
                return 105.14;
            case MDEA:
                return 119.16;
            case AMDEA:
                // MDEA is the primary amine
                return 119.16;
            default:
                return 119.16;
        }
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
