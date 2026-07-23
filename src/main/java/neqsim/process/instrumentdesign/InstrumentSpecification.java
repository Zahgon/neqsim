package neqsim.process.instrumentdesign;

/**
 * Specification for a single instrument in a process plant.
 *
 * <p>
 * Represents an instrument data sheet entry per ISA-5.1 / ISA-20 conventions. Each specification defines what to
 * measure, the type of instrument, its range, signal output, hazardous area classification, and optional SIL rating.
 * </p>
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class InstrumentSpecification implements java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * ISA-5.1 functional identification (e.g. "PT", "TT", "LT", "FT", "PSH", "LSLL").
     */
    private String isaSymbol;

    /**
     * Tag number (e.g. "PT-1001A"). Generated or manually assigned.
     */
    private String tagNumber;

    /**
     * Service description (e.g. "HP Separator Gas Outlet Pressure").
     */
    private String service;

    /**
     * Full instrument type name (e.g. "PressureTransmitter").
     */
    private String instrumentType;

    /**
     * Measurement range minimum in engineering units.
     */
    private double rangeMin;

    /**
     * Measurement range maximum in engineering units.
     */
    private double rangeMax;

    /**
     * Engineering unit for the measurement range (e.g. "bara", "degC", "%").
     */
    private String rangeUnit;

    /**
     * Output signal type (e.g. "4-20mA HART", "Foundation Fieldbus", "Discrete 24VDC").
     */
    private String outputSignal = "4-20mA HART";

    /**
     * Process connection size (e.g. "1/2 NPT", "DN15 RF").
     */
    private String connectionSize = "1/2 NPT";

    /**
     * Wetted parts material (e.g. "316SS", "Hastelloy C276").
     */
    private String material = "316SS";

    /**
     * Hazardous area zone classification (e.g. "Zone 1", "Zone 2").
     */
    private String hazardousAreaZone = "Zone 1";

    /**
     * Explosion protection marking (e.g. "Ex ia IIC T4 Ga").
     */
    private String exProtection = "Ex ia IIC T4 Ga";

    /**
     * I/O type: "AI" (analog input), "AO" (analog output), "DI" (digital input), "DO" (digital output).
     */
    private String ioType = "AI";

    /**
     * SIL rating (0 = no SIL, 1-3 = SIL level per IEC 61508).
     */
    private int silRating = 0;

    /**
     * Whether this instrument is safety-related (part of SIS).
     */
    private boolean safetyRelated = false;

    /**
     * Estimated unit cost in USD.
     */
    private double estimatedCostUSD = 0.0;

    /**
     * The runtime measurement device class this spec maps to.
     */
    private String deviceClassName;

    /**
     * Constructor for InstrumentSpecification.
     *
     * @param isaSymbol ISA-5.1 functional identification (e.g. "PT", "TT")
     * @param service service description
     * @param rangeMin measurement range minimum
     * @param rangeMax measurement range maximum
     * @param rangeUnit engineering unit for range
     * @param ioType I/O type ("AI", "AO", "DI", "DO")
     */
    public InstrumentSpecification(String isaSymbol, String service, double rangeMin, double rangeMax, String rangeUnit, String ioType) {
        this.isaSymbol = isaSymbol;
        this.service = service;
        this.rangeMin = rangeMin;
        this.rangeMax = rangeMax;
        this.rangeUnit = rangeUnit;
        this.ioType = ioType;
        this.instrumentType = mapIsaSymbolToType(isaSymbol);
        this.estimatedCostUSD = estimateDefaultCost(isaSymbol);
    }

    /**
     * Constructor for discrete/switch instruments (no range).
     *
     * @param isaSymbol ISA-5.1 functional identification (e.g. "PSH", "LSLL")
     * @param service service description
     * @param ioType I/O type ("DI" or "DO")
     * @param silRating SIL level (0-3)
     */
    public InstrumentSpecification(String isaSymbol, String service, String ioType, int silRating) {
        this.isaSymbol = isaSymbol;
        this.service = service;
        this.ioType = ioType;
        this.silRating = silRating;
        this.safetyRelated = silRating > 0;
        this.instrumentType = mapIsaSymbolToType(isaSymbol);
        this.estimatedCostUSD = estimateDefaultCost(isaSymbol);
        if (silRating > 0) {
            this.outputSignal = "Discrete 24VDC";
        }
    }

    /**
     * Map ISA-5.1 symbol to instrument type name.
     *
     * @param symbol ISA symbol
     * @return instrument type name
     */
    private String mapIsaSymbolToType(String symbol) {
        if (symbol == null) {
            return "Unknown";
        }
        String upper = symbol.toUpperCase().trim();
        if (upper.startsWith("PT") || upper.startsWith("PI")) {
            return "PressureTransmitter";
        } else if (upper.startsWith("PS")) {
            return "PressureSwitch";
        } else if (upper.startsWith("TT") || upper.startsWith("TI") || upper.startsWith("TE")) {
            return "TemperatureTransmitter";
        } else if (upper.startsWith("TS")) {
            return "TemperatureSwitch";
        } else if (upper.startsWith("LT") || upper.startsWith("LI")) {
            return "LevelTransmitter";
        } else if (upper.startsWith("LS")) {
            return "LevelSwitch";
        } else if (upper.startsWith("FT") || upper.startsWith("FI") || upper.startsWith("FE")) {
            return "FlowTransmitter";
        } else if (upper.startsWith("AT") || upper.startsWith("AI") || upper.startsWith("AE")) {
            return "Analyser";
        } else if (upper.startsWith("VT") || upper.startsWith("VI")) {
            return "VibrationTransmitter";
        } else if (upper.startsWith("ST") || upper.startsWith("SI")) {
            return "SpeedTransmitter";
        } else if (upper.startsWith("ZS") || upper.startsWith("ZT")) {
            return "PositionTransmitter";
        } else if (upper.startsWith("XV") || upper.startsWith("XS")) {
            return "SolenoidValve";
        } else {
            return "Instrument";
        }
    }

    /**
     * Estimate default cost in USD based on instrument type.
     *
     * @param symbol ISA symbol
     * @return estimated cost in USD
     */
    private double estimateDefaultCost(String symbol) {
        if (symbol == null) {
            return 2000.0;
        }
        String upper = symbol.toUpperCase().trim();
        if (upper.startsWith("PT") || upper.startsWith("PS")) {
            return 3500.0;
        } else if (upper.startsWith("TT") || upper.startsWith("TE") || upper.startsWith("TS")) {
            return 2500.0;
        } else if (upper.startsWith("LT") || upper.startsWith("LS")) {
            return 5000.0;
        } else if (upper.startsWith("FT") || upper.startsWith("FE")) {
            return 8000.0;
        } else if (upper.startsWith("AT") || upper.startsWith("AE")) {
            return 15000.0;
        } else if (upper.startsWith("VT")) {
            return 4000.0;
        } else if (upper.startsWith("XV")) {
            return 6000.0;
        } else if (upper.startsWith("ZS") || upper.startsWith("ZT")) {
            return 3000.0;
        } else {
            return 2000.0;
        }
    }

    public boolean isAnalog() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isDigital() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // === Getters and Setters ===
    public String getIsaSymbol() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setIsaSymbol(String isaSymbol) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getTagNumber() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTagNumber(String tagNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getService() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setService(String service) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getInstrumentType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setInstrumentType(String instrumentType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRangeMin() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRangeMin(double rangeMin) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRangeMax() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRangeMax(double rangeMax) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getRangeUnit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRangeUnit(String rangeUnit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getOutputSignal() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setOutputSignal(String outputSignal) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getConnectionSize() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setConnectionSize(String connectionSize) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getMaterial() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaterial(String material) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getHazardousAreaZone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHazardousAreaZone(String hazardousAreaZone) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getExProtection() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExProtection(String exProtection) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getIoType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setIoType(String ioType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getSilRating() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSilRating(int silRating) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isSafetyRelated() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSafetyRelated(boolean safetyRelated) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEstimatedCostUSD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEstimatedCostUSD(double estimatedCostUSD) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getDeviceClassName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDeviceClassName(String deviceClassName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
