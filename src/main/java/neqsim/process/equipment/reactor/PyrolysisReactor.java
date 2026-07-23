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
import neqsim.process.equipment.ProcessEquipmentBaseClass;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.characterization.BiomassCharacterization;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkEos;

/**
 * Pyrolysis reactor for thermal decomposition of biomass in the absence of oxygen.
 *
 * <p>
 * Models slow, fast, and flash pyrolysis by combining empirical product-distribution correlations with constrained
 * Gibbs equilibrium for the vapour phase. The reactor accepts a {@link BiomassCharacterization} feedstock and produces
 * three product streams:
 * </p>
 * <ul>
 * <li><b>Pyrolysis gas</b> — non-condensable gases (CO, CO2, H2, CH4)</li>
 * <li><b>Bio-oil</b> — condensable vapours modelled as a surrogate liquid stream</li>
 * <li><b>Biochar</b> — solid residue (fixed carbon + ash)</li>
 * </ul>
 *
 * <h2>Pyrolysis Modes</h2>
 *
 * <table>
 * <caption>Pyrolysis mode characteristics</caption>
 * <tr>
 * <th>Mode</th>
 * <th>Temperature</th>
 * <th>Heating Rate</th>
 * <th>Residence Time</th>
 * <th>Main Product</th>
 * </tr>
 * <tr>
 * <td>SLOW</td>
 * <td>300-500 C</td>
 * <td>low</td>
 * <td>minutes-hours</td>
 * <td>Biochar</td>
 * </tr>
 * <tr>
 * <td>FAST</td>
 * <td>400-600 C</td>
 * <td>high</td>
 * <td>seconds</td>
 * <td>Bio-oil</td>
 * </tr>
 * <tr>
 * <td>FLASH</td>
 * <td>450-650 C</td>
 * <td>very high</td>
 * <td>milliseconds</td>
 * <td>Bio-oil/Gas</td>
 * </tr>
 * </table>
 *
 * <p>
 * Product distribution is set by empirical yield fractions that the user can override. Default yields are estimated
 * from published correlations based on pyrolysis mode and biomass volatile matter content.
 * </p>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class PyrolysisReactor extends ProcessEquipmentBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1001L;

    /**
     * Logger instance.
     */
    private static final Logger logger = LogManager.getLogger(PyrolysisReactor.class);

    /**
     * Pyrolysis mode enumeration.
     */
    public enum PyrolysisMode {

        /**
         * Slow pyrolysis — low heating rate, char-dominant.
         */
        SLOW,
        /**
         * Fast pyrolysis — high heating rate, bio-oil dominant.
         */
        FAST,
        /**
         * Flash pyrolysis — very high heating rate, bio-oil/gas dominant.
         */
        FLASH
    }

    // ── Configuration ──
    /**
     * The biomass feedstock characterization.
     */
    private BiomassCharacterization biomass;

    /**
     * Biomass feed rate in kg/hr (dry basis).
     */
    private double biomassFeedRateKgPerHr = 0.0;

    /**
     * Pyrolysis mode.
     */
    private PyrolysisMode pyrolysisMode = PyrolysisMode.FAST;

    /**
     * Pyrolysis temperature in Kelvin.
     */
    private double pyrolysisTemperature = 273.15 + 500.0;

    /**
     * Reactor pressure in bara.
     */
    private double reactorPressure = 1.01325;

    /**
     * Heating rate in K/s (informational, affects default product yields).
     */
    private double heatingRate = 100.0;

    /**
     * Vapour residence time in seconds.
     */
    private double vapourResidenceTime = 2.0;

    // ── Product yield fractions (mass basis, dry biomass) ──
    /**
     * Char yield fraction (0-1). Overrides automatic estimate if set.
     */
    private double charYield = Double.NaN;

    /**
     * Bio-oil yield fraction (0-1). Overrides automatic estimate if set.
     */
    private double bioOilYield = Double.NaN;

    /**
     * Gas yield fraction (0-1). Overrides automatic estimate if set.
     */
    private double gasYield = Double.NaN;

    /**
     * Whether user-supplied yields should be used.
     */
    private boolean userYieldsSet = false;

    // ── Internal reactor ──
    /**
     * Internal Gibbs reactor for vapour-phase equilibrium.
     */
    private transient GibbsReactor gibbsReactor;

    // ── Output streams ──
    /**
     * Product gas outlet stream (non-condensable gases).
     */
    private StreamInterface gasOutStream;

    /**
     * Bio-oil outlet stream (condensable vapours).
     */
    private StreamInterface bioOilOutStream;

    /**
     * Biochar outlet stream (solid residue).
     */
    private StreamInterface biocharOutStream;

    // ── Results ──
    /**
     * Actual char yield used in last simulation (0-1).
     */
    private double actualCharYield = Double.NaN;

    /**
     * Actual bio-oil yield used in last simulation (0-1).
     */
    private double actualBioOilYield = Double.NaN;

    /**
     * Actual gas yield used in last simulation (0-1).
     */
    private double actualGasYield = Double.NaN;

    /**
     * Bio-oil HHV in MJ/kg.
     */
    private double bioOilHHV = Double.NaN;

    /**
     * Biochar HHV in MJ/kg.
     */
    private double biocharHHV = Double.NaN;

    /**
     * Gas LHV in MJ/Nm3.
     */
    private double gasLHVMjPerNm3 = Double.NaN;

    /**
     * Energy yield as fraction of feed energy in products.
     */
    private double energyYield = Double.NaN;

    /**
     * Whether the reactor has been run.
     */
    private boolean hasRun = false;

    // ── Atomic masses ──
    private static final double MW_C = 12.011;

    private static final double MW_H = 1.008;

    private static final double MW_O = 15.999;

    private static final double MW_N = 14.007;

    private static final double MW_S = 32.065;

    /**
     * Creates a pyrolysis reactor with the given name.
     *
     * @param name equipment name
     */
    public PyrolysisReactor(String name) {
        super(name);
    }

    public void setBiomass(BiomassCharacterization biomass, double feedRateKgPerHr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPyrolysisMode(PyrolysisMode mode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public PyrolysisMode getPyrolysisMode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPyrolysisTemperature(double temperatureK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPyrolysisTemperature(double temperature, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPyrolysisTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReactorPressure(double pressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReactorPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHeatingRate(double heatingRateKPerS) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHeatingRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setVapourResidenceTime(double seconds) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getVapourResidenceTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setProductYields(double charYieldFrac, double bioOilYieldFrac, double gasYieldFrac) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getGasOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getBioOilOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getBiocharOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getActualCharYield() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getActualBioOilYield() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getActualGasYield() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBioOilHHV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBiocharHHV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasLHVMjPerNm3() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEnergyYield() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public List<StreamInterface> getOutletStreams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public List<StreamInterface> getInletStreams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Estimates product yields based on pyrolysis mode and biomass properties when user values are not set.
     *
     * <p>
     * Default correlations are derived from published literature averages:
     * </p>
     * <ul>
     * <li>Slow: char ~ 35%, oil ~ 30%, gas ~ 35%</li>
     * <li>Fast: char ~ 15-20%, oil ~ 50-65%, gas ~ 15-25%</li>
     * <li>Flash: char ~ 10-15%, oil ~ 55-70%, gas ~ 15-25%</li>
     * </ul>
     *
     * <p>
     * Temperature adjustments: higher temperature shifts yield from char toward gas.
     * </p>
     */
    private void estimateProductYields() {
        if (userYieldsSet && !Double.isNaN(charYield) && !Double.isNaN(bioOilYield) && !Double.isNaN(gasYield)) {
            actualCharYield = charYield;
            actualBioOilYield = bioOilYield;
            actualGasYield = gasYield;
            return;
        }
        double tempC = pyrolysisTemperature - 273.15;
        // volatile matter %
        double vm = biomass.getVolatileMatter();
        switch(pyrolysisMode) {
            case SLOW:
                actualCharYield = 0.35;
                actualBioOilYield = 0.30;
                actualGasYield = 0.35;
                break;
            case FAST:
                actualCharYield = 0.18;
                actualBioOilYield = 0.60;
                actualGasYield = 0.22;
                break;
            case FLASH:
                actualCharYield = 0.12;
                actualBioOilYield = 0.65;
                actualGasYield = 0.23;
                break;
            default:
                actualCharYield = 0.20;
                actualBioOilYield = 0.55;
                actualGasYield = 0.25;
                break;
        }
        // Temperature correction: higher T shifts char to gas
        if (tempC > 500.0) {
            double shift = Math.min(0.10, (tempC - 500.0) / 1000.0);
            actualCharYield = Math.max(0.05, actualCharYield - shift);
            actualGasYield = actualGasYield + shift;
        } else if (tempC < 400.0) {
            double shift = Math.min(0.10, (400.0 - tempC) / 1000.0);
            actualCharYield = actualCharYield + shift;
            actualBioOilYield = Math.max(0.10, actualBioOilYield - shift);
        }
        // Volatile matter correction: high VM favours oil + gas over char
        if (vm > 80.0) {
            double shift = (vm - 80.0) / 200.0;
            actualCharYield = Math.max(0.05, actualCharYield - shift);
            actualBioOilYield = actualBioOilYield + shift * 0.6;
            actualGasYield = actualGasYield + shift * 0.4;
        }
        // Normalise to sum to 1.0
        double total = actualCharYield + actualBioOilYield + actualGasYield;
        if (total > 0.0) {
            actualCharYield /= total;
            actualBioOilYield /= total;
            actualGasYield /= total;
        }
    }

    /**
     * Calculates performance metrics after simulation.
     */
    private void calculatePerformanceMetrics() {
        if (gasOutStream == null) {
            return;
        }
        SystemInterface syngas = gasOutStream.getThermoSystem();
        if (syngas == null) {
            return;
        }
        // Gas LHV
        double coFrac = getMoleFraction(syngas, "CO");
        double h2Frac = getMoleFraction(syngas, "hydrogen");
        double ch4Frac = getMoleFraction(syngas, "methane");
        gasLHVMjPerNm3 = coFrac * 12.63 + h2Frac * 10.78 + ch4Frac * 35.88;
        // Bio-oil HHV estimate (typical 16-19 MJ/kg for fast pyrolysis bio-oil)
        bioOilHHV = 17.0;
        // Biochar HHV estimate (typical 25-33 MJ/kg)
        biocharHHV = 30.0;
        // Energy yield: energy in products / energy in feed
        double dryFeedKg = biomassFeedRateKgPerHr;
        double feedEnergyMJ = biomass.getHHV() * dryFeedKg;
        double charEnergyMJ = biocharHHV * dryFeedKg * actualCharYield;
        double oilEnergyMJ = bioOilHHV * dryFeedKg * actualBioOilYield;
        double gasTotalMol = syngas.getFlowRate("mole/hr");
        double gasNm3Hr = gasTotalMol * 22.414 / 1000.0;
        double gasEnergyMJ = gasLHVMjPerNm3 * gasNm3Hr;
        double totalProductEnergy = charEnergyMJ + oilEnergyMJ + gasEnergyMJ;
        energyYield = feedEnergyMJ > 0 ? totalProductEnergy / feedEnergyMJ : 0.0;
    }

    /**
     * Returns the mole fraction of a component in a system, or 0 if not present.
     *
     * @param system the thermo system
     * @param componentName the component name
     * @return mole fraction
     */
    private double getMoleFraction(SystemInterface system, String componentName) {
        try {
            if (system.hasComponent(componentName)) {
                return system.getPhase(0).getComponent(componentName).getz();
            }
        } catch (Exception e) {
            logger.debug("Could not get mole fraction for {}: {}", componentName, e.getMessage());
        }
        return 0.0;
    }

    /**
     * Ensures a component exists in the fluid at a trace amount.
     *
     * @param fluid the system interface
     * @param componentName the component name
     */
    private void ensureComponent(SystemInterface fluid, String componentName) {
        if (!fluid.hasComponent(componentName)) {
            fluid.addComponent(componentName, 1e-20, "mole/hr");
        }
    }

    public Map<String, Object> getResults() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
