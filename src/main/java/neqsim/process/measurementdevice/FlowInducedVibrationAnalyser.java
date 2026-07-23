package neqsim.process.measurementdevice;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.pipeline.PipeBeggsAndBrills;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * FlowInducedVibrationAnalyser class.
 *
 * @author SEROS
 * @version $Id: $Id
 */
public class FlowInducedVibrationAnalyser extends MeasurementDeviceBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(WaterDewPointAnalyser.class);

    /**
     * Qualitative pipe-support-arrangement categories recognised by the Energy Institute LOF model.
     *
     * <p>
     * The LOF correlation classifies the support arrangement qualitatively (a measure of overall stiffness) rather than
     * by a precise support spacing. The order below runs from the stiffest (lowest predicted vibration) to the most
     * flexible (highest predicted vibration).
     * </p>
     */
    public static final String[] VALID_SUPPORT_ARRANGEMENTS = new String[] { "Stiff", "Medium stiff", "Medium", "Flexible" };

    /**
     * Informational support spacing in metres.
     *
     * <p>
     * <b>Not used by the LOF or FRMS correlations.</b> The Energy Institute LOF model selects its coefficients from the
     * qualitative {@link #supportArrangement} category, so this value is kept only for documentation / reporting (e.g. an
     * as-built spacing from a STID line list). To obtain a recommended support spacing use
     * {@code neqsim.process.mechanicaldesign.pipeline.TopsidePipingMechanicalDesignCalculator}.
     * </p>
     */
    private double supportDistance = 3;

    private Boolean calcSupportArrangement = false;

    // Consult with a mechanical engineer regarding
    private String supportArrangement = "Stiff";

    // either the support distance or
    // natural frequency of vibrations, especially if measurements have been taken
    // Likelihood of failure
    private String method = "LOF";

    private PipeBeggsAndBrills pipe;

    private Boolean segmentSet = false;

    private int segment;

    private double FRMSConstant = 6.7;

    /**
     * Constructor for WaterDewPointAnalyser.
     *
     * @param pipe a {@link neqsim.process.equipment.pipeline.PipeBeggsAndBrills} object
     */
    public FlowInducedVibrationAnalyser(PipeBeggsAndBrills pipe) {
        this("Pipeline Flow Induced Vibration Analyzer", pipe);
    }

    /**
     * Constructor for FlowInducedVibrationAnalyser.
     *
     * @param name Name of FlowInducedVibrationAnalyser
     * @param pipe a {@link neqsim.process.equipment.pipeline.PipeBeggsAndBrills} object
     */
    public FlowInducedVibrationAnalyser(String name, PipeBeggsAndBrills pipe) {
        super(name, pipe.getName() + " FIV analyser");
        this.pipe = pipe;
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getMeasuredValue(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getMethod() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMethod(String method) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSegment(int segment) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFRMSConstant(double frms) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSupportArrangement(String arrangement) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Build a human-readable list of the accepted support-arrangement categories.
     *
     * @return comma-separated, quoted list of valid arrangements
     */
    private static String validArrangementsString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < VALID_SUPPORT_ARRANGEMENTS.length; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append('"').append(VALID_SUPPORT_ARRANGEMENTS[i]).append('"');
        }
        return sb.toString();
    }

    public String getSupportArrangement() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSupportDistance(Double distance) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSupportDistance() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
