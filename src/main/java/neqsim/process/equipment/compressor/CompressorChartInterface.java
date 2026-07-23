package neqsim.process.equipment.compressor;

/**
 * CompressorChartInterface interface.
 *
 * @author asmund
 * @version $Id: $Id
 */
public interface CompressorChartInterface extends Cloneable {

    /**
     * This method is used add a curve to the CompressorChart object.
     *
     * @param speed a double
     * @param flow an array of type double
     * @param head an array of type double
     * @param polytropicEfficiency an array of type double
     */
    public void addCurve(double speed, double[] flow, double[] head, double[] polytropicEfficiency);

    /**
     * This method is used add a curve to the CompressorChart object.
     *
     * @param speed a double
     * @param flowHead an array of type double
     * @param head an array of type double
     * @param flowPolytropicEfficiency an array of type double
     * @param polytropicEfficiency an array of type double
     */
    public void addCurve(double speed, double[] flowHead, double[] head, double[] flowPolytropicEfficiency, double[] polytropicEfficiency);

    /**
     * This method is used add a set of curves to the CompressorChart object.
     *
     * @param chartConditions an array of type double
     * @param speed an array of type double
     * @param flow an array of type double
     * @param head an array of type double
     * @param polyEff an array of type double
     */
    public void setCurves(double[] chartConditions, double[] speed, double[][] flow, double[][] head, double[][] polyEff);

    /**
     * This method is used add a set of curves to the CompressorChart object.
     *
     * @param chartConditions an array of type double
     * @param speed an array of type double
     * @param flow an array of type double
     * @param head an array of type double
     * @param flowPolyEff an array of type double
     * @param polyEff an array of type double
     */
    public void setCurves(double[] chartConditions, double[] speed, double[][] flow, double[][] head, double[][] flowPolyEff, double[][] polyEff);

    /**
     * Get method for polytropic head from reference curves.
     *
     * @param flow [m3/h], speed in [rpm].
     * @param speed a double
     * @return polytropic head in unit [getHeadUnit]
     */
    public double getPolytropicHead(double flow, double speed);

    /**
     * Get method for polytropic efficiency from reference curves.
     *
     * @param flow [m3/h], speed in [rpm].
     * @param speed a double
     * @return polytropic efficiency [%].
     */
    public double getPolytropicEfficiency(double flow, double speed);

    /**
     * Set method for the reference conditions of the compressor chart.
     *
     * @param refMW a double
     * @param refTemperature a double
     * @param refPressure a double
     * @param refZ a double
     */
    public void setReferenceConditions(double refMW, double refTemperature, double refPressure, double refZ);

    /**
     * Checks if set to use compressor chart for compressor calculations (chart is set for compressor).
     *
     * @return a boolean
     */
    public boolean isUseCompressorChart();

    /**
     * Set compressor calculations to use compressor chart.
     *
     * @param useCompressorChart a boolean
     */
    public void setUseCompressorChart(boolean useCompressorChart);

    /**
     * get the selected unit of head.
     *
     * @return unit of head
     */
    public String getHeadUnit();

    /**
     * set unit of head.
     *
     * @param headUnit a {@link java.lang.String} object
     */
    public void setHeadUnit(String headUnit);

    /**
     * get method for kappa setting. true = real kappa is used, false = ideal kappa is used
     *
     * @return true/false flag
     */
    public boolean useRealKappa();

    /**
     * set method for kappa setting. true = real kappa is used, false = ideal kappa is used
     *
     * @param useRealKappa a boolean
     */
    public void setUseRealKappa(boolean useRealKappa);

    /**
     * getSurgeCurve.
     *
     * @return a {@link neqsim.process.equipment.compressor.SafeSplineSurgeCurve} object
     */
    public SafeSplineSurgeCurve getSurgeCurve();

    /**
     * setSurgeCurve.
     *
     * @param surgeCurve a {@link neqsim.process.equipment.compressor.SafeSplineSurgeCurve} object
     */
    public void setSurgeCurve(SafeSplineSurgeCurve surgeCurve);

    /**
     * getStoneWallCurve.
     *
     * @return a {@link neqsim.process.equipment.compressor.StoneWallCurve} object
     */
    public StoneWallCurve getStoneWallCurve();

    /**
     * setStoneWallCurve.
     *
     * @param stoneWallCurve a {@link neqsim.process.equipment.compressor.StoneWallCurve} object
     */
    public void setStoneWallCurve(StoneWallCurve stoneWallCurve);

    /**
     * getSpeed.
     *
     * @param flow a double
     * @param head a double
     * @return a int
     */
    public int getSpeed(double flow, double head);

    public default double getSpeedValue(double flow, double head) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * plot.
     */
    public void plot();

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean equals(Object o);

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode();

    /**
     * getFlow.
     *
     * @param head a double
     * @param speed a double
     * @param guessFlow a double
     * @return a double
     */
    public double getFlow(double head, double speed, double guessFlow);

    /**
     * Getter for the field <code>minSpeedCurve</code>.
     *
     * @return the minimum speed curve value in RPM
     */
    public double getMinSpeedCurve();

    /**
     * Getter for the field <code>maxSpeedCurve</code>.
     *
     * @return the maximum speed curve value in RPM
     */
    public double getMaxSpeedCurve();

    public default boolean isHigherThanMaxSpeed(double calculatedSpeed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double getRatioToMaxSpeed(double calculatedSpeed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default boolean isLowerThanMinSpeed(double calculatedSpeed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double getRatioToMinSpeed(double calculatedSpeed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default boolean isSpeedWithinRange(double calculatedSpeed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * generateSurgeCurve.
     */
    public void generateSurgeCurve();

    /**
     * generateStoneWallCurve.
     */
    public void generateStoneWallCurve();

    /**
     * Get the surge flow (minimum flow) at a specific speed.
     *
     * @param speed The compressor speed in RPM
     * @return The surge flow (minimum flow) at the specified speed in m3/hr, or Double.NaN if no curves exist
     */
    public double getSurgeFlowAtSpeed(double speed);

    /**
     * Get the surge head (polytropic head at minimum flow) at a specific speed.
     *
     * @param speed The compressor speed in RPM
     * @return The surge head at the specified speed in kJ/kg or meter (depending on headUnit), or Double.NaN if no curves
     * exist
     */
    public double getSurgeHeadAtSpeed(double speed);

    /**
     * Get the stone wall flow (maximum flow) at a specific speed.
     *
     * @param speed The compressor speed in RPM
     * @return The stone wall flow (maximum flow) at the specified speed in m3/hr, or Double.NaN if no curves exist
     */
    public double getStoneWallFlowAtSpeed(double speed);

    /**
     * Get the stone wall head (polytropic head at maximum flow) at a specific speed.
     *
     * @param speed The compressor speed in RPM
     * @return The stone wall head at the specified speed in kJ/kg or meter (depending on headUnit), or Double.NaN if no
     * curves exist
     */
    public double getStoneWallHeadAtSpeed(double speed);

    public default void setInletStream(neqsim.process.equipment.stream.StreamInterface stream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default neqsim.process.equipment.stream.StreamInterface getInletStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default void setOperatingMW(double mw) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double getOperatingMW() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Get the speed values for all compressor curves.
     *
     * @return an array of speed values in RPM, or null if not set
     */
    public double[] getSpeeds();

    /**
     * Get the flow values for all compressor curves.
     *
     * @return a 2D array where each row corresponds to a speed and contains flow values in m3/hr, or null if not set
     */
    public double[][] getFlows();

    /**
     * Get the head values for all compressor curves.
     *
     * @return a 2D array where each row corresponds to a speed and contains head values in the unit specified by
     * getHeadUnit(), or null if not set
     */
    public double[][] getHeads();

    /**
     * Get the polytropic efficiency values for all compressor curves.
     *
     * @return a 2D array where each row corresponds to a speed and contains polytropic efficiency values in %, or null if
     * not set
     */
    public double[][] getPolytropicEfficiencies();

    /**
     * Get the chart conditions (e.g., reference molecular weight).
     *
     * @return an array of chart condition values, or null if not set
     */
    public double[] getChartConditions();

    public default double[][] getPowers() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double[][] getPressureRatios() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default void setReferenceDensity(double density) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double getReferenceDensity() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default void setInletPressure(double pressure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double getInletPressure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default void setPolytropicExponent(double exponent) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double getPolytropicExponent() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double[][] getDischargeTemperatures() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default void setInletTemperature(double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double getInletTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default void setGamma(double gamma) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public default double getGamma() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
