/*
 * GeometryDefinition.java
 *
 * Created on 10. desember 2000, 18:47
 */
package neqsim.fluidmechanics.geometrydefinitions;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.fluidmechanics.geometrydefinitions.internalgeometry.packings.PackingInterface;
import neqsim.fluidmechanics.geometrydefinitions.internalgeometry.wall.Wall;
import neqsim.fluidmechanics.geometrydefinitions.surrounding.SurroundingEnvironment;
import neqsim.fluidmechanics.geometrydefinitions.surrounding.SurroundingEnvironmentBaseClass;

/**
 * Abstract GeometryDefinition class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public abstract class GeometryDefinition implements GeometryDefinitionInterface, neqsim.thermo.ThermodynamicConstantsInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(GeometryDefinition.class);

    @Override
    public SurroundingEnvironment getSurroundingEnvironment() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setSurroundingEnvironment(SurroundingEnvironment surroundingEnvironment) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Wall getWall() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWall(Wall wall) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    double wallHeatTransferCoefficient = 20.0;

    private double innerWallTemperature = 276.5;

    protected PackingInterface packing = null;

    public double diameter = 0;

    public double radius = 0;

    public double innerSurfaceRoughness = 0.000005;

    public double nodeLength = 0;

    public double area = 0;

    public double relativeRoughnes = 0;

    public double[] layerConductivity;

    public double[] layerThickness;

    public Wall wall = new Wall();

    private SurroundingEnvironment surroundingEnvironment = new SurroundingEnvironmentBaseClass();

    /**
     * Constructor for GeometryDefinition.
     */
    public GeometryDefinition() {
    }

    /**
     * Constructor for GeometryDefinition.
     *
     * @param diameter a double
     */
    public GeometryDefinition(double diameter) {
        this.diameter = diameter;
        this.radius = diameter / 2.0;
        this.area = pi * Math.pow(radius, 2);
    }

    /**
     * Constructor for GeometryDefinition.
     *
     * @param diameter a double
     * @param roughness a double
     */
    public GeometryDefinition(double diameter, double roughness) {
        this(diameter);
        this.relativeRoughnes = roughness / diameter;
        this.innerSurfaceRoughness = roughness;
    }

    @Override
    public GeometryDefinitionInterface clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setNodeLength(double nodeLength) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setInnerSurfaceRoughness(double innerSurfaceRoughness) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setDiameter(double diameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getWallHeatTransferCoefficient() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getArea() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getRadius() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getInnerSurfaceRoughness() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getRelativeRoughnes() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getRelativeRoughnes(double diameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getCircumference() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getNodeLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public GeometryDefinitionInterface getGeometry() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setPackingType(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setPackingType(String name, String material, int size) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public PackingInterface getPacking() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getInnerWallTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setInnerWallTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setWallHeatTransferCoefficient(double wallHeatTransferCoefficient) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
