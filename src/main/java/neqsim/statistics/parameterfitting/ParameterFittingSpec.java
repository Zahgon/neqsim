package neqsim.statistics.parameterfitting;

import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

/**
 * Serializable specification for a complete experimental parameter fitting study.
 *
 * @author Even Solbraa
 * @version 1.0
 */
public class ParameterFittingSpec implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    private String name = "parameter fitting study";

    private ExperimentType experimentType = ExperimentType.GENERIC;

    private ArrayList<FittingParameter> parameters = new ArrayList<FittingParameter>();

    private ObjectiveFunctionType objectiveFunctionType = ObjectiveFunctionType.WEIGHTED_LEAST_SQUARES;

    private double robustTuningConstant = 1.345;

    private int maxRobustIterations = 5;

    private int maxNumberOfIterations = 50;

    private int multiStartCount = 1;

    private long randomSeed = 12345L;

    private double trainingFraction = Double.NaN;

    /**
     * Creates an empty specification.
     */
    public ParameterFittingSpec() {
    }

    /**
     * Creates a named specification.
     *
     * @param name specification name
     */
    public ParameterFittingSpec(String name) {
        this.name = defaultString(name, "parameter fitting study");
    }

    public ParameterFittingSpec addParameter(FittingParameter parameter) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void validate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @JsonIgnore
    public double[] getInitialGuess() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @JsonIgnore
    public double[] getInternalInitialGuess() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @JsonIgnore
    public String[] getParameterNames() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @JsonIgnore
    public double[][] getBounds() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @JsonIgnore
    public double[][] getInternalBounds() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] toExternalValues(double[] internalValues) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @JsonIgnore
    public boolean hasTransformedParameters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toJson() throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String toYaml() throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void saveJson(File file) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void saveYaml(File file) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ParameterFittingSpec fromJson(String json) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ParameterFittingSpec fromJson(File file) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ParameterFittingSpec fromYaml(String yaml) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static ParameterFittingSpec fromYaml(File file) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setName(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ExperimentType getExperimentType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setExperimentType(ExperimentType experimentType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public List<FittingParameter> getParameters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setParameters(List<FittingParameter> parameters) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ObjectiveFunctionType getObjectiveFunctionType() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setObjectiveFunctionType(ObjectiveFunctionType objectiveFunctionType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getRobustTuningConstant() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRobustTuningConstant(double robustTuningConstant) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getMaxRobustIterations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxRobustIterations(int maxRobustIterations) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getMaxNumberOfIterations() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMaxNumberOfIterations(int maxNumberOfIterations) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getMultiStartCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMultiStartCount(int multiStartCount) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public long getRandomSeed() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRandomSeed(long randomSeed) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getTrainingFraction() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setTrainingFraction(double trainingFraction) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Creates a JSON object mapper.
     *
     * @return JSON object mapper
     */
    private static ObjectMapper createJsonMapper() {
        return new ObjectMapper();
    }

    /**
     * Creates a YAML object mapper.
     *
     * @return YAML object mapper
     */
    private static ObjectMapper createYamlMapper() {
        return new ObjectMapper(new YAMLFactory());
    }

    /**
     * Returns a default string when the value is null.
     *
     * @param value user-supplied value
     * @param defaultValue fallback value
     * @return value or defaultValue
     */
    private static String defaultString(String value, String defaultValue) {
        return value == null ? defaultValue : value;
    }
}
