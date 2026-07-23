package neqsim.process.equipment.reactor;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;
import neqsim.thermo.system.SystemInterface;

/**
 * General kinetic reaction model for plug flow and stirred tank reactors.
 *
 * <p>
 * Supports power-law, Langmuir-Hinshelwood-Hougen-Watson (LHHW), and reversible equilibrium rate expressions with
 * Arrhenius temperature dependence. Reaction stoichiometry and kinetic parameters are defined independently, allowing
 * flexible modeling of homogeneous and heterogeneous catalytic reactions.
 * </p>
 *
 * <p>
 * The rate constant follows the modified Arrhenius form:
 * </p>
 *
 * <p>
 * k(T) = A * T^n * exp(-Ea / (R*T))
 * </p>
 *
 * <p>
 * For power-law kinetics the volumetric rate is:
 * </p>
 *
 * <p>
 * r = k(T) * prod(Ci^alpha_i) for irreversible reactions
 * </p>
 *
 * <p>
 * r = k(T) * [prod(Ci^alpha_i) - prod(Cj^beta_j) / Keq(T)] for reversible reactions
 * </p>
 *
 * <p>
 * For LHHW kinetics:
 * </p>
 *
 * <p>
 * r = k(T) * (driving force) / (adsorption term)^m
 * </p>
 *
 * <p>
 * Usage example:
 * </p>
 *
 * <pre>
 * KineticReaction rxn = new KineticReaction("NH3 synthesis");
 * rxn.setRateType(KineticReaction.RateType.POWER_LAW);
 * rxn.addReactant("nitrogen", 1, 1.0);
 * rxn.addReactant("hydrogen", 3, 1.5);
 * rxn.addProduct("ammonia", 2);
 * rxn.setPreExponentialFactor(8.849e14);
 * rxn.setActivationEnergy(170000.0);
 * rxn.setHeatOfReaction(-92400.0);
 * </pre>
 *
 * @author esol
 * @version 1.0
 */
public class KineticReaction implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1001L;

    /**
     * Universal gas constant [J/(mol*K)].
     */
    private static final double R_GAS = 8.31446;

    /**
     * Rate expression type.
     */
    public enum RateType {

        /**
         * Power-law: r = k * prod(Ci^alpha_i).
         */
        POWER_LAW,
        /**
         * Langmuir-Hinshelwood-Hougen-Watson.
         */
        LHHW,
        /**
         * Equilibrium-limited (use GibbsReactor instead for full equilibrium).
         */
        EQUILIBRIUM
    }

    /**
     * Rate basis for heterogeneous vs homogeneous reactions.
     */
    public enum RateBasis {

        /**
         * mol/(m3_reactor * s) - homogeneous volume basis.
         */
        VOLUME,
        /**
         * mol/(kg_catalyst * s) - heterogeneous catalyst mass basis.
         */
        CATALYST_MASS,
        /**
         * mol/(m2_catalyst * s) - surface area basis.
         */
        CATALYST_AREA
    }

    /**
     * Name of this reaction.
     */
    private String name;

    /**
     * Rate expression type.
     */
    private RateType rateType = RateType.POWER_LAW;

    /**
     * Rate basis.
     */
    private RateBasis rateBasis = RateBasis.VOLUME;

    /**
     * Stoichiometric coefficients: negative for reactants, positive for products.
     */
    private Map<String, Double> stoichiometry = new LinkedHashMap<String, Double>();

    /**
     * Reaction orders (kinetic exponents) for reactants.
     */
    private Map<String, Double> reactionOrders = new LinkedHashMap<String, Double>();

    /**
     * Reaction orders for products (used in reversible reactions).
     */
    private Map<String, Double> productOrders = new LinkedHashMap<String, Double>();

    /**
     * Pre-exponential factor A in rate constant [units depend on rate law and basis].
     */
    private double preExponentialFactor = 1.0e10;

    /**
     * Activation energy Ea [J/mol].
     */
    private double activationEnergy = 100000.0;

    /**
     * Temperature exponent n in modified Arrhenius k = A * T^n * exp(-Ea/RT).
     */
    private double temperatureExponent = 0.0;

    /**
     * Heat of reaction [J/mol] based on stoichiometry of first reactant. Negative = exothermic.
     */
    private double heatOfReaction = 0.0;

    /**
     * Whether the reaction is reversible.
     */
    private boolean reversible = false;

    /**
     * Equilibrium constant correlation coefficients. ln(Keq) = eqCoeffs[0] + eqCoeffs[1]/T + eqCoeffs[2]*ln(T) +
     * eqCoeffs[3]*T.
     */
    private double[] eqCoeffs = new double[4];

    /**
     * LHHW adsorption terms: component name to [Ki, adsorption order].
     */
    private Map<String, double[]> adsorptionTerms = new LinkedHashMap<String, double[]>();

    /**
     * LHHW adsorption exponent m (denominator raised to power m).
     */
    private int adsorptionExponent = 1;

    /**
     * LHHW adsorption pre-exponential factor.
     */
    private double adsorptionPreExpFactor = 1.0;

    /**
     * LHHW adsorption activation energy [J/mol].
     */
    private double adsorptionActivationEnergy = 0.0;

    /**
     * Constructor for KineticReaction.
     *
     * @param name the reaction name
     */
    public KineticReaction(String name) {
        this.name = name;
    }

    public void addReactant(String componentName, double stoichCoeff, double order) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addProduct(String componentName, double stoichCoeff) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addProduct(String componentName, double stoichCoeff, double reverseOrder) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateRate(SystemInterface system, int phaseIndex) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateRateConstant(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateEquilibriumConstant(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Calculate power-law rate.
     *
     * @param system thermodynamic system
     * @param phaseIndex phase index
     * @param rateConstant pre-calculated k(T)
     * @param temperature temperature [K]
     * @return rate [units per rateBasis]
     */
    private double calculatePowerLawRate(SystemInterface system, int phaseIndex, double rateConstant, double temperature) {
        // Forward rate: k * prod(Ci^alpha_i)
        double forwardRate = rateConstant;
        for (Map.Entry<String, Double> entry : reactionOrders.entrySet()) {
            String comp = entry.getKey();
            double order = entry.getValue();
            double concentration = getConcentration(system, phaseIndex, comp);
            if (concentration <= 0.0 && order > 0.0) {
                return 0.0;
            }
            forwardRate *= Math.pow(Math.max(concentration, 0.0), order);
        }
        if (!reversible) {
            return forwardRate;
        }
        // Reverse rate: prod(Cj^beta_j) / Keq(T)
        double keq = calculateEquilibriumConstant(temperature);
        if (keq <= 0.0) {
            return forwardRate;
        }
        double reverseProduct = 1.0;
        for (Map.Entry<String, Double> entry : productOrders.entrySet()) {
            String comp = entry.getKey();
            double order = entry.getValue();
            double concentration = getConcentration(system, phaseIndex, comp);
            reverseProduct *= Math.pow(Math.max(concentration, 1e-30), order);
        }
        return forwardRate - rateConstant * reverseProduct / keq;
    }

    /**
     * Calculate LHHW rate.
     *
     * @param system thermodynamic system
     * @param phaseIndex phase index
     * @param rateConstant pre-calculated k(T)
     * @param temperature temperature [K]
     * @return LHHW rate
     */
    private double calculateLHHWRate(SystemInterface system, int phaseIndex, double rateConstant, double temperature) {
        // Numerator: same as power-law forward rate
        double numerator = rateConstant;
        for (Map.Entry<String, Double> entry : reactionOrders.entrySet()) {
            String comp = entry.getKey();
            double order = entry.getValue();
            double concentration = getConcentration(system, phaseIndex, comp);
            if (concentration <= 0.0 && order > 0.0) {
                return 0.0;
            }
            numerator *= Math.pow(Math.max(concentration, 0.0), order);
        }
        // Denominator: (1 + sum(Ki * Ci^ni))^m
        double denomSum = 1.0;
        double kAds = adsorptionPreExpFactor * Math.exp(-adsorptionActivationEnergy / (R_GAS * temperature));
        for (Map.Entry<String, double[]> entry : adsorptionTerms.entrySet()) {
            String comp = entry.getKey();
            // [Ki_factor, adsorption order]
            double[] params = entry.getValue();
            double concentration = getConcentration(system, phaseIndex, comp);
            denomSum += params[0] * kAds * Math.pow(Math.max(concentration, 0.0), params[1]);
        }
        double denominator = Math.pow(denomSum, adsorptionExponent);
        if (denominator < 1e-30) {
            denominator = 1e-30;
        }
        return numerator / denominator;
    }

    /**
     * Get molar concentration of a component in the specified phase.
     *
     * @param system thermodynamic system
     * @param phaseIndex phase index
     * @param componentName component name
     * @return concentration in mol/m3
     */
    private double getConcentration(SystemInterface system, int phaseIndex, String componentName) {
        if (!system.hasComponent(componentName)) {
            return 0.0;
        }
        try {
            double moleFraction = system.getPhase(phaseIndex).getComponent(componentName).getx();
            double molarDensity = system.getPhase(phaseIndex).getDensity("mol/m3");
            return moleFraction * molarDensity;
        } catch (Exception ex) {
            return 0.0;
        }
    }

    public double getStoichiometricCoefficient(String componentName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Double> getStoichiometry() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRateType(RateType rateType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public RateType getRateType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRateBasis(RateBasis rateBasis) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public RateBasis getRateBasis() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPreExponentialFactor(double preExponentialFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPreExponentialFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setActivationEnergy(double activationEnergy) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getActivationEnergy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTemperatureExponent(double temperatureExponent) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTemperatureExponent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHeatOfReaction(double heatOfReaction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHeatOfReaction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReversible(boolean reversible) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isReversible() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEquilibriumConstantCorrelation(double a, double b, double c, double d) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addAdsorptionTerm(String componentName, double kiFactor, double adsorptionOrder) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAdsorptionExponent(int exponent) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAdsorptionPreExpFactor(double factor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAdsorptionActivationEnergy(double energy) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getAdsorptionExponent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
