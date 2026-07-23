package neqsim.process.equipment.absorber;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * Rate-based packed column absorber using the two-film model with mass transfer coefficients.
 *
 * <p>
 * This class implements a rigorous rate-based absorber/stripper model using the two-film theory with Onda (1968) or
 * Billet-Schultes (1999) correlations for mass transfer coefficients. It supports chemical enhancement factors for
 * reactive absorption (e.g., amine-CO2, amine-H2S).
 * </p>
 *
 * <p>
 * The column is divided into stages (segments), and for each stage the model:
 * </p>
 * <ol>
 * <li>Calculates gas-side and liquid-side mass transfer coefficients (kG, kL)</li>
 * <li>Applies enhancement factors for chemical reactions</li>
 * <li>Computes interfacial mass transfer rates using the overall driving force</li>
 * <li>Performs material and energy balances to update compositions and temperatures</li>
 * </ol>
 *
 * <h2>Mass Transfer Correlations</h2>
 * <p>
 * Supported mass transfer models via {@link MassTransferModel}:
 * </p>
 * <ul>
 * <li><b>ONDA_1968</b> — Onda, Takeuchi &amp; Okumoto, J. Chem. Eng. Japan, 1(1), 56-62 (1968)</li>
 * <li><b>BILLET_SCHULTES_1999</b> — Billet &amp; Schultes, Trans IChemE, 77(A), 498-504 (1999)</li>
 * </ul>
 *
 * <h2>Enhancement Factor Models</h2>
 * <ul>
 * <li><b>NONE</b> — Physical absorption only (E = 1.0)</li>
 * <li><b>HATTA_PSEUDO_FIRST_ORDER</b> — E = Ha/tanh(Ha) for pseudo-first-order reactions</li>
 * <li><b>VAN_KREVELEN_HOFTIJZER</b> — Generalized enhancement for fast reactions with finite reactant</li>
 * </ul>
 *
 * <h2>Usage Example</h2>
 *
 * <pre>
 * RateBasedAbsorber absorber = new RateBasedAbsorber("CO2 Absorber");
 * absorber.addGasInStream(sourGas);
 * absorber.addSolventInStream(leanAmine);
 * absorber.setNumberOfStages(20);
 * absorber.setPackedHeight(15.0);
 * absorber.setColumnDiameter(2.5);
 * absorber.setMassTransferModel(RateBasedAbsorber.MassTransferModel.ONDA_1968);
 * absorber.setEnhancementModel(RateBasedAbsorber.EnhancementModel.HATTA_PSEUDO_FIRST_ORDER);
 * absorber.setReactionRateConstant(5000.0); // 1/s for CO2-MDEA
 * absorber.run();
 * </pre>
 *
 * @author NeqSim
 * @version 1.0
 * @see SimpleAbsorber
 * @see SimpleTEGAbsorber
 */
public class RateBasedAbsorber extends SimpleAbsorber {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    private static final Logger logger = LogManager.getLogger(RateBasedAbsorber.class);

    /**
     * Mass transfer correlation model.
     */
    public enum MassTransferModel {

        /**
         * Onda, Takeuchi &amp; Okumoto (1968). Standard correlation for random and structured packing. Applicable for
         * Reynolds numbers 0.04-500 (liquid), Schmidt numbers 0.1-10000.
         */
        ONDA_1968,
        /**
         * Billet &amp; Schultes (1999). More accurate for structured packing. Uses packing-specific constants CL and CV
         * from vendor data.
         */
        BILLET_SCHULTES_1999
    }

    /**
     * Enhancement factor model for chemical absorption.
     */
    public enum EnhancementModel {

        /**
         * No enhancement — physical absorption only (E = 1.0).
         */
        NONE,
        /**
         * Pseudo-first-order approximation. E = Ha / tanh(Ha) where Ha = sqrt(k2 * D_A * C_B) / kL. Valid when Hatta number
         * is large and reactant is in excess.
         */
        HATTA_PSEUDO_FIRST_ORDER,
        /**
         * Van Krevelen-Hoftijzer model for fast reactions with finite reactant concentration. Accounts for depletion of
         * reactant B at the interface.
         */
        VAN_KREVELEN_HOFTIJZER
    }

    // ======================== Column geometry ========================
    /**
     * Column internal diameter [m].
     */
    private double columnDiameter = 1.0;

    /**
     * Total packed height [m].
     */
    private double packedHeight = 10.0;

    /**
     * Packing specific surface area [m2/m3].
     */
    private double packingSpecificArea = 250.0;

    /**
     * Packing void fraction [-].
     */
    private double packingVoidFraction = 0.95;

    /**
     * Packing nominal size [m].
     */
    private double packingNominalSize = 0.05;

    /**
     * Critical surface tension of packing material [N/m].
     */
    private double packingCriticalSurfaceTension = 0.075;

    // ======================== Model configuration ========================
    /**
     * Mass transfer correlation.
     */
    private MassTransferModel massTransferModel = MassTransferModel.ONDA_1968;

    /**
     * Enhancement factor model.
     */
    private EnhancementModel enhancementModel = EnhancementModel.NONE;

    /**
     * Second-order reaction rate constant [m3/(mol·s)] for enhancement factor.
     */
    private double reactionRateConstant = 0.0;

    /**
     * Stoichiometric ratio (moles of B consumed per mole of A absorbed).
     */
    private double stoichiometricRatio = 1.0;

    /**
     * Billet-Schultes packing constant CL [-].
     */
    private double billetCL = 1.0;

    /**
     * Billet-Schultes packing constant CV [-].
     */
    private double billetCV = 0.4;

    // ======================== Operating parameters ========================
    /**
     * Column operating pressure [Pa].
     */
    private double operatingPressure = 101325.0;

    // ======================== Streams ========================
    /**
     * Gas inlet stream (bottom of column).
     */
    private StreamInterface gasInStream;

    /**
     * Solvent inlet stream (top of column).
     */
    private StreamInterface solventInStream;

    /**
     * Gas outlet stream (top of column).
     */
    private StreamInterface gasOutStream;

    /**
     * Solvent outlet stream (bottom of column).
     */
    private StreamInterface solventOutStream;

    // ======================== Results ========================
    /**
     * Stage-by-stage results.
     */
    private List<StageResult> stageResults = new ArrayList<StageResult>();

    /**
     * Overall gas-phase mass transfer coefficient times interfacial area [1/s].
     */
    private double overallKGa = 0.0;

    /**
     * Overall liquid-phase mass transfer coefficient times interfacial area [1/s].
     */
    private double overallKLa = 0.0;

    /**
     * Number of overall gas-phase transfer units [-].
     */
    private double numberOfTransferUnits = 0.0;

    /**
     * Height of an overall gas-phase transfer unit [m].
     */
    private double heightOfTransferUnit = 0.0;

    /**
     * Wetted specific area [m2/m3].
     */
    private double wettedArea = 0.0;

    /**
     * Column cross-sectional area [m2].
     */
    private double columnArea = 0.0;

    /**
     * Constructor for RateBasedAbsorber.
     *
     * @param name name of the absorber
     */
    public RateBasedAbsorber(String name) {
        super(name);
        setNumberOfStages(10);
    }

    public void addGasInStream(StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addSolventInStream(StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public StreamInterface getGasOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface getSolventOutStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setColumnDiameter(double diameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getColumnDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPackedHeight(double height) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPackedHeight() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPackingSpecificArea(double area) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPackingVoidFraction(double voidFrac) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPackingNominalSize(double size) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setPackingCriticalSurfaceTension(double sigma) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMassTransferModel(MassTransferModel model) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MassTransferModel getMassTransferModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEnhancementModel(EnhancementModel model) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReactionRateConstant(double k2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setStoichiometricRatio(double ratio) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setBilletSchultesConstants(double cl, double cv) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getNumberOfTransferUnits() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHeightOfTransferUnit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOverallKGa() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOverallKLa() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getWettedArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<StageResult> getStageResults() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Calculate mass transfer for a single stage.
     *
     * @param gasPhase gas-phase system (modified in place)
     * @param liquidPhase liquid-phase system (modified in place)
     * @param stageHeight height of this stage segment [m]
     * @param stageIndex stage number (0-based)
     * @return stage calculation result
     */
    private StageResult calculateStage(SystemInterface gasPhase, SystemInterface liquidPhase, double stageHeight, int stageIndex) {
        StageResult result = new StageResult();
        result.stageNumber = stageIndex + 1;
        result.temperature = gasPhase.getTemperature();
        result.pressure = gasPhase.getPressure("Pa");
        // Get phase properties
        double rhoG = gasPhase.getDensity("kg/m3");
        double rhoL = liquidPhase.getDensity("kg/m3");
        double muG = gasPhase.getPhase(0).getViscosity("kg/msec");
        double muL = liquidPhase.getPhase(0).getViscosity("kg/msec");
        double sigmaL = gasPhase.getInterphaseProperties().getSurfaceTension(0, 1);
        if (sigmaL <= 0.0) {
            // Default if not available
            sigmaL = 0.03;
        }
        // Superficial velocities
        double gasFlow = gasInStream.getFlowRate("kg/hr") / 3600.0;
        double liquidFlow = solventInStream.getFlowRate("kg/hr") / 3600.0;
        double uG = gasFlow / (rhoG * columnArea);
        double uL = liquidFlow / (rhoL * columnArea);
        // Calculate mass transfer coefficients based on selected model
        double kG = 0.0;
        double kL = 0.0;
        double aw = 0.0;
        if (massTransferModel == MassTransferModel.ONDA_1968) {
            double[] ondaResult = calculateOndaMassTransfer(uG, uL, rhoG, rhoL, muG, muL, sigmaL);
            kG = ondaResult[0];
            kL = ondaResult[1];
            aw = ondaResult[2];
        } else {
            double[] billetResult = calculateBilletSchultesMassTransfer(uG, uL, rhoG, rhoL, muG, muL, sigmaL);
            kG = billetResult[0];
            kL = billetResult[1];
            aw = billetResult[2];
        }
        // Apply enhancement factor for chemical absorption
        double enhancementFactor = calculateEnhancementFactor(kL, liquidPhase, rhoL, muL);
        double kLEnhanced = kL * enhancementFactor;
        result.enhancementFactor = enhancementFactor;
        result.kGa = kG * aw;
        result.kLa = kLEnhanced * aw;
        result.wettedArea = aw;
        // Calculate mass transfer for each transferring component
        double totalMolesTransferred = 0.0;
        int nComp = gasPhase.getNumberOfComponents();
        for (int i = 0; i < nComp; i++) {
            String compName = gasPhase.getComponent(i).getName();
            // Check if this component exists in liquid phase
            if (!liquidPhase.hasComponent(compName)) {
                continue;
            }
            // Mole fractions
            double yBulk = gasPhase.getPhase(0).getComponent(i).getx();
            double xBulk = 0.0;
            int liqIndex = liquidPhase.getPhase(0).getComponent(compName).getComponentNumber();
            if (liqIndex >= 0) {
                xBulk = liquidPhase.getPhase(0).getComponent(liqIndex).getx();
            }
            // Equilibrium: y* = K * x (VLE K-value)
            double Ki = gasPhase.getPhase(0).getComponent(i).getFugacityCoefficient() / liquidPhase.getPhase(0).getComponent(liqIndex).getFugacityCoefficient();
            if (Ki <= 0.0) {
                Ki = 1.0;
            }
            double yEquil = Ki * xBulk;
            // Overall driving force (gas-side)
            double drivingForce = yBulk - yEquil;
            if (Math.abs(drivingForce) < 1e-15) {
                continue;
            }
            // Overall gas-phase mass transfer coefficient: 1/KOG = 1/kG + m/kL_enhanced
            // where m = slope of equilibrium line (Henry's law constant or K-value)
            double mSlope = Ki;
            double koG = 0.0;
            if (kG > 0 && kLEnhanced > 0) {
                koG = 1.0 / (1.0 / kG + mSlope / kLEnhanced);
            }
            // Molar flux [mol/(m2·s)]
            double totalMolarDensity = gasPhase.getPressure("Pa") / (8.314 * gasPhase.getTemperature());
            double flux = koG * totalMolarDensity * drivingForce;
            // Total moles transferred in this stage
            double interfacialArea = aw * columnArea * stageHeight;
            double molesTransferred = flux * interfacialArea;
            totalMolesTransferred += Math.abs(molesTransferred);
            // Update compositions: remove from gas, add to liquid
            if (molesTransferred > 0) {
                // Positive = transfer from gas to liquid (absorption)
                double maxRemovable = gasPhase.getComponent(i).getNumberOfmoles() * 0.9;
                double actualTransfer = Math.min(molesTransferred, maxRemovable);
                if (actualTransfer > 1e-20) {
                    gasPhase.addComponent(i, -actualTransfer);
                    liquidPhase.addComponent(liqIndex, actualTransfer);
                }
            }
        }
        result.molesTransferred = totalMolesTransferred;
        // Re-flash both phases after composition update
        ThermodynamicOperations gasOps = new ThermodynamicOperations(gasPhase);
        try {
            gasOps.TPflash();
        } catch (Exception ex) {
            logger.warn("Stage {} gas flash warning: {}", stageIndex, ex.getMessage());
        }
        gasPhase.initProperties();
        ThermodynamicOperations liqOps = new ThermodynamicOperations(liquidPhase);
        try {
            liqOps.TPflash();
        } catch (Exception ex) {
            logger.warn("Stage {} liquid flash warning: {}", stageIndex, ex.getMessage());
        }
        liquidPhase.initProperties();
        return result;
    }

    /**
     * Calculate mass transfer coefficients using the Onda (1968) correlation.
     *
     * <p>
     * Gas-side: kG = C1 * (a_p * D_G) * (Re_G)^0.7 * (Sc_G)^(1/3) * (a_p * d_p)^(-2.0)
     * </p>
     * <p>
     * Liquid-side: kL = 0.0051 * (Re_L)^(2/3) * (Sc_L)^(-0.5) * (a_p * d_p)^0.4 * (mu_L * g/rho_L)^(1/3)
     * </p>
     * <p>
     * Wetted area: a_w/a_p = 1 - exp(-1.45 * (sigma_c/sigma_L)^0.75 * Re_L^0.1 * Fr_L^(-0.05) * We_L^0.2)
     * </p>
     *
     * @param uG gas superficial velocity [m/s]
     * @param uL liquid superficial velocity [m/s]
     * @param rhoG gas density [kg/m3]
     * @param rhoL liquid density [kg/m3]
     * @param muG gas viscosity [Pa.s]
     * @param muL liquid viscosity [Pa.s]
     * @param sigmaL liquid surface tension [N/m]
     * @return array [kG, kL, aw] where kG in [mol/(m2.s.Pa)], kL in [m/s], aw in [m2/m3]
     */
    private double[] calculateOndaMassTransfer(double uG, double uL, double rhoG, double rhoL, double muG, double muL, double sigmaL) {
        double g = 9.81;
        double ap = packingSpecificArea;
        double dp = packingNominalSize;
        double sigmaC = packingCriticalSurfaceTension;
        // Typical diffusivities
        // Gas diffusivity [m2/s]
        double dG = 1.5e-5;
        // Liquid diffusivity [m2/s]
        double dL = 1.5e-9;
        // Reynolds numbers
        double reG = uG * rhoG / (muG * ap);
        double reL = uL * rhoL / (muL * ap);
        reL = Math.max(reL, 1e-6);
        // Schmidt numbers
        double scG = muG / (rhoG * dG);
        double scL = muL / (rhoL * dL);
        // Froude and Weber numbers for wetted area
        double frL = uL * uL * ap / g;
        double weL = uL * uL * rhoL / (sigmaL * ap);
        // Wetted area ratio (Onda 1968)
        double sigmaRatio = sigmaC / sigmaL;
        // Cap at 1.0 per Onda
        sigmaRatio = Math.min(sigmaRatio, 1.0);
        double awRatio = 1.0 - Math.exp(-1.45 * Math.pow(sigmaRatio, 0.75) * Math.pow(Math.max(reL, 0.01), 0.1) * Math.pow(Math.max(frL, 1e-6), -0.05) * Math.pow(Math.max(weL, 1e-6), 0.2));
        awRatio = Math.max(awRatio, 0.1);
        awRatio = Math.min(awRatio, 1.0);
        double aw = awRatio * ap;
        // Gas-phase mass transfer coefficient (Onda 1968)
        // kG * R * T / (a_p * D_G) = C1 * Re_G^0.7 * Sc_G^(1/3) * (a_p * d_p)^(-2.0)
        // Onda constant for kG
        double c1 = 5.23;
        double kGDimensionless = c1 * Math.pow(Math.max(reG, 0.01), 0.7) * Math.pow(scG, 1.0 / 3.0) * Math.pow(ap * dp, -2.0);
        // [m/s] gas-side MTC
        double kG = kGDimensionless * ap * dG;
        // Liquid-phase mass transfer coefficient (Onda 1968)
        // kL * (rho_L / (mu_L * g))^(1/3) = 0.0051 * (Re_L)^(2/3) * (Sc_L)^(-0.5) * (a_p*d_p)^0.4
        double kLDimensionless = 0.0051 * Math.pow(Math.max(reL, 0.01), 2.0 / 3.0) * Math.pow(scL, -0.5) * Math.pow(ap * dp, 0.4);
        // [m/s]
        double kL = kLDimensionless * Math.pow(muL * g / rhoL, 1.0 / 3.0);
        return new double[] { kG, kL, aw };
    }

    /**
     * Calculate mass transfer coefficients using the Billet-Schultes (1999) correlation.
     *
     * @param uG gas superficial velocity [m/s]
     * @param uL liquid superficial velocity [m/s]
     * @param rhoG gas density [kg/m3]
     * @param rhoL liquid density [kg/m3]
     * @param muG gas viscosity [Pa.s]
     * @param muL liquid viscosity [Pa.s]
     * @param sigmaL liquid surface tension [N/m]
     * @return array [kG, kL, aw] where kG in [m/s], kL in [m/s], aw in [m2/m3]
     */
    private double[] calculateBilletSchultesMassTransfer(double uG, double uL, double rhoG, double rhoL, double muG, double muL, double sigmaL) {
        double g = 9.81;
        double ap = packingSpecificArea;
        double eps = packingVoidFraction;
        double dG = 1.5e-5;
        double dL = 1.5e-9;
        // Effective velocity
        double uGe = uG / (eps * (1 - calculateLiquidHoldup(uL, rhoL, muL)));
        double uLe = uL / (eps * calculateLiquidHoldup(uL, rhoL, muL));
        // Hydraulic diameter
        double dh = 4.0 * eps / ap;
        // Reynolds numbers
        double reG = uGe * dh * rhoG / muG;
        double reL = uLe * dh * rhoL / muL;
        reL = Math.max(reL, 1e-6);
        // Schmidt numbers
        double scG = muG / (rhoG * dG);
        double scL = muL / (rhoL * dL);
        // Billet-Schultes gas-side MTC
        double kG = billetCV / Math.pow(dh, 0.5) * Math.sqrt(dG) * Math.pow(Math.max(reG, 0.01), 0.75) * Math.pow(scG, 1.0 / 3.0);
        // Billet-Schultes liquid-side MTC
        double kL = billetCL * Math.pow(12.0, 1.0 / 6.0) * Math.pow(dL / dh, 0.5) * Math.pow(uLe, 1.0 / 3.0) * Math.pow(g, 1.0 / 6.0);
        // Wetted area (simplified — same as Onda for random, or vendor data)
        // Default fraction for structured packing
        double aw = 0.85 * ap;
        return new double[] { kG, kL, aw };
    }

    /**
     * Calculate operating liquid holdup (simplified Stichlmair model).
     *
     * @param uL liquid superficial velocity [m/s]
     * @param rhoL liquid density [kg/m3]
     * @param muL liquid viscosity [Pa.s]
     * @return liquid holdup fraction [-]
     */
    private double calculateLiquidHoldup(double uL, double rhoL, double muL) {
        double g = 9.81;
        double ap = packingSpecificArea;
        double reL = uL * rhoL / (muL * ap);
        reL = Math.max(reL, 1e-6);
        double hL = 0.555 * Math.pow(reL, 1.0 / 3.0) * Math.pow(ap, 2.0 / 3.0) / Math.pow(rhoL * g / muL, 1.0 / 3.0);
        hL = Math.max(hL, 0.01);
        hL = Math.min(hL, 0.3);
        return hL;
    }

    /**
     * Calculate enhancement factor for chemical absorption.
     *
     * @param kL physical liquid-side mass transfer coefficient [m/s]
     * @param liquidPhase liquid phase system
     * @param rhoL liquid density [kg/m3]
     * @param muL liquid viscosity [Pa.s]
     * @return enhancement factor E [-]
     */
    private double calculateEnhancementFactor(double kL, SystemInterface liquidPhase, double rhoL, double muL) {
        if (enhancementModel == EnhancementModel.NONE || reactionRateConstant <= 0.0) {
            return 1.0;
        }
        // Liquid diffusivity [m2/s]
        double dL = 1.5e-9;
        // Reactant diffusivity [m2/s]
        double dB = 1.0e-9;
        if (enhancementModel == EnhancementModel.HATTA_PSEUDO_FIRST_ORDER) {
            // Pseudo-first-order: Ha = sqrt(k2 * C_B * D_A) / kL
            // E = Ha / tanh(Ha)
            // Approximate reactant concentration [mol/m3]
            double cB = rhoL / 0.1;
            double ha = Math.sqrt(reactionRateConstant * cB * dL) / Math.max(kL, 1e-10);
            if (ha < 0.3) {
                // Slow reaction regime
                return 1.0;
            }
            return ha / Math.tanh(ha);
        }
        if (enhancementModel == EnhancementModel.VAN_KREVELEN_HOFTIJZER) {
            // Van Krevelen-Hoftijzer for finite reactant
            double cB = rhoL / 0.1;
            double ha = Math.sqrt(reactionRateConstant * cB * dL) / Math.max(kL, 1e-10);
            // E_inf = 1 + (D_B/D_A) * (C_B / (nu * C_Ai))
            double eInf = 1.0 + (dB / dL) * cB / (stoichiometricRatio * 1.0);
            eInf = Math.max(eInf, 1.0);
            // Approximate: E ≈ min(E from Ha, E_inf)
            double eHa = ha / Math.tanh(ha);
            return Math.min(eHa, eInf);
        }
        return 1.0;
    }

    /**
     * Stage-by-stage calculation result container.
     */
    public static class StageResult implements Serializable {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1000;

        /**
         * Stage number (1-based).
         */
        public int stageNumber;

        /**
         * Stage temperature [K].
         */
        public double temperature;

        /**
         * Stage pressure [Pa].
         */
        public double pressure;

        /**
         * Gas-side KGa [1/s].
         */
        public double kGa;

        /**
         * Liquid-side KLa [1/s].
         */
        public double kLa;

        /**
         * Wetted area [m2/m3].
         */
        public double wettedArea;

        /**
         * Enhancement factor [-].
         */
        public double enhancementFactor = 1.0;

        /**
         * Total moles transferred in this stage [mol/s].
         */
        public double molesTransferred;

        public int getStageNumber() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getTemperature() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getPressure() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getKGa() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getKLa() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getWettedArea() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getEnhancementFactor() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getMolesTransferred() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }
}
