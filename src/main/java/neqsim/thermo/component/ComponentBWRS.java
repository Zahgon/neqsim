package neqsim.thermo.component;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.phase.PhaseBWRSEos;
import neqsim.thermo.phase.PhaseInterface;

/**
 * ComponentBWRS class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class ComponentBWRS extends ComponentSrk {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ComponentBWRS.class);

    /**
     * Unit conversion factor for MBWR-32 parameters. The database coefficients are calibrated in MPa-based units (density
     * in mol/L), while the framework uses R_SI = 8.3144621 J/(mol·K). Since R_SI / R_MPa = 1000, this factor compensates
     * for the unit mismatch in Helmholtz functions.
     */
    private static final double MBWR_UNIT_FACTOR = 1e3;

    int OP = 9;

    int OE = 6;

    private double[] aBWRS = new double[32];

    private double[] BP = new double[OP];

    private double[] BE = new double[OE];

    private double[] BPdT = new double[OP];

    private double[] BEdT = new double[OE];

    private double[] BPdTdT = new double[OP];

    private double[] BEdTdT = new double[OE];

    double rhoc = 0.0;

    double gammaBWRS = 0.0;

    PhaseBWRSEos refPhaseBWRS = null;

    /**
     * Constructor for ComponentBWRS.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentBWRS(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
        boolean paramsFound = false;
        try (neqsim.util.database.NeqSimDataBase database = new neqsim.util.database.NeqSimDataBase()) {
            java.sql.ResultSet dataSet = null;
            try {
                dataSet = database.getResultSet(("SELECT * FROM mbwr32param WHERE name='" + name + "'"));
                if (dataSet.next()) {
                    dataSet.getClob("name");
                    for (int i = 0; i < 32; i++) {
                        aBWRS[i] = Double.parseDouble(dataSet.getString("a" + i));
                    }
                    rhoc = Double.parseDouble(dataSet.getString("rhoc"));
                    gammaBWRS = 1.0 / (rhoc * rhoc);
                    paramsFound = true;
                }
            } catch (Exception ex) {
                logger.error(ex.getMessage(), ex);
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        if (!paramsFound) {
            // Estimate rhoc from critical volume so the mixture gamma mixing rule works.
            // criticalVolume is in cm3/mol (set by parent Component class from database).
            // rhoc in mol/L = 1000 / Vc(cm3/mol).
            double Vc = getCriticalVolume();
            if (Vc > 0) {
                rhoc = 1000.0 / Vc;
            } else {
                // Last resort: use critical properties via Zc = Pc*Vc/(R*Tc)
                // Approximate rhoc using Pc/(Zc*R_MPa*Tc) with Zc~0.27
                double Tc = getTC();
                // bara to MPa
                double Pc = getPC() / 10.0;
                if (Tc > 0 && Pc > 0) {
                    rhoc = Pc / (0.27 * 0.008314 * Tc);
                } else {
                    // safe default ~methane-like
                    rhoc = 10.0;
                }
            }
            gammaBWRS = 1.0 / (rhoc * rhoc);
            logger.warn("MBWR-32 parameters not found for component '{}'. " + "Only methane and ethane have MBWR-32 parameters. " + "This component will behave as ideal gas in BWRS calculations " + "(estimated rhoc={} mol/L from critical volume). " + "Consider using GERG-2008 (SystemGERG2008Eos) for multi-component gas mixtures.", name, String.format("%.2f", rhoc));
        }
    }

    /**
     * Constructor for ComponentBWRS.
     *
     * @param number a int. Not used.
     * @param TC Critical temperature [K]
     * @param PC Critical pressure [bara]
     * @param M Molar mass
     * @param a Acentric factor
     * @param moles Total number of moles of component.
     */
    public ComponentBWRS(int number, double TC, double PC, double M, double a, double moles) {
        super(number, TC, PC, M, a, moles);
    }

    @Override
    public ComponentBWRS clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init(double temperature, double pressure, double totalNumberOfMoles, double beta, int initType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdN(PhaseInterface phase, int numberOfComponentphases, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFpoldn(PhaseInterface phase, int numberOfComponentphases, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getdRhodn(PhaseInterface phase, int numberOfComponentphases, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getELdn(PhaseInterface phase, int numberOfComponentphases, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFexpdn(PhaseInterface phase, int numberOfComponentphases, double temperature, double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getABWRS() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getABWRS(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setABWRS(double[] aBWRS) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBP(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBP(double[] BP) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getBE() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBE(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBE(double[] BE) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRefPhaseBWRS(neqsim.thermo.phase.PhaseBWRSEos refPhaseBWRS) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGammaBWRS() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGammaBWRS(double gammaBWRS) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getBPdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBPdT(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBPdT(double[] BPdT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getBEdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBEdT(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBEdT(double[] BEdT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBPdTdT(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBEdTdT(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRhoc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRhoc(double rhoc) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean equals(Object obj) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
