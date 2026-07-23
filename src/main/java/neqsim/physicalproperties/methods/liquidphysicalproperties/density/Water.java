/*
 * Water.java
 *
 * Created on 13. July 2022
 */
package neqsim.physicalproperties.methods.liquidphysicalproperties.density;

import java.util.HashMap;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.physicalproperties.methods.liquidphysicalproperties.LiquidPhysicalPropertyMethod;
import neqsim.physicalproperties.methods.methodinterface.DensityInterface;
import neqsim.physicalproperties.system.PhysicalProperties;
import neqsim.thermo.component.ComponentInterface;

/**
 * Water Density Calculation class for aqueous salt solutions using Labiberte/Cooper partial specific volumes.
 *
 * @author esol
 */
public class Water extends LiquidPhysicalPropertyMethod implements DensityInterface {

    private static final long serialVersionUID = 1000;

    static Logger logger = LogManager.getLogger(Water.class);

    // Store c0...c4 parameters for each salt in a map [saltName -> {c0, c1, c2, c3,
    // c4}].
    // Adjust or rename keys to match the component names in your model.
    private static final Map<String, double[]> saltParameters = new HashMap<>();

    static {
        // Example: these entries must match how your components are named
        // in the phase, and use the correct c0..c4 from your table:
        saltParameters.put("nacl", new double[] { -0.00433, 0.06471, 1.0166, 0.014624, 3315.6 });
        saltParameters.put("kcl", new double[] { -0.46782, 4.308, 2.378, 0.022044, 2714.0 });
        saltParameters.put("nabr", new double[] { 109.77, 513.04, 1.5454, 0.011019, 1618.1 });
        saltParameters.put("cacl2", new double[] { -0.63254, 0.93995, 4.2785, 0.048319, 3180.9 });
        saltParameters.put("hcoona", new double[] { 0.72701, 5.2872, 1.2768, 0.012640, 2554.3 });
        saltParameters.put("hcook", new double[] { 13.500, 5.6764, 0.12357, 0.0055267, 2181.9 });
        saltParameters.put("kbr", new double[] { -0.0034507, 0.41086, 3.0836, 0.037482, 3202.1 });
        saltParameters.put("hcoocs", new double[] { 30.138, 8.7212, 0.094231, 0.0063516, 2139.9 });
    }

    /**
     * Constructor for Water.
     *
     * @param liquidPhase a {@link neqsim.physicalproperties.system.PhysicalProperties} object
     */
    public Water(PhysicalProperties liquidPhase) {
        super(liquidPhase);
    }

    @Override
    public Water clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Calculates partial-volume contributions from neutral salts reconstructed from explicit ions.
     *
     * @param pairedMoles mutable array receiving the number of moles consumed for each ion component
     * @param totalMass total phase mass in kg
     * @param temperatureC phase temperature in degrees Celsius
     * @return sum of salt partial-volume contributions in m<sup>3</sup>/kg mixture
     */
    private double calcIonPairSaltPartialVolumes(double[] pairedMoles, double totalMass, double temperatureC) {
        if (totalMass <= 0.0) {
            return 0.0;
        }
        double partialVolume = 0.0;
        partialVolume += calcIonPairSaltPartialVolume("cacl2", "Ca++", "Cl-", 1.0, 2.0, pairedMoles, totalMass, temperatureC);
        partialVolume += calcIonPairSaltPartialVolume("nacl", "Na+", "Cl-", 1.0, 1.0, pairedMoles, totalMass, temperatureC);
        partialVolume += calcIonPairSaltPartialVolume("kcl", "K+", "Cl-", 1.0, 1.0, pairedMoles, totalMass, temperatureC);
        partialVolume += calcIonPairSaltPartialVolume("nabr", "Na+", "Br-", 1.0, 1.0, pairedMoles, totalMass, temperatureC);
        partialVolume += calcIonPairSaltPartialVolume("kbr", "K+", "Br-", 1.0, 1.0, pairedMoles, totalMass, temperatureC);
        return partialVolume;
    }

    /**
     * Adds one reconstructed ion-pair salt contribution to the mixture partial volume.
     *
     * @param saltKey key in the salt density-parameter map
     * @param cationName cation component name
     * @param anionName anion component name
     * @param cationStoic cation stoichiometric coefficient in the neutral salt formula
     * @param anionStoic anion stoichiometric coefficient in the neutral salt formula
     * @param pairedMoles mutable array receiving consumed component moles
     * @param totalMass total phase mass in kg
     * @param temperatureC phase temperature in degrees Celsius
     * @return salt partial-volume contribution in m<sup>3</sup>/kg mixture
     */
    private double calcIonPairSaltPartialVolume(String saltKey, String cationName, String anionName, double cationStoic, double anionStoic, double[] pairedMoles, double totalMass, double temperatureC) {
        double[] params = saltParameters.get(saltKey);
        if (params == null) {
            return 0.0;
        }
        int cationIndex = findComponentIndex(cationName);
        int anionIndex = findComponentIndex(anionName);
        if (cationIndex < 0 || anionIndex < 0) {
            return 0.0;
        }
        ComponentInterface cation = liquidPhase.getPhase().getComponent(cationIndex);
        ComponentInterface anion = liquidPhase.getPhase().getComponent(anionIndex);
        double cationMoles = cation.getNumberOfMolesInPhase() - pairedMoles[cationIndex];
        double anionMoles = anion.getNumberOfMolesInPhase() - pairedMoles[anionIndex];
        double formulaMoles = Math.min(cationMoles / cationStoic, anionMoles / anionStoic);
        if (formulaMoles <= 1.0e-30) {
            return 0.0;
        }
        pairedMoles[cationIndex] += cationStoic * formulaMoles;
        pairedMoles[anionIndex] += anionStoic * formulaMoles;
        double saltMass = formulaMoles * (cationStoic * cation.getMolarMass() + anionStoic * anion.getMolarMass());
        double wSalt = saltMass / totalMass;
        if (wSalt <= 0.0) {
            return 0.0;
        }
        return wSalt * calcPartialVolumeSalt(params, temperatureC, wSalt);
    }

    /**
     * Finds a component by NeqSim component name.
     *
     * @param componentName component name to find
     * @return component index, or {@code -1} if absent
     */
    private int findComponentIndex(String componentName) {
        int numComps = liquidPhase.getPhase().getNumberOfComponents();
        for (int i = 0; i < numComps; i++) {
            String name = liquidPhase.getPhase().getComponent(i).getComponentName();
            if (name != null && name.equals(componentName)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Calculate partial specific volume (in m^3/kg) for a given salt using Labiberte and Cooper's correlation.
     *
     * <p>
     * v_salt = ( w_i + c2 + c3*T ) / [ (c0*w_i + c1) * exp( 0.000001*(T + c4)^2 ) ]
     *
     * Here T is in °C and w_i is the mass fraction of the salt.
     * </p>
     *
     * @param params correlation parameters for the salt
     * @param temperatureC temperature in Celsius
     * @param wSalt mass fraction of the salt
     * @return partial specific volume in m^3/kg
     */
    private double calcPartialVolumeSalt(double[] params, double temperatureC, double wSalt) {
        double c0 = params[0];
        double c1 = params[1];
        double c2 = params[2];
        double c3 = params[3];
        double c4 = params[4];
        // Numerator
        double numerator = wSalt + c2 + c3 * temperatureC;
        // Denominator
        double denominator = (c0 * wSalt + c1) * Math.exp(1.0e-6 * Math.pow(temperatureC + c4, 2.0));
        // in m^3/kg if parameters are consistent
        return numerator / denominator;
    }

    /**
     * Estimate density for non-salt solutes using available pure component data.
     *
     * @param comp component to evaluate
     * @param temperatureK temperature [K]
     * @param pressureBar pressure [bar]
     * @return estimated density in kg/m^3 or {@code 0.0} if no estimate is available
     */
    private double estimateComponentDensity(ComponentInterface comp, double temperatureK, double pressureBar) {
        double density = 0.0;
        try {
            density = comp.getNormalLiquidDensity("kg/m3");
        } catch (Exception ex) {
            logger.debug("Normal liquid density not available for component {}", comp.getName(), ex);
        }
        if (density > 0.0) {
            return density;
        }
        density = estimatePolarSolventDensity(comp.getName(), temperatureK);
        if (density > 0.0) {
            return density;
        }
        // fall back to using pure water density as a last resort for polar solvents
        if (isPolarSolventFallback(comp.getName())) {
            return calculatePureWaterDensity(temperatureK, pressureBar);
        }
        return 0.0;
    }

    private boolean isPolarSolventFallback(String componentName) {
        String name = normalizeComponentName(componentName);
        return name.equals("meg") || name.equals("deg") || name.equals("teg") || name.equals("methanol") || name.equals("ethanol");
    }

    private String normalizeComponentName(String componentName) {
        return componentName == null ? "" : componentName.toLowerCase().replaceAll("[^a-z0-9]", "");
    }

    private double estimatePolarSolventDensity(String componentName, double temperatureK) {
        // 20 °C reference
        final double tref = 293.15;
        final double deltaT = temperatureK - tref;
        String name = normalizeComponentName(componentName);
        double rhoRef;
        // volumetric thermal expansion coefficient [1/K]
        double alpha;
        switch(name) {
            case "meg":
            case "monoethyleneglycol":
            case "ethyleneglycol":
                rhoRef = 1113.2;
                alpha = 5.4e-4;
                break;
            case "deg":
            case "diethyleneglycol":
                rhoRef = 1118.0;
                alpha = 5.0e-4;
                break;
            case "teg":
            case "triethyleneglycol":
                rhoRef = 1125.0;
                alpha = 4.5e-4;
                break;
            case "methanol":
                rhoRef = 791.8;
                alpha = 1.20e-3;
                break;
            case "ethanol":
                rhoRef = 789.3;
                alpha = 1.10e-3;
                break;
            default:
                return 0.0;
        }
        double denom = 1.0 + alpha * deltaT;
        if (denom <= 0.0) {
            return 0.0;
        }
        return rhoRef / denom;
    }

    public static double calculatePureWaterDensity(double temperatureK, double pressureBar) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
