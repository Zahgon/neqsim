/*
 * SampleSet.java
 *
 * Created on 28. januar 2001, 13:17
 */
package neqsim.statistics.parameterfitting;

import java.util.ArrayList;
import java.util.Arrays;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * SampleSet class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class SampleSet implements Cloneable {

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(SampleSet.class);

    private ArrayList<SampleValue> samples = new ArrayList<SampleValue>(1);

    /**
     * Constructor for SampleSet.
     */
    public SampleSet() {
    }

    /**
     * Constructor for SampleSet.
     *
     * @param samplesIn an array of {@link neqsim.statistics.parameterfitting.SampleValue} objects
     */
    public SampleSet(SampleValue[] samplesIn) {
        samples.addAll(Arrays.asList(samplesIn));
    }

    /**
     * Constructor for SampleSet.
     *
     * @param samplesIn a {@link java.util.ArrayList} object
     */
    public SampleSet(ArrayList<SampleValue> samplesIn) {
        for (int i = 0; i < samplesIn.size(); i++) {
            samples.add(samplesIn.get(i));
        }
    }

    @Override
    public SampleSet clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void add(SampleValue sampleIn) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void addSampleSet(SampleSet sampleSet) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SampleValue getSample(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // public SampleValue[] getSamples() {
    // SampleValue[] samplesOut = new SampleValue[samples.size()];
    // for(int i=0;i<samples.size();i++){
    // samplesOut[i] = (SampleValue) this.samples.get(i);
    // }
    // return samplesOut;
    // }
    public int getLength() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public SampleSet createNewNormalDistributedSet() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
