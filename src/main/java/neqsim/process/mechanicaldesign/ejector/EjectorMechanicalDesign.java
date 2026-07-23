package neqsim.process.mechanicaldesign.ejector;

import neqsim.process.costestimation.ejector.EjectorCostEstimate;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.mechanicaldesign.MechanicalDesign;

/**
 * Mechanical design container for ejector sizing results.
 */
public class EjectorMechanicalDesign extends MechanicalDesign {

    private static final long serialVersionUID = 1L;

    private double mixingPressure;

    private double motiveNozzleThroatArea;

    private double motiveNozzleExitVelocity;

    private double suctionInletArea;

    private double suctionInletVelocity;

    private double mixingChamberArea;

    private double mixingChamberVelocity;

    private double diffuserOutletArea;

    private double diffuserOutletVelocity;

    private double entrainmentRatio;

    private double motiveNozzleEffectiveLength;

    private double suctionInletLength;

    private double mixingChamberLength;

    private double diffuserOutletLength;

    private double bodyVolume;

    private double connectedPipingVolume;

    private double suctionConnectionLength;

    private double dischargeConnectionLength;

    public EjectorMechanicalDesign(ProcessEquipmentInterface equipment) {
        super(equipment);
        costEstimate = new EjectorCostEstimate(this);
    }

    public void resetDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void updateDesign(double mixingPressure, double motiveNozzleThroatArea, double motiveNozzleExitVelocity, double suctionInletArea, double suctionInletVelocity, double mixingChamberArea, double mixingChamberVelocity, double diffuserOutletArea, double diffuserOutletVelocity, double entrainmentRatio, double motiveNozzleEffectiveLength, double suctionInletLength, double mixingChamberLength, double diffuserOutletLength, double bodyVolume, double connectedPipingVolume, double suctionConnectionLength, double dischargeConnectionLength) {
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
