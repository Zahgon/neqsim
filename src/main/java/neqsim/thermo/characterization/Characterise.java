package neqsim.thermo.characterization;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;

/**
 * Characterise class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class Characterise implements java.io.Serializable, Cloneable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(Characterise.class);

    SystemInterface system = null;

    TBPCharacterize TBPCharacterise = null;

    private TBPModelInterface TBPfractionModel = null;

    private PlusFractionModel plusFractionModelSelector = null;

    private PlusFractionModelInterface plusFractionModel = null;

    private LumpingModelInterface lumpingModel = null;

    protected String TBPFractionModelName = "PedersenSRK";

    protected LumpingModel lumpingModelSelector = null;

    protected TBPfractionModel TBPfractionModelSelector;

    /**
     * Constructor for Characterise.
     */
    public Characterise() {
    }

    /**
     * Constructor for Characterise.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public Characterise(SystemInterface system) {
        this.system = system;
        TBPCharacterise = new neqsim.thermo.characterization.TBPCharacterize(system);
        TBPfractionModelSelector = new TBPfractionModel();
        TBPfractionModel = TBPfractionModelSelector.getModel("");
        lumpingModelSelector = new LumpingModel(system);
        lumpingModel = lumpingModelSelector.getModel("");
        plusFractionModelSelector = new PlusFractionModel(system);
        plusFractionModel = plusFractionModelSelector.getModel("");
    }

    public void setThermoSystem(SystemInterface system) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public Characterise clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public TBPModelInterface getTBPModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTBPModel(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLumpingModel(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPlusFractionModel(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public PlusFractionModelInterface getPlusFractionModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Characterise setGammaShapeParameter(double alpha) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Characterise setGammaMinMW(double eta) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Characterise setAutoEstimateGammaAlpha(boolean autoEstimate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Characterise setGammaDensityModel(String densityModel) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public LumpingModelInterface getLumpingModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public LumpingConfigBuilder configureLumping() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void characterisePlusFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SystemInterface characterizeToReference(SystemInterface referenceFluid) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SystemInterface characterizeToReference(SystemInterface referenceFluid, CharacterizationOptions options) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Characterise transferBipsFrom(SystemInterface referenceFluid) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
