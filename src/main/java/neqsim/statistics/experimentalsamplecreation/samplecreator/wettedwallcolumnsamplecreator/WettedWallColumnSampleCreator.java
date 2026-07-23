/*
 * WettedWallColumnSampleCreator.java
 *
 * Created on 8. februar 2001, 09:14
 */
package neqsim.statistics.experimentalsamplecreation.samplecreator.wettedwallcolumnsamplecreator;

import Jama.Matrix;
import neqsim.statistics.dataanalysis.datasmoothing.DataSmoother;
import neqsim.statistics.experimentalequipmentdata.ExperimentalEquipmentData;
import neqsim.statistics.experimentalequipmentdata.wettedwallcolumndata.WettedWallColumnData;
import neqsim.statistics.experimentalsamplecreation.readdatafromfile.wettedwallcolumnreader.WettedWallColumnDataObject;
import neqsim.statistics.experimentalsamplecreation.readdatafromfile.wettedwallcolumnreader.WettedWallDataReader;
import neqsim.statistics.experimentalsamplecreation.samplecreator.SampleCreator;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkEos;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * WettedWallColumnSampleCreator class.
 *
 * @author even solbraa
 * @version $Id: $Id
 */
public class WettedWallColumnSampleCreator extends SampleCreator {

    WettedWallDataReader reader;

    double[] time;

    double[] pressure;

    double[] inletLiquidTemperature;

    double[] outletLiquidTemperature;

    double[] inletGasTemperature;

    double[] inletTotalGasFlowRate;

    double[] inletLiquidFlowRate;

    double[] co2SupplyRate;

    double[] columnWallTemperature;

    double[] dPdt;

    double[] dNdt;

    double[] dPdn;

    double[] dNdtOld;

    double[] dnVdt;

    double[] smoothedPressure;

    double[] smoothedInletLiquidTemperature;

    double[] smoothedOutletLiquidTemperature;

    double[] smoothedInletGasTemperature;

    double[] smoothedInletTotalGasFlowRate;

    double[] smoothedInletLiquidFlowRate;

    double[] smoothedCo2SupplyRate;

    double[] smoothedColumnWallTemperature;

    /**
     * Constructor for WettedWallColumnSampleCreator.
     */
    public WettedWallColumnSampleCreator() {
    }

    /**
     * Constructor for WettedWallColumnSampleCreator.
     *
     * @param file a {@link java.lang.String} object
     */
    public WettedWallColumnSampleCreator(String file) {
        reader = new WettedWallDataReader(file);
    }

    public void setSampleValues() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void smoothData() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcdPdt() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
