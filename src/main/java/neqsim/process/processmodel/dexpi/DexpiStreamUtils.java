package neqsim.process.processmodel.dexpi;

import java.util.List;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.TwoPortEquipment;
import neqsim.process.equipment.separator.Separator;
import neqsim.process.equipment.separator.ThreePhaseSeparator;
import neqsim.process.equipment.splitter.Splitter;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;

/**
 * Shared utilities for resolving outlet streams from NeqSim process equipment.
 *
 * <p>
 * This class centralizes the logic for extracting the primary outlet stream from any process equipment instance. It is
 * used by both {@link DexpiSimulationBuilder} and {@link DexpiXmlWriter} to avoid code duplication.
 * </p>
 *
 * @author NeqSim
 * @version 1.0
 */
public final class DexpiStreamUtils {

    private DexpiStreamUtils() {
    }

    public static StreamInterface getGasOutletStream(ProcessEquipmentInterface equipment) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static StreamInterface getLiquidOutletStream(ProcessEquipmentInterface equipment) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static StreamInterface getWaterOutletStream(ProcessEquipmentInterface equipment) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static boolean isMultiOutlet(ProcessEquipmentInterface equipment) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
