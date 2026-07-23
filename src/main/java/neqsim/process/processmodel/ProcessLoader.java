package neqsim.process.processmodel;

import java.io.File;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import neqsim.process.equipment.ProcessEquipmentInterface;
import neqsim.thermo.system.SystemInterface;
import neqsim.thermo.system.SystemSrkEos;

/**
 * The ProcessLoader class is responsible for loading process configurations from a YAML file and initializing the
 * process system with the specified units and their properties.
 *
 * @author esol
 */
public class ProcessLoader {

    public static void loadProcessFromYaml(File yamlFile, String yamlString, ProcessSystem process) throws Exception {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void loadProcessFromYaml(File yamlFile, ProcessSystem process) throws Exception {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void loadProcessFromYaml(String yamlString, ProcessSystem process) throws Exception {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private static void setProperty(ProcessEquipmentInterface unit, String property, Object value) {
        try {
            String setterName = "set" + Character.toUpperCase(property.charAt(0)) + property.substring(1);
            if (value instanceof List) {
                List<?> list = (List<?>) value;
                java.lang.reflect.Method method = unit.getClass().getMethod(setterName, double.class, String.class);
                method.invoke(unit, ((Number) list.get(0)).doubleValue(), list.get(1));
            } else if (value instanceof Map) {
                if (property.equalsIgnoreCase("fluid")) {
                    // Assume user gives Map<String, Double> for fluid components
                    SystemInterface fluid = new SystemSrkEos();
                    Map<String, Double> components = (Map<String, Double>) value;
                    for (Map.Entry<String, Double> comp : components.entrySet()) {
                        fluid.addComponent(comp.getKey(), comp.getValue());
                    }
                    java.lang.reflect.Method method = unit.getClass().getMethod("setFluid", SystemInterface.class);
                    method.invoke(unit, fluid);
                }
            }
        } catch (Exception e) {
            org.apache.logging.log4j.LogManager.getLogger(ProcessLoader.class).error("Error setting property: " + e.getMessage(), e);
        }
    }
}
