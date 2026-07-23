package neqsim.process.safety.overpressure;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Immutable description of a single credible overpressure relief scenario for a protected item.
 *
 * <p>
 * A relief scenario is one row of the API STD 521 section 4.4 / TR3001 section 4.7-4.8 cause table: it records the
 * overpressure cause, the calculated required relief rate, the relieving-fluid properties needed to size a pressure
 * relief device, the relieving phase, whether the rate was determined dynamically (TR3001 SR-26565), the governing
 * standard reference and any assumptions.
 * </p>
 *
 * <p>
 * Scenarios are created with the {@link Builder}. The {@code credible} flag allows a double-jeopardy filter (TR3001
 * section 4.2) to exclude a scenario from the governing-case selection without discarding it from the documented set.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public final class ReliefScenario implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String name;

    private final ReliefCause cause;

    private final ReliefPhase phase;

    private final double reliefRateKgPerS;

    private final double reliefTemperatureK;

    private final double molarMassKgPerMol;

    private final double compressibility;

    private final double specificHeatRatio;

    private final double densityKgPerM3;

    private final double viscosityPaS;

    private final double gasMassFraction;

    private final double gasDensityKgPerM3;

    private final double liquidDensityKgPerM3;

    private final double latentHeatJPerKg;

    private final double liquidHeatCapacityJPerKgK;

    private final boolean dynamicallyDetermined;

    private final boolean credible;

    private final String standardReference;

    private final List<String> assumptions;

    /**
     * Creates an immutable relief scenario from a builder.
     *
     * @param builder the populated builder; not null
     */
    private ReliefScenario(Builder builder) {
        this.name = builder.name;
        this.cause = builder.cause;
        this.phase = builder.phase;
        this.reliefRateKgPerS = builder.reliefRateKgPerS;
        this.reliefTemperatureK = builder.reliefTemperatureK;
        this.molarMassKgPerMol = builder.molarMassKgPerMol;
        this.compressibility = builder.compressibility;
        this.specificHeatRatio = builder.specificHeatRatio;
        this.densityKgPerM3 = builder.densityKgPerM3;
        this.viscosityPaS = builder.viscosityPaS;
        this.gasMassFraction = builder.gasMassFraction;
        this.gasDensityKgPerM3 = builder.gasDensityKgPerM3;
        this.liquidDensityKgPerM3 = builder.liquidDensityKgPerM3;
        this.latentHeatJPerKg = builder.latentHeatJPerKg;
        this.liquidHeatCapacityJPerKgK = builder.liquidHeatCapacityJPerKgK;
        this.dynamicallyDetermined = builder.dynamicallyDetermined;
        this.credible = builder.credible;
        this.standardReference = builder.standardReference != null ? builder.standardReference : (builder.cause != null ? builder.cause.getStandardReference() : "");
        this.assumptions = Collections.unmodifiableList(new ArrayList<String>(builder.assumptions));
    }

    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReliefCause getCause() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReliefPhase getPhase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReliefRateKgPerS() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReliefRateKgPerHr() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getReliefTemperatureK() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMolarMassKgPerMol() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCompressibility() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSpecificHeatRatio() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDensityKgPerM3() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getViscosityPaS() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasMassFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasDensityKgPerM3() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLiquidDensityKgPerM3() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLatentHeatJPerKg() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLiquidHeatCapacityJPerKgK() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isDynamicallyDetermined() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isCredible() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getStandardReference() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<String> getAssumptions() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ReliefScenario withCredible(boolean newCredible) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Builder for {@link ReliefScenario}.
     */
    public static final class Builder {

        private final String name;

        private final ReliefCause cause;

        private ReliefPhase phase = ReliefPhase.VAPOUR;

        private double reliefRateKgPerS = 0.0;

        private double reliefTemperatureK = Double.NaN;

        private double molarMassKgPerMol = Double.NaN;

        private double compressibility = 1.0;

        private double specificHeatRatio = 1.3;

        private double densityKgPerM3 = Double.NaN;

        private double viscosityPaS = Double.NaN;

        private double gasMassFraction = Double.NaN;

        private double gasDensityKgPerM3 = Double.NaN;

        private double liquidDensityKgPerM3 = Double.NaN;

        private double latentHeatJPerKg = Double.NaN;

        private double liquidHeatCapacityJPerKgK = Double.NaN;

        private boolean dynamicallyDetermined = false;

        private boolean credible = true;

        private String standardReference = null;

        private final List<String> assumptions = new ArrayList<String>();

        /**
         * Creates a builder for a relief scenario.
         *
         * @param name the scenario name; not null
         * @param cause the overpressure cause; not null
         */
        public Builder(String name, ReliefCause cause) {
            this.name = name;
            this.cause = cause;
        }

        public Builder phase(ReliefPhase phase) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder reliefRateKgPerS(double reliefRateKgPerS) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder reliefTemperatureK(double reliefTemperatureK) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder molarMassKgPerMol(double molarMassKgPerMol) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder compressibility(double compressibility) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder specificHeatRatio(double specificHeatRatio) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder densityKgPerM3(double densityKgPerM3) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder viscosityPaS(double viscosityPaS) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder gasMassFraction(double gasMassFraction) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder gasDensityKgPerM3(double gasDensityKgPerM3) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder liquidDensityKgPerM3(double liquidDensityKgPerM3) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder latentHeatJPerKg(double latentHeatJPerKg) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder liquidHeatCapacityJPerKgK(double liquidHeatCapacityJPerKgK) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder dynamicallyDetermined(boolean dynamicallyDetermined) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder credible(boolean credible) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder standardReference(String standardReference) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder addAssumption(String assumption) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public Builder assumptions(List<String> assumptionList) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ReliefScenario build() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
