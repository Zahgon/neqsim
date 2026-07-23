package neqsim.pvtsimulation.util;

/**
 * Black oil correlations for estimating PVT properties.
 *
 * <p>
 * This class provides industry-standard empirical correlations for:
 * <ul>
 * <li>Bubble point pressure (Pb)</li>
 * <li>Solution gas-oil ratio (Rs)</li>
 * <li>Oil formation volume factor (Bo)</li>
 * <li>Dead oil viscosity</li>
 * <li>Live oil viscosity (saturated and undersaturated)</li>
 * <li>Gas formation volume factor (Bg)</li>
 * <li>Gas viscosity</li>
 * <li>Oil compressibility</li>
 * </ul>
 *
 * <p>
 * Supported correlations include:
 * <ul>
 * <li>Standing (1947)</li>
 * <li>Vasquez-Beggs (1980)</li>
 * <li>Glaso (1980)</li>
 * <li>Petrosky-Farshad (1993)</li>
 * <li>Beggs-Robinson (1975) - viscosity</li>
 * <li>Lee-Gonzalez-Eakin (1966) - gas viscosity</li>
 * </ul>
 *
 * <p>
 * <b>Unit Support:</b> All core methods use field units (psia, °F, scf/STB, cP). For SI/NeqSim units, use the
 * overloaded methods that accept a {@link BlackOilUnits} parameter, or use the convenience "SI" suffix methods (e.g.,
 * {@code bubblePointStandingSI}).
 *
 * @author ESOL
 * @see BlackOilUnits
 */
public final class BlackOilCorrelations {

    /**
     * Default unit system for new calculations.
     */
    private static volatile BlackOilUnits defaultUnits = BlackOilUnits.FIELD;

    private BlackOilCorrelations() {
        // Utility class
    }

    public static BlackOilUnits getDefaultUnits() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static void setDefaultUnits(BlackOilUnits units) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== BUBBLE POINT PRESSURE ====================
    public static double bubblePointStanding(double Rs, double gammaG, double gammaO, double T, boolean useAPI) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double bubblePointVasquezBeggs(double Rs, double gammaG, double api, double T) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double bubblePointGlaso(double Rs, double gammaG, double api, double T) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== BUBBLE POINT - UNIT-AWARE METHODS ====================
    public static double bubblePointStanding(double Rs, double gammaG, double api, double T, BlackOilUnits inputUnits) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double bubblePointStandingSI(double Rs, double gammaG, double api, double T) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double bubblePointVasquezBeggs(double Rs, double gammaG, double api, double T, BlackOilUnits inputUnits) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double bubblePointVasquesBeggsS(double Rs, double gammaG, double api, double T) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double bubblePointGlaso(double Rs, double gammaG, double api, double T, BlackOilUnits inputUnits) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double bubblePointGlasoSI(double Rs, double gammaG, double api, double T) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== SOLUTION GAS-OIL RATIO ====================
    public static double solutionGORStanding(double p, double gammaG, double api, double T) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double solutionGORVasquezBeggs(double p, double gammaG, double api, double T) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== SOLUTION GOR - UNIT-AWARE METHODS ====================
    public static double solutionGORStanding(double p, double gammaG, double api, double T, BlackOilUnits inputUnits) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double solutionGORStandingSI(double p, double gammaG, double api, double T) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double solutionGORVasquezBeggs(double p, double gammaG, double api, double T, BlackOilUnits inputUnits) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double solutionGORVasquesBeggsS(double p, double gammaG, double api, double T) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== OIL FORMATION VOLUME FACTOR ====================
    public static double oilFVFStanding(double Rs, double gammaG, double gammaO, double T) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double oilFVFVasquezBeggs(double Rs, double gammaG, double api, double T) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double oilFVFUndersaturated(double Bob, double co, double p, double pb) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== OIL FVF - UNIT-AWARE METHODS ====================
    public static double oilFVFStanding(double Rs, double gammaG, double gammaO, double T, BlackOilUnits inputUnits) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double oilFVFStandingSI(double Rs, double gammaG, double gammaO, double T) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double oilFVFVasquezBeggs(double Rs, double gammaG, double api, double T, BlackOilUnits inputUnits) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double oilFVFVasquesBeggsS(double Rs, double gammaG, double api, double T) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double oilFVFUndersaturated(double Bob, double co, double p, double pb, BlackOilUnits inputUnits) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== OIL COMPRESSIBILITY ====================
    public static double oilCompressibilityVasquezBeggs(double Rs, double gammaG, double api, double T, double p) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double oilCompressibilityVasquezBeggs(double Rs, double gammaG, double api, double T, double p, BlackOilUnits inputUnits) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double oilCompressibilityVasquesBeggsS(double Rs, double gammaG, double api, double T, double p) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== DEAD OIL VISCOSITY ====================
    public static double deadOilViscosityBeggsRobinson(double api, double T) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double deadOilViscosityGlaso(double api, double T) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double deadOilViscosityKartoatmodjo(double api, double T) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== DEAD OIL VISCOSITY - UNIT-AWARE METHODS ====================
    public static double deadOilViscosityBeggsRobinson(double api, double T, BlackOilUnits inputUnits) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double deadOilViscosityBeggsRobinsonSI(double api, double T) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double deadOilViscosityGlaso(double api, double T, BlackOilUnits inputUnits) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double deadOilViscosityGlasoSI(double api, double T) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double deadOilViscosityKartoatmodjo(double api, double T, BlackOilUnits inputUnits) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double deadOilViscosityKartoatmodjoSI(double api, double T) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== LIVE OIL VISCOSITY (SATURATED) ====================
    public static double saturatedOilViscosityBeggsRobinson(double muOD, double Rs) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double saturatedOilViscosityKartoatmodjo(double muOD, double Rs) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== SATURATED OIL VISCOSITY - UNIT-AWARE METHODS ====================
    public static double saturatedOilViscosityBeggsRobinson(double muOD, double Rs, BlackOilUnits inputUnits) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double saturatedOilViscosityBeggsRobinsonSI(double muOD, double Rs) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double saturatedOilViscosityKartoatmodjo(double muOD, double Rs, BlackOilUnits inputUnits) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double saturatedOilViscosityKartoatmodjoSI(double muOD, double Rs) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== UNDERSATURATED OIL VISCOSITY ====================
    public static double undersaturatedOilViscosityVasquezBeggs(double muOb, double p, double pb) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double undersaturatedOilViscosityBergmanSutton(double muOb, double p, double pb) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== UNDERSATURATED OIL VISCOSITY - UNIT-AWARE METHODS ====================
    public static double undersaturatedOilViscosityVasquezBeggs(double muOb, double p, double pb, BlackOilUnits inputUnits) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double undersaturatedOilViscosityVasquesBeggsS(double muOb, double p, double pb) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double undersaturatedOilViscosityBergmanSutton(double muOb, double p, double pb, BlackOilUnits inputUnits) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double undersaturatedOilViscosityBergmanSuttonSI(double muOb, double p, double pb) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== GAS FORMATION VOLUME FACTOR ====================
    public static double gasFVF(double p, double T, double z) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double gasFVFrbPerMscf(double p, double T, double z) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== GAS FVF - UNIT-AWARE METHODS ====================
    public static double gasFVF(double p, double T, double z, BlackOilUnits inputUnits) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double gasFVFSI(double p, double T, double z) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== GAS VISCOSITY ====================
    public static double gasViscosityLeeGonzalezEakin(double T, double rhoG, double Mg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== GAS VISCOSITY - UNIT-AWARE METHODS ====================
    public static double gasViscosityLeeGonzalezEakin(double T, double rhoG, double Mg, BlackOilUnits inputUnits) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double gasViscosityLeeGonzalezEakinSI(double T, double rhoG, double Mg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ==================== UTILITY METHODS ====================
    public static double specificGravityFromAPI(double api) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double apiFromSpecificGravity(double sg) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double celsiusToFahrenheit(double tempC) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double fahrenheitToCelsius(double tempF) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double baraToPsia(double bara) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double psiaToBara(double psia) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double gorSm3ToScfPerStb(double gorSm3) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double gorScfToSm3(double gorScf) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double boToBblPerStb(double boBbl) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
