/*
 * StatisticsBaseClass.java
 *
 * Created on 22. januar 2001, 23:00
 */
package neqsim.statistics.parameterfitting;

import java.awt.Container;
import java.awt.FlowLayout;
import java.text.DecimalFormat;
import java.text.FieldPosition;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import Jama.Matrix;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * Abstract StatisticsBaseClass class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public abstract class StatisticsBaseClass implements Cloneable, StatisticsInterface {

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(StatisticsBaseClass.class);

    protected SampleSet sampleSet = new SampleSet();

    protected double chiSquare = 0;

    protected double[][] dyda;

    protected double[] beta;

    protected double[][] alpha;

    protected double[] parameterStandardDeviation;

    protected double[] parameterUncertainty;

    protected double multiFactor = 10.0;

    private int numberOfTuningParameters = 1;

    protected Matrix coVarianceMatrix;

    protected Matrix parameterCorrelationMatrix;

    protected double[][] xVal;

    protected double[] expVal;

    protected double[] absDev;

    protected double[] reldeviation;

    protected double[] calcVal;

    protected String[][] valTable;

    protected double absStdDev = 0.0;

    protected double biasdev = 0.0;

    protected double incompleteGammaComplemented = 0.0;

    /**
     * Constructor for StatisticsBaseClass.
     */
    public StatisticsBaseClass() {
    }

    @Override
    public StatisticsBaseClass clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSampleSet(SampleSet sampleSet) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addSampleSet(SampleSet sampleSet) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public StatisticsBaseClass createNewRandomClass() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcValue(SampleValue sample) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void checkBounds(Matrix newParameters) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcTrueValue(SampleValue sample) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcTrueValue(double val, SampleValue sample) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFittingParameters(double[] parameterVals) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFittingParameter(int parameterNumber, double parameterVal) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SampleValue getSample(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SampleSet getSampleSet() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcChiSquare() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] calcAlphaMatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] calcBetaMatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] calcDerivatives() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // public void calcParameterStandardDeviation(){
    // parameterStandardDeviation = new
    // double[sampleSet.getSample(0).getFunction().getNumberOfFittingParams()];
    // for(int
    // j=0;j<sampleSet.getSample(0).getFunction().getNumberOfFittingParams();j++){
    // parameterStandardDeviation[j] = 0.0;
    // for(int i=0;i<sampleSet.getLength();i++){
    // parameterStandardDeviation[j] += Math.pow(1.0/dyda[i][j],2.0)*Math.pow(
    // sampleSet.getSample(i).getStandardDeviation(),2.0);
    // }
    // parameterStandardDeviation[j] = Math.sqrt(parameterStandardDeviation[j]);
    // }
    // }
    public void calcParameterStandardDeviation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcParameterUncertainty() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcCoVarianceMatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcCorrelationMatrix() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public abstract void init();

    /**
     * {@inheritDoc}
     */
    @Override
    public abstract void solve();

    public void runMonteCarloSimulation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void runMonteCarloSimulation(int numRuns) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcAbsDev() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public void displayValues() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayResult() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public void displayResultWithDeviation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public void displayMatrix(Matrix coVarianceMatrix, String name, int d) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void calcDeviation() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void writeToTextFile(String name) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public void displaySimple() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    @ExcludeFromJacocoGeneratedReport
    public void displayCurveFit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getNumberOfTuningParameters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setNumberOfTuningParameters(int numberOfTuningParameters) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
