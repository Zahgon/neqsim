package neqsim.thermo.phase;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.physicalproperties.system.PhysicalPropertyModel;
import neqsim.thermo.component.ComponentGEInterface;
import neqsim.thermo.component.ComponentGePitzer;
import neqsim.thermo.mixingrule.MixingRuleTypeInterface;
import neqsim.util.exception.IsNaNException;
import neqsim.util.exception.TooManyIterationsException;

/**
 * Phase implementation for the Pitzer activity coefficient model.
 *
 * @author esol
 */
public class PhasePitzer extends PhaseGE {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(PhasePitzer.class);

    private double[][] beta0;

    private double[][] beta1;

    private double[][] cphi;

    /**
     * Second virial coefficient for 2-2 electrolytes (Harvie &amp; Weare 1984).
     */
    private double[][] beta2;

    /**
     * Cation-cation or anion-anion mixing parameter theta (Harvie &amp; Weare 1984).
     */
    private double[][] theta;

    /**
     * Ternary mixing parameter psi (cation-cation-anion or anion-anion-cation).
     */
    private double[][][] psi;

    /**
     * T-dependent coefficients for beta0: beta0(T) = beta0_25 + T1*(1/T-1/Tr) + T2*ln(T/Tr).
     */
    private double[][] beta0T1;

    private double[][] beta0T2;

    /**
     * T-dependent coefficients for beta1.
     */
    private double[][] beta1T1;

    private double[][] beta1T2;

    /**
     * T-dependent coefficients for Cphi.
     */
    private double[][] cphiT1;

    private double[][] cphiT2;

    /**
     * Whether parameters have been loaded from database.
     */
    private boolean parametersLoaded = false;

    /**
     * Constructor for PhasePitzer.
     */
    public PhasePitzer() {
        setPhysicalPropertyModel(PhysicalPropertyModel.SALT_WATER);
        int max = componentArray.length;
        beta0 = new double[max][max];
        beta1 = new double[max][max];
        cphi = new double[max][max];
        beta2 = new double[max][max];
        theta = new double[max][max];
        psi = new double[max][max][max];
        beta0T1 = new double[max][max];
        beta0T2 = new double[max][max];
        beta1T1 = new double[max][max];
        beta1T2 = new double[max][max];
        cphiT1 = new double[max][max];
        cphiT2 = new double[max][max];
    }

    @Override
    public void addComponent(String name, double moles, double molesInPhase, int compNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getExcessGibbsEnergy(PhaseInterface phase, int numberOfComponents, double temperature, double pressure, PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setMixingRule(MixingRuleTypeInterface mr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAlpha(double[][] alpha) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setDij(double[][] Dij) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setDijT(double[][] DijT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBinaryParameters(int i, int j, double b0, double b1, double c) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBeta0T(int i, int j, double t1, double t2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBeta1T(int i, int j, double t1, double t2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCphiT(int i, int j, double t1, double t2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void loadParametersFromDatabase() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBeta0ij(int i, int j, double TK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBeta1ij(int i, int j, double TK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCphiij(int i, int j, double TK) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isParametersLoaded() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBeta2ij(int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBeta2(int i, int j, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getThetaij(int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTheta(int i, int j, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPsiijk(int i, int j, int k) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPsi(int i, int j, int k, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBeta0ij(int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBeta1ij(int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCphiij(int i, int j) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getIonicStrength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSolventWeight() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getActivityCoefficient(int k) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getOsmoticCoefficientOfWater() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getOsmoticCoefficientOfWaterMolality() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getOsmoticCoefficient(int waterComponentNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double molarVolume(double pressure, double temperature, double A, double B, PhaseType pt) throws IsNaNException, TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getHresTP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getHresdP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSresTV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSresTP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getGresTP() {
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
    public double getEnthalpy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getEntropy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCv() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Calculates the Pitzer osmotic coefficient for the aqueous phase.
     *
     * @return osmotic coefficient of water on the molality scale
     */
    private double getPitzerOsmoticCoefficient() {
        if (!parametersLoaded) {
            loadParametersFromDatabase();
        }
        double ionicStrength = getIonicStrength();
        double sqrtIonicStrength = Math.sqrt(ionicStrength);
        double aPhi = getDebyeHuckelAphi(temperature);
        double b = 1.2;
        double sumMolalities = 0.0;
        double zSum = 0.0;
        for (int i = 0; i < numberOfComponents; i++) {
            double charge = getComponent(i).getIonicCharge();
            if (Math.abs(charge) > 0.5) {
                double molality = getComponent(i).getMolality(this);
                sumMolalities += molality;
                zSum += Math.abs(charge) * molality;
            }
        }
        if (sumMolalities < 1.0e-12) {
            return 1.0;
        }
        double fPhi = -aPhi * Math.pow(ionicStrength, 1.5) / (1.0 + b * sqrtIonicStrength);
        double binarySum = 0.0;
        for (int cation = 0; cation < numberOfComponents; cation++) {
            double cationCharge = getComponent(cation).getIonicCharge();
            if (cationCharge <= 0.0) {
                continue;
            }
            double cationMolality = getComponent(cation).getMolality(this);
            for (int anion = 0; anion < numberOfComponents; anion++) {
                double anionCharge = getComponent(anion).getIonicCharge();
                if (anionCharge >= 0.0) {
                    continue;
                }
                double anionMolality = getComponent(anion).getMolality(this);
                double bPhi = getBphi(cation, anion, ionicStrength);
                double c = getCphiij(cation, anion, temperature) / (2.0 * Math.sqrt(Math.abs(cationCharge * anionCharge)));
                binarySum += cationMolality * anionMolality * (bPhi + zSum * c);
            }
        }
        double thetaPsiSum = getThetaPsiOsmoticContribution();
        return 1.0 + (2.0 / sumMolalities) * (fPhi + binarySum + thetaPsiSum);
    }

    /**
     * Calculates the Pitzer Debye-Huckel A-phi coefficient.
     *
     * @param temperatureKelvin temperature in K
     * @return Debye-Huckel A-phi coefficient
     */
    private double getDebyeHuckelAphi(double temperatureKelvin) {
        double temperatureCelsius = temperatureKelvin - 273.15;
        double densityWater = 999.83 + 5.0948e-2 * temperatureCelsius - 7.5722e-3 * temperatureCelsius * temperatureCelsius + 3.8907e-5 * Math.pow(temperatureCelsius, 3.0) - 1.2e-7 * Math.pow(temperatureCelsius, 4.0);
        if (temperatureCelsius > 100.0) {
            double deltaTemperature = temperatureCelsius - 100.0;
            densityWater = 958.0 - 1.08 * deltaTemperature - 0.0028 * deltaTemperature * deltaTemperature;
        }
        if (densityWater < 700.0) {
            densityWater = 700.0;
        }
        double dielectricConstantWater = 87.740 - 0.40008 * temperatureCelsius + 9.398e-4 * temperatureCelsius * temperatureCelsius - 1.410e-6 * Math.pow(temperatureCelsius, 3.0);
        if (dielectricConstantWater < 20.0) {
            dielectricConstantWater = 20.0;
        }
        return 1.4006e6 * Math.sqrt(densityWater / 1000.0) / Math.pow(dielectricConstantWater * temperatureKelvin, 1.5);
    }

    /**
     * Calculates the Pitzer B-phi interaction function for an ion pair.
     *
     * @param cation cation component index
     * @param anion anion component index
     * @param ionicStrength ionic strength in mol/kg
     * @return B-phi interaction function
     */
    private double getBphi(int cation, int anion, double ionicStrength) {
        double cationCharge = getComponent(cation).getIonicCharge();
        double anionCharge = getComponent(anion).getIonicCharge();
        boolean is22 = Math.abs(cationCharge) >= 1.5 && Math.abs(anionCharge) >= 1.5;
        double sqrtIonicStrength = Math.sqrt(ionicStrength);
        double bPhi = getBeta0ij(cation, anion, temperature) + getBeta1ij(cation, anion, temperature) * Math.exp((is22 ? -1.4 : -2.0) * sqrtIonicStrength);
        if (is22) {
            bPhi += getBeta2ij(cation, anion) * Math.exp(-12.0 * sqrtIonicStrength);
        }
        return bPhi;
    }

    /**
     * Calculates theta and psi contributions to the osmotic coefficient.
     *
     * @return theta and psi contribution to the Pitzer osmotic-coefficient sum
     */
    private double getThetaPsiOsmoticContribution() {
        double thetaPsiSum = 0.0;
        for (int cation1 = 0; cation1 < numberOfComponents; cation1++) {
            if (getComponent(cation1).getIonicCharge() <= 0.0) {
                continue;
            }
            double molalityCation1 = getComponent(cation1).getMolality(this);
            for (int cation2 = cation1 + 1; cation2 < numberOfComponents; cation2++) {
                if (getComponent(cation2).getIonicCharge() <= 0.0) {
                    continue;
                }
                double molalityCation2 = getComponent(cation2).getMolality(this);
                thetaPsiSum += molalityCation1 * molalityCation2 * getThetaij(cation1, cation2);
                for (int anion = 0; anion < numberOfComponents; anion++) {
                    if (getComponent(anion).getIonicCharge() >= 0.0) {
                        continue;
                    }
                    thetaPsiSum += molalityCation1 * molalityCation2 * getComponent(anion).getMolality(this) * getPsiijk(cation1, cation2, anion);
                }
            }
        }
        for (int anion1 = 0; anion1 < numberOfComponents; anion1++) {
            if (getComponent(anion1).getIonicCharge() >= 0.0) {
                continue;
            }
            double molalityAnion1 = getComponent(anion1).getMolality(this);
            for (int anion2 = anion1 + 1; anion2 < numberOfComponents; anion2++) {
                if (getComponent(anion2).getIonicCharge() >= 0.0) {
                    continue;
                }
                double molalityAnion2 = getComponent(anion2).getMolality(this);
                thetaPsiSum += molalityAnion1 * molalityAnion2 * getThetaij(anion1, anion2);
                for (int cation = 0; cation < numberOfComponents; cation++) {
                    if (getComponent(cation).getIonicCharge() <= 0.0) {
                        continue;
                    }
                    thetaPsiSum += molalityAnion1 * molalityAnion2 * getComponent(cation).getMolality(this) * getPsiijk(anion1, anion2, cation);
                }
            }
        }
        return thetaPsiSum;
    }

    /**
     * Calculates total excess Gibbs energy at a trial temperature without changing phase composition.
     *
     * @param trialTemperature temperature in K for the derivative evaluation
     * @return total excess Gibbs energy in J for this phase
     */
    private double getExcessGibbsEnergyAtTemperature(double trialTemperature) {
        return getExcessGibbsEnergy(this, numberOfComponents, trialTemperature, pressure, getType());
    }

    /**
     * Restores component activity coefficients at the current phase temperature after derivative calls.
     */
    private void restoreActivityCoefficientsAtCurrentTemperature() {
        getExcessGibbsEnergyAtTemperature(temperature);
    }

    /**
     * Gets the centered finite-difference step used for temperature derivatives.
     *
     * @return temperature derivative step in K
     */
    private double getTemperatureDerivativeStep() {
        double step = Math.max(1.0e-3, Math.min(0.05, temperature * 1.0e-4));
        if (temperature - step <= 1.0) {
            step = Math.max(1.0e-6, 0.5 * (temperature - 1.0));
        }
        return step;
    }
}
