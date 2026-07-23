package neqsim.process.hydrogen;

import neqsim.process.equipment.stream.Stream;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkEos;

/**
 * Shared stream factory methods for hydrogen-production plant builders.
 *
 * <p>
 * The helper creates simple methane, steam, oxygen, fuel, and air streams with the syngas product components seeded at
 * trace amounts so equilibrium reactors can form hydrogen, carbon monoxide, and carbon dioxide without requiring
 * callers to remember the component bookkeeping.
 * </p>
 *
 * @author NeqSim contributors
 * @version 1.0
 */
abstract class HydrogenPlantBuilderBase {

    /**
     * Trace mole amount used for product seeding.
     */
    private static final double TRACE = 1.0e-20;

    protected Stream createMethaneSteamFeed(String name, double methaneMolesPerSec, double steamToCarbon, double temperatureK, double pressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    protected Stream createMethaneSteamOxygenFeed(String name, double methaneMolesPerSec, double steamToCarbon, double oxygenToCarbon, double temperatureK, double pressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    protected Stream createMethaneFuel(String name, double methaneMolesPerSec, double temperatureK, double pressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    protected Stream createAir(String name, double oxygenMolesPerSec, double temperatureK, double pressureBara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Creates a base SRK thermodynamic system.
     *
     * @param temperatureK temperature in Kelvin
     * @param pressureBara pressure in bara
     * @return thermodynamic system
     */
    private SystemInterface createBaseSystem(double temperatureK, double pressureBara) {
        return new SystemSrkEos(temperatureK, pressureBara);
    }

    /**
     * Adds trace syngas products and initializes the system.
     *
     * @param system thermodynamic system to update
     */
    private void seedSyngasProducts(SystemInterface system) {
        system.addComponent("oxygen", TRACE, "mole/sec");
        system.addComponent("hydrogen", TRACE, "mole/sec");
        system.addComponent("CO", TRACE, "mole/sec");
        system.addComponent("CO2", TRACE, "mole/sec");
        system.addComponent("nitrogen", TRACE, "mole/sec");
        initialize(system);
    }

    /**
     * Initializes component database and thermodynamic state.
     *
     * @param system thermodynamic system to initialize
     */
    private void initialize(SystemInterface system) {
        system.createDatabase(true);
        system.setMixingRule("classic");
        system.init(0);
        system.init(3);
    }
}
