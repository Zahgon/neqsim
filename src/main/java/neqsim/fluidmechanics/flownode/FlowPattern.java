package neqsim.fluidmechanics.flownode;

/**
 * Enumeration of two-phase flow patterns in pipes.
 *
 * <p>
 * Flow patterns describe the geometric distribution of gas and liquid phases in a pipe. The flow pattern significantly
 * affects mass transfer, heat transfer, and pressure drop calculations.
 * </p>
 *
 * @author ASMF
 * @version 1.0
 */
public enum FlowPattern {

    /**
     * Stratified flow - gas flows above liquid with a smooth or wavy interface. Occurs at low gas and liquid velocities
     * in horizontal or near-horizontal pipes.
     */
    STRATIFIED("stratified"),
    /**
     * Stratified wavy flow - stratified flow with interfacial waves. Transition between smooth stratified and slug flow.
     */
    STRATIFIED_WAVY("stratified_wavy"),
    /**
     * Annular flow - liquid flows as a film on the pipe wall with gas in the core. Occurs at high gas velocities.
     */
    ANNULAR("annular"),
    /**
     * Slug flow - alternating slugs of liquid and elongated gas bubbles (Taylor bubbles). Common intermittent flow
     * pattern.
     */
    SLUG("slug"),
    /**
     * Bubble flow - discrete gas bubbles dispersed in continuous liquid phase. Occurs at low gas velocities and high
     * liquid velocities.
     */
    BUBBLE("bubble"),
    /**
     * Droplet/mist flow - liquid droplets dispersed in continuous gas phase. Occurs at very high gas velocities.
     */
    DROPLET("droplet"),
    /**
     * Churn flow - chaotic oscillating flow, transition between slug and annular. Occurs in vertical or near-vertical
     * pipes.
     */
    CHURN("churn"),
    /**
     * Dispersed bubble flow - small bubbles uniformly distributed in liquid. High liquid velocity, low gas content.
     */
    DISPERSED_BUBBLE("dispersed_bubble");

    private final String name;

    FlowPattern(String name) {
        this.name = name;
    }

    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static FlowPattern fromString(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
