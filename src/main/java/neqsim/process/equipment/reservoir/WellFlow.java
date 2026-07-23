package neqsim.process.equipment.reservoir;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.TwoPortEquipment;
import neqsim.process.equipment.capacity.CapacityConstraint;
import neqsim.process.equipment.capacity.CapacityConstraint.ConstraintType;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.equipment.valve.ThrottlingValve;
import neqsim.process.mechanicaldesign.well.WellFlowMechanicalDesign;
import neqsim.thermo.system.SystemInterface;

/**
 * WellFlow class - Inflow Performance Relationship (IPR) model for reservoir-to-wellbore flow.
 *
 * <p>
 * This class models the reservoir inflow into the wellbore using various IPR correlations. It calculates either the
 * bottom-hole flowing pressure (Pwf) from a specified flow rate, or the flow rate from a specified Pwf, depending on
 * the operating mode.
 * </p>
 *
 * <h2>Supported IPR Models</h2>
 * <ul>
 * <li><b>PRODUCTION_INDEX</b> - Constant PI using squared-pressure drawdown: q = PI × (Pr² - Pwf²)</li>
 * <li><b>VOGEL</b> - Solution gas drive oil wells (1968): q/qmax = 1 - 0.2(Pwf/Pr) - 0.8(Pwf/Pr)²</li>
 * <li><b>FETKOVICH</b> - Gas well deliverability (1973): q = C × (Pr² - Pwf²)ⁿ</li>
 * <li><b>BACKPRESSURE</b> - Non-Darcy/turbulence effects: Pr² - Pwf² = a×q + b×q²</li>
 * <li><b>TABLE</b> - Tabulated IPR from well tests</li>
 * </ul>
 *
 * <h2>Usage Example 1 - Basic Gas Well</h2>
 *
 * <pre>{@code
 * // Create reservoir stream at reservoir conditions
 * Stream reservoirStream = new Stream("reservoir", reservoirFluid);
 * reservoirStream.setFlowRate(5.0, "MSm3/day");
 * reservoirStream.run();
 *
 * // Create WellFlow with production index
 * WellFlow well = new WellFlow("gas producer");
 * well.setInletStream(reservoirStream);
 * well.setWellProductionIndex(5.0e-4); // MSm3/day/bar²
 * well.run();
 *
 * System.out.println("BHP = " + well.getOutletStream().getPressure("bara") + " bara");
 * }</pre>
 *
 * <h2>Usage Example 2 - Vogel IPR for Oil Well</h2>
 *
 * <pre>{@code
 * WellFlow oilWell = new WellFlow("oil producer");
 * oilWell.setInletStream(reservoirStream);
 *
 * // Set Vogel parameters from well test
 * // qTest=3000 Sm3/day at Pwf=180 bara, Pr=250 bara
 * oilWell.setVogelParameters(3000, 180, 250);
 * oilWell.run();
 * }</pre>
 *
 * <h2>Usage Example 3 - Multi-Layer Commingled Well</h2>
 *
 * <pre>{@code
 * WellFlow commingledWell = new WellFlow("commingled producer");
 * commingledWell.setInletStream(mainReservoirStream);
 *
 * // Add multiple producing layers
 * commingledWell.addLayer("Upper Sand", upperStream, 220.0, 3.0e-4);
 * commingledWell.addLayer("Middle Sand", middleStream, 200.0, 2.0e-4);
 * commingledWell.addLayer("Lower Sand", lowerStream, 180.0, 1.5e-4);
 *
 * // Solve for commingled production at specified BHP
 * commingledWell.setOutletPressure(150.0, "bara");
 * commingledWell.solveFlowFromOutletPressure(true);
 * commingledWell.run();
 *
 * // Get individual layer contributions
 * double[] layerRates = commingledWell.getLayerFlowRates("Sm3/day");
 * }</pre>
 *
 * <h2>Integration with Process Simulation</h2>
 *
 * <pre>{@code
 * // Create reservoir
 * SimpleReservoir reservoir = new SimpleReservoir("Field");
 * reservoir.setReservoirFluid(fluid, gasVol, oilVol, waterVol);
 * StreamInterface prodStream = reservoir.addGasProducer("PROD-1");
 * prodStream.setFlowRate(5.0, "MSm3/day");
 *
 * // Create well with IPR
 * WellFlow wellIPR = new WellFlow("PROD-1 IPR");
 * wellIPR.setInletStream(prodStream);
 * wellIPR.setWellProductionIndex(5.0e-4);
 *
 * // Create tubing (VLP)
 * PipeBeggsAndBrills tubing = new PipeBeggsAndBrills("tubing", wellIPR.getOutletStream());
 * tubing.setLength(2500);
 * tubing.setElevation(2500);
 * tubing.setDiameter(0.1016);
 *
 * // Add to process system
 * ProcessSystem process = new ProcessSystem();
 * process.add(reservoir);
 * process.add(wellIPR);
 * process.add(tubing);
 * process.run();
 * }</pre>
 *
 * @author asmund
 * @version $Id: $Id
 * @see TubingPerformance
 * @see WellSystem
 * @see SimpleReservoir
 */
public class WellFlow extends TwoPortEquipment {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ThrottlingValve.class);

    SystemInterface thermoSystem;

    private double wellProductionIndex = 0;

    double pressureOut = 1.0;

    String pressureUnit = "bara";

    boolean useWellProductionIndex = false;

    boolean calcpressure = true;

    /**
     * Mechanical design carrying the rough well CAPEX.
     */
    private WellFlowMechanicalDesign wellFlowMechanicalDesign = null;

    // ----------------------------------------------------------------
    // Subsurface capacity-constraint support (drawdown / min BHP)
    // ----------------------------------------------------------------
    /**
     * Default maximum allowable reservoir drawdown (Pr - Pwf), bar.
     */
    private static final double DEFAULT_MAX_DRAWDOWN_BAR = 9999.0;

    /**
     * Maximum allowable reservoir drawdown (Pr - Pwf), bar.
     */
    private double maxDrawdownBar = DEFAULT_MAX_DRAWDOWN_BAR;

    /**
     * Minimum allowable flowing bottom-hole pressure (Pwf), bara. A value of 0 disables the minimum BHP constraint.
     */
    private double minBottomHolePressureBara = 0.0;

    /**
     * Whether the subsurface capacity constraints participate in capacity analysis.
     */
    private boolean wellConstraintsEnabled = false;

    /**
     * Flow direction mode for the well.
     */
    public enum FlowMode {

        /**
         * Standard production mode (fluid flows from reservoir to wellbore).
         */
        PRODUCTION,
        /**
         * Injection mode (fluid flows from wellbore to reservoir).
         */
        INJECTION
    }

    /**
     * Inflow performance models supported by the well.
     */
    public enum InflowPerformanceModel {

        /**
         * Constant production index.
         */
        PRODUCTION_INDEX,
        /**
         * Vogel correlation for solution gas drive wells.
         */
        VOGEL,
        /**
         * Fetkovich correlation for gas wells.
         */
        FETKOVICH,
        /**
         * Backpressure equation with optional non-Darcy term.
         */
        BACKPRESSURE,
        /**
         * Table-driven inflow curve (flow vs. bottom-hole pressure).
         */
        TABLE
    }

    InflowPerformanceModel inflowModel = InflowPerformanceModel.PRODUCTION_INDEX;

    // Vogel parameters
    double vogelQmax = 0.0;

    double vogelRefPres = 0.0;

    // Fetkovich parameters
    double fetkovichC = 0.0;

    double fetkovichN = 1.0;

    // Backpressure parameters
    double backpressureA = 0.0;

    double backpressureB = 0.0;

    // Table-driven inflow parameters
    double[] inflowTablePwf = new double[0];

    double[] inflowTableRate = new double[0];

    // Multi-layer support
    private transient List<ReservoirLayer> layers = new ArrayList<>();

    private boolean isMultiLayer = false;

    private FlowMode flowMode = FlowMode.PRODUCTION;

    private String targetZoneName = null;

    /**
     * Represents a single reservoir layer for commingled well production or injection.
     */
    public static class ReservoirLayer {

        /**
         * Layer name.
         */
        public String name;

        /**
         * Stream from this layer.
         */
        public StreamInterface stream;

        /**
         * Reservoir pressure for this layer (bara).
         */
        public double reservoirPressure;

        /**
         * Productivity/Injectivity index for this layer.
         */
        public double productivityIndex;

        /**
         * Calculated flow rate from this layer.
         */
        public double calculatedRate;

        /**
         * Fracture pressure for this layer (bara). -1 means not set.
         */
        public double fracturePressure = -1.0;

        /**
         * Stress contrast at caprock/barrier boundary (bar).
         */
        public double barrierStressContrast = 0.0;

        /**
         * Whether this is the target zone for injection.
         */
        public boolean isTargetZone = false;

        /**
         * Create a reservoir layer.
         *
         * @param name layer identifier
         * @param stream fluid stream from layer
         * @param reservoirPressure layer reservoir pressure (bara)
         * @param pi layer productivity index
         */
        public ReservoirLayer(String name, StreamInterface stream, double reservoirPressure, double pi) {
            this.name = name;
            this.stream = stream;
            this.reservoirPressure = reservoirPressure;
            this.productivityIndex = pi;
        }

        public void setFracturePressure(double pressure, String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setBarrierStressContrast(double contrast, String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isFractureContained(double bhp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFractureContainmentMargin(double bhp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Constructor for WellFlow.
     *
     * @param name a {@link java.lang.String} object
     */
    public WellFlow(String name) {
        super(name);
    }

    @Override
    public WellFlowMechanicalDesign getMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWellCapex(double wellCapexUsd) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWellCapex() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addLayer(String name, StreamInterface stream, double reservoirPressure, double pi) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addInjectionZone(String name, StreamInterface zoneFluid, double reservoirPressure, double injectivityIndex, double fracturePressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFlowMode(FlowMode mode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public FlowMode getFlowMode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTargetZone(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getZoneAllocationFractions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean[] getZoneFractureRisk() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInjectionEfficiency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOutOfZoneRate(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumberOfLayers() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getLayerFlowRates(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReservoirLayer getLayer(int index) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Run multi-layer commingled production or injection calculation.
     *
     * <p>
     * For commingled wells, the flow from each layer is calculated based on the common bottom-hole pressure. In
     * production mode: q = PI * (Pres² - Pwf²). In injection mode: q = II * (Pwf - Pres) for liquid or q = II * (Pwf² -
     * Pres²) for gas.
     * </p>
     *
     * @param id calculation UUID
     */
    private void runMultiLayer(UUID id) {
        if (layers.isEmpty()) {
            throw new RuntimeException(new neqsim.util.exception.InvalidInputException("WellFlow", "runMultiLayer", "layers", "- No layers defined for multi-layer well"));
        }
        // Common bottom-hole pressure
        double pwf = pressureOut;
        if (flowMode == FlowMode.INJECTION) {
            runMultiLayerInjection(pwf);
        } else {
            runMultiLayerProduction(pwf);
        }
    }

    /**
     * Run multi-layer production calculation.
     *
     * @param pwf common bottom-hole pressure (bara)
     */
    private void runMultiLayerProduction(double pwf) {
        double totalFlow = 0.0;
        for (ReservoirLayer layer : layers) {
            double presRes = layer.reservoirPressure;
            double pi = layer.productivityIndex;
            double layerFlow = pi * (Math.pow(presRes, 2.0) - Math.pow(pwf, 2.0));
            if (layerFlow < 0) {
                layerFlow = 0.0;
            }
            layer.calculatedRate = layerFlow;
            totalFlow += layerFlow;
        }
        thermoSystem = layers.get(0).stream.getThermoSystem().clone();
        thermoSystem.setPressure(pwf, "bara");
        outStream.setThermoSystem(thermoSystem);
        outStream.setFlowRate(totalFlow, "MSm3/day");
        outStream.run();
    }

    /**
     * Run multi-layer injection allocation calculation.
     *
     * <p>
     * For injection, fluid enters the wellbore from the surface and distributes across open zones based on each zone's
     * injectivity and pressure differential. The injection rate into zone i is: q_i = II_i * (Pwf² - Pres_i²) for gas, or
     * q_i = II_i * (Pwf - Pres_i) for liquid.
     * </p>
     *
     * @param pwf common bottom-hole pressure (bara)
     */
    private void runMultiLayerInjection(double pwf) {
        double totalFlow = 0.0;
        for (ReservoirLayer layer : layers) {
            double presRes = layer.reservoirPressure;
            double ii = layer.productivityIndex;
            // Injection: flow from wellbore into reservoir (Pwf > Pres)
            double layerFlow = ii * (Math.pow(pwf, 2.0) - Math.pow(presRes, 2.0));
            if (layerFlow < 0) {
                // Zone not accepting fluid if Pres > Pwf
                layerFlow = 0.0;
            }
            layer.calculatedRate = layerFlow;
            totalFlow += layerFlow;
        }
        thermoSystem = layers.get(0).stream.getThermoSystem().clone();
        thermoSystem.setPressure(pwf, "bara");
        outStream.setThermoSystem(thermoSystem);
        outStream.setFlowRate(totalFlow, "MSm3/day");
        outStream.run();
    }

    @Override
    public void runTransient(double dt, UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWellProductionIndex() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ================================================================
    // Subsurface capacity constraints (drawdown / minimum BHP)
    // ================================================================
    public double getDrawdown() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBottomHolePressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxDrawdown(double maxDrawdown, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxDrawdown() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinBottomHolePressure(double minPressure, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinBottomHolePressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public WellFlow useWellConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isWellConstraintsEnabled() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    protected void initializeDefaultConstraints() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * (Re)builds and registers the subsurface capacity constraints with the current limits and enabled state. Re-adding a
     * constraint with the same name overwrites the previous definition, so this method is idempotent and safe to call
     * from setters.
     */
    private void refreshWellCapacityConstraints() {
        // getCapacityConstraints() lazily triggers initializeDefaultConstraints(); calling the helper
        // directly here keeps the constraint design values and enabled flags in sync with the setters.
        addWellCapacityConstraints();
    }

    /**
     * Adds the drawdown and minimum-BHP capacity constraints using live stream suppliers.
     */
    private void addWellCapacityConstraints() {
        // Reservoir drawdown constraint (Pr - Pwf). Maximum-type: utilization = drawdown / maxDrawdown.
        addCapacityConstraint(new CapacityConstraint("well drawdown", "bar", ConstraintType.SOFT).setDesignValue(maxDrawdownBar).setWarningThreshold(0.9).setDataSource("equipment").setDescription("Reservoir drawdown Pr - Pwf (sand/coning deliverability limit)").setEnabled(wellConstraintsEnabled).setValueSupplier(new java.util.function.DoubleSupplier() {

            @Override
            public double getAsDouble() {
                throw new UnsupportedOperationException("STUB: not implemented");
            }
        }));
        // Minimum bottom-hole pressure constraint. Minimum-type: utilization = minBHP / Pwf.
        addCapacityConstraint(new CapacityConstraint("min BHP", "bara", ConstraintType.SOFT).setMinValue(minBottomHolePressureBara).setWarningThreshold(1.1).setDataSource("equipment").setDescription("Minimum flowing bottom-hole pressure (liquid loading / bubble point limit)").setEnabled(wellConstraintsEnabled && minBottomHolePressureBara > 0.0).setValueSupplier(new java.util.function.DoubleSupplier() {

            @Override
            public double getAsDouble() {
                throw new UnsupportedOperationException("STUB: not implemented");
            }
        }));
    }

    public void setWellProductionIndex(double wellProductionIndex) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setOutletPressure(double pressure, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void solveFlowFromOutletPressure(boolean solve) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isCalculatingOutletPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setVogelParameters(double qTest, double pwfTest, double reservoirPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFetkovichParameters(double c, double n, double reservoirPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBackpressureParameters(double a, double b, double reservoirPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTableInflow(double[] bottomHolePressures, double[] flowRates) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDarcyLawParameters(double permeability, double thickness, double viscosity, double reservoirRadius, double wellRadius, double skinFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private double computeBackpressureFlow(double drawdown) {
        if (backpressureA == 0.0 && backpressureB == 0.0) {
            throw new RuntimeException(new neqsim.util.exception.InvalidInputException("WellFlow", "run:calcFlow", "flow", "- Backpressure parameters a and b must be specified"));
        }
        if (backpressureB == 0.0) {
            return drawdown / backpressureA;
        }
        double discriminant = Math.pow(backpressureA, 2.0) + 4.0 * backpressureB * drawdown;
        if (discriminant < 0) {
            logger.error("pressure lower that 0");
            throw new RuntimeException(new neqsim.util.exception.InvalidInputException("WellFlow", "run:calcFlow", "flow", "- Drawdown is insufficient for backpressure calculation"));
        }
        return (-backpressureA + Math.sqrt(discriminant)) / (2.0 * backpressureB);
    }

    private double interpolateFlowForPressure(double pwf) {
        if (pwf <= inflowTablePwf[0]) {
            return inflowTableRate[0];
        }
        int lastIndex = inflowTablePwf.length - 1;
        if (pwf >= inflowTablePwf[lastIndex]) {
            return inflowTableRate[lastIndex];
        }
        for (int i = 0; i < lastIndex; i++) {
            double lowP = inflowTablePwf[i];
            double highP = inflowTablePwf[i + 1];
            if (pwf >= lowP && pwf <= highP) {
                double fraction = (pwf - lowP) / (highP - lowP);
                return inflowTableRate[i] + fraction * (inflowTableRate[i + 1] - inflowTableRate[i]);
            }
        }
        return inflowTableRate[lastIndex];
    }

    private double interpolatePressureForFlow(double flow) {
        if (flow <= inflowTableRate[0]) {
            return inflowTablePwf[0];
        }
        int lastIndex = inflowTableRate.length - 1;
        if (flow >= inflowTableRate[lastIndex]) {
            return inflowTablePwf[lastIndex];
        }
        for (int i = 0; i < lastIndex; i++) {
            double lowQ = inflowTableRate[i];
            double highQ = inflowTableRate[i + 1];
            if (flow >= lowQ && flow <= highQ) {
                double fraction = (flow - lowQ) / (highQ - lowQ);
                return inflowTablePwf[i] + fraction * (inflowTablePwf[i + 1] - inflowTablePwf[i]);
            }
        }
        return inflowTablePwf[lastIndex];
    }

    private void sortTableByPressure() {
        for (int i = 0; i < inflowTablePwf.length - 1; i++) {
            for (int j = 0; j < inflowTablePwf.length - i - 1; j++) {
                if (inflowTablePwf[j] > inflowTablePwf[j + 1]) {
                    double tempP = inflowTablePwf[j];
                    inflowTablePwf[j] = inflowTablePwf[j + 1];
                    inflowTablePwf[j + 1] = tempP;
                    double tempQ = inflowTableRate[j];
                    inflowTableRate[j] = inflowTableRate[j + 1];
                    inflowTableRate[j + 1] = tempQ;
                }
            }
        }
    }

    public void loadIPRFromFile(String filePath) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void loadIPRFromFile(Path filePath) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getIPRTablePressures() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getIPRTableRates() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
