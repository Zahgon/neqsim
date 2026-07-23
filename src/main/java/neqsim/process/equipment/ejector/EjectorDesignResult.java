package neqsim.process.equipment.ejector;

/**
 * Immutable container for mechanical design results of an ejector.
 */
public final class EjectorDesignResult {

    private final double mixingPressure;

    private final double motiveNozzleThroatArea;

    private final double motiveNozzleExitVelocity;

    private final double suctionInletArea;

    private final double suctionInletVelocity;

    private final double mixingChamberArea;

    private final double mixingChamberVelocity;

    private final double diffuserOutletArea;

    private final double diffuserOutletVelocity;

    private final double entrainmentRatio;

    private final double motiveNozzleEffectiveLength;

    private final double suctionInletLength;

    private final double mixingChamberLength;

    private final double diffuserOutletLength;

    private final double bodyVolume;

    private final double connectedPipingVolume;

    private final double suctionConnectionLength;

    private final double dischargeConnectionLength;

    /**
     * Creates a new design result.
     *
     * @param mixingPressure mixing pressure
     * @param motiveNozzleThroatArea motive nozzle throat area
     * @param motiveNozzleExitVelocity motive nozzle exit velocity
     * @param suctionInletArea suction inlet area
     * @param suctionInletVelocity suction inlet velocity
     * @param mixingChamberArea mixing chamber area
     * @param mixingChamberVelocity mixing chamber velocity
     * @param diffuserOutletArea diffuser outlet area
     * @param diffuserOutletVelocity diffuser outlet velocity
     * @param entrainmentRatio entrainment ratio
     * @param motiveNozzleEffectiveLength motive nozzle effective length
     * @param suctionInletLength suction inlet length
     * @param mixingChamberLength mixing chamber length
     * @param diffuserOutletLength diffuser outlet length
     * @param bodyVolume body volume
     * @param connectedPipingVolume connected piping volume
     * @param suctionConnectionLength suction connection length
     * @param dischargeConnectionLength discharge connection length
     */
    public EjectorDesignResult(double mixingPressure, double motiveNozzleThroatArea, double motiveNozzleExitVelocity, double suctionInletArea, double suctionInletVelocity, double mixingChamberArea, double mixingChamberVelocity, double diffuserOutletArea, double diffuserOutletVelocity, double entrainmentRatio, double motiveNozzleEffectiveLength, double suctionInletLength, double mixingChamberLength, double diffuserOutletLength, double bodyVolume, double connectedPipingVolume, double suctionConnectionLength, double dischargeConnectionLength) {
        this.mixingPressure = mixingPressure;
        this.motiveNozzleThroatArea = motiveNozzleThroatArea;
        this.motiveNozzleExitVelocity = motiveNozzleExitVelocity;
        this.suctionInletArea = suctionInletArea;
        this.suctionInletVelocity = suctionInletVelocity;
        this.mixingChamberArea = mixingChamberArea;
        this.mixingChamberVelocity = mixingChamberVelocity;
        this.diffuserOutletArea = diffuserOutletArea;
        this.diffuserOutletVelocity = diffuserOutletVelocity;
        this.entrainmentRatio = entrainmentRatio;
        this.motiveNozzleEffectiveLength = motiveNozzleEffectiveLength;
        this.suctionInletLength = suctionInletLength;
        this.mixingChamberLength = mixingChamberLength;
        this.diffuserOutletLength = diffuserOutletLength;
        this.bodyVolume = bodyVolume;
        this.connectedPipingVolume = connectedPipingVolume;
        this.suctionConnectionLength = suctionConnectionLength;
        this.dischargeConnectionLength = dischargeConnectionLength;
    }

    public static EjectorDesignResult empty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMixingPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMotiveNozzleThroatArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMotiveNozzleExitVelocity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMotiveNozzleDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSuctionInletArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSuctionInletVelocity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSuctionInletDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMixingChamberArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMixingChamberVelocity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMixingChamberDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDiffuserOutletArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDiffuserOutletVelocity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDiffuserOutletDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEntrainmentRatio() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMotiveNozzleEffectiveLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSuctionInletLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMixingChamberLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDiffuserOutletLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getBodyVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getConnectedPipingVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTotalVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSuctionConnectionLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDischargeConnectionLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private static double areaToDiameter(double area) {
        if (area <= 0.0) {
            return 0.0;
        }
        return Math.sqrt(4.0 * area / Math.PI);
    }
}
