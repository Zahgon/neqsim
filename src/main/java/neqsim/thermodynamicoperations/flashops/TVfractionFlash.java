/*
 * TVflash.java
 *
 * Created on 8. mars 2001, 10:56
 */
package neqsim.thermodynamicoperations.flashops;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.component.ComponentInterface;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.system.SystemInterface;

/**
 * TVflash class.
 *
 * @author even solbraa
 * @version $Id: $Id
 */
public class TVfractionFlash extends Flash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(TVfractionFlash.class);

    /**
     * Maximum consecutive failures before aborting.
     */
    private static final int MAX_CONSECUTIVE_FAILURES = 3;

    double Vfractionspec = 0;

    Flash tpFlash;

    double oldPres = 1.0;

    private boolean reportedUncountableState = false;

    /**
     * Flag indicating if the flash calculation converged successfully.
     */
    private boolean converged = false;

    /**
     * Whether the vapor volume fraction objective uses the Peneloux volume-corrected phase volumes. Enabled by default so
     * vapor/liquid volume ratios (for example the ASTM D6377 VPCR4 4:1 ratio) reflect the corrected liquid density.
     */
    private boolean useVolumeCorrection = true;

    /**
     * Constructor for TVflash.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param Vfractionspec a double
     */
    public TVfractionFlash(SystemInterface system, double Vfractionspec) {
        this.system = system;
        this.tpFlash = new TPflash(system);
        this.Vfractionspec = Vfractionspec;
    }

    public boolean isUseVolumeCorrection() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUseVolumeCorrection(boolean useVolumeCorrection) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdQdVdP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdQdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double solveQ() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isConverged() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public org.jfree.chart.JFreeChart getJFreeChart(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private boolean stateHasUncountableNumbers(SystemInterface sys) {
        for (int phaseIndex = 0; phaseIndex < sys.getNumberOfPhases(); phaseIndex++) {
            PhaseInterface phase = sys.getPhase(phaseIndex);
            if (phase == null) {
                continue;
            }
            if (!Double.isFinite(phase.getBeta())) {
                reportNonFinite("phase beta", phaseIndex, null, phase.getBeta());
                return true;
            }
            if (!Double.isFinite(phase.getZ())) {
                reportNonFinite("phase Z", phaseIndex, null, phase.getZ());
                return true;
            }
            for (int compIndex = 0; compIndex < phase.getNumberOfComponents(); compIndex++) {
                ComponentInterface component = phase.getComponent(compIndex);
                double x = component.getx();
                if (!Double.isFinite(x) || x < 0.0) {
                    reportNonFinite("component x", phaseIndex, component.getComponentName(), x);
                    return true;
                }
                double logPhi = component.getLogFugacityCoefficient();
                if (!Double.isFinite(logPhi)) {
                    reportNonFinite("component logPhi", phaseIndex, component.getComponentName(), logPhi);
                    return true;
                }
                double phi = component.getFugacityCoefficient();
                if (!Double.isFinite(phi) || phi <= 0.0) {
                    reportNonFinite("component phi", phaseIndex, component.getComponentName(), phi);
                    return true;
                }
            }
        }
        return false;
    }

    private void reportNonFinite(String field, int phaseIndex, String componentName, double value) {
        if (reportedUncountableState) {
            return;
        }
        reportedUncountableState = true;
        if (componentName != null) {
            logger.debug("Solution contains uncountable numbers: {} for component '{}' in phase {} (value={})", field, componentName, phaseIndex, value);
        } else {
            logger.debug("Solution contains uncountable numbers: {} in phase {} (value={})", field, phaseIndex, value);
        }
    }
}
