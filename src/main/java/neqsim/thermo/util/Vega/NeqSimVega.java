package neqsim.thermo.util.Vega;

import org.netlib.util.StringW;
import org.netlib.util.doubleW;
import org.netlib.util.intW;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkEos;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * NeqSimVega class.
 *
 * @author [author]
 */
public class NeqSimVega {

    PhaseInterface phase = null;

    Vega Vega = new Vega();

    /**
     * Constructor for NeqSimGERG2008.
     */
    public NeqSimVega() {
    }

    /**
     * Constructor for NeqSimGERG2008.
     *
     * @param phase a {@link neqsim.thermo.phase.PhaseInterface} object
     */
    public NeqSimVega(PhaseInterface phase) {
        this.setPhase(phase);
        if (Double.isNaN(Vega.R) || Vega.R == 0) {
            Vega.SetupVega();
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

    /**
     * getMolarMass.
     *
     * @return a double
     */
    // public double getMolarMass() {
    // doubleW mm = new doubleW(0.0);
    // GERG2008.MolarMassGERG(normalizedGERGComposition, mm);
    // return mm.val / 1.0e3;
    // }
    public double getMolarDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public doubleW[] getAlpha0_Vega() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public doubleW[][] getAlphares_Vega() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] propertiesVega(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getProperties(PhaseInterface phase, String[] properties) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] propertiesVega() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPhase(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * normalizeComposition.
     */
    /*
   * public void normalizeComposition() { double result = 0; for (double value : notNormalizedGERGComposition) { result
   * += value; } for (int k = 0; k < normalizedGERGComposition.length; k++) { normalizedGERGComposition[k] =
   * notNormalizedGERGComposition[k] / result; } }
   */
    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
