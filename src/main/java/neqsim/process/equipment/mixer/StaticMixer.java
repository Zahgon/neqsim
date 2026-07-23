/*
 * staticMixer.java
 *
 * Created on 11. mars 2001, 01:49
 */
package neqsim.process.equipment.mixer;

import java.util.UUID;
import com.google.gson.GsonBuilder;
import neqsim.process.util.monitor.MixerResponse;
import neqsim.process.util.report.ReportConfig;
import neqsim.process.util.report.ReportConfig.DetailLevel;
import neqsim.thermo.system.SystemSoreideWhitson;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * StaticMixer class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class StaticMixer extends Mixer {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Constructor for StaticMixer.
     *
     * @param name a {@link java.lang.String} object
     */
    public StaticMixer(String name) {
        super(name);
    }

    @Override
    public void mixStream() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double guessTemperature() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calcMixStreamEnthalpy() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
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
