package neqsim.process.equipment.flare;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.google.gson.GsonBuilder;

/**
 * Relevant-wind calculator for flare thermal-radiation studies. Wind speed and direction strongly affect the location
 * and magnitude of the peak radiation footprint of a flare: wind bends the flame, moving the radiation centre and the
 * point of closest approach to people and equipment. Radiation studies therefore evaluate a "relevant" (design) wind
 * speed and the worst wind sector rather than just a single calm case.
 *
 * <p>
 * This utility:
 * </p>
 * <ul>
 * <li>scales a reference wind speed to the flare-tip elevation using the power-law wind profile V(z) = V<sub>ref</sub>
 * &middot; (z / z<sub>ref</sub>)<sup>&alpha;</sup>;</li>
 * <li>scans a supplied wind rose (sectors with mean speed and frequency) for the worst (highest) sector wind at the
 * flare elevation;</li>
 * <li>returns a frequency-weighted "relevant" wind speed, i.e. the speed whose cumulative exceedance frequency exceeds
 * a chosen design fraction.</li>
 * </ul>
 *
 * @author NeqSim
 * @version 1.0
 */
public class RelevantWindCalculator implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(RelevantWindCalculator.class);

    /**
     * A single wind-rose sector entry.
     */
    public static class WindSector implements Serializable {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1L;

        /**
         * Sector direction label (e.g. "N", "NE").
         */
        private String direction;

        /**
         * Mean wind speed at the reference height in m/s.
         */
        private double speedAtReference;

        /**
         * Annual frequency of this sector (0-1).
         */
        private double frequency;

        /**
         * Speed scaled to the flare elevation in m/s.
         */
        private double speedAtFlare;

        /**
         * Constructs a wind sector.
         *
         * @param direction sector direction label
         * @param speedAtReference mean wind speed at the reference height in m/s
         * @param frequency annual frequency of this sector (0-1)
         */
        public WindSector(String direction, double speedAtReference, double frequency) {
            this.direction = direction;
            this.speedAtReference = speedAtReference;
            this.frequency = frequency;
        }

        public String getDirection() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getSpeedAtReference() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getFrequency() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getSpeedAtFlare() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    /**
     * Reference measurement height in meters.
     */
    private double referenceHeight = 10.0;

    /**
     * Flare-tip elevation in meters.
     */
    private double flareTipElevation = 100.0;

    /**
     * Power-law wind-shear exponent.
     */
    private double windShearExponent = 0.14;

    /**
     * Design cumulative-exceedance fraction for the relevant wind (0-1).
     */
    private double designExceedanceFraction = 0.95;

    /**
     * Wind-rose sectors.
     */
    private List<WindSector> sectors = new ArrayList<WindSector>();

    // ====================== Results ======================
    private double worstSectorSpeed = 0.0;

    private String worstSectorDirection = "";

    private double relevantWindSpeed = 0.0;

    /**
     * Default constructor for RelevantWindCalculator.
     */
    public RelevantWindCalculator() {
    }

    public void setProfile(double referenceHeightM, double flareTipElevationM, double shearExponent) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDesignExceedanceFraction(double fraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addSector(String direction, double speedAtReference, double frequency) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Scales a reference wind speed to the flare elevation using the power-law profile.
     *
     * @param speedAtReference wind speed at the reference height in m/s
     * @return wind speed at the flare elevation in m/s
     */
    private double scaleToFlare(double speedAtReference) {
        return speedAtReference * Math.pow(flareTipElevation / referenceHeight, windShearExponent);
    }

    public void calc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWorstSectorSpeed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getWorstSectorDirection() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRelevantWindSpeed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<WindSector> getSectors() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
