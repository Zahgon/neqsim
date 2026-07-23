package neqsim.process.equipment.util;

import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.physicalproperties.PhysicalPropertyType;
import neqsim.process.equipment.TwoPortEquipment;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * GORfitter class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class MPFMfitter extends TwoPortEquipment {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(MPFMfitter.class);

    double pressure = ThermodynamicConstantsInterface.referencePressure;

    double temperature = 15.0;

    // "actual";
    private String referenceConditions = "standard";

    private boolean fitAsGVF = false;

    private double GOR = 120.0;

    private double GVF;

    String unitT = "C";

    String unitP = "bara";

    SystemInterface referenceFluidPackage = null;

    @Deprecated
    public /**
     * Constructor for MPFMfitter.
     */
    MPFMfitter() {
        super("MPFMfitter fitter");
    }

    /**
     * Constructor for MPFMfitter.
     *
     * @param stream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    @Deprecated
    public MPFMfitter(StreamInterface stream) {
        this("MPFMfitter", stream);
    }

    /**
     * Constructor for MPFMfitter.
     *
     * @param name a {@link java.lang.String} object
     * @param stream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public MPFMfitter(String name, StreamInterface stream) {
        super(name, stream);
    }

    public double getGFV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setInletStream(StreamInterface inletStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPressure(double pressure, String unitP) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTemperature(double temperature, String unitT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGOR() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGOR(double gOR) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGVF(double gvf) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getReferenceConditions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReferenceConditions(String referenceConditions) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isFitAsGVF() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFitAsGVF(boolean fitAsGVF) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SystemInterface getReferenceFluidPackage() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReferenceFluidPackage(SystemInterface referenceFluidPackage) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
