package neqsim.process.mechanicaldesign.separator.internals;

import java.io.Serializable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Base class for demisting internals used in separators and gas scrubbers.
 *
 * <p>
 * Models wire mesh, vane pack, and cyclone demisting devices. Provides methods to calculate allowable gas velocity
 * (Souders-Brown), pressure drop (Euler number), and liquid carry-over fraction.
 * </p>
 *
 * <p>
 * Typical Euler numbers (Eu):
 * </p>
 * <table>
 * <caption>Typical Euler numbers by demister type</caption>
 * <tr>
 * <th>Demister Type</th>
 * <th>Eu</th>
 * </tr>
 * <tr>
 * <td>Wire mesh (standard)</td>
 * <td>100–200</td>
 * </tr>
 * <tr>
 * <td>Wire mesh (high-capacity)</td>
 * <td>50–100</td>
 * </tr>
 * <tr>
 * <td>Vane pack (horizontal flow)</td>
 * <td>20–60</td>
 * </tr>
 * <tr>
 * <td>Multi-cyclone</td>
 * <td>40–80</td>
 * </tr>
 * </table>
 *
 * @author NeqSim
 * @version 1.0
 */
public class DemistingInternal implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(DemistingInternal.class);

    /**
     * Name identifier for this internal.
     */
    private String name = "";

    /**
     * Cross-sectional area available for gas flow [m2].
     */
    private double area = 0.0;

    /**
     * Euler number used for pressure drop calculation [-].
     */
    private double euNumber = 150.0;

    /**
     * Souders-Brown K-factor for maximum allowable gas velocity [m/s]. Typical values: wire mesh 0.05-0.12, vane pack
     * 0.10-0.20, cyclone 0.15-0.30.
     */
    private double kFactor = 0.107;

    /**
     * Void fraction of the demisting element [-].
     */
    private double voidFraction = 0.97;

    /**
     * Thickness of the demisting pad [m].
     */
    private double thickness = 0.15;

    /**
     * Wire diameter for wire mesh type [m].
     */
    private double wireDiameter = 0.00028;

    /**
     * Demister type: "wire_mesh", "vane_pack", or "cyclone".
     */
    private String type = "wire_mesh";

    /**
     * Constructs a DemistingInternal with default parameters.
     */
    public DemistingInternal() {
    }

    /**
     * Constructs a DemistingInternal with a name.
     *
     * @param name the name of this demisting internal
     */
    public DemistingInternal(String name) {
        this.name = name;
    }

    /**
     * Constructs a DemistingInternal with a name and type.
     *
     * @param name the name of this demisting internal
     * @param type the demister type ("wire_mesh", "vane_pack", or "cyclone")
     */
    public DemistingInternal(String name, String type) {
        this.name = name;
        this.type = type;
        applyTypeDefaults(type);
    }

    /**
     * Applies default parameters based on the demister type.
     *
     * @param demisterType the demister type string
     */
    private void applyTypeDefaults(String demisterType) {
        if ("wire_mesh".equalsIgnoreCase(demisterType)) {
            this.kFactor = 0.107;
            this.voidFraction = 0.97;
            this.thickness = 0.15;
            this.wireDiameter = 0.00028;
            this.euNumber = 150.0;
        } else if ("vane_pack".equalsIgnoreCase(demisterType)) {
            this.kFactor = 0.15;
            this.voidFraction = 0.90;
            this.thickness = 0.30;
            this.wireDiameter = 0.0;
            this.euNumber = 40.0;
        } else if ("cyclone".equalsIgnoreCase(demisterType)) {
            this.kFactor = 0.20;
            this.voidFraction = 0.85;
            this.thickness = 0.50;
            this.wireDiameter = 0.0;
            this.euNumber = 60.0;
        }
    }

    public double calcGasVelocity(double gasVelocitySuperficial, double gasDensity, double liquidDensity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcPressureDrop(double gasVelocity, double gasDensity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcLiquidCarryOver(double gasVelocity, double maxGasVelocity) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setArea(double area) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEuNumber() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEuNumber(double euNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getKFactor() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setKFactor(double kFactor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getVoidFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setVoidFraction(double voidFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getThickness() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setThickness(double thickness) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWireDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWireDiameter(double wireDiameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setType(String type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
