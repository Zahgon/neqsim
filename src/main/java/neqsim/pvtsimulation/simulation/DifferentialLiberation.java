package neqsim.pvtsimulation.simulation;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.phase.PhaseType;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkEos;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * DifferentialLiberation class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class DifferentialLiberation extends BasePVTsimulation {

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(DifferentialLiberation.class);

    double VoilStd = 0.0;

    double[] relativeVolume = null;

    double[] totalVolume = null;

    double[] liquidVolumeRelativeToVsat = null;

    double[] liquidVolume = null;

    private double[] oilDensity = null;

    private double[] gasStandardVolume = null;

    double saturationVolume = 0;

    double saturationPressure = 0;

    boolean saturationConditionFound = false;

    private double[] Bo;

    private double[] Bg;

    private double[] Rs;

    private double[] Zgas;

    private double[] relGasGravity;

    double[] gasVolume;

    /**
     * Constructor for DifferentialLiberation.
     *
     * @param tempSystem a {@link neqsim.thermo.system.SystemInterface} object
     */
    public DifferentialLiberation(SystemInterface tempSystem) {
        super(tempSystem);
    }

    public void calcSaturationConditions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void runCalc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getRelativeVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSaturationPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getBo() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getBg() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getRs() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getZgas() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getRelGasGravity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getGasStandardVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getOilDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // =====================================================
    // QC Methods - Whitson PVT Methodology
    // =====================================================
    public boolean validateBoMonotonicity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean validateRsMonotonicity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean validateBgMonotonicity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean validateOilDensityMonotonicity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateMaterialBalanceResidual() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getShrinkage() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String generateQCReport() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
