package neqsim.process.chemistry.equipment;

import java.util.UUID;
import neqsim.process.chemistry.ProductionChemical;
import neqsim.process.equipment.TwoPortEquipment;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.system.SystemInterface;

/**
 * Process equipment representing a production-chemical injection point.
 *
 * <p>
 * The injection point takes one inlet stream (the produced fluid) and a {@link ProductionChemical} description plus a
 * target dose (kg/h or ppm). On {@code run()} it:
 * </p>
 * <ol>
 * <li>clones the inlet thermo system into the outlet</li>
 * <li>computes the injected mass flow of the chemical (and its solvent fraction if water-based)</li>
 * <li>updates the outlet by adding the inhibitor mass to the appropriate aqueous component (water for water-based
 * products) when the chemistry permits — otherwise records the dose as metadata on the outlet stream</li>
 * <li>exposes {@link #getActiveIngredientPpmInWater()} for downstream chemistry models</li>
 * </ol>
 *
 * <p>
 * The class deliberately avoids running an electrolyte flash on every call (heavy and brittle in a flowsheet); it
 * instead tracks the dose at the outlet and lets dedicated chemistry models do the rigorous chemistry. Use it as a
 * flow-sheet-visible, snapshot-able placeholder for chemical injection.
 * </p>
 *
 * @author ESOL
 * @version 1.0
 */
public class InhibitorInjectionPoint extends TwoPortEquipment {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Chemical being injected.
     */
    private ProductionChemical chemical;

    /**
     * Mode for specifying dose.
     */
    private DoseMode doseMode = DoseMode.PPM;

    /**
     * Numeric dose value (interpretation per {@link DoseMode}).
     */
    private double doseValue = 0.0;

    /**
     * Last computed active-ingredient ppm in the water phase.
     */
    private double activeIngredientPpmInWater = 0.0;

    /**
     * Last computed total injection mass flow in kg/h.
     */
    private double injectionRateKgPerHour = 0.0;

    /**
     * Dose specification mode.
     */
    public enum DoseMode {

        /**
         * Dose in ppm of active ingredient on the water phase mass basis.
         */
        PPM,
        /**
         * Dose in ppm of active ingredient on the total fluid mass basis.
         */
        PPM_TOTAL,
        /**
         * Dose in kg/h of neat product.
         */
        KG_PER_HOUR
    }

    /**
     * Constructs an injection point with no inlet stream.
     *
     * @param name equipment name
     */
    public InhibitorInjectionPoint(String name) {
        super(name);
    }

    /**
     * Constructs an injection point with an inlet stream.
     *
     * @param name equipment name
     * @param inletStream inlet stream
     */
    public InhibitorInjectionPoint(String name, StreamInterface inletStream) {
        super(name);
        setInletStream(inletStream);
    }

    public void setChemical(ProductionChemical chemical) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProductionChemical getChemical() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDoseMode(DoseMode mode) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDoseValue(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDoseInPpmOnWater(double ppm) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDoseInKgPerHour(double kgHr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getActiveIngredientPpmInWater() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInjectionRateKgPerHour() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
