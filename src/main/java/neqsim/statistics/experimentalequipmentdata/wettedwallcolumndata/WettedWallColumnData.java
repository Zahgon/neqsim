/*
 * WettedWallColumnData.java
 *
 * Created on 9. februar 2001, 10:01
 */
package neqsim.statistics.experimentalequipmentdata.wettedwallcolumndata;

import neqsim.statistics.experimentalequipmentdata.ExperimentalEquipmentData;

/**
 * WettedWallColumnData class.
 *
 * @author even solbraa
 * @version $Id: $Id
 */
public class WettedWallColumnData extends ExperimentalEquipmentData {

    /**
     * Constructor for WettedWallColumnData.
     */
    public WettedWallColumnData() {
    }

    /**
     * Constructor for WettedWallColumnData.
     *
     * @param diameter a double
     * @param length a double
     * @param volume a double
     */
    public WettedWallColumnData(double diameter, double length, double volume) {
        this.diameter = diameter;
        this.length = length;
        this.volume = volume;
    }

    public void setDiameter(double diameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDiameter() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLength(double length) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setVolume(double volume) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getVolume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
