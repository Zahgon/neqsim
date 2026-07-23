package neqsim.process.util.optimizer;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.processmodel.ProcessSystem;
import neqsim.thermo.system.SystemInterface;

/**
 * Generates Eclipse VFP tables (VFPPROD/VFPEXP format) with GOR and water cut dimensions.
 *
 * <p>
 * For each combination of (flow rate, outlet pressure, water cut, GOR), calculates the required inlet pressure by
 * running the process simulation. This is the standard Eclipse VFP format for export systems/pipelines.
 * </p>
 *
 * <h2>Table Format</h2>
 *
 * <pre>
 * BHP[rate][outletP][WC][GOR] = required inlet pressure (bara)
 *
 * Where:
 *   - BHP = inlet pressure required to achieve the given rate
 *   - THP = outlet pressure constraint
 *   - rate = target flow rate (Sm3/d or kg/hr)
 *   - WC = water cut (fraction 0-1)
 *   - GOR = gas-oil ratio (Sm3/Sm3)
 * </pre>
 *
 * <h2>Thread Safety</h2>
 * <p>
 * The generator uses a process factory to create fresh ProcessSystem instances for parallel execution, ensuring thread
 * safety. This pattern follows the established approach in eclipse_lift_curve_manifold_pressure_paralell_run.ipynb.
 * </p>
 *
 * <h2>Usage Example</h2>
 *
 * <pre>
 * // Setup fluid input and generator
 * FluidMagicInput input = FluidMagicInput.fromE300File("FLUID.E300");
 * input.setGORRange(250, 10000);
 * input.setWaterCutRange(0.05, 0.60);
 * input.separateToStandardConditions();
 *
 * RecombinationFlashGenerator flashGen = new RecombinationFlashGenerator(input);
 *
 * // Create VFP generator with process factory
 * MultiScenarioVFPGenerator vfpGen = new MultiScenarioVFPGenerator(() -&gt; createMyProcess(), // Factory
 *     // for
 *     // thread-safe
 *     // execution
 *     "Feed", "Export");
 * vfpGen.setFlashGenerator(flashGen);
 *
 * // Configure table axes
 * vfpGen.setFlowRates(new double[] { 5000, 10000, 20000, 40000, 60000 });
 * vfpGen.setOutletPressures(new double[] { 50, 60, 70, 80 });
 * vfpGen.setWaterCuts(new double[] { 0.05, 0.20, 0.40, 0.60 });
 * vfpGen.setGORs(new double[] { 250, 500, 1000, 2000, 5000, 10000 });
 *
 * // Generate table
 * VFPTable table = vfpGen.generateVFPTable();
 *
 * // Export to Eclipse format
 * vfpGen.exportVFPEXP("process_vfp.inc", 1);
 * </pre>
 *
 * @author ESOL
 * @version 1.0
 * @see FluidMagicInput
 * @see RecombinationFlashGenerator
 */
public class MultiScenarioVFPGenerator implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1003L;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(MultiScenarioVFPGenerator.class);

    // Process configuration
    private transient Supplier<ProcessSystem> processFactory;

    private String feedStreamName;

    private String outletStreamName;

    // Fluid generation
    private RecombinationFlashGenerator flashGenerator;

    // 80°C default
    private double inletTemperature = 353.15;

    // Table axes
    // Sm3/d or kg/hr
    private double[] flowRates;

    // bara (THP in Eclipse)
    private double[] outletPressures;

    // fraction 0-1
    private double[] waterCuts;

    // Sm3/Sm3
    private double[] GORs;

    // Flow rate settings
    private String flowRateUnit = "Sm3/day";

    // Binary search settings for inlet pressure
    // bara
    private double minInletPressure = 10.0;

    // bara
    private double maxInletPressure = 200.0;

    // bara
    private double pressureTolerance = 0.5;

    // Parallel execution
    private boolean enableParallel = true;

    private int numberOfWorkers = Runtime.getRuntime().availableProcessors();

    // Results
    private VFPTable vfpTable;

    /**
     * Constructor with process factory for thread-safe parallel execution.
     *
     * @param processFactory factory function that creates a fresh process system
     * @param feedStreamName name of inlet stream
     * @param outletStreamName name of outlet stream (pressure target)
     */
    public MultiScenarioVFPGenerator(Supplier<ProcessSystem> processFactory, String feedStreamName, String outletStreamName) {
        this.processFactory = processFactory;
        this.feedStreamName = feedStreamName;
        this.outletStreamName = outletStreamName;
    }

    /**
     * Constructor with single process (for sequential execution or when process is thread-safe).
     *
     * @param process the process system (will be copied for parallel execution)
     * @param feedStreamName name of inlet stream
     * @param outletStreamName name of outlet stream
     */
    public MultiScenarioVFPGenerator(ProcessSystem process, String feedStreamName, String outletStreamName) {
        this.processFactory = () -> process.copy();
        this.feedStreamName = feedStreamName;
        this.outletStreamName = outletStreamName;
    }

    public VFPTable generateVFPTable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Execute tasks sequentially.
     *
     * @param tasks list of VFP tasks
     */
    private void executeSequential(List<VFPTask> tasks) {
        int completed = 0;
        for (VFPTask task : tasks) {
            VFPPoint point = calculateVFPPoint(task);
            vfpTable.setPoint(point);
            completed++;
            if (completed % 10 == 0 || completed == tasks.size()) {
                logger.info("Progress: {}/{}", completed, tasks.size());
            }
        }
    }

    /**
     * Execute tasks in parallel using ThreadPoolExecutor.
     *
     * @param tasks list of VFP tasks
     */
    private void executeParallel(List<VFPTask> tasks) {
        ExecutorService executor = Executors.newFixedThreadPool(numberOfWorkers);
        List<Future<VFPPoint>> futures = new ArrayList<>();
        for (VFPTask task : tasks) {
            futures.add(executor.submit(() -> calculateVFPPoint(task)));
        }
        int completed = 0;
        for (Future<VFPPoint> future : futures) {
            try {
                VFPPoint point = future.get();
                vfpTable.setPoint(point);
                completed++;
                if (completed % 20 == 0 || completed == tasks.size()) {
                    String status = point.feasible ? String.format("P_in=%.1f bara", point.bhp) : "INFEASIBLE";
                    logger.info("[{}/{}] Rate={:.0f}, THP={:.0f}, WC={:.0f}%, GOR={:.0f} → {}", completed, tasks.size(), point.flowRate, point.thp, point.waterCut * 100, point.gor, status);
                }
            } catch (Exception e) {
                logger.error("Task execution failed", e);
                completed++;
            }
        }
        executor.shutdown();
        try {
            executor.awaitTermination(1, TimeUnit.HOURS);
        } catch (InterruptedException e) {
            logger.warn("Executor interrupted", e);
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Calculate single VFP point with fresh process system (thread-safe).
     *
     * <p>
     * Uses binary search to find minimum inlet pressure that achieves target outlet pressure at the specified flow rate.
     * </p>
     *
     * @param task the VFP task to calculate
     * @return VFPPoint with results
     */
    private VFPPoint calculateVFPPoint(VFPTask task) {
        VFPPoint result = new VFPPoint(task);
        try {
            // Create FRESH process system for thread safety
            ProcessSystem process = processFactory.get();
            // Generate fluid for this GOR and WC
            SystemInterface fluid = flashGenerator.generateFluid(task.gor, task.waterCut, task.flowRate, inletTemperature, maxInletPressure);
            // Get feed stream
            StreamInterface feedStream = (StreamInterface) process.getUnit(feedStreamName);
            if (feedStream == null) {
                throw new IllegalStateException("Feed stream not found: " + feedStreamName);
            }
            // Binary search for minimum inlet pressure
            double pLow = minInletPressure;
            double pHigh = maxInletPressure;
            // First check if achievable at pHigh
            if (!tryInletPressure(process, feedStream, fluid, task.flowRate, task.thp, pHigh)) {
                result.feasible = false;
                return result;
            }
            // Binary search for minimum P
            double bestP = pHigh;
            while ((pHigh - pLow) > pressureTolerance) {
                double pTry = (pLow + pHigh) / 2.0;
                if (tryInletPressure(process, feedStream, fluid, task.flowRate, task.thp, pTry)) {
                    bestP = pTry;
                    // Can we go lower?
                    pHigh = pTry;
                } else {
                    // Need higher pressure
                    pLow = pTry;
                }
            }
            result.bhp = bestP;
            result.feasible = true;
        } catch (Exception e) {
            logger.debug("VFP point failed: GOR={}, WC={}, Rate={}: {}", task.gor, task.waterCut, task.flowRate, e.getMessage());
            result.feasible = false;
        }
        return result;
    }

    /**
     * Try running process at given inlet pressure, check if outlet target achieved.
     *
     * @param process the process system
     * @param feedStream the feed stream to modify
     * @param fluid the fluid composition
     * @param flowRate target flow rate
     * @param targetOutletP target outlet pressure
     * @param inletP inlet pressure to try
     * @return true if target achieved
     */
    private boolean tryInletPressure(ProcessSystem process, StreamInterface feedStream, SystemInterface fluid, double flowRate, double targetOutletP, double inletP) {
        try {
            // Set feed stream conditions
            feedStream.setFluid(fluid.clone());
            feedStream.setPressure(inletP, "bara");
            feedStream.setTemperature(inletTemperature, "K");
            feedStream.setFlowRate(flowRate, flowRateUnit);
            // Run process
            process.run();
            // Check outlet pressure
            StreamInterface outletStream = (StreamInterface) process.getUnit(outletStreamName);
            if (outletStream == null) {
                return false;
            }
            double actualOutletP = outletStream.getPressure("bara");
            return actualOutletP >= targetOutletP;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Validate configuration before running.
     */
    private void validateConfiguration() {
        if (processFactory == null) {
            throw new IllegalStateException("Process factory not set");
        }
        if (flashGenerator == null) {
            throw new IllegalStateException("Flash generator not set");
        }
        if (flowRates == null || flowRates.length == 0) {
            throw new IllegalStateException("Flow rates not set");
        }
        if (outletPressures == null || outletPressures.length == 0) {
            throw new IllegalStateException("Outlet pressures not set");
        }
        if (waterCuts == null || waterCuts.length == 0) {
            throw new IllegalStateException("Water cuts not set");
        }
        if (GORs == null || GORs.length == 0) {
            throw new IllegalStateException("GORs not set");
        }
    }

    public void exportVFPEXP(String filePath, int tableNumber) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void exportVFPEXP(Path filePath, int tableNumber) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toVFPEXPString(int tableNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== Getters and Setters ====================
    public void setFluidInput(FluidMagicInput fluidInput) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFlashGenerator(RecombinationFlashGenerator flashGenerator) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public RecombinationFlashGenerator getFlashGenerator() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFlowRates(double[] flowRates) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getFlowRates() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOutletPressures(double[] outletPressures) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getOutletPressures() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWaterCuts(double[] waterCuts) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getWaterCuts() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGORs(double[] gors) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getGORs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFlowRateUnit(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getFlowRateUnit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInletTemperature(double temperatureK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInletTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinInletPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxInletPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPressureTolerance(double tolerance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEnableParallel(boolean enable) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setNumberOfWorkers(int workers) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public VFPTable getVfpTable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== Inner Classes ====================
    /**
     * Task for calculating a single VFP point.
     */
    private static class VFPTask implements Serializable {

        private static final long serialVersionUID = 1L;

        double flowRate;

        double thp;

        double waterCut;

        double gor;

        int rIdx;

        int tIdx;

        int wIdx;

        int gIdx;

        VFPTask(double flowRate, double thp, double waterCut, double gor, int rIdx, int tIdx, int wIdx, int gIdx) {
            this.flowRate = flowRate;
            this.thp = thp;
            this.waterCut = waterCut;
            this.gor = gor;
            this.rIdx = rIdx;
            this.tIdx = tIdx;
            this.wIdx = wIdx;
            this.gIdx = gIdx;
        }
    }

    /**
     * Result of a single VFP point calculation.
     */
    private static class VFPPoint extends VFPTask {

        private static final long serialVersionUID = 1L;

        double bhp;

        boolean feasible;

        VFPPoint(VFPTask task) {
            super(task.flowRate, task.thp, task.waterCut, task.gor, task.rIdx, task.tIdx, task.wIdx, task.gIdx);
        }
    }

    /**
     * VFP table containing all calculated points.
     */
    public static class VFPTable implements Serializable {

        private static final long serialVersionUID = 1L;

        private double[] flowRates;

        private double[] outletPressures;

        private double[] waterCuts;

        private double[] GORs;

        // [rate][thp][wc][gor]
        private double[][][][] bhpTable;

        // [rate][thp][wc][gor]
        private boolean[][][][] feasible;

        private String flowRateUnit = "Sm3/day";

        /**
         * Create VFP table with specified dimensions.
         *
         * @param flowRates flow rate values
         * @param outletPressures outlet pressure values
         * @param waterCuts water cut values
         * @param GORs GOR values
         */
        public VFPTable(double[] flowRates, double[] outletPressures, double[] waterCuts, double[] GORs) {
            this.flowRates = flowRates.clone();
            this.outletPressures = outletPressures.clone();
            this.waterCuts = waterCuts.clone();
            this.GORs = GORs.clone();
            int nR = flowRates.length;
            int nT = outletPressures.length;
            int nW = waterCuts.length;
            int nG = GORs.length;
            this.bhpTable = new double[nR][nT][nW][nG];
            this.feasible = new boolean[nR][nT][nW][nG];
            // Initialize with NaN
            for (int r = 0; r < nR; r++) {
                for (int t = 0; t < nT; t++) {
                    for (int w = 0; w < nW; w++) {
                        for (int g = 0; g < nG; g++) {
                            bhpTable[r][t][w][g] = Double.NaN;
                            feasible[r][t][w][g] = false;
                        }
                    }
                }
            }
        }

        void setPoint(VFPPoint point) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[][][][] getBHPTable() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getBHP(int rateIdx, int thpIdx, int wcIdx, int gorIdx) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isFeasible(int rateIdx, int thpIdx, int wcIdx, int gorIdx) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getFeasibleCount() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getTotalPoints() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setFlowRateUnit(String unit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getFlowRateUnit() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[] getFlowRates() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[] getOutletPressures() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[] getWaterCuts() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double[] getGORs() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void printSlice(int wcIdx, int gorIdx) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
