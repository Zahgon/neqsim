package neqsim.process.equipment.network;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import neqsim.process.equipment.ProcessEquipmentBaseClass;
import neqsim.process.equipment.mixer.Mixer;
import neqsim.process.equipment.pipeline.PipeBeggsAndBrills;
import neqsim.process.equipment.reservoir.WellFlow;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.equipment.valve.ThrottlingValve;
import neqsim.util.unit.PressureUnit;

/**
 * Network wrapper that links {@link WellFlow} inflow models with {@link PipeBeggsAndBrills} hydraulics and gathers the
 * outlets into configurable manifolds.
 */
public class WellFlowlineNetwork extends ProcessEquipmentBaseClass {

    private static final long serialVersionUID = 1000L;

    /**
     * A branch represents one well + flowline path to a manifold.
     */
    public static class Branch {

        private final String name;

        private final WellFlow well;

        private final PipeBeggsAndBrills pipeline;

        private ThrottlingValve choke;

        Branch(String name, WellFlow well, PipeBeggsAndBrills pipeline, ThrottlingValve choke) {
            this.name = name;
            this.well = well;
            this.pipeline = pipeline;
            this.choke = choke;
            updatePipelineInlet();
        }

        private void updatePipelineInlet() {
            if (choke != null) {
                choke.setInletStream(well.getOutletStream());
                pipeline.setInletStream(choke.getOutletStream());
            } else {
                pipeline.setInletStream(well.getOutletStream());
            }
        }

        void run(UUID id) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        void runTransient(double dt, UUID id) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public String getName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public WellFlow getWell() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public PipeBeggsAndBrills getPipeline() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ThrottlingValve getChoke() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setChoke(ThrottlingValve choke) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Represents a manifold that mixes incoming branches (and optional upstream pipeline) before optionally sending flow
     * further downstream through a connecting pipeline.
     */
    public static class ManifoldNode {

        private final String name;

        private final Mixer mixer;

        private final List<Branch> branches = new ArrayList<>();

        private final List<PipeBeggsAndBrills> inboundPipelines = new ArrayList<>();

        private PipeBeggsAndBrills pipelineToNext;

        ManifoldNode(String name) {
            this.name = name;
            this.mixer = new Mixer(name + " mixer");
        }

        public String getName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Mixer getMixer() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public List<Branch> getBranches() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        void addBranch(Branch branch) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        void addInboundPipeline(PipeBeggsAndBrills pipeline) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        List<PipeBeggsAndBrills> getInboundPipelines() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        void setPipelineToNext(PipeBeggsAndBrills pipelineToNext) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        PipeBeggsAndBrills getPipelineToNext() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    private final transient List<ManifoldNode> manifolds = new ArrayList<>();

    private PipeBeggsAndBrills facilityPipeline;

    private boolean propagateArrivalPressureToWells = true;

    private boolean forceFlowFromPressureSolve = true;

    private Double targetEndpointPressure;

    private String targetEndpointPressureUnit = "bara";

    private double iterationTolerance = 1.0e-4;

    private int maxIterations = 20;

    private Double lastTerminalManifoldPressure;

    /**
     * Create a new network wrapper.
     *
     * @param name network name
     */
    public WellFlowlineNetwork(String name) {
        super(name);
        manifolds.add(new ManifoldNode(name + " arrival manifold"));
    }

    public ManifoldNode createManifold(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Branch addBranch(String branchName, WellFlow well, PipeBeggsAndBrills pipeline) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Branch addBranch(String branchName, WellFlow well, PipeBeggsAndBrills pipeline, ManifoldNode manifold) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Branch addBranch(String branchName, WellFlow well, PipeBeggsAndBrills pipeline, ThrottlingValve choke, ManifoldNode manifold) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Branch addBranch(String branchName, StreamInterface reservoirStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Branch addBranch(String branchName, StreamInterface reservoirStream, ManifoldNode manifold) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<Branch> getBranches() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<ManifoldNode> getManifolds() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Mixer getArrivalMixer() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFacilityPipeline(PipeBeggsAndBrills pipeline) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ManifoldNode addManifold(String name, PipeBeggsAndBrills connectionPipeline) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void connectManifolds(ManifoldNode upstream, ManifoldNode downstream, PipeBeggsAndBrills connectionPipeline) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPropagateArrivalPressureToWells(boolean propagate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setForceFlowFromPressureSolve(boolean enable) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTargetEndpointPressure(double pressure, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setIterationTolerance(double tolerance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxIterations(int maxIterations) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getArrivalStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Double getTerminalManifoldPressure(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void runTransient(double dt, UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Force a single pressure at each manifold outlet and optionally push that backpressure to wells that solve for flow
     * from outlet pressure.
     *
     * @param id calculation identifier
     */
    private void enforceManifoldPressures(UUID id) {
        if (getBranches().isEmpty()) {
            return;
        }
        for (ManifoldNode manifold : getReachableManifoldsInFlowOrder()) {
            double manifoldPressure = manifold.getMixer().getOutletStream().getPressure("bara");
            for (Branch branch : manifold.getBranches()) {
                branch.getPipeline().getOutletStream().setPressure(manifoldPressure, "bara");
                if (branch.getChoke() != null) {
                    branch.getChoke().getOutletStream().setPressure(manifoldPressure, "bara");
                }
                if (propagateArrivalPressureToWells && !branch.getWell().isCalculatingOutletPressure()) {
                    branch.getWell().setOutletPressure(manifoldPressure, "bara");
                }
            }
            for (PipeBeggsAndBrills inbound : manifold.getInboundPipelines()) {
                inbound.getOutletStream().setPressure(manifoldPressure, "bara");
            }
            // Recompute combined arrival with harmonized pressures.
            manifold.getMixer().run(id);
        }
        if (facilityPipeline != null) {
            facilityPipeline.run(id);
        }
    }

    /**
     * Iteratively adjust terminal manifold pressure so that the endpoint (arrival or facility outlet) pressure matches
     * the configured target.
     *
     * @param id calculation identifier
     */
    private void iterateForEndpointPressure(UUID id) {
        double manifoldGuess = targetEndpointPressure;
        double achievedPressure = runWithEndpointPressure(manifoldGuess, id);
        double prevGuess = manifoldGuess;
        double prevAchieved = achievedPressure;
        boolean haveSecantPoint = false;
        for (int i = 0; i < maxIterations && Math.abs(achievedPressure - targetEndpointPressure) > iterationTolerance; i++) {
            double error = achievedPressure - targetEndpointPressure;
            double nextGuess;
            if (haveSecantPoint) {
                // Estimate the local endpoint sensitivity dP_endpoint/dP_manifold from the last two
                // evaluations and take a secant (Newton-like) step. This converges far faster and more
                // robustly than the unity-slope assumption when a facility pipeline with a flow-dependent
                // pressure drop sits between the terminal manifold and the endpoint, where the true slope
                // is not 1.0.
                double slope = (achievedPressure - prevAchieved) / (manifoldGuess - prevGuess);
                if (Double.isFinite(slope) && Math.abs(slope) > 1.0e-6) {
                    nextGuess = manifoldGuess - error / slope;
                } else {
                    nextGuess = manifoldGuess - error;
                }
            } else {
                // First correction: only one evaluation available, fall back to the unity-slope step.
                nextGuess = manifoldGuess - error;
            }
            nextGuess = Math.max(0.1, nextGuess);
            prevGuess = manifoldGuess;
            prevAchieved = achievedPressure;
            manifoldGuess = nextGuess;
            achievedPressure = runWithEndpointPressure(manifoldGuess, id);
            haveSecantPoint = true;
        }
        // Harmonize pressures after the final iteration to keep branch and manifold streams aligned
        // with the terminal pressure used to hit the endpoint target.
        enforceManifoldPressures(id);
    }

    /**
     * Execute branch runs and facility pipeline while enforcing a specified terminal manifold pressure.
     *
     * @param manifoldPressure pressure in bara at the terminal manifold
     * @param id calculation identifier
     * @return pressure achieved at the endpoint (arrival if no facility pipeline, otherwise facility pipeline outlet)
     */
    private double runWithEndpointPressure(double manifoldPressure, UUID id) {
        lastTerminalManifoldPressure = manifoldPressure;
        runManifolds(id, true, manifoldPressure);
        if (facilityPipeline != null) {
            facilityPipeline.setInletStream(getTailManifold().getMixer().getOutletStream());
            facilityPipeline.run(id);
            return facilityPipeline.getOutletStream().getPressure("bara");
        }
        return getTailManifold().getMixer().getOutletStream().getPressure("bara");
    }

    /**
     * Run through all manifolds and branches in upstream-to-downstream order.
     *
     * @param id calculation identifier
     * @param forceEndpointPressure whether to force endpoint pressure
     * @param endpointPressure the endpoint pressure to force
     */
    private void runManifolds(UUID id, boolean forceEndpointPressure, Double endpointPressure) {
        List<ManifoldNode> orderedManifolds = getReachableManifoldsInFlowOrder();
        for (int i = 0; i < orderedManifolds.size(); i++) {
            ManifoldNode manifold = orderedManifolds.get(i);
            boolean isTerminal = manifold == getTailManifold();
            runManifold(manifold, id, forceEndpointPressure && isTerminal, endpointPressure);
        }
    }

    private void runManifold(ManifoldNode manifold, UUID id, boolean overridePressure, Double forcedPressure) {
        // Step 1: Run all inbound pipelines and add their outlet streams to the mixer
        for (PipeBeggsAndBrills inbound : manifold.getInboundPipelines()) {
            // Wire inlet stream if it's a pipelineToNext from an upstream manifold
            if (inbound.getInletStream() == null) {
                // Find the upstream manifold that has this pipeline as its pipelineToNext
                for (ManifoldNode upstream : manifolds) {
                    if (upstream.getPipelineToNext() == inbound) {
                        inbound.setInletStream(upstream.getMixer().getOutletStream());
                        break;
                    }
                }
            }
            try {
                inbound.run(id);
            } catch (RuntimeException ex) {
                inbound.getOutletStream().setPressure(1.0, "bara");
            }
            // Add outlet stream to mixer if not already added
            StreamInterface inboundStream = inbound.getOutletStream();
            if (inboundStream != null) {
                boolean alreadyAdded = false;
                for (int i = 0; i < manifold.getMixer().getNumberOfInputStreams(); i++) {
                    if (manifold.getMixer().getStream(i) == inboundStream) {
                        alreadyAdded = true;
                        break;
                    }
                }
                if (!alreadyAdded) {
                    manifold.getMixer().addStream(inboundStream);
                }
            }
        }
        // Step 2: Run all branches
        for (Branch branch : manifold.getBranches()) {
            if (forceFlowFromPressureSolve && branch.getWell().isCalculatingOutletPressure()) {
                branch.getWell().solveFlowFromOutletPressure(true);
            }
            if (overridePressure && forcedPressure != null) {
                if (branch.getChoke() != null) {
                    branch.getChoke().setOutletPressure(forcedPressure, "bara");
                }
            }
            branch.run(id);
            double outletPressure = branch.getPipeline().getOutletStream().getPressure("bara");
            double safePressure = forcedPressure != null ? forcedPressure : 1.0;
            if (Double.isNaN(outletPressure) || outletPressure < 0.1) {
                branch.getPipeline().getOutletStream().setPressure(safePressure, "bara");
                if (branch.getChoke() != null) {
                    branch.getChoke().getOutletStream().setPressure(safePressure, "bara");
                }
                if (propagateArrivalPressureToWells && !branch.getWell().isCalculatingOutletPressure()) {
                    branch.getWell().setOutletPressure(safePressure, "bara");
                }
            }
        }
        // Step 3: Run mixer to combine all inbound and branch streams
        if (manifold.getMixer().getNumberOfInputStreams() > 0) {
            manifold.getMixer().run(id);
        }
        // Step 4: Propagate manifold pressure back to all outlets
        if (manifold.getMixer().getOutletStream() == null) {
            // Nothing reached this manifold, so skip pressure harmonization and downstream updates
            return;
        }
        double manifoldPressure = manifold.getMixer().getOutletStream().getPressure("bara");
        if (overridePressure && forcedPressure != null) {
            manifoldPressure = forcedPressure;
            manifold.getMixer().getOutletStream().setPressure(manifoldPressure, "bara");
        }
        for (Branch branch : manifold.getBranches()) {
            branch.getPipeline().getOutletStream().setPressure(manifoldPressure, "bara");
            if (branch.getChoke() != null) {
                branch.getChoke().getOutletStream().setPressure(manifoldPressure, "bara");
            }
            if (propagateArrivalPressureToWells && !branch.getWell().isCalculatingOutletPressure() && branch.getChoke() == null) {
                branch.getWell().setOutletPressure(manifoldPressure, "bara");
            }
        }
        for (PipeBeggsAndBrills inbound : manifold.getInboundPipelines()) {
            inbound.getOutletStream().setPressure(manifoldPressure, "bara");
        }
        // Step 5: Re-run mixer to ensure all pressures are consistent
        if (manifold.getMixer().getNumberOfInputStreams() > 0) {
            manifold.getMixer().run(id);
        }
        // Step 6: Run pipelineToNext if it exists
        if (manifold.getPipelineToNext() != null) {
            manifold.getPipelineToNext().setInletStream(manifold.getMixer().getOutletStream());
            try {
                manifold.getPipelineToNext().run(id);
            } catch (RuntimeException ex) {
                manifold.getPipelineToNext().getOutletStream().setPressure(1.0, "bara");
            }
        }
    }

    /**
     * Determine a topologically sorted list of manifolds that feed the tail manifold. Manifolds that are not connected to
     * the terminal chain are ignored to avoid null arrival streams interfering with calculations.
     *
     * @return list of manifolds in flow order
     */
    private List<ManifoldNode> getReachableManifoldsInFlowOrder() {
        List<ManifoldNode> ordered = new ArrayList<>();
        ManifoldNode tail = getTailManifold();
        for (ManifoldNode manifold : manifolds) {
            if (!manifold.getBranches().isEmpty() || !manifold.getInboundPipelines().isEmpty() || manifold == tail) {
                ordered.add(manifold);
            }
        }
        return ordered;
    }

    private ManifoldNode getTailManifold() {
        return manifolds.get(manifolds.size() - 1);
    }
}
