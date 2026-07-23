/*
 * SampleCreator.java
 *
 * Created on 8. februar 2001, 09:14
 */
package neqsim.statistics.experimentalsamplecreation.samplecreator;

import neqsim.statistics.experimentalequipmentdata.ExperimentalEquipmentData;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;

/**
 * SampleCreator class.
 *
 * @author even solbraa
 * @version $Id: $Id
 */
public class SampleCreator {

    protected SystemInterface system;

    ThermodynamicOperations thermoOps;

    ExperimentalEquipmentData equipment;

    /**
     * Constructor for SampleCreator.
     */
    public SampleCreator() {
    }

    /**
     * Constructor for SampleCreator.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     * @param thermoOps a {@link neqsim.thermodynamicoperations.ThermodynamicOperations} object
     */
    public SampleCreator(SystemInterface system, ThermodynamicOperations thermoOps) {
        this.system = system;
        this.thermoOps = thermoOps;
    }

    public void setThermoSystem(SystemInterface system) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExperimentalEquipment(ExperimentalEquipmentData equipment) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
