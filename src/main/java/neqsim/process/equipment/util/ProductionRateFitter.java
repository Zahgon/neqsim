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
 * Reconciles a stream to measured production data in a single unit: it matches a target gas-oil ratio (GOR), a target
 * produced <b>gas-phase</b> standard volumetric rate, and a target produced water rate.
 *
 * <p>
 * This complements {@link GORfitter}, which only matches the GOR and preserves total mass (so the produced gas rate
 * drifts from a measured target). {@code ProductionRateFitter} performs, in order: (1) an optional GOR fit at standard
 * conditions, (2) scaling of the total hydrocarbon flow so the <b>gas-phase</b> standard volume rate equals the
 * measured gas rate, and (3) setting the aqueous flow to the measured produced-water rate. The result is a stream
 * consistent with measured gas rate, GOR, and water rate for wells-to-facility production models.
 * </p>
 *
 * @author neqsim
 * @version $Id$
 */
public class ProductionRateFitter extends TwoPortEquipment {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ProductionRateFitter.class);

    /**
     * Molar mass of water [kg/mol].
     */
    private static final double WATER_MOLAR_MASS = 0.0180153;

    /**
     * Produced-water density used to convert a volumetric water rate to mass [kg/Sm3].
     */
    private double waterDensity = 1000.0;

    private String referenceConditions = "standard";

    private double GOR = -1.0;

    private boolean fitGas = false;

    private double gasRate = 0.0;

    private String gasRateUnit = "MSm3/day";

    private boolean fitWater = false;

    private double waterRate = 0.0;

    private String waterRateUnit = "Sm3/day";

    /**
     * Constructor for ProductionRateFitter.
     *
     * @param name name of the unit
     * @param stream inlet stream
     */
    public ProductionRateFitter(String name, StreamInterface stream) {
        super(name, stream);
    }

    @Override
    public void setInletStream(StreamInterface inletStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGOR(double gor) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGOR() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setGasRate(double rate, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWaterRate(double rate, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWaterDensity(double density) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getReferenceConditions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReferenceConditions(String referenceConditions) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Convert a volumetric rate expressed at standard conditions to Sm3/sec.
     *
     * @param rate the rate value
     * @param unit the rate unit
     * @return the rate in Sm3/sec
     */
    private double toSm3PerSec(double rate, String unit) {
        if (unit == null) {
            return rate;
        }
        switch(unit) {
            case "MSm3/day":
                return rate * 1.0e6 / (24.0 * 3600.0);
            case "Sm3/day":
                return rate / (24.0 * 3600.0);
            case "Sm3/hr":
                return rate / 3600.0;
            case "Sm3/sec":
                return rate;
            default:
                logger.warn("Unknown rate unit {}; assuming Sm3/sec", unit);
                return rate;
        }
    }

    /**
     * Standard-condition moles per Sm3 of gas (ideal gas).
     */
    private double molesPerSm3() {
        return ThermodynamicConstantsInterface.atm / (ThermodynamicConstantsInterface.R * ThermodynamicConstantsInterface.standardStateTemperature);
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
