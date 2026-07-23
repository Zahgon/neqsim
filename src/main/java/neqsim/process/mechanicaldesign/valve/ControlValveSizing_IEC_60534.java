package neqsim.process.mechanicaldesign.valve;

import java.util.HashMap;
import java.util.Map;
import neqsim.process.equipment.stream.StreamInterface;
import neqsim.process.equipment.valve.ThrottlingValve;
import neqsim.process.equipment.valve.ValveInterface;
import neqsim.thermo.phase.PhaseType;
import neqsim.thermo.system.SystemInterface;

/**
 * ControlValveSizing_IEC_60534 class.
 *
 * @author esol
 */
public class ControlValveSizing_IEC_60534 extends ControlValveSizing {

    private static final long serialVersionUID = 1L;

    // === IEC 60534 Constants (Units: Q[m^3/h], P[kPa], rho[kg/m^3]) ===
    /**
     * Constant for liquids (flow in m^3/h, pressure in kPa).
     */
    static final double N1 = 0.1;

    /**
     * Constant for gases (flow in m^3/h, pressure in kPa, T in K @ 0°C ref).
     */
    static final double N9 = 24.6;

    /**
     * Reference density of water [kg/m^3] used in the standard.
     */
    static final double rho0 = 999.103;

    /**
     * Universal gas constant [J/(mol*K)].
     */
    static final double R = 8.314462;

    /**
     * Conversion factor from Kv to Cv.
     */
    static final double KV_TO_CV_FACTOR = 1.156;

    /**
     * Standard temperature for IEC 60534 gas volumetric flow [K].
     */
    static final double T_STD = 273.15;

    /**
     * Standard pressure for IEC 60534 gas volumetric flow [kPa].
     */
    static final double P_STD_KPA = 101.325;

    // === Valve Parameters ===
    double FL = 0.9;

    double Fd = 1.0;

    // Upstream pipe diameter [m]
    double D1 = 0.0;

    // Downstream pipe diameter [m]
    double D2 = 0.0;

    // Valve diameter [m]
    double d = 0.0;

    double FD = 1.0;

    boolean allowLaminar = true;

    boolean fullOutput = true;

    @Override
    public boolean isAllowChoked() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAllowChoked(boolean allowChoked) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isAllowLaminar() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setAllowLaminar(boolean allowLaminar) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isFullOutput() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFullOutput(boolean fullOutput) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public enum FluidType {

        LIQUID, GAS
    }

    /**
     * Constructor for ControlValveSizing_IEC_60534.
     */
    public ControlValveSizing_IEC_60534() {
    }

    /**
     * Constructor for ControlValveSizing_IEC_60534.
     *
     * @param valveMechanicalDesign a {@link neqsim.process.mechanicaldesign.valve.ValveMechanicalDesign} object
     */
    public ControlValveSizing_IEC_60534(ValveMechanicalDesign valveMechanicalDesign) {
        super(valveMechanicalDesign);
    }

    public double getFL() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFL(double FL) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getFd() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setFd(double Fd) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getD1() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setD1(double D1) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getD2() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setD2(double D2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getD() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setD(double d) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // === Main API ===
    @Override
    public Map<String, Object> calcValveSize(double percentOpening) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ValveInterface getValve() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> sizeControlValve(FluidType type, double rhoOrT, double MW, double mu, double gammaOrPsat, double ZOrPc, double P1, double P2, double Q, Double D1, Double D2, Double d, double FL, double Fd, double xTOrNone, boolean allowChoked, boolean allowLaminar, boolean fullOutput, double percentOpening) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> sizeControlValveLiquid(double rho, double Psat, double Pc, double P1, double P2, double Q, double percentOpening) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double calculateFlowRateFromValveOpening(double adjustedKv, StreamInterface inletStream, StreamInterface outletStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateFlowRateFromValveOpeningGas(double adjustedKv, StreamInterface inletStream, StreamInterface outletStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateFlowRateFromValveOpeningLiquid(double adjustedKv, double rho, double Psat, double Pc, double P1, double P2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateFlowRateFromValveOpeningLiquid(double adjustedKv, StreamInterface inletStream, StreamInterface outletStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateValveOpeningFromFlowRateLiquid(double Q, double Kv, double rho, double Psat, double Pc, double P1, double P2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateValveOpeningFromFlowRateLiquid(double Q, double Kv, StreamInterface inletStream, StreamInterface outletStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double findOutletPressureForFixedKvLiquid(double rho, double Psat, double Pc, double mu, double P1, double Q, double actualKv, double FL, double Fd, boolean allowChoked, boolean allowLaminar) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // add a general method to find outlet pressure for fixed Kv that work for both gas and liquid
    public double findOutletPressureForFixedKvLiquid(double actualKv, StreamInterface inletStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Map<String, Object> sizeControlValveGas(double T, double MW, double gamma, double Z, double P1, double P2, double Q, double percentOpening) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateFlowRateFromKvAndValveOpeningGas(double adjustedKv, double T, double MW, double mu, double gamma, double Z, double P1, double P2, double FL, double xT, boolean allowChoked) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateFlowRateFromKvAndValveOpeningGas(double adjustedKv, StreamInterface inletStream, StreamInterface outletStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateValveOpeningFromFlowRateGas(double Q, double Kv, double T, double MW, double mu, double gamma, double Z, double P1, double P2, double FL, double xT, boolean allowChoked) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calculateValveOpeningFromFlowRateGas(double Q, double Kv, double valveOpening, StreamInterface inletStream, StreamInterface outletStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double findOutletPressureForFixedKvGas(double T, double MW, double gamma, double Z, double P1, double Q, double actualKv) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double findOutletPressureForFixedKvGas(double actualKv, StreamInterface inletStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    boolean isChokedTurbulentL(double dP, double P1, double Psat, double FF, double FL) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    boolean isChokedTurbulentG(double x, double Fgamma, double xT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    double ffCriticalPressureRatioL(double Psat, double Pc) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    double Kv_to_Cv(double Kv) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    double Cv_to_Kv(double Cv) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double findOutletPressureForFixedKv(double actualKv, StreamInterface inletStream) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
