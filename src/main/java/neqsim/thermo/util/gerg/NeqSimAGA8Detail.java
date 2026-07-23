package neqsim.thermo.util.gerg;

import org.netlib.util.StringW;
import org.netlib.util.doubleW;
import org.netlib.util.intW;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkEos;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * NeqSimAGA8Detail class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class NeqSimAGA8Detail {

    double[] normalizedGERGComposition = new double[21 + 1];

    double[] notNormalizedGERGComposition = new double[21 + 1];

    PhaseInterface phase = null;

    DETAIL DETAIL = new DETAIL();

    /**
     * Constructor for NeqSimAGA8Detail.
     */
    public NeqSimAGA8Detail() {
    }

    /**
     * Constructor for NeqSimAGA8Detail.
     *
     * @param phase a {@link neqsim.thermo.phase.PhaseInterface} object
     */
    public NeqSimAGA8Detail(PhaseInterface phase) {
        this.setPhase(phase);
        if (Double.isNaN(DETAIL.RDetail) || DETAIL.RDetail == 0) {
            DETAIL.SetupDetail();
        }
    }

    public double getMolarDensity(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDensity(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMolarMass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMolarDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] propertiesDetail(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getProperties(PhaseInterface phase, String[] properties) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] propertiesDetail() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPhase(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void normalizeComposition() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
