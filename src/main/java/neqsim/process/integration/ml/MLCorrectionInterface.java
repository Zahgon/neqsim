package neqsim.process.integration.ml;

/**
 * Interface for integrating machine learning corrections with physics-based models.
 *
 * <p>
 * This interface enables hybrid AI approaches where ML models augment first-principles physics predictions. It is
 * designed for integration with AI-based production optimization platforms.
 * </p>
 *
 * <p>
 * Typical use cases:
 * </p>
 * <ul>
 * <li>Bias correction of thermodynamic model predictions</li>
 * <li>Data-driven enhancement of equipment models</li>
 * <li>Real-time model adaptation based on production data</li>
 * </ul>
 *
 * @author ESOL
 * @version 1.0
 */
public interface MLCorrectionInterface {

    /**
     * Applies ML correction to a physics-based prediction.
     *
     * @param physicsPrediction the prediction from the physics model
     * @param features input features for the ML model
     * @return corrected prediction
     */
    double correct(double physicsPrediction, double[] features);

    default double[] correctBatch(double[] physicsPredictions, double[][] featureMatrix) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Gets the expected feature names for this ML model.
     *
     * @return array of feature names in expected order
     */
    String[] getFeatureNames();

    /**
     * Gets the number of features expected by this model.
     *
     * @return number of features
     */
    int getFeatureCount();

    /**
     * Checks if the model is ready for inference.
     *
     * @return true if the model can make predictions
     */
    boolean isReady();

    /**
     * Updates the ML model with new weights/parameters.
     *
     * <p>
     * This method is called when an external AI platform pushes updated model parameters after retraining.
     * </p>
     *
     * @param modelPayload serialized model parameters
     */
    void onModelUpdate(byte[] modelPayload);

    /**
     * Gets the model version or identifier.
     *
     * @return model version string
     */
    String getModelVersion();

    default double getConfidence(double[] features) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    default double getUncertainty(double physicsPrediction, double[] features) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
