package neqsim.process.safety.risk.sis.nog070;

import java.io.Serializable;
import com.google.gson.GsonBuilder;

/**
 * Result of a NOG 070 SIL determination for a Safety Instrumented Function.
 *
 * <p>
 * Compares the achieved SIL (derived from a calculated PFD<sub>avg</sub>) against the NOG 070 minimum SIL for the given
 * SIF type and reports whether the design is NOG 070 compliant.
 * </p>
 *
 * <p>
 * The SIL <em>achieved</em> from the PFD is the standard IEC 61511 mapping:
 * </p>
 *
 * <table>
 * <caption>PFD to SIL mapping (IEC 61508/61511)</caption>
 * <tr>
 * <th>PFD<sub>avg</sub> range</th>
 * <th>Achieved SIL</th>
 * </tr>
 * <tr>
 * <td>1.0e-5 &le; PFD &lt; 1.0e-4</td>
 * <td>4</td>
 * </tr>
 * <tr>
 * <td>1.0e-4 &le; PFD &lt; 1.0e-3</td>
 * <td>3</td>
 * </tr>
 * <tr>
 * <td>1.0e-3 &le; PFD &lt; 1.0e-2</td>
 * <td>2</td>
 * </tr>
 * <tr>
 * <td>1.0e-2 &le; PFD &lt; 1.0e-1</td>
 * <td>1</td>
 * </tr>
 * </table>
 *
 * @author ESOL
 * @version 1.0
 */
public class Nog070SilDetermination implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Nog070SifType sifType;

    private final double pfdAvg;

    private final int achievedSil;

    private final int minimumSil;

    private final boolean compliant;

    private final String message;

    /**
     * Constructs a NOG 070 SIL determination result.
     *
     * @param sifType the SIF type catalogued by NOG 070
     * @param pfdAvg the calculated average probability of failure on demand
     * @param achievedSil the SIL derived from PFD per IEC 61508/61511
     * @param minimumSil the NOG 070 minimum SIL for the SIF type
     * @param compliant true when achievedSil &ge; minimumSil
     * @param message human readable summary
     */
    public Nog070SilDetermination(Nog070SifType sifType, double pfdAvg, int achievedSil, int minimumSil, boolean compliant, String message) {
        this.sifType = sifType;
        this.pfdAvg = pfdAvg;
        this.achievedSil = achievedSil;
        this.minimumSil = minimumSil;
        this.compliant = compliant;
        this.message = message;
    }

    public static Nog070SilDetermination evaluate(Nog070SifType sifType, double pfdAvg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static Nog070SilDetermination evaluate(Nog070SifType sifType, double pfdAvg, int minimumSil) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static int pfdToSil(double pfdAvg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Nog070SifType getSifType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPfdAvg() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getAchievedSil() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getMinimumSil() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isCompliant() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getMessage() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
