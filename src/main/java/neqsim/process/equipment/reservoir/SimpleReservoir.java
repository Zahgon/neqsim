/*
 * SimpleReservoir.java
 *
 * Created on 12. mars 2001, 19:48
 */
package neqsim.process.equipment.reservoir;

import java.util.ArrayList;
import java.util.UUID;
import neqsim.process.equipment.ProcessEquipmentBaseClass;
import neqsim.process.equipment.pipeline.AdiabaticTwoPhasePipe;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermodynamicoperations.ThermodynamicOperations;
import neqsim.util.ExcludeFromJacocoGeneratedReport;
import neqsim.util.unit.PressureUnit;

/**
 * SimpleReservoir class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class SimpleReservoir extends ProcessEquipmentBaseClass {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    SystemInterface thermoSystem;

    double oilVolume = 0.0;

    double gasVolume = 0.0;

    double waterVolume = 0.0;

    ArrayList<Well> gasProducer = new ArrayList<Well>();

    ArrayList<Well> oilProducer = new ArrayList<Well>();

    ArrayList<Well> gasInjector = new ArrayList<Well>();

    ArrayList<Well> waterInjector = new ArrayList<Well>();

    ArrayList<Well> waterProducer = new ArrayList<Well>();

    double gasProductionTotal = 0.0;

    double oilProductionTotal = 0.0;

    double OOIP = 0.0;

    double OGIP = 0.0;

    // StreamInterface gasOutStream;
    // StreamInterface oilOutStream;
    double reservoirVolume = 0.0;

    double lowPressureLimit = 50.0;

    /**
     * Constructor for SimpleReservoir.
     *
     * @param name a {@link java.lang.String} object
     */
    public SimpleReservoir(String name) {
        super(name);
    }

    public SystemInterface getReservoirFluid() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /*
   * public StreamInterface getGasOutStream() { return gasOutStream; }
   *
   * public StreamInterface getOilOutStream() { return oilOutStream; }
   */
    public StreamInterface addGasProducer(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface addOilProducer(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface addWaterInjector(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface addWaterProducer(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public StreamInterface addGasInjector(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasInPlace(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOilInPlace(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Well getGasProducer(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Well getOilProducer(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Well getOilProducer(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Well getWaterProducer(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Well getWaterInjector(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Well getGasInjector(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setReservoirFluid(SystemInterface thermoSystem, double gasVolume, double oilVolume, double waterVolume) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void run(UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double GORprodution() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasProdution(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOilProdution(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getWaterProdution(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void runTransient(double dt, UUID id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasProductionTotal(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOilProductionTotal(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getProductionTotal(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOOIP(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOGIP(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double getTime() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLowPressureLimit(double value, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLowPressureLimit(String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
