package neqsim.process.equipment.adsorber;

import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.physicalproperties.interfaceproperties.solidadsorption.IsothermType;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;

/**
 * Pressure-Swing-Adsorption (PSA) bed pre-configured for hydrogen purification.
 *
 * <p>
 * Thin specialisation of {@link AdsorptionBed} that picks defaults appropriate for industrial H2 purification trains
 * downstream of steam-methane-reforming + water-gas-shift, e.g. the Skarstrom / 4-bed / 6-bed configurations described
 * in Yang (Adsorbents: Fundamentals and Applications, 2003) and Ruthven (Principles of Adsorption and Adsorption
 * Processes, 1984).
 * </p>
 *
 * <p>
 * Hydrogen has a much lower Langmuir affinity than CO, CO2, CH4, N2 on activated carbon and zeolite 13X, so H2 passes
 * through the bed largely unadsorbed while the heavier components are captured. The bed therefore behaves as an
 * inverted separator: the {@link #getOutletStream() outlet stream} is the H2 product, and the adsorbed components are
 * reported as the {@link #getTailGasComposition() tail-gas composition}.
 * </p>
 *
 * <p>
 * Convenience methods:
 * </p>
 * <ul>
 * <li>{@link #setSorbent(SorbentType)} - select a textbook sorbent + bulk density default</li>
 * <li>{@link #setRecoveryTarget(double)} - cycle-averaged H2 recovery factor (0..1)</li>
 * <li>{@link #getH2Purity()} - mole fraction H2 in the product stream</li>
 * <li>{@link #getH2Recovery()} - mole flow H2 in product / mole flow H2 in feed</li>
 * </ul>
 *
 * <p>
 * Only the steady-state, cyclic-steady-state representation is implemented here; cycle-resolved transient simulation is
 * provided by the inherited {@link AdsorptionBed#runTransient runTransient} method together with
 * {@link AdsorptionCycleController}.
 * </p>
 *
 * @author NeqSim contributors
 * @version 1.0
 */
public class PressureSwingAdsorptionBed extends AdsorptionBed {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Logger for this class.
     */
    private static final Logger logger = LogManager.getLogger(PressureSwingAdsorptionBed.class);

    /**
     * Sorbent selection for H2-purification service.
     */
    public enum SorbentType {

        /**
         * Activated carbon — strong CO2/CH4/HC affinity, used as the bulk-removal layer.
         */
        ACTIVATED_CARBON("AC", 500.0),
        /**
         * Zeolite 13X — used as a polishing layer for N2 and residual CO/CO2 in industrial H2-PSA skids. Higher bulk
         * density than activated carbon.
         */
        ZEOLITE_13X("Zeolite 13X", 700.0);

        private final String material;

        private final double defaultBulkDensity;

        SorbentType(String material, double defaultBulkDensity) {
            this.material = material;
            this.defaultBulkDensity = defaultBulkDensity;
        }

        public String getMaterial() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getDefaultBulkDensity() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Cycle-averaged H2 recovery factor (0..1).
     */
    private double recoveryTarget = 0.85;

    /**
     * Cached H2 component index (in feed-stream order).
     */
    private int hydrogenComponentIndex = -1;

    /**
     * H2 moles in the feed (mol/s), captured during {@link #run(UUID)}.
     */
    private double feedH2MoleFlow = 0.0;

    /**
     * Hydrogen mole fraction in the product (set by {@link #run(UUID)}).
     */
    private double h2Purity = 0.0;

    /**
     * Hydrogen recovery, product/feed (set by {@link #run(UUID)}).
     */
    private double h2Recovery = 0.0;

    /**
     * Tail-gas mole flow per component (mol/s), in feed-stream component order. The tail gas is the difference between
     * feed and product.
     */
    private double[] tailGasMoleFlow;

    /**
     * Sorbent currently selected.
     */
    private SorbentType sorbent = SorbentType.ACTIVATED_CARBON;

    // --------------------------------------------------------------------------
    // Constructors
    // --------------------------------------------------------------------------
    /**
     * Construct a PSA bed with the given name and Skarstrom-cycle defaults.
     *
     * @param name name of the unit operation
     */
    public PressureSwingAdsorptionBed(String name) {
        super(name);
        applyPsaDefaults();
    }

    /**
     * Construct a PSA bed with the given name, inlet stream, and Skarstrom-cycle defaults.
     *
     * @param name name of the unit operation
     * @param inletStream feed stream (typically shifted syngas at 20-30 bara)
     */
    public PressureSwingAdsorptionBed(String name, StreamInterface inletStream) {
        super(name, inletStream);
        applyPsaDefaults();
    }

    /**
     * Apply typical industrial H2-PSA defaults: Langmuir isotherm, activated carbon, 2 m diameter by 4 m bed height, 35%
     * void fraction, Ergun pressure drop on.
     */
    private void applyPsaDefaults() {
        setIsothermType(IsothermType.LANGMUIR);
        setSorbent(SorbentType.ACTIVATED_CARBON);
        setBedDiameter(2.0);
        setBedLength(4.0);
        setVoidFraction(0.35);
        setCalculatePressureDrop(true);
    }

    // --------------------------------------------------------------------------
    // Configuration
    // --------------------------------------------------------------------------
    public void setSorbent(SorbentType sorbent) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SorbentType getSorbent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRecoveryTarget(double recoveryTarget) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRecoveryTarget() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // --------------------------------------------------------------------------
    // Run
    // --------------------------------------------------------------------------
    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // --------------------------------------------------------------------------
    // Results accessors
    // --------------------------------------------------------------------------
    public double getH2Purity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getH2Recovery() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getTailGasMoleFlow() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getTailGasComposition() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Find the index of hydrogen in the system component list. Recognises common naming variants.
     *
     * @param system thermo system to inspect
     * @return component index of hydrogen, or -1 if not present
     */
    private static int findHydrogenIndex(SystemInterface system) {
        int n = system.getPhase(0).getNumberOfComponents();
        for (int i = 0; i < n; i++) {
            String name = system.getPhase(0).getComponent(i).getComponentName();
            if (name == null) {
                continue;
            }
            String lower = name.toLowerCase();
            if (lower.equals("hydrogen") || lower.equals("h2")) {
                return i;
            }
        }
        return -1;
    }
}
