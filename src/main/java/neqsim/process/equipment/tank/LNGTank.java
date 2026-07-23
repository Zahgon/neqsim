package neqsim.process.equipment.tank;

import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * LNG storage tank model with boil-off gas (BOG) generation.
 *
 * <p>
 * Models an LNG storage tank (membrane or Moss sphere type) with heat ingress through insulation, generating a boil-off
 * gas (BOG) stream. The BOG rate depends on tank geometry, insulation properties, ambient temperature, and LNG
 * composition.
 * </p>
 *
 * <p>
 * The model calculates the steady-state boil-off rate as:
 * </p>
 *
 * <pre>
 *   Q_ingress = U * A * (T_ambient - T_LNG)
 *   BOG_rate  = Q_ingress / latent_heat_of_vaporisation
 * </pre>
 *
 * <p>
 * Typical boil-off rates are 0.05 - 0.15 %/day of total LNG volume for modern insulated tanks.
 * </p>
 *
 * @author NeqSim
 * @version 1.0
 */
public class LNGTank extends Tank {

    private static final long serialVersionUID = 1003;

    private static final Logger logger = LogManager.getLogger(LNGTank.class);

    /**
     * Insulation type enumeration.
     */
    public enum InsulationType {

        /**
         * Membrane tank (GTT Mark III or NO96).
         */
        MEMBRANE,
        /**
         * Moss spherical tank.
         */
        MOSS,
        /**
         * SPB prismatic tank.
         */
        PRISMATIC
    }

    /**
     * Tank insulation type.
     */
    private InsulationType insulationType = InsulationType.MEMBRANE;

    /**
     * Overall heat transfer coefficient through insulation (W/m2/K).
     */
    private double overallHeatTransferCoeff = 0.04;

    /**
     * Tank outer surface area (m2).
     */
    private double tankSurfaceArea = 10000.0;

    /**
     * Ambient temperature (K).
     */
    private double ambientTemperature = 273.15 + 25.0;

    /**
     * LNG storage temperature (K). Default -162 C.
     */
    private double lngTemperature = 273.15 - 162.0;

    /**
     * LNG storage pressure (bara).
     */
    private double storagePressure = 1.1;

    /**
     * Calculated heat ingress (W).
     */
    private double heatIngress = 0.0;

    /**
     * Calculated boil-off rate (%/day of LNG mass).
     */
    private double boilOffRatePctPerDay = 0.0;

    /**
     * Calculated BOG mass flow rate (kg/hr).
     */
    private double bogMassFlowRate = 0.0;

    /**
     * Total LNG inventory (kg).
     */
    private double lngInventory = 50000000.0;

    /**
     * BOG outlet stream.
     */
    private StreamInterface bogStream;

    /**
     * LNG liquid outlet stream.
     */
    private StreamInterface lngProductStream;

    /**
     * Latent heat of vaporisation of LNG (J/kg).
     */
    private double latentHeat = 510000.0;

    /**
     * Constructor for LNGTank.
     *
     * @param name name of the LNG tank
     */
    public LNGTank(String name) {
        super(name);
    }

    /**
     * Constructor for LNGTank with an inlet LNG stream.
     *
     * @param name name of the LNG tank
     * @param inletStream inlet LNG stream
     */
    public LNGTank(String name, StreamInterface inletStream) {
        super(name);
        addStream(inletStream);
    }

    public void setInsulationType(InsulationType type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public InsulationType getInsulationType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOverallHeatTransferCoefficient(double u) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOverallHeatTransferCoefficient() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAmbientTemperature(double temperature, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAmbientTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTankSurfaceArea(double area) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTankSurfaceArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLNGInventory(double inventory) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLNGInventory() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStoragePressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getStoragePressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHeatIngress() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBoilOffRatePctPerDay() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBOGMassFlowRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getBOGStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getLNGProductStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public java.util.List<StreamInterface> getOutletStreams() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
