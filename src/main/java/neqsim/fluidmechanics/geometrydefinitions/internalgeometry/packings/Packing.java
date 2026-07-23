/*
 * Packing.java
 *
 * Created on 25. august 2001, 23:34
 */
package neqsim.fluidmechanics.geometrydefinitions.internalgeometry.packings;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.util.NamedBaseClass;

/**
 * Packing class.
 *
 * @author esol
 * @version $Id: $Id
 */
public abstract class Packing extends NamedBaseClass implements PackingInterface {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(Packing.class);

    double voidFractionPacking = 0.951;

    double size = 0;

    double surfaceAreaPrVolume = 112.6;

    /**
     * Constructor for Packing.
     *
     * @param name Name of packing
     */
    public Packing(String name) {
        super(name);
        try (neqsim.util.database.NeqSimProcessDesignDataBase database = new neqsim.util.database.NeqSimProcessDesignDataBase()) {
            // System.out.println("init packing");
            java.sql.ResultSet dataSet = database.getResultSet(("SELECT * FROM packing WHERE name='" + name + "'"));
            dataSet.next();
            // C
            size = 1e-3 * Double.parseDouble(dataSet.getString("size"));
            surfaceAreaPrVolume = Double.parseDouble(dataSet.getString("surfaceAreaPrVolume"));
            voidFractionPacking = Double.parseDouble(dataSet.getString("voidFraction"));
            // System.out.println("packing ok");
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    /**
     * Constructor for Packing.
     *
     * @param name Name of packing
     * @param material Name of material
     * @param size a int
     */
    public Packing(String name, String material, int size) {
        super(name);
        try (neqsim.util.database.NeqSimProcessDesignDataBase database = new neqsim.util.database.NeqSimProcessDesignDataBase()) {
            System.out.println("init packing");
            java.sql.ResultSet dataSet = database.getResultSet(("SELECT * FROM packing WHERE name='" + name + "' AND size=" + size + " AND material='" + material + "'"));
            dataSet.next();
            // C
            this.size = 1e-3 * Double.parseDouble(dataSet.getString("size"));
            surfaceAreaPrVolume = Double.parseDouble(dataSet.getString("surfaceAreaPrVolume"));
            voidFractionPacking = Double.parseDouble(dataSet.getString("voidFraction"));
            System.out.println("packing ok");
        } catch (Exception ex) {
            logger.error(ex.getMessage(), ex);
        }
    }

    @Override
    public double getSurfaceAreaPrVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getVoidFractionPacking() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setVoidFractionPacking(double voidFractionPacking) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSize(double size) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getSize() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
