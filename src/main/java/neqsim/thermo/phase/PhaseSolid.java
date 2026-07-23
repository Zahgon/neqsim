/*
 * PhaseSolid.java
 *
 * Created on 18. august 2001, 12:38
 */
package neqsim.thermo.phase;

import neqsim.thermo.component.ComponentSolid;

/**
 * Abstract PhaseSolid class.
 *
 * @author esol
 * @version $Id: $Id
 */
public abstract class PhaseSolid extends PhaseSrkEos {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Flag to control whether EOS-based properties should be used instead of literature-based values.
     *
     * <p>
     * When true, thermodynamic properties (density, entropy, enthalpy, heat capacities) are calculated using the
     * underlying equation of state (SRK EOS). This is useful for Pedersen's approach where asphaltene is modeled as a
     * heavy liquid phase with EOS-calculable properties.
     * </p>
     *
     * <p>
     * When false (default), solid-specific literature values are used for properties like density (e.g., 1150 kg/m³ for
     * asphaltene), and residual properties return 0 as is typical for solids.
     * </p>
     */
    private boolean useEosProperties = false;

    /**
     * Constructor for PhaseSolid.
     */
    public PhaseSolid() {
        setType(PhaseType.SOLID);
        calcMolarVolume = false;
    }

    @Override
    public PhaseSolid clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init(double totalNumberOfMoles, int numberOfComponents, int initType, PhaseType pt, double beta) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(String name, double moles, double molesInPhase, int compNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getEnthalpy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSolidRefFluidPhase(PhaseInterface refPhase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDensityTemp() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isAsphaltenePhase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void updatePhaseTypeForAsphaltene() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Get asphaltene density based on literature values. Asphaltene density is typically 1100-1200 kg/m³.
     *
     * @return asphaltene density in kg/m3
     */
    private double getAsphaltenePhaseAltDensity() {
        double density = 0.0;
        for (int i = 0; i < numberOfComponents; i++) {
            String compName = getComponent(i).getComponentName().toLowerCase();
            double compDensity;
            // For asphaltene, use literature values since database values are unreliable
            if (compName.contains("asphaltene")) {
                // Typical asphaltene density kg/m3 (literature: 1100-1200)
                compDensity = 1150.0;
            } else if (compName.contains("resin")) {
                // Typical resin density kg/m3
                compDensity = 1080.0;
            } else {
                // Try database value for other components
                compDensity = ((ComponentSolid) componentArray[i]).getPureComponentSolidDensity(getTemperature()) * 1000.0;
                // Check for invalid values
                if (compDensity <= 0.0 || Double.isNaN(compDensity) || compDensity > 2000.0 || compDensity < 500.0) {
                    // Default
                    compDensity = 1100.0;
                }
            }
            density += getWtFrac(i) * compDensity;
        }
        // Ensure positive and realistic density
        if (density <= 500.0 || density > 2000.0 || Double.isNaN(density)) {
            // Default asphaltene density
            density = 1150.0;
        }
        return density;
    }

    public boolean isUseEosProperties() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setUseEosProperties(boolean useEosProperties) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSresTP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getHresTP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCpres() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCvres() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCp() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCv() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSoundSpeed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getJouleThomsonCoefficient() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
