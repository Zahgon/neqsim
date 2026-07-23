package neqsim.process.mpc;

import java.io.Serializable;

/**
 * Result of a linearization operation containing the gain matrix and metadata.
 *
 * <p>
 * The linearization result captures the sensitivity of controlled variables (CVs) to manipulated variables (MVs) and
 * disturbance variables (DVs) around an operating point. These sensitivities form the gain matrices used by linear MPC
 * algorithms.
 * </p>
 *
 * <p>
 * The gain matrix G[i][j] represents ∂CV[i]/∂MV[j], the change in CV[i] per unit change in MV[j]. Similarly, the
 * disturbance gain matrix D[i][k] represents ∂CV[i]/∂DV[k].
 * </p>
 *
 * @author Even Solbraa
 * @version 1.0
 * @since 3.0
 */
public class LinearizationResult implements Serializable {

    private static final long serialVersionUID = 1000L;

    /**
     * Gain matrix: gainMatrix[cv][mv] = ∂CV/∂MV.
     */
    private final double[][] gainMatrix;

    /**
     * Disturbance gain matrix: disturbanceGainMatrix[cv][dv] = ∂CV/∂DV.
     */
    private final double[][] disturbanceGainMatrix;

    /**
     * Operating point values for MVs.
     */
    private final double[] mvOperatingPoint;

    /**
     * Operating point values for CVs.
     */
    private final double[] cvOperatingPoint;

    /**
     * Operating point values for DVs.
     */
    private final double[] dvOperatingPoint;

    /**
     * Names of MVs.
     */
    private final String[] mvNames;

    /**
     * Names of CVs.
     */
    private final String[] cvNames;

    /**
     * Names of DVs.
     */
    private final String[] dvNames;

    /**
     * Perturbation size used for finite differences.
     */
    private final double perturbationSize;

    /**
     * Time taken for linearization (milliseconds).
     */
    private final long computationTimeMs;

    /**
     * Whether linearization was successful.
     */
    private final boolean successful;

    /**
     * Error message if linearization failed.
     */
    private final String errorMessage;

    /**
     * Construct a successful linearization result.
     *
     * @param gainMatrix the MV-to-CV gain matrix
     * @param disturbanceGainMatrix the DV-to-CV gain matrix
     * @param mvOperatingPoint MV values at operating point
     * @param cvOperatingPoint CV values at operating point
     * @param dvOperatingPoint DV values at operating point
     * @param mvNames names of MVs
     * @param cvNames names of CVs
     * @param dvNames names of DVs
     * @param perturbationSize perturbation used
     * @param computationTimeMs time taken
     */
    public LinearizationResult(double[][] gainMatrix, double[][] disturbanceGainMatrix, double[] mvOperatingPoint, double[] cvOperatingPoint, double[] dvOperatingPoint, String[] mvNames, String[] cvNames, String[] dvNames, double perturbationSize, long computationTimeMs) {
        this.gainMatrix = deepCopy(gainMatrix);
        this.disturbanceGainMatrix = deepCopy(disturbanceGainMatrix);
        this.mvOperatingPoint = mvOperatingPoint != null ? mvOperatingPoint.clone() : new double[0];
        this.cvOperatingPoint = cvOperatingPoint != null ? cvOperatingPoint.clone() : new double[0];
        this.dvOperatingPoint = dvOperatingPoint != null ? dvOperatingPoint.clone() : new double[0];
        this.mvNames = mvNames != null ? mvNames.clone() : new String[0];
        this.cvNames = cvNames != null ? cvNames.clone() : new String[0];
        this.dvNames = dvNames != null ? dvNames.clone() : new String[0];
        this.perturbationSize = perturbationSize;
        this.computationTimeMs = computationTimeMs;
        this.successful = true;
        this.errorMessage = null;
    }

    /**
     * Construct a failed linearization result.
     *
     * @param errorMessage the error description
     * @param computationTimeMs time taken before failure
     */
    public LinearizationResult(String errorMessage, long computationTimeMs) {
        this.gainMatrix = new double[0][0];
        this.disturbanceGainMatrix = new double[0][0];
        this.mvOperatingPoint = new double[0];
        this.cvOperatingPoint = new double[0];
        this.dvOperatingPoint = new double[0];
        this.mvNames = new String[0];
        this.cvNames = new String[0];
        this.dvNames = new String[0];
        this.perturbationSize = 0;
        this.computationTimeMs = computationTimeMs;
        this.successful = false;
        this.errorMessage = errorMessage;
    }

    private double[][] deepCopy(double[][] matrix) {
        if (matrix == null) {
            return new double[0][0];
        }
        double[][] copy = new double[matrix.length][];
        for (int i = 0; i < matrix.length; i++) {
            copy[i] = matrix[i] != null ? matrix[i].clone() : new double[0];
        }
        return copy;
    }

    public boolean isSuccessful() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getErrorMessage() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getGainMatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGain(int cvIndex, int mvIndex) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGain(String cvName, String mvName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getDisturbanceGainMatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDisturbanceGain(int cvIndex, int dvIndex) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getMvOperatingPoint() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getCvOperatingPoint() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getDvOperatingPoint() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String[] getMvNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String[] getCvNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String[] getDvNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumMV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumCV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getNumDV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPerturbationSize() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public long getComputationTimeMs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getGainsForCV(int cvIndex) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getGainsForMV(int mvIndex) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private int findIndex(String[] names, String name) {
        if (name == null || names == null) {
            return -1;
        }
        for (int i = 0; i < names.length; i++) {
            if (name.equals(names[i])) {
                return i;
            }
        }
        return -1;
    }

    public String formatGainMatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
