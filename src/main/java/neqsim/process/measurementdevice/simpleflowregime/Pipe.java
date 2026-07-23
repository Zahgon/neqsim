package neqsim.process.measurementdevice.simpleflowregime;

/**
 * Pipe class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class Pipe {

    private String name;

    private double internalDiameter = 0.05;

    private double leftLength = 167.0;

    private double rightLength = 7.7;

    private double angle = 2.0;

    final double pi = 3.1415926;

    // User Defined pipe parameters including pipe name (constructor):
    Pipe(String name, double internalDiameter, double leftLength, double rightLength, double angle) {
        this.setName(name);
        this.setInternalDiameter(internalDiameter);
        this.setLeftLength(leftLength);
        this.setRightLength(rightLength);
        this.setAngle(angle);
    }

    // Encapsulation: Get and Set Methods. This keyword referes to the current object
    // 1. Pipe name encapsulation
    public void setName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // 2. Pipe Internal Diameter encapsulation
    public void setInternalDiameter(double internalDiameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getInternalDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // 3. Pipe Internal Diameter encapsulation
    public void setLeftLength(double leftLength) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLeftLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // 4. Pipe Right Length encapsulation
    public void setRightLength(double rightLength) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRightLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // 4. Pipe Angle encapsulation
    public void setAngle(double angle) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAngle(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
