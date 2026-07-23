package neqsim.process.processmodel.dexpi;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import neqsim.process.controllerdevice.ControllerDeviceBaseClass;
import neqsim.process.controllerdevice.ControllerDeviceInterface;
import neqsim.process.equipment.EquipmentEnum;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.process.equipment.stream.Stream;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.measurementdevice.MeasurementDeviceInterface;
import neqsim.process.processmodel.ProcessSystem;
import neqsim.process.processmodel.dexpi.DexpiTopologyResolver.ResolvedTopology;
import neqsim.process.processmodel.dexpi.DexpiTopologyResolver.TopologyEdge;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkEos;

/**
 * High-level builder that converts a DEXPI P&amp;ID XML file into a runnable NeqSim {@link ProcessSystem}.
 *
 * <p>
 * Usage:
 * </p>
 *
 * <pre>
 * SystemInterface fluid = new SystemSrkEos(298.15, 50.0);
 * fluid.addComponent("methane", 0.9);
 * fluid.addComponent("ethane", 0.1);
 * fluid.setMixingRule("classic");
 *
 * ProcessSystem process = new DexpiSimulationBuilder(new File("plant.xml")).setFluidTemplate(fluid)
 *     .setFeedPressure(50.0, "bara").setFeedTemperature(30.0, "C").setFeedFlowRate(1.0, "MSm3/day").build();
 *
 * process.run();
 * </pre>
 *
 * <p>
 * The builder performs these steps:
 * </p>
 * <ol>
 * <li>Parse the DEXPI XML document securely (XXE protection)</li>
 * <li>Resolve topology (nozzle/connection graph)</li>
 * <li>Identify equipment and piping components with their sizing attributes</li>
 * <li>Create a feed stream from the fluid template</li>
 * <li>Walk the topology in upstream-to-downstream order, instantiating real NeqSim equipment via
 * {@link DexpiEquipmentFactory}</li>
 * <li>Wire outlet streams of upstream equipment to inlet of downstream equipment</li>
 * <li>Optionally auto-instrument the process with transmitters and PID controllers</li>
 * </ol>
 *
 * @author NeqSim
 * @version 1.0
 */
public class DexpiSimulationBuilder {

    private static final Logger logger = LogManager.getLogger(DexpiSimulationBuilder.class);

    private final File dexpiFile;

    private SystemInterface fluidTemplate;

    private double feedPressure = 50.0;

    private String feedPressureUnit = "bara";

    private double feedTemperature = 30.0;

    private String feedTemperatureUnit = "C";

    private double feedFlowRate = 1.0;

    private String feedFlowRateUnit = "MSm3/day";

    private boolean autoInstrument = false;

    private boolean namespaceAware = false;

    /**
     * Creates a new simulation builder for the given DEXPI XML file.
     *
     * @param dexpiFile the DEXPI XML file to process
     */
    public DexpiSimulationBuilder(File dexpiFile) {
        this.dexpiFile = Objects.requireNonNull(dexpiFile, "dexpiFile");
    }

    public DexpiSimulationBuilder setFluidTemplate(SystemInterface fluidTemplate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DexpiSimulationBuilder setFeedPressure(double pressure, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DexpiSimulationBuilder setFeedTemperature(double temperature, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DexpiSimulationBuilder setFeedFlowRate(double flowRate, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DexpiSimulationBuilder setAutoInstrument(boolean autoInstrument) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public DexpiSimulationBuilder setNamespaceAware(boolean namespaceAware) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ProcessSystem build() throws IOException, DexpiXmlReaderException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Builds a map of equipment ID to DexpiProcessUnit with sizing attributes populated.
     *
     * @param document the parsed XML document
     * @param topology the resolved topology
     * @return map of equipment ID to DexpiProcessUnit
     */
    private Map<String, DexpiProcessUnit> buildUnitMap(Document document, ResolvedTopology topology) {
        Map<String, DexpiProcessUnit> unitMap = new HashMap<>();
        Map<String, EquipmentEnum> equipmentMapping = DexpiMappingLoader.loadEquipmentMapping();
        Map<String, EquipmentEnum> pipingMapping = DexpiMappingLoader.loadPipingComponentMapping();
        for (Map.Entry<String, Element> entry : topology.getEquipmentElements().entrySet()) {
            String equipId = entry.getKey();
            Element element = entry.getValue();
            String componentClass = element.getAttribute("ComponentClass");
            EquipmentEnum equipEnum = equipmentMapping.get(componentClass);
            if (equipEnum == null) {
                equipEnum = pipingMapping.get(componentClass);
            }
            if (equipEnum == null) {
                logger.debug("No mapping for ComponentClass '{}', skipping '{}'", componentClass, equipId);
                continue;
            }
            String tagName = getGenericAttribute(element, DexpiMetadata.TAG_NAME);
            String name = tagName != null ? tagName : equipId;
            String lineNumber = getGenericAttribute(element, DexpiMetadata.LINE_NUMBER);
            String fluidCode = getGenericAttribute(element, DexpiMetadata.FLUID_CODE);
            DexpiProcessUnit unit = new DexpiProcessUnit(name, componentClass, equipEnum, lineNumber, fluidCode);
            unit.setDexpiId(equipId);
            // Extract sizing attributes
            for (String attr : DexpiMetadata.sizingAttributes()) {
                String value = getGenericAttribute(element, attr);
                if (value != null) {
                    unit.setSizingAttribute(attr, value);
                }
            }
            unitMap.put(equipId, unit);
        }
        logger.debug("Built {} DexpiProcessUnit entries", unitMap.size());
        return unitMap;
    }

    /**
     * Gets the outlet stream from a process equipment instance.
     *
     * @param equipment the equipment
     * @return the outlet stream, or null if not available
     */
    private StreamInterface getOutletStream(ProcessEquipmentInterface equipment) {
        return DexpiStreamUtils.getGasOutletStream(equipment);
    }

    /**
     * Applies auto-instrumentation using the DynamicProcessHelper, then logs associations between DEXPI instrument tags
     * and auto-generated transmitters/controllers.
     *
     * @param processSystem the process system to instrument
     * @param dexpiInstruments the DEXPI instrument info list (may be empty)
     */
    private void applyAutoInstrumentation(ProcessSystem processSystem, List<DexpiInstrumentInfo> dexpiInstruments) {
        try {
            neqsim.process.util.DynamicProcessHelper helper = new neqsim.process.util.DynamicProcessHelper(processSystem);
            helper.instrumentAndControl();
            logger.info("Auto-instrumentation applied");
            // Wire DEXPI instrument tags: rename auto-generated tags to match DEXPI names
            if (!dexpiInstruments.isEmpty()) {
                Map<String, MeasurementDeviceInterface> transmitters = helper.getTransmitters();
                Map<String, ControllerDeviceInterface> controllers = helper.getControllers();
                for (DexpiInstrumentInfo info : dexpiInstruments) {
                    String category = info.getCategory();
                    if (category == null) {
                        continue;
                    }
                    // Match DEXPI instrument to auto-generated tag by category (P->PT, L->LT,
                    // T->TT, F->FT)
                    String autoPrefix = category + "T-";
                    for (Map.Entry<String, MeasurementDeviceInterface> entry : transmitters.entrySet()) {
                        if (entry.getKey().startsWith(autoPrefix) && info.getTagName() != null) {
                            entry.getValue().setName(info.getTagName());
                            logger.info("Renamed transmitter '{}' to DEXPI tag '{}'", entry.getKey(), info.getTagName());
                            break;
                        }
                    }
                    if (info.hasControlFunction()) {
                        String autoControlPrefix = category + "C-";
                        for (Map.Entry<String, ControllerDeviceInterface> entry : controllers.entrySet()) {
                            if (entry.getKey().startsWith(autoControlPrefix) && info.getTagName() != null) {
                                String controlTag = info.getTagName().replaceFirst("^(" + category + ")T", "$1C");
                                if (entry.getValue() instanceof ControllerDeviceBaseClass) {
                                    ((ControllerDeviceBaseClass) entry.getValue()).setName(controlTag);
                                }
                                logger.info("Renamed controller '{}' to DEXPI tag '{}'", entry.getKey(), controlTag);
                                break;
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.warn("Auto-instrumentation failed: {}", e.getMessage());
        }
    }

    /**
     * Parses DEXPI instrument info from the XML document.
     *
     * @param document the parsed XML document
     * @return list of DEXPI instrument info records (may be empty)
     */
    private List<DexpiInstrumentInfo> parseDexpiInstruments(Document document) {
        try {
            return DexpiXmlReader.parseInstrumentsFromDocument(document);
        } catch (Exception e) {
            logger.debug("No instruments parsed from DEXPI: {}", e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Returns the fluid template, creating a default if none was set.
     *
     * @return the fluid template
     */
    private SystemInterface getOrCreateFluidTemplate() {
        if (fluidTemplate != null) {
            return fluidTemplate;
        }
        SystemSrkEos system = new SystemSrkEos(298.15, feedPressure);
        system.addComponent("methane", 0.9);
        system.addComponent("ethane", 0.1);
        system.setMixingRule(2);
        system.init(0);
        return system;
    }

    /**
     * Parses a DEXPI XML document with security hardening.
     *
     * @param inputStream the input stream
     * @param nsAware whether to enable namespace-aware parsing
     * @return the parsed Document
     * @throws DexpiXmlReaderException if parsing fails
     */
    private static Document parseDocument(InputStream inputStream, boolean nsAware) throws DexpiXmlReaderException {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            factory.setNamespaceAware(nsAware);
            factory.setExpandEntityReferences(false);
            factory.setXIncludeAware(false);
            DocumentBuilder builder = factory.newDocumentBuilder();
            builder.setErrorHandler(new org.xml.sax.ErrorHandler() {

                @Override
                public void warning(SAXParseException exception) throws SAXException {
                    throw new UnsupportedOperationException("STUB: not implemented");
                }

                @Override
                public void error(SAXParseException exception) throws SAXException {
                    throw new UnsupportedOperationException("STUB: not implemented");
                }

                @Override
                public void fatalError(SAXParseException exception) throws SAXException {
                    throw new UnsupportedOperationException("STUB: not implemented");
                }
            });
            Document document = builder.parse(inputStream);
            document.getDocumentElement().normalize();
            return document;
        } catch (ParserConfigurationException | SAXException | IOException | IllegalArgumentException e) {
            throw new DexpiXmlReaderException("Unable to parse DEXPI XML", e);
        }
    }

    /**
     * Reads a GenericAttribute value from the given element.
     *
     * @param element the XML element
     * @param attributeName the attribute name to search for
     * @return the attribute value, or null if not found
     */
    private static String getGenericAttribute(Element element, String attributeName) {
        NodeList genericNodes = element.getChildNodes();
        for (int i = 0; i < genericNodes.getLength(); i++) {
            Node child = genericNodes.item(i);
            if (child.getNodeType() != Node.ELEMENT_NODE) {
                continue;
            }
            Element childEl = (Element) child;
            if ("GenericAttributes".equals(childEl.getTagName())) {
                NodeList attributes = childEl.getElementsByTagName("GenericAttribute");
                for (int j = 0; j < attributes.getLength(); j++) {
                    Node attrNode = attributes.item(j);
                    if (attrNode.getNodeType() != Node.ELEMENT_NODE) {
                        continue;
                    }
                    Element attr = (Element) attrNode;
                    if (attributeName.equals(attr.getAttribute("Name"))) {
                        String value = attr.getAttribute("Value");
                        if (value == null || value.isEmpty()) {
                            value = attr.getAttribute("ValueURI");
                        }
                        if (value != null && !value.isEmpty()) {
                            return value;
                        }
                    }
                }
            }
        }
        return null;
    }
}
