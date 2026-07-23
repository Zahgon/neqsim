package neqsim.thermo.characterization;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.system.SystemInterface;

/**
 * Utility for characterising an oil system from assay information.
 */
public class OilAssayCharacterisation implements Cloneable, Serializable {

    private static final long serialVersionUID = 1000L;

    private static final Logger logger = LogManager.getLogger(OilAssayCharacterisation.class);

    private static final double FRACTION_TOLERANCE = 1e-10;

    private static final double KELVIN_OFFSET = 273.15;

    // API definition reference
    private static final double WATER_DENSITY_60F_G_CC = 0.999016;

    // density.
    private transient SystemInterface system;

    // kg basis when converting mass fraction to moles.
    private double totalAssayMass = 1.0;

    private List<AssayCut> cuts = new ArrayList<>();

    public OilAssayCharacterisation(SystemInterface system) {
        setThermoSystem(system);
    }

    public void setThermoSystem(SystemInterface system) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalAssayMass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTotalAssayMass(double totalAssayMass) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void clearCuts() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addCut(AssayCut cut) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addCuts(Collection<AssayCut> cuts) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<AssayCut> getCuts() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void apply() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private double[] resolveMassFractions() {
        double[] massFractions = new double[cuts.size()];
        double specifiedMass = 0.0;
        double volumeMass = 0.0;
        boolean hasVolumeFractions = false;
        for (int i = 0; i < cuts.size(); i++) {
            AssayCut cut = cuts.get(i);
            if (cut.hasMassFraction()) {
                double massFraction = cut.getMassFraction();
                specifiedMass += massFraction;
                massFractions[i] = massFraction;
            } else if (cut.hasVolumeFraction()) {
                hasVolumeFractions = true;
                double density = cut.resolveDensity();
                volumeMass += cut.getVolumeFraction() * density;
            } else {
                throw new IllegalStateException("Assay cut " + cut.getName() + " must define a mass or volume fraction");
            }
        }
        if (specifiedMass > 1.0 + 1e-6) {
            throw new IllegalStateException("Specified mass fractions exceed unity: " + specifiedMass);
        }
        double remainingMass = Math.max(0.0, 1.0 - specifiedMass);
        if (hasVolumeFractions) {
            if (!(volumeMass > 0.0)) {
                throw new IllegalStateException("Unable to derive mass fractions from volume data");
            }
            for (int i = 0; i < cuts.size(); i++) {
                AssayCut cut = cuts.get(i);
                if (!cut.hasMassFraction() && cut.hasVolumeFraction()) {
                    double density = cut.resolveDensity();
                    double cutMass = cut.getVolumeFraction() * density;
                    massFractions[i] = cutMass / volumeMass * remainingMass;
                }
            }
        }
        double totalMassFraction = 0.0;
        for (double fraction : massFractions) {
            totalMassFraction += fraction;
        }
        if (!(totalMassFraction > 0.0)) {
            throw new IllegalStateException("No valid mass fractions derived from assay data");
        }
        if (Math.abs(totalMassFraction - 1.0) > 1.0e-8) {
            for (int i = 0; i < massFractions.length; i++) {
                massFractions[i] /= totalMassFraction;
            }
        }
        return massFractions;
    }

    @Override
    public OilAssayCharacterisation clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static final class AssayCut implements Cloneable, Serializable {

        private static final long serialVersionUID = 1000L;

        private final String name;

        private Double massFraction;

        private Double volumeFraction;

        private Double density;

        private Double apiGravity;

        private Double averageBoilingPointKelvin;

        private Double molarMass;

        public AssayCut(String name) {
            this.name = Objects.requireNonNull(name, "name");
        }

        public String getName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public AssayCut withMassFraction(double massFraction) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public AssayCut withWeightPercent(double weightPercent) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public AssayCut withVolumeFraction(double volumeFraction) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public AssayCut withVolumePercent(double volumePercent) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public AssayCut withDensity(double density) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public AssayCut withApiGravity(double apiGravity) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public AssayCut withAverageBoilingPointKelvin(double temperatureKelvin) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public AssayCut withAverageBoilingPointCelsius(double temperatureCelsius) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public AssayCut withAverageBoilingPointFahrenheit(double temperatureFahrenheit) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public AssayCut withMolarMass(double molarMass) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean hasMassFraction() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMassFraction() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean hasVolumeFraction() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getVolumeFraction() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean hasMolarMass() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double resolveDensity() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double resolveAverageBoilingPoint() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double resolveMolarMass(double density, double boilingPointKelvin) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public AssayCut clone() throws CloneNotSupportedException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        private static double sanitiseFraction(double fraction) {
            if (fraction < 0.0) {
                throw new IllegalArgumentException("Fraction cannot be negative");
            }
            double candidate = fraction;
            if (candidate > 1.0 + 1e-9) {
                candidate = candidate / 100.0;
            }
            if (candidate < 0.0 || candidate > 1.0 + 1e-9) {
                throw new IllegalArgumentException("Fraction must be between 0 and 1");
            }
            return candidate;
        }
    }
}
