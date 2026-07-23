/*
 * BaseContract.java
 *
 * Created on 15. juni 2004, 21:43
 */
package neqsim.standards.salescontract;

import java.awt.BorderLayout;
import java.awt.Container;
import java.util.ArrayList;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.standards.StandardInterface;
import neqsim.standards.gasquality.BestPracticeHydrocarbonDewPoint;
import neqsim.standards.gasquality.Draft_ISO18453;
import neqsim.standards.gasquality.GasChromotograpyhBase;
import neqsim.standards.gasquality.Standard_ISO6974;
import neqsim.standards.gasquality.Standard_ISO6976;
import neqsim.standards.gasquality.SulfurSpecificationMethod;
import neqsim.standards.gasquality.UKspecifications_ICF_SI;
import neqsim.thermo.system.SystemInterface;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * BaseContract class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class BaseContract implements ContractInterface {

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(BaseContract.class);

    private String[][] resultTable = new String[50][9];

    double waterDewPointTemperature = -12.0;

    double waterDewPointSpecPressure = 70.0;

    private String contractName = "";

    ArrayList<ContractSpecification> spesifications = new ArrayList<ContractSpecification>();

    private int specificationsNumber = 0;

    /**
     * Constructor for BaseContract.
     */
    public BaseContract() {
    }

    /**
     * Constructor for BaseContract.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public BaseContract(SystemInterface system) {
        StandardInterface standard = new Draft_ISO18453(system);
        spesifications.add(new ContractSpecification("", "", "", "water dew point specification", standard, 0, 0, "degC", 0, 0, 0, ""));
    }

    /**
     * Constructor for BaseContract.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param terminal a {@link java.lang.String} object
     * @param country a {@link java.lang.String} object
     */
    public BaseContract(SystemInterface system, String terminal, String country) {
        // int numb = 0;
        this.setContractName(contractName);
        try (neqsim.util.database.NeqSimContractDataBase database = new neqsim.util.database.NeqSimContractDataBase();
            java.sql.ResultSet dataSet = database.getResultSet("SELECT * FROM gascontractspecifications WHERE TERMINAL='" + terminal + "'" + " AND COUNTRY='" + country + "'")) {
            while (dataSet.next()) {
                // numb++;
                StandardInterface method = getMethod(system, dataSet.getString("METHOD"));
                double referencePressure = Double.parseDouble(dataSet.getString("ReferencePbar"));
                method.setReferencePressure(referencePressure);
                spesifications.add(getSpecification(method, dataSet.getString("NAME"), dataSet.getString("SPECIFICATION"), dataSet.getString("COUNTRY"), dataSet.getString("TERMINAL"), Double.parseDouble(dataSet.getString("MINVALUE")), Double.parseDouble(dataSet.getString("MAXVALUE")), dataSet.getString("UNIT"), Double.parseDouble(dataSet.getString("ReferenceTdegC")), Double.parseDouble(dataSet.getString("ReferenceTdegC")), referencePressure, // dataSet.getString("Comments"));
                ""));
                // System.out.println(dataSet.getString("Comments"));
                // System.out.println("specification added..." + numb);
            }
        } catch (Exception ex) {
            logger.error("error in comp");
        } finally {
            specificationsNumber = spesifications.size();
        }
    }

    public StandardInterface getMethod(SystemInterface system, String methodName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ContractSpecification getSpecification(StandardInterface method, String specificationName, String specificationName2, String country, String terminal, double minValue, double maxValue, String unit, double referenceTemperature, double referenceTemperatureComb, double referencePressure, String comments) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void runCheck() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void display() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setContract(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getWaterDewPointTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setWaterDewPointTemperature(double waterDewPointTemperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getWaterDewPointSpecPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setWaterDewPointSpecPressure(double waterDewPointSpecPressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getSpecificationsNumber() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setSpecificationsNumber(int specificationsNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String[][] getResultTable() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setResultTable(String[][] resultTable) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getContractName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setContractName(String contractName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
