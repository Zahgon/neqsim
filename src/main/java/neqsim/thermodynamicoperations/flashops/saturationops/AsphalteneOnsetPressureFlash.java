package neqsim.thermodynamicoperations.flashops.saturationops;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * Calculates the asphaltene onset pressure at a given temperature.
 *
 * <p>
 * The asphaltene onset pressure (AOP) is the pressure at which asphaltenes begin to precipitate from the oil phase.
 * This typically occurs near the bubble point pressure where the oil's solvency for asphaltenes decreases due to
 * light-end vaporization.
 * </p>
 *
 * <p>
 * The algorithm uses a pressure search with solid phase stability analysis:
 * </p>
 * <ol>
 * <li>Start at a high pressure (reservoir conditions) where asphaltenes are stable</li>
 * <li>Decrease pressure incrementally</li>
 * <li>At each pressure, perform a flash with solid phase check</li>
 * <li>Onset pressure is where solid asphaltene phase first appears</li>
 * </ol>
 *
 * <p>
 * References:
 * </p>
 * <ul>
 * <li>Hammami, A., et al. (2000). SPE 58745</li>
 * <li>Akbarzadeh, K., et al. (2007). Fluid Phase Equilibria</li>
 * </ul>
 *
 * @author ASMF
 * @version 1.0
 */
public class AsphalteneOnsetPressureFlash extends ConstantDutyFlash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(AsphalteneOnsetPressureFlash.class);

    /**
     * Maximum number of iterations for pressure search.
     */
    private static final int MAX_ITERATIONS = 100;

    /**
     * Pressure tolerance for convergence (bara).
     */
    private static final double PRESSURE_TOLERANCE = 0.1;

    /**
     * Initial pressure step for search (bara).
     */
    private double pressureStep = 5.0;

    /**
     * Starting pressure for search (bara).
     */
    private double startPressure;

    /**
     * Minimum pressure to search to (bara).
     */
    private double minPressure = 1.0;

    /**
     * The calculated onset pressure (bara).
     */
    private double onsetPressure = Double.NaN;

    /**
     * Flag indicating if onset was found.
     */
    private boolean onsetFound = false;

    /**
     * Amount of asphaltene precipitated at onset (mole fraction).
     */
    private double precipitatedFraction = 0.0;

    /**
     * Constructor for AsphalteneOnsetPressureFlash.
     *
     * @param system the thermodynamic system (should contain asphaltene component)
     */
    public AsphalteneOnsetPressureFlash(SystemInterface system) {
        super(system);
        this.startPressure = system.getPressure();
    }

    /**
     * Constructor with specified pressure range.
     *
     * @param system the thermodynamic system
     * @param startPressure starting pressure for search (bara)
     * @param minPressure minimum pressure to search to (bara)
     */
    public AsphalteneOnsetPressureFlash(SystemInterface system, double startPressure, double minPressure) {
        super(system);
        this.startPressure = startPressure;
        this.minPressure = minPressure;
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Refines the onset pressure using bisection method.
     *
     * @param upperP upper pressure bound (stable)
     * @param lowerP lower pressure bound (unstable)
     * @param ops thermodynamic operations object
     * @return refined onset pressure
     */
    private double refinePressure(double upperP, double lowerP, ThermodynamicOperations ops) {
        double high = upperP;
        double low = lowerP;
        double mid;
        int bisectIter = 0;
        while ((high - low) > PRESSURE_TOLERANCE && bisectIter < 20) {
            bisectIter++;
            mid = (high + low) / 2.0;
            system.setPressure(mid);
            try {
                ops.TPflash();
            } catch (Exception e) {
                logger.debug("Flash failed during refinement at P = {}", mid);
                high = mid;
                continue;
            }
            if (checkForAsphaltenePrecipitation()) {
                // Precipitation at mid, onset is above
                low = mid;
            } else {
                // Stable at mid, onset is below
                high = mid;
            }
        }
        return (high + low) / 2.0;
    }

    /**
     * Checks if the system contains an asphaltene component.
     *
     * @return true if asphaltene component exists
     */
    private boolean hasAsphalteneComponent() {
        for (int i = 0; i < system.getPhase(0).getNumberOfComponents(); i++) {
            String name = system.getPhase(0).getComponent(i).getComponentName().toLowerCase();
            if (name.contains("asphaltene") || name.contains("asphalten")) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if asphaltene precipitation has occurred.
     *
     * <p>
     * Supports both solid asphaltene (PhaseType.ASPHALTENE) and liquid-liquid split (PhaseType.LIQUID_ASPHALTENE) for
     * Pedersen's approach.
     * </p>
     *
     * @return true if asphaltene-rich phase exists
     */
    private boolean checkForAsphaltenePrecipitation() {
        // Check for solid asphaltene phase (PhaseType.ASPHALTENE)
        if (system.hasPhaseType("asphaltene")) {
            try {
                if (system.getPhaseOfType("asphaltene").getNumberOfMolesInPhase() > 1e-10) {
                    return true;
                }
            } catch (Exception e) {
                // Phase type check failed
            }
        }
        // Check for liquid asphaltene phase (Pedersen's method - PhaseType.LIQUID_ASPHALTENE)
        if (system.hasPhaseType("asphaltene liquid")) {
            try {
                if (system.getPhaseOfType("asphaltene liquid").getNumberOfMolesInPhase() > 1e-10) {
                    return true;
                }
            } catch (Exception e) {
                // Phase type check failed
            }
        }
        // Check for asphaltene-rich liquid phases using isAsphalteneRich()
        for (int p = 0; p < system.getNumberOfPhases(); p++) {
            if (system.getPhase(p).isAsphalteneRich()) {
                return true;
            }
        }
        // Also check for generic solid phase that may contain asphaltene
        if (system.hasPhaseType("solid")) {
            // Verify it contains asphaltene component
            try {
                neqsim.thermo.phase.PhaseInterface solidPhase = system.getPhaseOfType("solid");
                if (solidPhase.getNumberOfMolesInPhase() > 1e-10) {
                    // Check if solid phase contains asphaltene component
                    for (int i = 0; i < solidPhase.getNumberOfComponents(); i++) {
                        String name = solidPhase.getComponent(i).getComponentName().toLowerCase();
                        if ((name.contains("asphaltene") || name.contains("asphalten")) && solidPhase.getComponent(i).getNumberOfMolesInPhase() > 1e-10) {
                            return true;
                        }
                    }
                }
            } catch (Exception e) {
                // Phase type check failed
            }
        }
        return false;
    }

    /**
     * Calculates the fraction of asphaltene that has precipitated.
     *
     * <p>
     * Supports both solid asphaltene precipitation and liquid-liquid split (Pedersen's method).
     * </p>
     *
     * @return mole fraction of asphaltene in precipitated phase
     */
    private double calculatePrecipitatedFraction() {
        // Check for asphaltene, liquid asphaltene, or solid phase
        boolean hasAsphaltenePhase = system.hasPhaseType("asphaltene");
        boolean hasLiquidAsphaltenePhase = system.hasPhaseType("asphaltene liquid");
        boolean hasSolidPhase = system.hasPhaseType("solid");
        if (!hasAsphaltenePhase && !hasLiquidAsphaltenePhase && !hasSolidPhase) {
            // Also check for asphaltene-rich liquid phases
            boolean hasAsphalteneRichPhase = false;
            for (int p = 0; p < system.getNumberOfPhases(); p++) {
                if (system.getPhase(p).isAsphalteneRich()) {
                    hasAsphalteneRichPhase = true;
                    break;
                }
            }
            if (!hasAsphalteneRichPhase) {
                return 0.0;
            }
        }
        double totalAsphaltene = 0.0;
        double precipitatedAsphaltene = 0.0;
        for (int i = 0; i < system.getPhase(0).getNumberOfComponents(); i++) {
            String name = system.getPhase(0).getComponent(i).getComponentName().toLowerCase();
            if (name.contains("asphaltene") || name.contains("asphalten")) {
                totalAsphaltene = system.getPhase(0).getComponent(i).getz() * system.getTotalNumberOfMoles();
                if (hasAsphaltenePhase) {
                    precipitatedAsphaltene = system.getPhaseOfType("asphaltene").getComponent(i).getNumberOfMolesInPhase();
                } else if (hasLiquidAsphaltenePhase) {
                    precipitatedAsphaltene = system.getPhaseOfType("asphaltene liquid").getComponent(i).getNumberOfMolesInPhase();
                } else if (hasSolidPhase) {
                    precipitatedAsphaltene = system.getPhaseOfType("solid").getComponent(i).getNumberOfMolesInPhase();
                } else {
                    // Check for asphaltene-rich liquid phases
                    for (int p = 0; p < system.getNumberOfPhases(); p++) {
                        if (system.getPhase(p).isAsphalteneRich()) {
                            precipitatedAsphaltene = system.getPhase(p).getComponent(i).getNumberOfMolesInPhase();
                            break;
                        }
                    }
                }
                break;
            }
        }
        if (totalAsphaltene > 1e-10) {
            return precipitatedAsphaltene / totalAsphaltene;
        }
        return 0.0;
    }

    public double getOnsetPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOnsetPressure(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isOnsetFound() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPrecipitatedFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPressureStep(double step) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinPressure(double minP) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void printToFile(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public org.jfree.chart.JFreeChart getJFreeChart(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SystemInterface getThermoSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
