/*
 * Standard.java
 *
 * Created on 13. juni 2004, 23:56
 */
package neqsim.standards;

import java.awt.BorderLayout;
import java.awt.Container;
import java.text.DecimalFormat;
import java.text.FieldPosition;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import neqsim.standards.salescontract.BaseContract;
import neqsim.standards.salescontract.ContractInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;
import neqsim.util.NamedBaseClass;

/**
 * Abstract Standard class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public abstract class Standard extends NamedBaseClass implements StandardInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    protected String standardDescription = "Base Description";

    protected ContractInterface salesContract = new BaseContract();

    protected String[][] resultTable = null;

    protected SystemInterface thermoSystem;

    protected ThermodynamicOperations thermoOps;

    // "ideal"real
    private String referenceState = "real";

    private double referencePressure = 70.0;

    /**
     * Constructor for Standard.
     *
     * @param name name of standard
     * @param description description
     */
    public Standard(String name, String description) {
        super(name);
        standardDescription = description;
    }

    /**
     * Constructor for Standard.
     *
     * @param name name of standard
     * @param thermoSyst input fluid
     * @param description description of standard
     */
    public Standard(String name, String description, SystemInterface thermoSyst) {
        this(name, description);
        setThermoSystem(thermoSyst);
    }

    @Override
    public SystemInterface getThermoSystem() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setThermoSystem(SystemInterface thermoSystem) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setSalesContract(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setSalesContract(ContractInterface salesContract) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public ContractInterface getSalesContract() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String getStandardDescription() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStandardDescription(String standardDescription) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String[][] createTable(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void display(String name) {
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

    public String getReferenceState() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReferenceState(String referenceState) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getReferencePressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setReferencePressure(double referencePressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
