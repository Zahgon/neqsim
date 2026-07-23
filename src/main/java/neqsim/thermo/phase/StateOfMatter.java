package neqsim.thermo.phase;

/**
 * States of matter, a way of relating the PhaseTypes to classical states of matter.
 *
 * @author ASMF
 */
public enum StateOfMatter {

    GAS, LIQUID, SOLID;

    public static StateOfMatter fromPhaseType(PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static boolean isGas(PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static boolean isLiquid(PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static boolean isSolid(PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static boolean isAsphaltene(PhaseType pt) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
