package neqsim.thermodynamicoperations.flashops.saturationops;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * SolidComplexTemperatureCalc class.
 *
 * @author asmund
 * @version $Id: $Id
 */
public class SolidComplexTemperatureCalc extends ConstantDutyTemperatureFlash {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(SolidComplexTemperatureCalc.class);

    String comp1;

    String comp2;

    /**
     * Default Kcomplex value.
     */
    public double Kcomplex = 0.133736021815520500;

    /**
     * Default HrefComplex value.
     */
    public double HrefComplex = 4598.717135;

    /**
     * Default TrefComplex value.
     */
    public double TrefComplex = 244.19;

    /**
     * Constructor for SolidComplexTemperatureCalc.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public SolidComplexTemperatureCalc(SystemInterface system) {
        super(system);
    }

    /**
     * Constructor for SolidComplexTemperatureCalc.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param comp1 a {@link java.lang.String} object
     * @param comp2 a {@link java.lang.String} object
     */
    public SolidComplexTemperatureCalc(SystemInterface system, String comp1, String comp2) {
        this(system);
        this.comp1 = comp1;
        this.comp2 = comp2;
        if (comp1.equals("MEG") && comp2.equals("water")) {
            Kcomplex = 0.168048;
            HrefComplex = 14450.0;
            TrefComplex = 223.95;
        }
        // TEGwater parameters
        if (comp1.equals("TEG") && comp2.equals("water")) {
            // Kcomplex = 0.157232243643;
            Kcomplex = 0.148047309951772870;
            // HrefComplex = 4863.59239495220;
            HrefComplex = 6629.1366952637;
            TrefComplex = 244.19;
        }
        if (comp1.equals("methanol") && comp2.equals("water")) {
            Kcomplex = 0.208059;
            HrefComplex = 8540.0;
            TrefComplex = 171.25;
        }
    }

    public void runOld() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void printToFile(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getKcomplex() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setKcomplex(double Kcomplex) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHrefComplex() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHrefComplex(double HrefComplex) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTrefComplex() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTrefComplex(double TrefComplex) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
