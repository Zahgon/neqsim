package neqsim.process.equipment.reactor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.GsonBuilder;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkEos;

/**
 * Fermentation reactor with Monod and Contois kinetics for bio-chemical conversion.
 *
 * <p>
 * Extends {@link Fermenter} with mechanistic kinetic models (Monod, Contois) for microbial growth, substrate
 * consumption, and product formation. Supports substrate inhibition, product inhibition, and fed-batch operation modes.
 * Suitable for modelling ethanol fermentation, organic acid production, and other biofuel/bioproduct pathways.
 * </p>
 *
 * <h2>Kinetic Models</h2>
 *
 * <table>
 * <caption>Supported kinetic model types</caption>
 * <tr>
 * <th>Model</th>
 * <th>Equation</th>
 * <th>Typical Use</th>
 * </tr>
 * <tr>
 * <td>MONOD</td>
 * <td>mu = muMax * S / (Ks + S)</td>
 * <td>Dilute substrates, wastewater</td>
 * </tr>
 * <tr>
 * <td>CONTOIS</td>
 * <td>mu = muMax * S / (Ksx * X + S)</td>
 * <td>High-solids, solid-state fermentation</td>
 * </tr>
 * <tr>
 * <td>SUBSTRATE_INHIBITED</td>
 * <td>mu = muMax * S / (Ks + S + S^2/Ki)</td>
 * <td>High-concentration substrates</td>
 * </tr>
 * <tr>
 * <td>PRODUCT_INHIBITED</td>
 * <td>mu = muMax * S / (Ks + S) * (1 - P/Pmax)^n</td>
 * <td>Ethanol fermentation</td>
 * </tr>
 * </table>
 *
 * <h2>Operation Modes</h2>
 * <ul>
 * <li><b>CONTINUOUS</b> - steady-state CSTR with constant dilution rate</li>
 * <li><b>BATCH</b> - closed system, time-integrated kinetics</li>
 * <li><b>FED_BATCH</b> - batch with periodic substrate feeding</li>
 * </ul>
 *
 * <p>
 * Usage example:
 * </p>
 *
 * <pre>
 * FermentationReactor reactor = new FermentationReactor("EtOH-R1");
 * reactor.setKineticModel(FermentationReactor.KineticModel.PRODUCT_INHIBITED);
 * reactor.setOperationMode(FermentationReactor.OperationMode.CONTINUOUS);
 * reactor.setMaxSpecificGrowthRate(0.40); // 1/hr
 * reactor.setMonodConstant(2.0); // g/L
 * reactor.setYieldBiomass(0.05); // g cells / g substrate
 * reactor.setYieldProduct(0.46); // g ethanol / g glucose (stoichiometric ~0.51)
 * reactor.setProductInhibitionConcentration(90.0); // g/L
 * reactor.setSubstrateConcentration(180.0); // g/L glucose
 * reactor.setBiomassConcentration(2.0); // g/L inoculum
 * reactor.setVesselVolume(200.0); // m3
 * reactor.setResidenceTime(48.0, "hr");
 * reactor.setReactorTemperature(32.0, "C");
 * reactor.run();
 *
 * double substrateConversion = reactor.getSubstrateConversion();
 * double productConcentration = reactor.getProductConcentrationGPerL();
 * double productivity = reactor.getProductivity();
 * </pre>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class FermentationReactor extends Fermenter {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1003L;

    /**
     * Logger instance.
     */
    private static final Logger logger = LogManager.getLogger(FermentationReactor.class);

    /**
     * Kinetic model type enumeration.
     */
    public enum KineticModel {

        /**
         * Classic Monod kinetics: mu = muMax * S / (Ks + S).
         */
        MONOD,
        /**
         * Contois kinetics: mu = muMax * S / (Ksx * X + S).
         */
        CONTOIS,
        /**
         * Substrate-inhibited Monod: mu = muMax * S / (Ks + S + S^2/Ki).
         */
        SUBSTRATE_INHIBITED,
        /**
         * Product-inhibited Monod: mu = muMax * S / (Ks + S) * (1 - P/Pmax)^n.
         */
        PRODUCT_INHIBITED
    }

    /**
     * Operation mode enumeration.
     */
    public enum OperationMode {

        /**
         * Continuous steady-state CSTR.
         */
        CONTINUOUS,
        /**
         * Batch fermentation.
         */
        BATCH,
        /**
         * Fed-batch with periodic substrate addition.
         */
        FED_BATCH
    }

    // ── Kinetic parameters ──
    /**
     * Selected kinetic model.
     */
    private KineticModel kineticModel = KineticModel.MONOD;

    /**
     * Operation mode.
     */
    private OperationMode operationMode = OperationMode.CONTINUOUS;

    /**
     * Maximum specific growth rate in 1/hr.
     */
    private double muMax = 0.30;

    /**
     * Monod half-saturation constant (Ks) in g/L.
     */
    private double monodConstant = 1.0;

    /**
     * Contois constant (Ksx) in g substrate / g biomass, used with CONTOIS model.
     */
    private double contoisConstant = 5.0;

    /**
     * Substrate inhibition constant (Ki) in g/L, used with SUBSTRATE_INHIBITED model.
     */
    private double substrateInhibitionConstant = 150.0;

    /**
     * Product inhibition concentration (Pmax) in g/L, used with PRODUCT_INHIBITED model.
     */
    private double productInhibitionConcentration = 100.0;

    /**
     * Product inhibition exponent, used with PRODUCT_INHIBITED model.
     */
    private double productInhibitionExponent = 1.0;

    // ── Yield coefficients ──
    /**
     * Biomass yield (g cells / g substrate consumed).
     */
    private double yieldBiomass = 0.10;

    /**
     * Product yield (g product / g substrate consumed).
     */
    private double yieldProduct = 0.45;

    /**
     * Maintenance coefficient (g substrate / (g cells * hr)).
     */
    private double maintenanceCoeff = 0.01;

    // ── Operating conditions ──
    /**
     * Initial / feed substrate concentration in g/L.
     */
    private double substrateConcentration = 100.0;

    /**
     * Initial / feed biomass concentration in g/L.
     */
    private double biomassConcentration = 1.0;

    /**
     * Initial product concentration in g/L.
     */
    private double initialProductConcentration = 0.0;

    // ── Fed-batch configuration ──
    /**
     * Feeding rate in L/hr for fed-batch mode.
     */
    private double feedingRate = 0.0;

    /**
     * Feed substrate concentration in g/L for fed-batch mode.
     */
    private double feedSubstrateConcentration = 300.0;

    /**
     * Batch time in hours for BATCH and FED_BATCH modes.
     */
    private double batchTime = 48.0;

    // ── Product stream configuration ──
    /**
     * Name of the main fermentation product for NeqSim component mapping.
     */
    private String productComponentName = "ethanol";

    /**
     * Name of the substrate component for NeqSim component mapping.
     */
    private String substrateComponentName = "n-hexane";

    /**
     * Name of the gas product component.
     */
    private String gasProductName = "CO2";

    /**
     * Gas product yield per substrate consumed (mol gas / mol substrate).
     */
    private double gasYieldMolPerMol = 2.0;

    // ── Output streams ──
    /**
     * Liquid product outlet stream.
     */
    private StreamInterface liquidOutStream;

    /**
     * Gas product outlet stream (CO2, etc.).
     */
    private StreamInterface gasOutStream;

    // ── Results ──
    /**
     * Final biomass concentration in g/L.
     */
    private double finalBiomassConc = 0.0;

    /**
     * Final substrate concentration in g/L.
     */
    private double finalSubstrateConc = 0.0;

    /**
     * Final product concentration in g/L.
     */
    private double finalProductConc = 0.0;

    /**
     * Substrate conversion (0-1).
     */
    private double substrateConversion = 0.0;

    /**
     * Specific growth rate achieved in 1/hr.
     */
    private double specificGrowthRate = 0.0;

    /**
     * Volumetric productivity in g/(L*hr).
     */
    private double productivity = 0.0;

    /**
     * Total substrate consumed in kg/hr.
     */
    private double substrateConsumedKgPerHr = 0.0;

    /**
     * Total product formed in kg/hr.
     */
    private double productFormedKgPerHr = 0.0;

    /**
     * Whether the reactor has been run.
     */
    private boolean hasRun = false;

    /**
     * Creates a fermentation reactor with the given name.
     *
     * @param name equipment name
     */
    public FermentationReactor(String name) {
        super(name);
        setAerobic(false);
        setIsothermal(true);
    }

    /**
     * Creates a fermentation reactor with inlet stream.
     *
     * @param name equipment name
     * @param inletStream feed stream
     */
    public FermentationReactor(String name, StreamInterface inletStream) {
        super(name, inletStream);
        setAerobic(false);
        setIsothermal(true);
    }

    // ── Kinetic model configuration ──
    public void setKineticModel(KineticModel model) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public KineticModel getKineticModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOperationMode(OperationMode mode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public OperationMode getOperationMode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxSpecificGrowthRate(double muMax) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxSpecificGrowthRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMonodConstant(double ks) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMonodConstant() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setContoisConstant(double ksx) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getContoisConstant() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSubstrateInhibitionConstant(double ki) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSubstrateInhibitionConstant() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setProductInhibitionConcentration(double pmax) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getProductInhibitionConcentration() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setProductInhibitionExponent(double n) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getProductInhibitionExponent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ── Yield configuration ──
    public void setYieldBiomass(double yxs) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getYieldBiomass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setYieldProduct(double yps) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getYieldProduct() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMaintenanceCoefficient(double ms) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMaintenanceCoefficient() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ── Operating conditions ──
    public void setSubstrateConcentration(double concGPerL) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSubstrateConcentration() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBiomassConcentration(double concGPerL) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBiomassConcentration() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInitialProductConcentration(double concGPerL) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ── Fed-batch configuration ──
    public void setFeedingRate(double rateL_hr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFeedSubstrateConcentration(double concGPerL) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBatchTime(double hours) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBatchTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ── Component mapping ──
    public void setProductComponentName(String componentName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getProductComponentName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSubstrateComponentName(String componentName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSubstrateComponentName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGasProductName(String componentName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGasYieldMolPerMol(double yieldMolPerMol) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ── Results access ──
    public StreamInterface getLiquidOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getGasOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFinalBiomassConcentration() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFinalSubstrateConcentration() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getProductConcentrationGPerL() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSubstrateConversion() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSpecificGrowthRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getProductivity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSubstrateConsumedKgPerHr() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getProductFormedKgPerHr() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public List<StreamInterface> getOutletStreams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double computeGrowthRate(double s, double x, double p) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Runs continuous CSTR simulation solving steady-state mass balances.
     *
     * @param id UUID for this run
     * @param volL reactor volume in liters
     */
    private void runContinuous(UUID id, double volL) {
        // hours
        double tau = getResidenceTime();
        // 1/hr
        double dilutionRate = 1.0 / tau;
        // Iterative solver: find steady-state S, X, P
        double s = substrateConcentration;
        double x = biomassConcentration;
        double p = initialProductConcentration;
        for (int iter = 0; iter < 200; iter++) {
            double mu = computeGrowthRate(s, x, p);
            // CSTR steady-state: D*X = mu*X => mu = D (at steady state)
            // Substrate balance: D*(S0 - S) = mu*X/Yxs + ms*X
            // Product balance: D*(P0 - P) = -yieldProduct * (mu*X/Yxs + ms*X) (product mass balance)
            // Solve for S from mu = D condition
            double sNew = solveSteadyStateSubstrate(dilutionRate);
            if (sNew < 0 || sNew > substrateConcentration) {
                // Washout condition: D > muMax, no conversion
                finalSubstrateConc = substrateConcentration;
                finalBiomassConc = 0.0;
                finalProductConc = 0.0;
                substrateConversion = 0.0;
                specificGrowthRate = 0.0;
                break;
            }
            double substrateConsumedPerL = substrateConcentration - sNew;
            double xNew = yieldBiomass * substrateConsumedPerL / (1.0 + maintenanceCoeff * tau);
            double pNew = initialProductConcentration + yieldProduct * substrateConsumedPerL;
            if (Math.abs(sNew - s) < 1e-8) {
                s = sNew;
                x = xNew;
                p = pNew;
                break;
            }
            s = sNew;
            x = xNew;
            p = pNew;
        }
        finalSubstrateConc = Math.max(0.0, s);
        finalBiomassConc = Math.max(0.0, x);
        finalProductConc = Math.max(0.0, p);
        substrateConversion = substrateConcentration > 0 ? 1.0 - finalSubstrateConc / substrateConcentration : 0.0;
        specificGrowthRate = computeGrowthRate(finalSubstrateConc, finalBiomassConc, finalProductConc);
        productivity = tau > 0 ? finalProductConc / tau : 0.0;
        // Mass flows
        double volumetricFlowLPerHr = volL / Math.max(1e-10, tau);
        substrateConsumedKgPerHr = (substrateConcentration - finalSubstrateConc) * volumetricFlowLPerHr / 1000.0;
        productFormedKgPerHr = finalProductConc * volumetricFlowLPerHr / 1000.0;
        buildOutputStreams(id, volumetricFlowLPerHr);
    }

    /**
     * Runs batch or fed-batch simulation using time integration.
     *
     * @param id UUID for this run
     * @param volL reactor volume in liters
     */
    private void runBatch(UUID id, double volL) {
        // time step in hours
        double dt = 0.05;
        int steps = (int) Math.ceil(batchTime / dt);
        double s = substrateConcentration;
        double x = biomassConcentration;
        double p = initialProductConcentration;
        double v = volL;
        for (int i = 0; i < steps; i++) {
            double mu = computeGrowthRate(s, x, p);
            // Growth
            double dxdt = mu * x;
            // Substrate consumption
            double dsdt = -(mu / Math.max(1e-10, yieldBiomass)) * x - maintenanceCoeff * x;
            // Product formation
            double dpdt = yieldProduct * (mu / Math.max(1e-10, yieldBiomass)) * x;
            // Fed-batch feeding
            if (operationMode == OperationMode.FED_BATCH && feedingRate > 0) {
                double feedFrac = feedingRate / Math.max(1e-10, v);
                dsdt += feedFrac * (feedSubstrateConcentration - s);
                dxdt -= feedFrac * x;
                dpdt -= feedFrac * p;
                v += feedingRate * dt;
            }
            s = Math.max(0.0, s + dsdt * dt);
            x = Math.max(0.0, x + dxdt * dt);
            p = Math.max(0.0, p + dpdt * dt);
            if (s <= 0.0) {
                break;
            }
        }
        finalSubstrateConc = s;
        finalBiomassConc = x;
        finalProductConc = p;
        substrateConversion = substrateConcentration > 0 ? 1.0 - finalSubstrateConc / substrateConcentration : 0.0;
        specificGrowthRate = computeGrowthRate(finalSubstrateConc, finalBiomassConc, finalProductConc);
        productivity = batchTime > 0 ? finalProductConc / batchTime : 0.0;
        substrateConsumedKgPerHr = (substrateConcentration - finalSubstrateConc) * volL / (1000.0 * batchTime);
        productFormedKgPerHr = finalProductConc * volL / (1000.0 * batchTime);
        double volumetricFlowLPerHr = volL / Math.max(1e-10, batchTime);
        buildOutputStreams(id, volumetricFlowLPerHr);
    }

    /**
     * Solves for steady-state substrate concentration in CSTR from kinetic model.
     *
     * @param dilutionRate dilution rate in 1/hr (= 1/tau)
     * @return steady-state substrate concentration in g/L
     */
    private double solveSteadyStateSubstrate(double dilutionRate) {
        // At steady state mu = D, solve for S
        switch(kineticModel) {
            case CONTOIS:
                // D = muMax * S / (Ksx * X + S), but X depends on S - use iterative
                return solveIterative(dilutionRate);
            case SUBSTRATE_INHIBITED:
                // D = muMax * S / (Ks + S + S^2/Ki) - quadratic
                return solveSubstrateInhibited(dilutionRate);
            case PRODUCT_INHIBITED:
                return solveIterative(dilutionRate);
            case MONOD:
            default:
                // D = muMax * S / (Ks + S) => S = Ks * D / (muMax - D)
                if (dilutionRate >= muMax) {
                    // washout
                    return substrateConcentration;
                }
                return monodConstant * dilutionRate / (muMax - dilutionRate);
        }
    }

    /**
     * Solves substrate-inhibited kinetics for steady-state S.
     *
     * @param d dilution rate
     * @return steady-state substrate concentration
     */
    private double solveSubstrateInhibited(double d) {
        // d = muMax * S / (Ks + S + S^2/Ki)
        // d*(Ks + S + S^2/Ki) = muMax * S
        // d*Ks + d*S + d*S^2/Ki = muMax * S
        // d*S^2/Ki + (d - muMax)*S + d*Ks = 0
        double a = d / substrateInhibitionConstant;
        double b = d - muMax;
        double c = d * monodConstant;
        double disc = b * b - 4.0 * a * c;
        if (disc < 0 || a == 0) {
            // washout
            return substrateConcentration;
        }
        double s1 = (-b - Math.sqrt(disc)) / (2.0 * a);
        double s2 = (-b + Math.sqrt(disc)) / (2.0 * a);
        // Return the smaller positive root
        if (s1 > 0 && s1 < substrateConcentration) {
            return s1;
        }
        if (s2 > 0 && s2 < substrateConcentration) {
            return s2;
        }
        return substrateConcentration;
    }

    /**
     * Iterative solver for steady-state substrate in complex kinetic models.
     *
     * @param d dilution rate
     * @return steady-state substrate concentration
     */
    private double solveIterative(double d) {
        double s = substrateConcentration * 0.5;
        double x = biomassConcentration;
        double p = initialProductConcentration;
        for (int iter = 0; iter < 500; iter++) {
            double subConsumed = substrateConcentration - s;
            x = yieldBiomass * subConsumed / (1.0 + maintenanceCoeff / Math.max(1e-10, d));
            p = initialProductConcentration + yieldProduct * subConsumed;
            double mu = computeGrowthRate(s, Math.max(0.001, x), p);
            double error = mu - d;
            if (Math.abs(error) < 1e-10) {
                break;
            }
            // Bisection: if mu > D, S is too high; if mu < D, S is too low
            // Simple Newton-like step
            double sNew = s - error * s / Math.max(1e-10, mu) * 0.5;
            sNew = Math.max(0.0, Math.min(substrateConcentration, sNew));
            if (Math.abs(sNew - s) < 1e-10) {
                break;
            }
            s = sNew;
        }
        return s;
    }

    /**
     * Creates the liquid and gas output streams from fermentation results.
     *
     * @param id UUID for this run
     * @param volumetricFlowLPerHr volumetric flow in L/hr
     */
    private void buildOutputStreams(UUID id, double volumetricFlowLPerHr) {
        double reactorTemp = Double.isNaN(getReactorTemperature()) ? 273.15 + 30.0 : getReactorTemperature();
        double reactorPres = Double.isNaN(getReactorPressure()) ? 1.01325 : getReactorPressure();
        // ── Liquid product stream ──
        // ~water density
        double waterKgPerHr = volumetricFlowLPerHr / 1000.0 * 997.0;
        double waterMolPerHr = waterKgPerHr * 1000.0 / 18.015;
        // ethanol MW
        double productMolPerHr = productFormedKgPerHr * 1000.0 / 46.07;
        // n-hexane
        double substrateMolPerHr = finalSubstrateConc * volumetricFlowLPerHr / 1000.0 * 1000.0 / 86.18;
        // MW
        SystemInterface liquidFluid = new SystemSrkEos(reactorTemp, reactorPres);
        liquidFluid.addComponent("water", Math.max(1e-10, waterMolPerHr), "mole/hr");
        liquidFluid.addComponent(productComponentName, Math.max(1e-10, productMolPerHr), "mole/hr");
        if (finalSubstrateConc > 0.01) {
            liquidFluid.addComponent(substrateComponentName, Math.max(1e-10, substrateMolPerHr), "mole/hr");
        }
        liquidFluid.setMixingRule("classic");
        liquidFluid.init(0);
        liquidFluid.init(3);
        liquidOutStream = new Stream(getName() + " liquid", liquidFluid);
        liquidOutStream.run(id);
        // ── Gas product stream (CO2) ──
        double gasProductKgPerHr = substrateConsumedKgPerHr * gasYieldMolPerMol * 44.01 / 180.16;
        double gasMolPerHr = gasProductKgPerHr * 1000.0 / 44.01;
        SystemInterface gasFluid = new SystemSrkEos(reactorTemp, reactorPres);
        gasFluid.addComponent(gasProductName, Math.max(1e-10, gasMolPerHr), "mole/hr");
        gasFluid.addComponent("water", Math.max(1e-10, gasMolPerHr * 0.02), "mole/hr");
        gasFluid.setMixingRule("classic");
        gasFluid.init(0);
        gasFluid.init(3);
        gasOutStream = new Stream(getName() + " gas", gasFluid);
        gasOutStream.run(id);
    }

    public Map<String, Object> getResults() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
