package neqsim.thermo.mixingrule;

import neqsim.util.exception.InvalidInputException;

/**
 * Types of CPAMixingRule, relating to different kind of mixing rules relevant for CPA type phases. Available types are:
 * <ul>
 * <li>CPA_RADOCH - 1 -</li>
 * <li>PCSAFTA_RADOCH - 3 -</li>
 * </ul>
 *
 * @author ASMF
 */
public enum CPAMixingRuleType implements MixingRuleTypeInterface {

    CPA_RADOCH(1), PCSAFTA_RADOCH(3);

    /**
     * Holder for old style integer pt.
     */
    private final int value;

    /**
     * Holder for old style string physical property description.
     */
    // We know we'll never mutate this, so we can keep
    // a local copy for fast lookup in forName
    private static final CPAMixingRuleType[] copyOfValues = values();

    /**
     * Constructor for CPAMixingRuleType enum.
     *
     * @param value Numeric value index for mixing rule
     */
    private CPAMixingRuleType(int value) {
        this.value = value;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Deprecated
    public int getValue() {
        return this.value;
    }

    public static CPAMixingRuleType byName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static CPAMixingRuleType byValue(int value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
