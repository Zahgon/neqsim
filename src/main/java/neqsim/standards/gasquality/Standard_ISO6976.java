package neqsim.standards.gasquality;

import java.text.DecimalFormat;
import java.text.FieldPosition;
import java.util.ArrayList;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.system.SystemInterface;

/**
 * Standard_ISO6976 class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class Standard_ISO6976 extends neqsim.standards.Standard implements neqsim.thermo.ThermodynamicConstantsInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(Standard_ISO6976.class);

    // metering conditions
    ArrayList<String> componentsNotDefinedByStandard = new ArrayList<String>();

    double volRefT = 0;

    double volRefP = ThermodynamicConstantsInterface.referencePressure;

    // ThermodynamicConstantsInterface.R
    double R = 8.314510;

    double molRefm3 = 0.0;

    // combustion conditions
    double energyRefT = 25;

    double energyRefP = ThermodynamicConstantsInterface.referencePressure;

    // mass volume molar
    String referenceType = "volume";

    String energyUnit = "KJ/Nm3";

    double energy = 1.0;

    double Zmix0 = 1.0;

    double Zmix15 = 1.0;

    double Zmix20 = 1.0;

    double Zair0 = 0.99941;

    double Zair15 = 0.99958;

    double Zair20 = 0.99963;

    double averageCarbonNumber = 0.0;

    int[] carbonNumber;

    double[] M;

    double[] Z0;

    double[] Z15;

    double[] Z20;

    double[] bsqrt0;

    double[] bsqrt15;

    double[] bsqrt20;

    double[] Hsup0;

    double[] Hsup15;

    double[] Hsup20;

    double[] Hsup25;

    double[] Hsup60F;

    double[] Hinf0;

    double[] Hinf15;

    double[] Hinf20;

    double[] Hinf25;

    double[] Hinf60F;

    double Mmix = 0.0;

    double HsupIdeal0 = 0.0;

    double HsupIdeal15 = 0.0;

    double HsupIdeal20 = 0.0;

    double HsupIdeal25 = 0.0;

    double HsupIdeal60F = 0.0;

    double HinfIdeal0 = 0.0;

    double HinfIdeal15 = 0.0;

    double HinfIdeal20 = 0.0;

    double HinfIdeal25 = 0.0;

    double HinfIdeal60F = 0.0;

    double wobbeIdeal = 0.0;

    double wobbeReal = 0.0;

    double relDensIdeal = 0.0;

    double relDensReal = 0.0;

    double densIdeal = 0.0;

    double densReal = 0.0;

    /**
     * Constructor for Standard_ISO6976.
     *
     * @param thermoSystem SystemInterface to base object on
     */
    public Standard_ISO6976(SystemInterface thermoSystem) {
        this("Standard_ISO6976", "Calculation of calorific values, density, relative density and Wobbe index from composition", thermoSystem);
    }

    /**
     * Constructor for Standard_ISO6976.
     *
     * @param name Name of standard
     * @param description Description of standard
     * @param thermoSystem SystemInterface to base object on
     */
    public Standard_ISO6976(String name, String description, SystemInterface thermoSystem) {
        super(name, description, thermoSystem);
        M = new double[thermoSystem.getPhase(0).getNumberOfComponents()];
        carbonNumber = new int[thermoSystem.getPhase(0).getNumberOfComponents()];
        Z0 = new double[thermoSystem.getPhase(0).getNumberOfComponents()];
        Z15 = new double[thermoSystem.getPhase(0).getNumberOfComponents()];
        Z20 = new double[thermoSystem.getPhase(0).getNumberOfComponents()];
        bsqrt0 = new double[thermoSystem.getPhase(0).getNumberOfComponents()];
        bsqrt15 = new double[thermoSystem.getPhase(0).getNumberOfComponents()];
        bsqrt20 = new double[thermoSystem.getPhase(0).getNumberOfComponents()];
        Hsup0 = new double[thermoSystem.getPhase(0).getNumberOfComponents()];
        Hsup15 = new double[thermoSystem.getPhase(0).getNumberOfComponents()];
        Hsup20 = new double[thermoSystem.getPhase(0).getNumberOfComponents()];
        Hsup25 = new double[thermoSystem.getPhase(0).getNumberOfComponents()];
        Hsup60F = new double[thermoSystem.getPhase(0).getNumberOfComponents()];
        Hinf0 = new double[thermoSystem.getPhase(0).getNumberOfComponents()];
        Hinf15 = new double[thermoSystem.getPhase(0).getNumberOfComponents()];
        Hinf20 = new double[thermoSystem.getPhase(0).getNumberOfComponents()];
        Hinf25 = new double[thermoSystem.getPhase(0).getNumberOfComponents()];
        Hinf60F = new double[thermoSystem.getPhase(0).getNumberOfComponents()];
        try (neqsim.util.database.NeqSimDataBase database = new neqsim.util.database.NeqSimDataBase()) {
            java.sql.ResultSet dataSet = null;
            for (int i = 0; i < thermoSystem.getPhase(0).getNumberOfComponents(); i++) {
                try {
                    dataSet = database.getResultSet(("SELECT * FROM ISO6976constants WHERE ComponentName='" + this.thermoSystem.getPhase(0).getComponent(i).getName() + "'"));
                    dataSet.next();
                    dataSet.getString("ID");
                } catch (Exception ex) {
                    try {
                        String compName = "inert";
                        String compType = this.thermoSystem.getPhase(0).getComponent(i).getComponentType();
                        if (compType.equals("HC") || compType.equals("TBP") || compType.equals("plus")) {
                            compName = "n-heptane";
                        } else if (compType.equals("alcohol") || compType.equals("glycol")) {
                            compName = "methanol";
                        }
                        dataSet.close();
                        dataSet = database.getResultSet(("SELECT * FROM iso6976constants WHERE ComponentName='" + compName + "'"));
                        M[i] = this.thermoSystem.getPhase(0).getComponent(i).getMolarMass();
                        dataSet.next();
                    } catch (Exception ex2) {
                        logger.error(ex2.getMessage());
                    }
                    componentsNotDefinedByStandard.add(this.thermoSystem.getPhase(0).getComponent(i).getComponentName());
                }
                if (dataSet == null) {
                    logger.error("No ISO6976 data found for component " + this.thermoSystem.getPhase(0).getComponent(i).getName());
                    continue;
                }
                carbonNumber[i] = Integer.parseInt(dataSet.getString("numberOfCarbon"));
                M[i] = Double.parseDouble(dataSet.getString("MolarMass"));
                Z0[i] = Double.parseDouble(dataSet.getString("Z0"));
                Z15[i] = Double.parseDouble(dataSet.getString("Z15"));
                Z20[i] = Double.parseDouble(dataSet.getString("Z20"));
                bsqrt0[i] = Double.parseDouble(dataSet.getString("srtb0"));
                bsqrt15[i] = Double.parseDouble(dataSet.getString("srtb15"));
                bsqrt20[i] = Double.parseDouble(dataSet.getString("srtb20"));
                Hsup0[i] = Double.parseDouble(dataSet.getString("Hsupmolar0"));
                Hsup15[i] = Double.parseDouble(dataSet.getString("Hsupmolar15"));
                Hsup20[i] = Double.parseDouble(dataSet.getString("Hsupmolar20"));
                Hsup25[i] = Double.parseDouble(dataSet.getString("Hsupmolar25"));
                Hsup60F[i] = Double.parseDouble(dataSet.getString("Hsupmolar60F"));
                Hinf0[i] = Double.parseDouble(dataSet.getString("Hinfmolar0"));
                Hinf15[i] = Double.parseDouble(dataSet.getString("Hinfmolar15"));
                Hinf20[i] = Double.parseDouble(dataSet.getString("Hinfmolar20"));
                Hinf25[i] = Double.parseDouble(dataSet.getString("Hinfmolar25"));
                Hinf60F[i] = Double.parseDouble(dataSet.getString("Hinfmolar60F"));
            }
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
        // logger.info("ok adding components in " + getName());
    }

    /**
     * Constructor for Standard_ISO6976.
     *
     * @param thermoSystem a {@link neqsim.thermo.system.SystemInterface} object
     * @param volumetricReferenceTemperaturedegC a double (valid are 0, 15, 15.55 and 20)
     * @param energyReferenceTemperaturedegC a double (valid are 0, 15, 15.55 and 20)
     * @param calculationType a {@link java.lang.String} object
     */
    public Standard_ISO6976(SystemInterface thermoSystem, double volumetricReferenceTemperaturedegC, double energyReferenceTemperaturedegC, String calculationType) {
        this(thermoSystem);
        this.referenceType = calculationType;
        volRefT = volumetricReferenceTemperaturedegC;
        energyRefT = energyReferenceTemperaturedegC;
    }

    @Override
    public void calculate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getValue(String returnParameter, String returnUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void checkReferenceCondition() {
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

    @Override
    public String[][] createTable(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEnergyRefT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEnergyRefT(double energyRefT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEnergyRefP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEnergyRefP(double energyRefP) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getVolRefT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setVolRefT(double volRefT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ArrayList<String> getComponentsNotDefinedByStandard() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalMolesOfInerts() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void removeInertsButNitrogen() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAverageCarbonNumber() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getReferenceType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReferenceType(String referenceType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
