package neqsim.process.equipment.heatexchanger;

import java.util.UUID;
import com.google.gson.GsonBuilder;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.mechanicaldesign.heatexchanger.HeatExchangerMechanicalDesign;
import neqsim.process.util.monitor.HeaterResponse;
import neqsim.process.util.report.ReportConfig;
import neqsim.process.util.report.ReportConfig.DetailLevel;

/**
 * Cooler class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class Cooler extends Heater {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for Cooler.
     *
     * @param name name of cooler
     */
    public Cooler(String name) {
        super(name);
    }

    /**
     * Constructor for Cooler.
     *
     * @param name a {@link java.lang.String} object
     * @param inStream a {@link neqsim.process.equipment.stream.StreamInterface} object
     */
    public Cooler(String name, StreamInterface inStream) {
        super(name, inStream);
    }

    @Override
    public HeatExchangerMechanicalDesign getMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initMechanicalDesign() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getEntropyProduction(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toJson() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toJson(ReportConfig cfg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
