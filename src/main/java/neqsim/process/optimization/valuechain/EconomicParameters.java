package neqsim.process.optimization.valuechain;

import java.io.Serializable;

/**
 * Economic and carbon parameters shared by the value-chain optimization classes.
 *
 * <p>
 * Collects the prices, costs and financial assumptions needed to turn a converged NeqSim flowsheet into an economic
 * objective: gas and oil sales prices, the cost of the energy consumed by rotating equipment, a carbon price/tax
 * applied to the associated CO<sub>2</sub>, the carbon intensity of that energy, and the annual discount rate used for
 * net-present-value calculations. All monetary values are expressed in the configured {@link #getCurrency() currency}
 * (default {@code "NOK"}).
 * </p>
 *
 * <p>
 * The class is a plain, serializable parameter holder with a fluent API so it can be built inline:
 * </p>
 *
 * <pre>
 * EconomicParameters econ = new EconomicParameters().setGasPrice(3.0).setPowerCost(0.6).setCo2Tax(1200.0)
 *     .setCo2IntensityTonnePerMWh(0.20).setDiscountRate(0.08);
 * </pre>
 *
 * @author NeqSim Development Team
 * @version 1.0
 */
public class EconomicParameters implements Serializable {

    /**
     * Serialization version identifier.
     */
    private static final long serialVersionUID = 1000L;

    /**
     * Sales price of gas in currency per standard cubic metre.
     */
    private double gasPriceNokPerSm3 = 3.0;

    /**
     * Sales price of oil/condensate in currency per standard cubic metre.
     */
    private double oilPriceNokPerSm3 = 4500.0;

    /**
     * Cost of consumed electrical/shaft energy in currency per kWh.
     */
    private double powerCostNokPerKWh = 0.6;

    /**
     * Carbon price/tax in currency per tonne of CO<sub>2</sub>.
     */
    private double co2TaxNokPerTonne = 1200.0;

    /**
     * Carbon intensity of the consumed energy in tonnes CO<sub>2</sub> per MWh.
     */
    private double co2IntensityTonnePerMwh = 0.20;

    /**
     * Annual discount rate used for net-present-value calculations (0.08 = 8%).
     */
    private double discountRate = 0.08;

    /**
     * Currency label used for reporting.
     */
    private String currency = "NOK";

    /**
     * Creates a set of economic parameters with default North-Sea-style values.
     */
    public EconomicParameters() {
    }

    public EconomicParameters setGasPrice(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public EconomicParameters setOilPrice(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public EconomicParameters setPowerCost(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public EconomicParameters setCo2Tax(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public EconomicParameters setCo2IntensityTonnePerMWh(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public EconomicParameters setDiscountRate(double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public EconomicParameters setCurrency(String value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGasPrice() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getOilPrice() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPowerCost() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCo2Tax() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getCo2IntensityTonnePerMWh() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDiscountRate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getCurrency() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double discountFactor(double year) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
