package neqsim.fluidmechanics.flowsolver.twophaseflowsolver.twophasepipeflowsolver;

/**
 * Configuration class for mass transfer calculations in two-phase pipe flow.
 *
 * <p>
 * Provides user-configurable parameters for transfer limiting, convergence, stability, and model options. Default
 * values are based on literature recommendations and numerical stability analysis.
 * </p>
 *
 * <p>
 * <strong>Literature References:</strong>
 * </p>
 * <ul>
 * <li>Krishna, R., Standart, G.L. (1976). Mass and energy transfer in multicomponent systems. Chemical Engineering
 * Communications, 3(4-5), 201-275.</li>
 * <li>Solbraa, E. (2002). Measurement and modelling of absorption of carbon dioxide into methyldiethanolamine solutions
 * at high pressures. PhD thesis, NTNU.</li>
 * <li>Taylor, R., Krishna, R. (1993). Multicomponent Mass Transfer. Wiley.</li>
 * </ul>
 *
 * @author ASMF
 * @version 1.0
 */
public class MassTransferConfig {

    // ==================== TRANSFER LIMITS ====================
    /**
     * Maximum fraction of available moles that can transfer in BIDIRECTIONAL mode per node. Default 0.9 (90%) provides
     * good stability for most cases.
     *
     * <p>
     * Literature: Krishna &amp; Standart (1976) recommend limiting single-node transfer to prevent numerical
     * oscillations.
     * </p>
     */
    private double maxTransferFractionBidirectional = 0.9;

    /**
     * Maximum fraction of available moles that can transfer in directional modes per node. Default 0.5 (50%) is more
     * conservative for single-direction scenarios.
     */
    private double maxTransferFractionDirectional = 0.5;

    /**
     * Whether to use adaptive limiting based on local Courant-like condition. When true, the transfer limit adapts to
     * local conditions (flow rate, interfacial area, etc.).
     */
    private boolean useAdaptiveLimiting = true;

    // ==================== CONVERGENCE ====================
    /**
     * Convergence tolerance for mass transfer calculations. Default 1e-4 provides good balance between accuracy and
     * speed.
     */
    private double convergenceTolerance = 1e-4;

    /**
     * Maximum number of iterations for mass transfer solver.
     */
    private int maxIterations = 100;

    /**
     * Minimum iterations to perform before checking convergence.
     */
    private int minIterations = 5;

    // ==================== STABILITY ====================
    /**
     * Minimum relative mole fraction below which a component is considered depleted. This is relative to total system
     * moles.
     */
    private double minMolesFraction = 1e-15;

    /**
     * Absolute minimum moles for numerical stability.
     */
    private double absoluteMinMoles = 1e-20;

    /**
     * Maximum temperature change allowed per node (K). Prevents numerical instabilities from large enthalpy changes.
     */
    private double maxTemperatureChangePerNode = 50.0;

    /**
     * Maximum fraction of a phase that can disappear in a single node. For complete evaporation or dissolution scenarios.
     */
    private double maxPhaseDepletionPerNode = 0.95;

    /**
     * Whether to allow complete phase disappearance.
     */
    private boolean allowPhaseDisappearance = true;

    // ==================== MODEL OPTIONS ====================
    /**
     * Whether to include Marangoni effect correction for surface-active components. Reduces mass transfer coefficient for
     * species with high surface activity.
     *
     * <p>
     * Reference: Springer, T.G., Pigford, R.L. (1970). Influence of surface turbulence and surfactants on gas transport
     * through liquid interfaces. Ind. Eng. Chem. Fundam., 9(3), 458-465.
     * </p>
     */
    private boolean includeMarangoniEffect = false;

    /**
     * Whether to include droplet entrainment in annular flow interfacial area calculation.
     *
     * <p>
     * Reference: Ishii, M., Mishima, K. (1989). Droplet entrainment correlation in annular two-phase flow. Int. J. Heat
     * Mass Transfer, 32(10), 1835-1846.
     * </p>
     */
    private boolean includeEntrainment = true;

    /**
     * Whether to include wave enhancement for stratified wavy flow interfacial area.
     *
     * <p>
     * Reference: Tzotzi, C., Andritsos, N. (2013). Interfacial shear stress in wavy stratified gas-liquid flow. Chem.
     * Eng. Sci., 86, 49-57.
     * </p>
     */
    private boolean includeWaveEnhancement = true;

    /**
     * Whether to include turbulence effects in mass transfer coefficient correlations.
     */
    private boolean includeTurbulenceEffects = true;

    /**
     * Whether to couple heat and mass transfer iteratively. When true, the evaporative cooling / heating effect is
     * properly accounted for.
     */
    private boolean coupledHeatMassTransfer = true;

    /**
     * Number of outer iterations for coupled heat-mass transfer.
     */
    private int coupledIterations = 10;

    // ==================== THREE-PHASE OPTIONS ====================
    /**
     * Whether to enable three-phase mass transfer (gas-oil-water).
     */
    private boolean enableThreePhase = false;

    /**
     * Index of the aqueous phase in three-phase systems.
     */
    private int aqueousPhaseIndex = 2;

    /**
     * Index of the oil/organic phase in three-phase systems.
     */
    private int organicPhaseIndex = 1;

    // ==================== DIAGNOSTICS ====================
    /**
     * Whether to enable convergence diagnostics and logging.
     */
    private boolean enableDiagnostics = false;

    /**
     * Whether to detect and report convergence stalls.
     */
    private boolean detectStalls = true;

    /**
     * Number of iterations to look back for stall detection.
     */
    private int stallDetectionWindow = 5;

    // ==================== CONSTRUCTORS ====================
    /**
     * Creates a MassTransferConfig with default values.
     */
    public MassTransferConfig() {
    }

    public static MassTransferConfig forEvaporation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static MassTransferConfig forDissolution() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static MassTransferConfig forThreePhase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static MassTransferConfig forHighAccuracy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== GETTERS AND SETTERS ====================
    public double getMaxTransferFractionBidirectional() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxTransferFractionBidirectional(double fraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxTransferFractionDirectional() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxTransferFractionDirectional(double fraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isUseAdaptiveLimiting() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUseAdaptiveLimiting(boolean useAdaptiveLimiting) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getConvergenceTolerance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setConvergenceTolerance(double tolerance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getMaxIterations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxIterations(int maxIterations) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getMinIterations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinIterations(int minIterations) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMinMolesFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinMolesFraction(double fraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAbsoluteMinMoles() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAbsoluteMinMoles(double moles) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxTemperatureChangePerNode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxTemperatureChangePerNode(double maxChange) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMaxPhaseDepletionPerNode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxPhaseDepletionPerNode(double fraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isAllowPhaseDisappearance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAllowPhaseDisappearance(boolean allow) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isIncludeMarangoniEffect() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setIncludeMarangoniEffect(boolean include) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isIncludeEntrainment() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setIncludeEntrainment(boolean include) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isIncludeWaveEnhancement() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setIncludeWaveEnhancement(boolean include) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isIncludeTurbulenceEffects() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setIncludeTurbulenceEffects(boolean include) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isCoupledHeatMassTransfer() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCoupledHeatMassTransfer(boolean coupled) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getCoupledIterations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCoupledIterations(int iterations) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isEnableThreePhase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEnableThreePhase(boolean enable) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getAqueousPhaseIndex() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAqueousPhaseIndex(int index) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getOrganicPhaseIndex() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOrganicPhaseIndex(int index) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isEnableDiagnostics() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEnableDiagnostics(boolean enable) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isDetectStalls() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDetectStalls(boolean detect) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getStallDetectionWindow() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStallDetectionWindow(int window) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
