package neqsim.standards.oilquality;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;

/**
 * Estimated Smoke Point - ASTM D1322 (screening correlation).
 *
 * <p>
 * The smoke point is the maximum flame height in millimetres at which a kerosene / jet fuel burns without smoking. It
 * is a measure of the burning quality and is controlled in aviation turbine fuel specifications (e.g. Jet A-1 requires
 * a smoke point of at least 25 mm). A high smoke point indicates a paraffinic, low-aromatic fuel.
 * </p>
 *
 * <p>
 * <b>This class returns an estimate, not a laboratory measurement.</b> The smoke point tracks aromaticity, which is
 * captured here through the estimated aniline point from {@link Standard_ASTM_D611}. A more paraffinic fuel has a
 * higher aniline point and a higher smoke point:
 * </p>
 *
 * <pre>
 * {@code
 * SmokePoint[mm] = sp0 + sp1 * anilinePoint[C]
 * }
 * </pre>
 *
 * <p>
 * with defaults {@code sp0 = 8.5}, {@code sp1 = 0.325}, anchored to: paraffinic kerosene (aniline point &asymp; 60
 * &deg;C &rarr; smoke point &asymp; 28 mm) and aromatic kerosene (aniline point &asymp; 20 &deg;C &rarr; smoke point
 * &asymp; 15 mm). The coefficients are configurable so the correlation can be calibrated to measured assay data. For
 * rigorous work, calibrate against ASTM D1322 laboratory data.
 * </p>
 *
 * <p>
 * Usage example:
 * </p>
 *
 * <pre>
 * {@code
 * Standard_ASTM_D1322 smoke = new Standard_ASTM_D1322(jetFluid);
 * smoke.calculate();
 * double smokePointMm = smoke.getValue("smokePoint", "mm");
 * }
 * </pre>
 *
 * @author ESOL
 * @version 1.0
 */
public class Standard_ASTM_D1322 extends neqsim.standards.Standard {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(Standard_ASTM_D1322.class);

    /**
     * Smoke point in millimetres.
     */
    private double smokePointMm = Double.NaN;

    /**
     * Aniline point in Celsius used in the correlation.
     */
    private double anilinePointC = Double.NaN;

    /**
     * Correlation intercept coefficient.
     */
    private double sp0 = 8.5;

    /**
     * Correlation aniline-point coefficient.
     */
    private double sp1 = 0.325;

    /**
     * Optional minimum smoke-point specification limit in mm (NaN = no limit).
     */
    private double minSmokeSpecMm = Double.NaN;

    /**
     * Constructor for Standard_ASTM_D1322.
     *
     * @param thermoSystem a {@link neqsim.thermo.system.SystemInterface} object representing the fuel
     */
    public Standard_ASTM_D1322(SystemInterface thermoSystem) {
        super("Standard_ASTM_D1322", "ASTM D1322 - Estimated Smoke Point", thermoSystem);
    }

    @Override
    public void calculate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getValue(String returnParameter, String returnUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getValue(String returnParameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getUnit(String returnParameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isOnSpec() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCorrelationCoefficients(double newSp0, double newSp1) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMinSmokeSpec(double minSmokeMm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void clearMinSmokeSpec() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
