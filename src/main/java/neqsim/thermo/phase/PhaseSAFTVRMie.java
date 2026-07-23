package neqsim.thermo.phase;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.component.ComponentSAFTVRMie;

/**
 * Phase class for the SAFT-VR Mie equation of state following Lafitte et al. (2013).
 *
 * <p>
 * Implements the Helmholtz free energy as: A = A_ideal + A_mono + A_chain where A_mono comprises hard-sphere reference
 * plus first-order (a1) and second-order (a2) Barker-Henderson perturbation terms for the Mie potential, and A_chain is
 * the chain-connectivity correction. The perturbation terms use the Sutherland mean-field energy a1S with effective
 * packing fraction mapping and the B correction, following the exact formulation of Lafitte et al. J. Chem. Phys. 139,
 * 154504 (2013).
 * </p>
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class PhaseSAFTVRMie extends PhaseSrkEos {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(PhaseSAFTVRMie.class);

    /**
     * Cached molar volume for successive initial guess.
     */
    private transient double cachedMolarVolume = -1.0;

    /**
     * Controls whether g_Mie perturbation corrections are used in chain term.
     */
    private transient boolean gMieCorrectionEnabled = true;

    /**
     * Blending fraction for g_Mie perturbation correction in chain term. 0.0 = g_HS(x0) only, 1.0 = full g_Mie. Used by
     * the continuation/homotopy solver.
     */
    private transient double gMieBlendFraction = 1.0;

    /**
     * Toggle hard-sphere plus chain contribution (1 = on, 0 = off).
     */
    int useHS = 1;

    /**
     * Toggle dispersion contribution (1 = on, 0 = off).
     */
    int useDISP = 1;

    // Core SAFT variables
    double volumeSAFT = 1.0;

    double nSAFT = 0.0;

    double dSAFT = 0.0;

    double dmeanSAFT = 0.0;

    double mSAFT = 1.0;

    double mmin1SAFT = 0.0;

    double ghsSAFT = 1.0;

    double aHSSAFT = 0.0;

    // Volume derivatives of packing fraction (w.r.t. V_m3, NO 1e-5 factor)
    double dnSAFTdV = 0.0;

    double dnSAFTdVdV = 0.0;

    // Hard-sphere derivatives w.r.t. eta
    double daHSSAFTdN = 0.0;

    double daHSSAFTdNdN = 0.0;

    double dgHSSAFTdN = 0.0;

    double dgHSSAFTdNdN = 0.0;

    // Temperature derivatives of packing fraction
    double dNSAFTdT = 0.0;

    double dNSAFTdTdT = 0.0;

    double dNSAFTdTdV = 0.0;

    // Lafitte 2013 first-order perturbation (a1 per NkT)
    double a1Disp = 0.0;

    double da1DispDeta = 0.0;

    double d2a1DispDeta2 = 0.0;

    double da1DispDT = 0.0;

    double d2a1DispDT2 = 0.0;

    double d2a1DispDetaDT = 0.0;

    // Lafitte 2013 second-order perturbation (a2 per NkT)
    double a2Disp = 0.0;

    double da2DispDeta = 0.0;

    double d2a2DispDeta2 = 0.0;

    double da2DispDT = 0.0;

    double d2a2DispDT2 = 0.0;

    double d2a2DispDetaDT = 0.0;

    // Lafitte 2013 third-order perturbation (a3 per NkT)
    double a3Disp = 0.0;

    double da3DispDeta = 0.0;

    double d2a3DispDeta2 = 0.0;

    double da3DispDT = 0.0;

    double d2a3DispDT2 = 0.0;

    double d2a3DispDetaDT = 0.0;

    /**
     * Per-component weighted pair-sum of dispersion terms: aDispPerComp[i] = sum_l xs_l * (a1_il+a2_il+a3_il). Used for
     * analytical dF_DISP/dNi computation. Only allocated for multi-component systems.
     */
    double[] aDispPerComp = null;

    // ===== Association (CPA-style) fields =====
    /**
     * Toggle association contribution (1 = on, 0 = off).
     */
    int useASSOC = 0;

    /**
     * Total number of association sites across all components.
     */
    int totalNumberOfAssociationSites = 0;

    /**
     * Site offset for component i: first site of comp i is siteOffset[i].
     */
    int[] siteOffset = null;

    /**
     * Self-association scheme indicator. selfAssocScheme[comp][siteA][siteB] = 1 if site A can bond with site B on the
     * same component (0 otherwise).
     */
    int[][][] selfAssocScheme = null;

    /**
     * Cross-association scheme indicator. crossAssocScheme[compI][compJ][siteA][siteB] = 1 if site A on comp I can bond
     * with site B on comp J.
     */
    int[][][][] crossAssocScheme = null;

    /**
     * Association strength delta[siteI][siteJ] between flattened sites (global indexing). Delta = scheme *
     * (exp(eps_HB/RT) - 1) * sigma_ij^3 * NA * 1e5 * kappa_ij * g_HS.
     */
    double[][] deltaAssoc = null;

    /**
     * Temperature derivative of delta.
     */
    double[][] deltadTAssoc = null;

    /**
     * Sum of (1-XA)*ni over all sites: hcpatot = sum_i ni * sum_A (1 - X_Ai).
     */
    double hcpatot = 0.0;

    /**
     * dh/dT.
     */
    double hcpatotdT = 0.0;

    /**
     * d2h/dT2.
     */
    double hcpatotdTdT = 0.0;

    /**
     * Association g (hard-sphere RDF used in delta). For SAFT-VR Mie this equals ghsSAFT.
     */
    double gcpaAssoc = 1.0;

    /**
     * d(ln g)/dV in SI units (m^3).
     */
    double gcpavAssoc = 0.0;

    /**
     * d2(ln g)/dV2 in SI units (m^6).
     */
    double gcpavvAssoc = 0.0;

    /**
     * d3(ln g)/dV3 in SI units.
     */
    double gcpavvvAssoc = 0.0;

    /**
     * Cached F_ASSOC value from volInit.
     */
    double cachedFAssoc = 0.0;

    /**
     * Cached dF_ASSOC/dV_SI from volInit (m^-3).
     */
    double cacheddFAssocDV = 0.0;

    /**
     * Cached d2F_ASSOC/dV_SI2 from volInit (m^-6), computed numerically.
     */
    double cacheddFAssocDVDV = 0.0;

    /**
     * Whether cacheddFAssocDVDV is valid (computed after molar volume convergence).
     */
    boolean assocDVDVValid = false;

    /**
     * Effective packing fraction parameterization coefficients from Lafitte 2013. c_i(lambda) = A[i][0] +
     * A[i][1]/(lambda-3) + A[i][2]/(lambda-3)^2 + A[i][3]/(lambda-3)^3 Rows: c1, c2, c3, c4.
     */
    static final double[][] etaEffCoeffs = { { 0.81096, 1.7888, -37.578, 92.284 }, { 1.0205, -19.341, 151.26, -463.50 }, { -1.9057, 22.845, -228.14, 973.92 }, { 1.08850, -6.1962, 106.98, -677.64 } };

    /**
     * Pad\u00e9 coefficient matrix for f1-f6 functions (Lafitte 2013 Table 3).
     *
     * <p>
     * Each column m (0-5) corresponds to function f_{m+1}. Rows 0-3: numerator coefficients (alpha^0 to alpha^3). Rows
     * 4-6: denominator coefficients (alpha^1 to alpha^3; alpha^0 = 1). f_m(alpha) = (phi[0][m] + phi[1][m]*alpha +
     * phi[2][m]*alpha^2 + phi[3][m]*alpha^3) / (1 + phi[4][m]*alpha + phi[5][m]*alpha^2 + phi[6][m]*alpha^3).
     * </p>
     */
    static final double[][] phiPade = { { 7.5365557, -359.440, 1550.9, -1.199320, -1911.2800, 9236.9 }, { -37.604630, 1825.60, -5070.1, 9.063632, 21390.175, -129430.0 }, { 71.745953, -3168.00, 6534.6, -17.94820, -51320.700, 357230.0 }, { -46.835520, 1884.20, -3288.7, 11.34027, 37064.540, -315530.0 }, { -2.4679820, -0.82376, -2.7171, 20.52142, 1103.7420, 1390.2 }, { -0.5027200, -3.19350, 2.0883, -56.63770, -3264.6100, -4518.2 }, { 8.0956883, 3.70900, 0.0000, 40.53683, 2556.1810, 4241.6 } };

    /**
     * Dufal 2015 association integral I(T*, rho*) coefficient matrix.
     *
     * <p>
     * From Dufal et al. (2015) Mol. Phys. 113(9-10), 948-984, Table A-1. I(Tr, rhoStar) = sum_n sum_m c[n][m] * Tr^m *
     * rhoStar^n, where Tr = T / (epsilon/kB) and rhoStar = rhoS * sigma^3. The matrix is upper-triangular: for row n, m
     * runs from 0 to 10-n. Row index n = power of rhoStar (0..10). Column index m = power of Tr (0..10).
     * </p>
     */
    static final double[][] DUFAL_C = { { 0.0756425183020431, -0.128667137050961, 0.128350632316055, -0.0725321780970292, 0.0257782547511452, -0.00601170055221687, 0.000933363147191978, -9.55607377143667e-05, 6.19576039900837e-06, -2.30466608213628e-07, 3.74605718435540e-09 }, { 0.134228218276565, -0.182682168504886, 0.0771662412959262, -0.000717458641164565, -0.00872427344283170, 0.00297971836051287, -0.000484863997651451, 4.35262491516424e-05, -2.07789181640066e-06, 4.13749349344802e-08, 0 }, { -0.565116428942893, 1.00930692226792, -0.660166945915607, 0.214492212294301, -0.0388462990166792, 0.00406016982985030, -0.000239515566373142, 7.25488368831468e-06, -8.58904640281928e-08, 0, 0 }, { -0.387336382687019, -0.211614570109503, 0.450442894490509, -0.176931752538907, 0.0317171522104923, -0.00291368915845693, 0.000130193710011706, -2.14505500786531e-06, 0, 0, 0 }, { 2.13713180911797, -2.02798460133021, 0.336709255682693, 0.00118106507393722, -0.00600058423301506, 0.000626343952584415, -2.03636395699819e-05, 0, 0, 0, 0 }, { -0.300527494795524, 2.89920714512243, -0.567134839686498, 0.0518085125423494, -0.00239326776760414, 4.15107362643844e-05, 0, 0, 0, 0, 0 }, { -6.21028065719194, -1.92883360342573, 0.284109761066570, -0.0157606767372364, 0.000368599073256615, 0, 0, 0, 0, 0, 0 }, { 11.6083532818029, 0.742215544511197, -0.0823976531246117, 0.00186167650098254, 0, 0, 0, 0, 0, 0, 0 }, { -10.2632535542427, -0.125035689035085, 0.0114299144831867, 0, 0, 0, 0, 0, 0, 0, 0 }, { 4.65297446837297, -0.00192518067137033, 0, 0, 0, 0, 0, 0, 0, 0, 0 }, { -0.867296219639940, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0 } };

    public static double calcDufalI(double Tr, double rhoStar) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double calcDufalIdRhoStar(double Tr, double rhoStar) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double calcDufalIdTr(double Tr, double rhoStar) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Constructor for PhaseSAFTVRMie.
     */
    public PhaseSAFTVRMie() {
    }

    @Override
    public PhaseSAFTVRMie clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void addComponent(String name, double moles, double molesInPhase, int compNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init(double totalNumberOfMoles, int numberOfComponents, int initType, PhaseType pt, double beta) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Detects associating components and builds the site-site bonding scheme arrays. Called once at initType=0. Sets
     * useASSOC=1 if any component has association sites.
     *
     * @param numberOfComponents number of components
     */
    private void initAssociationSchemes(int numberOfComponents) {
        // Count total association sites
        totalNumberOfAssociationSites = 0;
        siteOffset = new int[numberOfComponents];
        for (int i = 0; i < numberOfComponents; i++) {
            siteOffset[i] = totalNumberOfAssociationSites;
            // Only count sites for components that have VR Mie params AND association params
            if (hasAssociationParams(i)) {
                totalNumberOfAssociationSites += getComponent(i).getNumberOfAssociationSites();
            }
        }
        if (totalNumberOfAssociationSites == 0) {
            useASSOC = 0;
            return;
        }
        useASSOC = 1;
        // Build self-association scheme
        selfAssocScheme = new int[numberOfComponents][][];
        for (int i = 0; i < numberOfComponents; i++) {
            int nSitesI = hasAssociationParams(i) ? getComponent(i).getNumberOfAssociationSites() : 0;
            selfAssocScheme[i] = new int[nSitesI][nSitesI];
            if (nSitesI > 0) {
                setupAssociationScheme(selfAssocScheme[i], getComponent(i).getAssociationScheme(), nSitesI);
            }
        }
        // Build cross-association scheme
        crossAssocScheme = new int[numberOfComponents][numberOfComponents][][];
        for (int i = 0; i < numberOfComponents; i++) {
            for (int j = 0; j < numberOfComponents; j++) {
                int nSitesI = hasAssociationParams(i) ? getComponent(i).getNumberOfAssociationSites() : 0;
                int nSitesJ = hasAssociationParams(j) ? getComponent(j).getNumberOfAssociationSites() : 0;
                crossAssocScheme[i][j] = new int[nSitesI][nSitesJ];
                if (i == j) {
                    // Self interaction: copy self scheme
                    for (int a = 0; a < nSitesI; a++) {
                        for (int b = 0; b < nSitesJ; b++) {
                            crossAssocScheme[i][j][a][b] = selfAssocScheme[i][a][b];
                        }
                    }
                } else if (nSitesI > 0 && nSitesJ > 0) {
                    // Cross-association: use CR-1 combining rule
                    setupCrossAssociationScheme(crossAssocScheme[i][j], getComponent(i).getAssociationScheme(), nSitesI, getComponent(j).getAssociationScheme(), nSitesJ);
                }
            }
        }
        // Allocate delta arrays (global site indexing)
        deltaAssoc = new double[totalNumberOfAssociationSites][totalNumberOfAssociationSites];
        deltadTAssoc = new double[totalNumberOfAssociationSites][totalNumberOfAssociationSites];
        // Initialize XA=1.0 on each component
        for (int i = 0; i < numberOfComponents; i++) {
            ComponentSAFTVRMie ci = (ComponentSAFTVRMie) getComponent(i);
            int nSites = hasAssociationParams(i) ? getComponent(i).getNumberOfAssociationSites() : 0;
            ci.initAssociationArrays(nSites);
        }
    }

    /**
     * Checks whether component i has valid SAFT-VR Mie association parameters (both VR Mie segment params and association
     * energy/volume must be set).
     *
     * @param compIndex component index
     * @return true if component has association params
     */
    private boolean hasAssociationParams(int compIndex) {
        ComponentSAFTVRMie c = (ComponentSAFTVRMie) getComponent(compIndex);
        return c.getNumberOfAssociationSites() > 0 && c.getAssociationEnergySAFTVRMie() != 0.0 && (c.getAssociationVolumeSAFTVRMie() > 0 || c.getAssociationVolumeSAFT() != 0.0) && c.getSigmaSAFTVRMie() > 0;
    }

    /**
     * Sets up self-association scheme matrix for a given scheme type. Following the standard CPA/SAFT convention: sites
     * are split into electron donors and acceptors.
     *
     * @param scheme output matrix [nSites][nSites] to fill with 0/1
     * @param schemeName scheme name from database: "4C", "2B", "3B", "1A", "2A"
     * @param nSites number of sites
     */
    private void setupAssociationScheme(int[][] scheme, String schemeName, int nSites) {
        if (schemeName == null) {
            return;
        }
        if ("4C".equals(schemeName) && nSites >= 4) {
            // Sites 0,1 = electron donors (e.g. H), sites 2,3 = acceptors (e.g. lone pairs)
            // Donors bond with acceptors only
            scheme[0][2] = 1;
            scheme[0][3] = 1;
            scheme[1][2] = 1;
            scheme[1][3] = 1;
            scheme[2][0] = 1;
            scheme[2][1] = 1;
            scheme[3][0] = 1;
            scheme[3][1] = 1;
        } else if ("2B".equals(schemeName) && nSites >= 2) {
            // Site 0 = donor, site 1 = acceptor
            scheme[0][1] = 1;
            scheme[1][0] = 1;
        } else if ("3B".equals(schemeName) && nSites >= 3) {
            // Sites 0,1 = donors, site 2 = acceptor; donor-acceptor bonding
            scheme[0][2] = 1;
            scheme[1][2] = 1;
            scheme[2][0] = 1;
            scheme[2][1] = 1;
        } else if ("1A".equals(schemeName) && nSites >= 1) {
            // Single site: self-bonds
            scheme[0][0] = 1;
        } else if ("2A".equals(schemeName) && nSites >= 2) {
            // Two identical sites: all bond with all
            scheme[0][0] = 1;
            scheme[0][1] = 1;
            scheme[1][0] = 1;
            scheme[1][1] = 1;
        }
    }

    /**
     * Sets up cross-association scheme between two components using CR-1 combining rule. Donors on one component bond
     * with acceptors on the other.
     *
     * @param scheme output matrix [nSitesI][nSitesJ]
     * @param schemeI scheme name of component I
     * @param nSitesI number of sites on I
     * @param schemeJ scheme name of component J
     * @param nSitesJ number of sites on J
     */
    private void setupCrossAssociationScheme(int[][] scheme, String schemeI, int nSitesI, String schemeJ, int nSitesJ) {
        // Simple approach: identify donor/acceptor sites for each component
        // and allow cross donor-acceptor bonding
        boolean[] donorsI = getSiteDonors(schemeI, nSitesI);
        boolean[] acceptorsI = getSiteAcceptors(schemeI, nSitesI);
        boolean[] donorsJ = getSiteDonors(schemeJ, nSitesJ);
        boolean[] acceptorsJ = getSiteAcceptors(schemeJ, nSitesJ);
        for (int a = 0; a < nSitesI; a++) {
            for (int b = 0; b < nSitesJ; b++) {
                if ((donorsI[a] && acceptorsJ[b]) || (acceptorsI[a] && donorsJ[b])) {
                    scheme[a][b] = 1;
                }
            }
        }
    }

    /**
     * Returns donor mask for sites of a given scheme type.
     *
     * @param schemeName scheme name
     * @param nSites number of sites
     * @return boolean array where true = donor
     */
    private boolean[] getSiteDonors(String schemeName, int nSites) {
        boolean[] donors = new boolean[nSites];
        if ("4C".equals(schemeName) && nSites >= 4) {
            donors[0] = true;
            // sites 0,1 are donors
            donors[1] = true;
        } else if ("2B".equals(schemeName) && nSites >= 2) {
            donors[0] = true;
        } else if ("3B".equals(schemeName) && nSites >= 3) {
            donors[0] = true;
            donors[1] = true;
        } else if ("1A".equals(schemeName) && nSites >= 1) {
            donors[0] = true;
        } else if ("2A".equals(schemeName) && nSites >= 2) {
            donors[0] = true;
            donors[1] = true;
        }
        return donors;
    }

    /**
     * Returns acceptor mask for sites of a given scheme type.
     *
     * @param schemeName scheme name
     * @param nSites number of sites
     * @return boolean array where true = acceptor
     */
    private boolean[] getSiteAcceptors(String schemeName, int nSites) {
        boolean[] acceptors = new boolean[nSites];
        if ("4C".equals(schemeName) && nSites >= 4) {
            acceptors[2] = true;
            // sites 2,3 are acceptors
            acceptors[3] = true;
        } else if ("2B".equals(schemeName) && nSites >= 2) {
            acceptors[1] = true;
        } else if ("3B".equals(schemeName) && nSites >= 3) {
            acceptors[2] = true;
        } else if ("1A".equals(schemeName) && nSites >= 1) {
            acceptors[0] = true;
        } else if ("2A".equals(schemeName) && nSites >= 2) {
            acceptors[0] = true;
            acceptors[1] = true;
        }
        return acceptors;
    }

    // ===== Volume initialization =====
    public void volInit() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Recomputes the base SAFT quantities (nSAFT, dnSAFTdV, etc.) for the current molarVolume. This is used during
     * numerical association derivative computation to update the SAFT state without running a full volInit (which would
     * recurse).
     */
    private void recomputeSAFTBaseQuantities() {
        // Recompute the packing fraction and its volume derivatives for the current molarVolume
        volumeSAFT = getVolume() * 1.0e-5;
        double nMoles = getNumberOfMolesInPhase();
        double dAvg3 = 0.0;
        for (int i = 0; i < numberOfComponents; i++) {
            double xi = getComponent(i).getNumberOfMolesInPhase() / nMoles;
            dAvg3 += xi * getComponent(i).getmSAFTi() * Math.pow(((ComponentSAFTVRMie) getComponent(i)).getdSAFTi(), 3.0);
        }
        nSAFT = Math.PI / 6.0 * ThermodynamicConstantsInterface.avagadroNumber * dAvg3 / volumeSAFT;
        if (nSAFT < 0 || nSAFT > 0.55) {
            nSAFT = Math.max(1e-15, Math.min(0.54, nSAFT));
        }
        dnSAFTdV = -nSAFT / volumeSAFT;
        dnSAFTdVdV = 2.0 * nSAFT / (volumeSAFT * volumeSAFT);
    }

    /**
     * Computes the effective chain ln(g) as a composition-weighted average over components. ln(g_eff) = sum_i [w_i *
     * ln(g_Mie_ii)] where w_i = x_i*(m_i-1) / sum_j x_j*(m_j-1). For a single-component system this reduces to
     * ln(g_Mie_ii). For mixtures, components with m_i = 1 do not contribute (their chain weight is zero).
     *
     * @param etaVal packing fraction
     * @param alpha g_Mie blend fraction (0 = g_HS only, 1 = full g_Mie)
     * @return weighted average ln(g)
     */
    private double calcLnGChainEffective(double etaVal, double alpha) {
        double lnGWeighted = 0.0;
        double totalWeight = 0.0;
        for (int i = 0; i < numberOfComponents; i++) {
            ComponentSAFTVRMie ci = (ComponentSAFTVRMie) getComponent(i);
            double xi = ci.getNumberOfMolesInPhase() / getNumberOfMolesInPhase();
            double wi = xi * (ci.getmSAFTi() - 1.0);
            if (wi < 1.0e-30) {
                continue;
            }
            double sigmaI = ci.getSigmaSAFTi();
            double dI = ci.getdSAFTi();
            double x0I = (dI > 0) ? sigmaI / dI : 1.0;
            double epsOvKTI = ci.getEpsikSAFT() / temperature;
            double lrI = ci.getLambdaRSAFTVRMie();
            double laI = ci.getLambdaASAFTVRMie();
            double cMieI = ComponentSAFTVRMie.calcMiePrefactor(lrI, laI);
            double gMieI = calcGMieBlended(etaVal, x0I, lrI, laI, epsOvKTI, cMieI, alpha);
            if (!Double.isFinite(gMieI) || gMieI <= 0) {
                continue;
            }
            lnGWeighted += wi * Math.log(gMieI);
            totalWeight += wi;
        }
        if (totalWeight < 1.0e-30) {
            return 0.0;
        }
        return lnGWeighted / totalWeight;
    }

    // ===== Lafitte 2013 Effective Packing Fraction =====
    static double calcEtaEffCoeff(int i, double lambda) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static double calcEtaEff(double eta, double lambda) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static double calcDEtaEffDeta(double eta, double lambda) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ===== Lafitte 2013 Sutherland Mean-Field =====
    static double calcA1Sutherland(double eta, double lambda, double epsOverKT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static double calcBCorrection(double eta, double lambda, double epsOverKT, double x0) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double calcA1MieAtEta(double eta, double lambdaR, double lambdaA, double epsOverKT, double cMie, double x0) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ===== Lafitte 2013 Second-Order Perturbation =====
    public static double calcKHS(double eta) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double calcMieAlpha(double lambdaR, double lambdaA) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double calcPadeF(int funcIndex, double alpha) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static double calcChi(double zetaSt, double lambdaR, double lambdaA) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double calcA2MieAtEta(double eta, double zetaSt, double lambdaR, double lambdaA, double epsOverKT, double cMie, double x0) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double calcA3Mie(double zetaSt, double lambdaR, double lambdaA, double epsOverKT) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ===== Chain contribution: g_Mie(σ) following Lafitte 2013 Eqs. 35-39 =====
    public static double calcAS1Bare(double eta, double lambda) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double calcBBare(double eta, double lambda, double x0) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double calcGHS_x0(double eta, double x0) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double calcG1Chain(double eta, double lambdaR, double lambdaA, double cMie, double x0) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double calcG2Chain(double eta, double zetaSt, double lambdaR, double lambdaA, double epsOverKT, double cMie, double x0) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double calcGMie(double eta, double zetaSt, double lambdaR, double lambdaA, double epsOverKT, double cMie, double x0) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    static double calcGMieBlended(double eta, double x0, double lambdaR, double lambdaA, double epsOverKT, double cMie, double alpha) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ===== Main dispersion computation =====
    /**
     * Computes first, second, and third-order perturbation terms and all their eta and T derivatives using pair summation
     * per Lafitte 2013 Eqs. 37-40. For multi-component mixtures, a_k = sum_ij xs_i * xs_j * a_k^ij where a_k^ij uses
     * pair-specific cross parameters (sigma_ij, eps_ij, lambda_ij). For single-component systems, falls back to direct
     * evaluation.
     */
    private void computeDispersionTerms() {
        double eta = nSAFT;
        if (numberOfComponents == 1) {
            // Pure component: direct evaluation (no pair sum needed)
            ComponentSAFTVRMie comp = (ComponentSAFTVRMie) getComponent(0);
            double sigma = comp.getSigmaSAFTi();
            double epsk = comp.getEpsikSAFT();
            double d = comp.getdSAFTi();
            double lambdaR = comp.getLambdaRSAFTVRMie();
            double lambdaA = comp.getLambdaASAFTVRMie();
            double epsOverKT = epsk / temperature;
            double cMie = ComponentSAFTVRMie.calcMiePrefactor(lambdaR, lambdaA);
            double x0 = (d > 0) ? sigma / d : 1.0;
            computeDispTermsSingleFluid(eta, epsOverKT, cMie, x0, lambdaR, lambdaA, sigma, epsk);
        } else {
            // Multi-component: pair summation (Lafitte 2013 Eqs. 37-40)
            computeDispTermsPairSum(eta);
        }
    }

    /**
     * Computes dispersion terms for a single effective fluid (pure component or one-fluid mapped).
     *
     * @param eta packing fraction
     * @param epsOverKT reduced energy parameter
     * @param cMie Mie prefactor
     * @param x0 sigma/d ratio
     * @param lambdaR repulsive exponent
     * @param lambdaA attractive exponent
     * @param sigma segment diameter in m
     * @param epsk energy parameter eps/k in K
     */
    private void computeDispTermsSingleFluid(double eta, double epsOverKT, double cMie, double x0, double lambdaR, double lambdaA, double sigma, double epsk) {
        a1Disp = calcA1MieAtEta(eta, lambdaR, lambdaA, epsOverKT, cMie, x0);
        double dEta = Math.max(Math.abs(eta) * 1.0e-5, 1.0e-12);
        double etaP = eta + dEta;
        double etaM = Math.max(eta - dEta, 1.0e-15);
        dEta = (etaP - etaM) / 2.0;
        double a1P = calcA1MieAtEta(etaP, lambdaR, lambdaA, epsOverKT, cMie, x0);
        double a1M = calcA1MieAtEta(etaM, lambdaR, lambdaA, epsOverKT, cMie, x0);
        da1DispDeta = (a1P - a1M) / (2.0 * dEta);
        d2a1DispDeta2 = (a1P - 2.0 * a1Disp + a1M) / (dEta * dEta);
        double dT = temperature * 1.0e-5;
        double tP = temperature + dT;
        double tM = temperature - dT;
        double epsOverKTp = epsk / tP;
        double epsOverKTm = epsk / tM;
        double dP = ComponentSAFTVRMie.calcEffectiveDiameter(sigma, epsk, tP, lambdaR, lambdaA);
        double dM = ComponentSAFTVRMie.calcEffectiveDiameter(sigma, epsk, tM, lambdaR, lambdaA);
        double x0p = (dP > 0) ? sigma / dP : 1.0;
        double x0m = (dM > 0) ? sigma / dM : 1.0;
        double a1Tp = calcA1MieAtEta(eta, lambdaR, lambdaA, epsOverKTp, cMie, x0p);
        double a1Tm = calcA1MieAtEta(eta, lambdaR, lambdaA, epsOverKTm, cMie, x0m);
        da1DispDT = (a1Tp - a1Tm) / (2.0 * dT);
        d2a1DispDT2 = (a1Tp - 2.0 * a1Disp + a1Tm) / (dT * dT);
        double a1PpTp = calcA1MieAtEta(etaP, lambdaR, lambdaA, epsOverKTp, cMie, x0p);
        double a1MpTp = calcA1MieAtEta(etaM, lambdaR, lambdaA, epsOverKTp, cMie, x0p);
        double a1PpTm = calcA1MieAtEta(etaP, lambdaR, lambdaA, epsOverKTm, cMie, x0m);
        double a1MpTm = calcA1MieAtEta(etaM, lambdaR, lambdaA, epsOverKTm, cMie, x0m);
        d2a1DispDetaDT = (a1PpTp - a1MpTp - a1PpTm + a1MpTm) / (4.0 * dEta * dT);
        double x03 = x0 * x0 * x0;
        double zetaSt = eta * x03;
        a2Disp = calcA2MieAtEta(eta, zetaSt, lambdaR, lambdaA, epsOverKT, cMie, x0);
        double zetaStP = etaP * x03;
        double zetaStM = etaM * x03;
        double a2P = calcA2MieAtEta(etaP, zetaStP, lambdaR, lambdaA, epsOverKT, cMie, x0);
        double a2M = calcA2MieAtEta(etaM, zetaStM, lambdaR, lambdaA, epsOverKT, cMie, x0);
        da2DispDeta = (a2P - a2M) / (2.0 * dEta);
        d2a2DispDeta2 = (a2P - 2.0 * a2Disp + a2M) / (dEta * dEta);
        double x0p3 = x0p * x0p * x0p;
        double x0m3 = x0m * x0m * x0m;
        double a2Tp = calcA2MieAtEta(eta, eta * x0p3, lambdaR, lambdaA, epsOverKTp, cMie, x0p);
        double a2Tm = calcA2MieAtEta(eta, eta * x0m3, lambdaR, lambdaA, epsOverKTm, cMie, x0m);
        da2DispDT = (a2Tp - a2Tm) / (2.0 * dT);
        d2a2DispDT2 = (a2Tp - 2.0 * a2Disp + a2Tm) / (dT * dT);
        double a2PpTp = calcA2MieAtEta(etaP, etaP * x0p3, lambdaR, lambdaA, epsOverKTp, cMie, x0p);
        double a2MpTp = calcA2MieAtEta(etaM, etaM * x0p3, lambdaR, lambdaA, epsOverKTp, cMie, x0p);
        double a2PpTm = calcA2MieAtEta(etaP, etaP * x0m3, lambdaR, lambdaA, epsOverKTm, cMie, x0m);
        double a2MpTm = calcA2MieAtEta(etaM, etaM * x0m3, lambdaR, lambdaA, epsOverKTm, cMie, x0m);
        d2a2DispDetaDT = (a2PpTp - a2MpTp - a2PpTm + a2MpTm) / (4.0 * dEta * dT);
        a3Disp = calcA3Mie(zetaSt, lambdaR, lambdaA, epsOverKT);
        double a3eP = calcA3Mie(zetaStP, lambdaR, lambdaA, epsOverKT);
        double a3eM = calcA3Mie(zetaStM, lambdaR, lambdaA, epsOverKT);
        da3DispDeta = (a3eP - a3eM) / (2.0 * dEta);
        d2a3DispDeta2 = (a3eP - 2.0 * a3Disp + a3eM) / (dEta * dEta);
        double a3Tp = calcA3Mie(eta * x0p3, lambdaR, lambdaA, epsOverKTp);
        double a3Tm = calcA3Mie(eta * x0m3, lambdaR, lambdaA, epsOverKTm);
        da3DispDT = (a3Tp - a3Tm) / (2.0 * dT);
        d2a3DispDT2 = (a3Tp - 2.0 * a3Disp + a3Tm) / (dT * dT);
        double a3PpTp = calcA3Mie(etaP * x0p3, lambdaR, lambdaA, epsOverKTp);
        double a3MpTp = calcA3Mie(etaM * x0p3, lambdaR, lambdaA, epsOverKTp);
        double a3PpTm = calcA3Mie(etaP * x0m3, lambdaR, lambdaA, epsOverKTm);
        double a3MpTm = calcA3Mie(etaM * x0m3, lambdaR, lambdaA, epsOverKTm);
        d2a3DispDetaDT = (a3PpTp - a3MpTp - a3PpTm + a3MpTm) / (4.0 * dEta * dT);
    }

    /**
     * Computes pair-summed dispersion terms for multi-component mixtures. a_k = sum_ij xs_i * xs_j * a_k^ij per Lafitte
     * 2013 Eqs. 37-40. Cross parameters follow Eq. 36: sigma_ij = arithmetic mean, eps_ij = geometric mean with sigma^3
     * correction, lambda_ij = 3 + geometric mean of (lambda-3), d_ij = BH diameter of cross potential.
     *
     * @param eta packing fraction
     */
    private void computeDispTermsPairSum(double eta) {
        // Base values
        double[] base = calcPairDispSum(eta, temperature);
        a1Disp = base[0];
        a2Disp = base[1];
        a3Disp = base[2];
        // Compute per-component weighted sums for analytical dF_DISP/dNi
        aDispPerComp = calcPairDispSumPerComp(eta, temperature);
        // Eta derivatives via central differences
        double dEta = Math.max(Math.abs(eta) * 1.0e-5, 1.0e-12);
        double etaP = eta + dEta;
        double etaM = Math.max(eta - dEta, 1.0e-15);
        dEta = (etaP - etaM) / 2.0;
        double[] vP = calcPairDispSum(etaP, temperature);
        double[] vM = calcPairDispSum(etaM, temperature);
        da1DispDeta = (vP[0] - vM[0]) / (2.0 * dEta);
        d2a1DispDeta2 = (vP[0] - 2.0 * base[0] + vM[0]) / (dEta * dEta);
        da2DispDeta = (vP[1] - vM[1]) / (2.0 * dEta);
        d2a2DispDeta2 = (vP[1] - 2.0 * base[1] + vM[1]) / (dEta * dEta);
        da3DispDeta = (vP[2] - vM[2]) / (2.0 * dEta);
        d2a3DispDeta2 = (vP[2] - 2.0 * base[2] + vM[2]) / (dEta * dEta);
        // Temperature derivatives
        double dT = temperature * 1.0e-5;
        double tP = temperature + dT;
        double tM = temperature - dT;
        double[] tpv = calcPairDispSum(eta, tP);
        double[] tmv = calcPairDispSum(eta, tM);
        da1DispDT = (tpv[0] - tmv[0]) / (2.0 * dT);
        d2a1DispDT2 = (tpv[0] - 2.0 * base[0] + tmv[0]) / (dT * dT);
        da2DispDT = (tpv[1] - tmv[1]) / (2.0 * dT);
        d2a2DispDT2 = (tpv[1] - 2.0 * base[1] + tmv[1]) / (dT * dT);
        da3DispDT = (tpv[2] - tmv[2]) / (2.0 * dT);
        d2a3DispDT2 = (tpv[2] - 2.0 * base[2] + tmv[2]) / (dT * dT);
        // Mixed derivatives d^2/deta/dT
        double[] ePtP = calcPairDispSum(etaP, tP);
        double[] eMtP = calcPairDispSum(etaM, tP);
        double[] ePtM = calcPairDispSum(etaP, tM);
        double[] eMtM = calcPairDispSum(etaM, tM);
        d2a1DispDetaDT = (ePtP[0] - eMtP[0] - ePtM[0] + eMtM[0]) / (4.0 * dEta * dT);
        d2a2DispDetaDT = (ePtP[1] - eMtP[1] - ePtM[1] + eMtM[1]) / (4.0 * dEta * dT);
        d2a3DispDetaDT = (ePtP[2] - eMtP[2] - ePtM[2] + eMtM[2]) / (4.0 * dEta * dT);
    }

    /**
     * Evaluates pair-summed a1, a2, a3 at given eta and temperature. For each pair (i,j), computes cross parameters per
     * Lafitte 2013 Eq. 36 including the sigma^3-corrected epsilon and BH diameter from the cross-potential.
     *
     * @param eta packing fraction
     * @param temp temperature in K
     * @return double[3] = {a1_sum, a2_sum, a3_sum}
     */
    private double[] calcPairDispSum(double eta, double temp) {
        double nMoles = getNumberOfMolesInPhase();
        double mbar = mSAFT;
        double a1sum = 0.0;
        double a2sum = 0.0;
        double a3sum = 0.0;
        for (int i = 0; i < numberOfComponents; i++) {
            ComponentSAFTVRMie ci = (ComponentSAFTVRMie) getComponent(i);
            double xi = ci.getNumberOfMolesInPhase() / nMoles;
            double mi = ci.getmSAFTi();
            double xsi = (mbar > 0) ? xi * mi / mbar : 0.0;
            for (int j = 0; j < numberOfComponents; j++) {
                ComponentSAFTVRMie cj = (ComponentSAFTVRMie) getComponent(j);
                double xj = cj.getNumberOfMolesInPhase() / nMoles;
                double mj = cj.getmSAFTi();
                double xsj = (mbar > 0) ? xj * mj / mbar : 0.0;
                double w = xsi * xsj;
                if (w < 1.0e-30) {
                    continue;
                }
                // Cross parameters (Lafitte 2013 Eq. 36)
                double sigi = ci.getSigmaSAFTi();
                double sigj = cj.getSigmaSAFTi();
                double sigij = 0.5 * (sigi + sigj);
                // Epsilon with sigma^3 correction: eps_ij = sqrt(eps_i*eps_j) * sqrt(sig_i^3*sig_j^3) /
                // sig_ij^3
                double si3 = sigi * sigi * sigi;
                double sj3 = sigj * sigj * sigj;
                double sij3 = sigij * sigij * sigij;
                double epsij = Math.sqrt(ci.getEpsikSAFT() * cj.getEpsikSAFT()) * Math.sqrt(si3 * sj3) / sij3;
                double lrij = 3.0 + Math.sqrt((ci.getLambdaRSAFTVRMie() - 3.0) * (cj.getLambdaRSAFTVRMie() - 3.0));
                double laij = 3.0 + Math.sqrt((ci.getLambdaASAFTVRMie() - 3.0) * (cj.getLambdaASAFTVRMie() - 3.0));
                // BH diameter from cross potential (NOT arithmetic average of pure diameters)
                double dij = ComponentSAFTVRMie.calcEffectiveDiameter(sigij, epsij, temp, lrij, laij);
                double cMieij = ComponentSAFTVRMie.calcMiePrefactor(lrij, laij);
                double x0ij = (dij > 0) ? sigij / dij : 1.0;
                double betaij = epsij / temp;
                double zetaStij = eta * x0ij * x0ij * x0ij;
                a1sum += w * calcA1MieAtEta(eta, lrij, laij, betaij, cMieij, x0ij);
                a2sum += w * calcA2MieAtEta(eta, zetaStij, lrij, laij, betaij, cMieij, x0ij);
                a3sum += w * calcA3Mie(zetaStij, lrij, laij, betaij);
            }
        }
        return new double[] { a1sum, a2sum, a3sum };
    }

    /**
     * Computes per-component weighted dispersion sums: aDispPerComp[i] = sum_l xs_l * (a1_il+a2_il+a3_il). Used for the
     * analytical dF_DISP/dNi formula.
     *
     * @param eta packing fraction
     * @param temp temperature in K
     * @return array of per-component dispersion sums
     */
    private double[] calcPairDispSumPerComp(double eta, double temp) {
        double nMoles = getNumberOfMolesInPhase();
        double mbar = mSAFT;
        double[] result = new double[numberOfComponents];
        for (int i = 0; i < numberOfComponents; i++) {
            ComponentSAFTVRMie ci = (ComponentSAFTVRMie) getComponent(i);
            double sigi = ci.getSigmaSAFTi();
            double epsi = ci.getEpsikSAFT();
            double lri = ci.getLambdaRSAFTVRMie();
            double lai = ci.getLambdaASAFTVRMie();
            double sum = 0.0;
            for (int l = 0; l < numberOfComponents; l++) {
                ComponentSAFTVRMie cl = (ComponentSAFTVRMie) getComponent(l);
                double xl = cl.getNumberOfMolesInPhase() / nMoles;
                double ml = cl.getmSAFTi();
                double xsl = (mbar > 0) ? xl * ml / mbar : 0.0;
                if (xsl < 1.0e-30) {
                    continue;
                }
                double sigl = cl.getSigmaSAFTi();
                double sigil = 0.5 * (sigi + sigl);
                double si3 = sigi * sigi * sigi;
                double sl3 = sigl * sigl * sigl;
                double sil3 = sigil * sigil * sigil;
                double epsil = Math.sqrt(epsi * cl.getEpsikSAFT()) * Math.sqrt(si3 * sl3) / sil3;
                double lril = 3.0 + Math.sqrt((lri - 3.0) * (cl.getLambdaRSAFTVRMie() - 3.0));
                double lail = 3.0 + Math.sqrt((lai - 3.0) * (cl.getLambdaASAFTVRMie() - 3.0));
                double dil = ComponentSAFTVRMie.calcEffectiveDiameter(sigil, epsil, temp, lril, lail);
                double cMieil = ComponentSAFTVRMie.calcMiePrefactor(lril, lail);
                double x0il = (dil > 0) ? sigil / dil : 1.0;
                double betail = epsil / temp;
                double zetaStil = eta * x0il * x0il * x0il;
                double ail = calcA1MieAtEta(eta, lril, lail, betail, cMieil, x0il) + calcA2MieAtEta(eta, zetaStil, lril, lail, betail, cMieil, x0il) + calcA3Mie(zetaStil, lril, lail, betail);
                sum += xsl * ail;
            }
            result[i] = sum;
        }
        return result;
    }

    // ===== Association contribution (SAFT-VR Mie) =====
    /**
     * Initializes association-related quantities for the current volume. Computes the Dufal 2015 association integral
     * I(Tr, rhoStar) and its volume derivatives using the polynomial from Dufal et al. (2015) Mol. Phys. 113(9-10),
     * 948-984.
     *
     * <p>
     * The I integral replaces the simple g_HS contact RDF used in PC-SAFT. It captures the orientationally-averaged Mie
     * potential Boltzmann factor integral and provides a more accurate association strength for SAFT-VR Mie. For the
     * Michelsen-Hendriks dF/dV shortcut, gcpavAssoc is set to d(ln I)/dV.
     * </p>
     */
    private void initAssocGDerivatives() {
        if (useASSOC == 0) {
            return;
        }
        double NA = ThermodynamicConstantsInterface.avagadroNumber;
        // Compute segment density and composition-averaged sigma^3 for Dufal I
        double totalSegMoles = 0.0;
        double sigma3x = 0.0;
        double epsRef = 0.0;
        for (int i = 0; i < numberOfComponents; i++) {
            ComponentSAFTVRMie ci = (ComponentSAFTVRMie) getComponent(i);
            double ni = ci.getNumberOfMolesInPhase();
            double mi = ci.getmSAFTi();
            double xSi = ni * mi;
            totalSegMoles += xSi;
            double sigi = ci.getSigmaSAFTi();
            sigma3x += xSi * xSi * sigi * sigi * sigi;
            if (hasAssociationParams(i) && epsRef == 0.0) {
                epsRef = ci.getEpsikSAFT();
            }
        }
        if (totalSegMoles > 0) {
            sigma3x /= (totalSegMoles * totalSegMoles);
        }
        // Segment number density and reduced density
        double rhoS = NA * totalSegMoles / volumeSAFT;
        double rhoStar = rhoS * sigma3x;
        double Tr = (epsRef > 0) ? temperature / epsRef : 1.0;
        // Dufal I polynomial and its density derivative
        double I_val = calcDufalI(Tr, rhoStar);
        double dIdRhoStar = calcDufalIdRhoStar(Tr, rhoStar);
        gcpaAssoc = I_val;
        // d(ln I)/dV: rhoStar = rhoS * sigma3x, dRhoStar/dV = -rhoStar/V
        // d(ln I)/dV = (1/I) * dI/dRhoStar * (-rhoStar/V)
        if (I_val > 1.0e-30) {
            gcpavAssoc = -(rhoStar / (volumeSAFT * I_val)) * dIdRhoStar;
        } else {
            gcpavAssoc = 0.0;
        }
        // Higher volume derivatives via numerical differentiation of d(ln I)/dV
        double dV = Math.max(volumeSAFT * 1.0e-5, 1.0e-20);
        double rhoStarP = rhoS * sigma3x * volumeSAFT / (volumeSAFT + dV);
        double rhoStarM = rhoS * sigma3x * volumeSAFT / (volumeSAFT - dV);
        double I_P = calcDufalI(Tr, rhoStarP);
        double I_M = calcDufalI(Tr, rhoStarM);
        double dIdRhoP = calcDufalIdRhoStar(Tr, rhoStarP);
        double dIdRhoM = calcDufalIdRhoStar(Tr, rhoStarM);
        double dlnIdV_P = (I_P > 1e-30) ? -(rhoStarP / ((volumeSAFT + dV) * I_P)) * dIdRhoP : 0.0;
        double dlnIdV_M = (I_M > 1e-30) ? -(rhoStarM / ((volumeSAFT - dV) * I_M)) * dIdRhoM : 0.0;
        gcpavvAssoc = (dlnIdV_P - dlnIdV_M) / (2.0 * dV);
        // Third derivative numerically
        double dV2 = Math.max(volumeSAFT * 1.0e-4, 1.0e-18);
        double rhoStarP2 = rhoS * sigma3x * volumeSAFT / (volumeSAFT + dV2);
        double rhoStarM2 = rhoS * sigma3x * volumeSAFT / (volumeSAFT - dV2);
        double I_P2 = calcDufalI(Tr, rhoStarP2);
        double I_M2 = calcDufalI(Tr, rhoStarM2);
        double dIdRhoP2 = calcDufalIdRhoStar(Tr, rhoStarP2);
        double dIdRhoM2 = calcDufalIdRhoStar(Tr, rhoStarM2);
        double dlnIdV_P2 = (I_P2 > 1e-30) ? -(rhoStarP2 / ((volumeSAFT + dV2) * I_P2)) * dIdRhoP2 : 0;
        double dlnIdV_M2 = (I_M2 > 1e-30) ? -(rhoStarM2 / ((volumeSAFT - dV2) * I_M2)) * dIdRhoM2 : 0;
        double gcpavvP = (dlnIdV_P2 - gcpavAssoc) / dV2;
        double gcpavvM = (gcpavAssoc - dlnIdV_M2) / dV2;
        gcpavvvAssoc = (gcpavvP - gcpavvM) / dV2;
    }

    /**
     * Computes the effective association g_Mie as a composition-weighted average over associating component pairs. For
     * pure components, returns g_Mie(sigma; eta, T) directly. Uses the full Mie RDF from Lafitte 2013 Eq. 35 instead of
     * the simple hard-sphere g_HS contact value.
     *
     * @param etaVal packing fraction
     * @return effective g_Mie for association delta computation
     */
    private double calcAssocGMieEffective(double etaVal) {
        if (etaVal < 1.0e-10 || etaVal > 0.55) {
            double om = 1.0 - Math.max(etaVal, 0.0);
            return (1.0 - Math.max(etaVal, 0.0) / 2.0) / (om * om * om);
        }
        double nMoles = getNumberOfMolesInPhase();
        double lnGSum = 0.0;
        double weightSum = 0.0;
        for (int i = 0; i < numberOfComponents; i++) {
            if (!hasAssociationParams(i)) {
                continue;
            }
            ComponentSAFTVRMie ci = (ComponentSAFTVRMie) getComponent(i);
            double xi = ci.getNumberOfMolesInPhase() / nMoles;
            int nSitesI = ci.getNumberOfAssociationSites();
            for (int j = 0; j < numberOfComponents; j++) {
                if (!hasAssociationParams(j)) {
                    continue;
                }
                ComponentSAFTVRMie cj = (ComponentSAFTVRMie) getComponent(j);
                double xj = cj.getNumberOfMolesInPhase() / nMoles;
                int nSitesJ = cj.getNumberOfAssociationSites();
                double weight = xi * nSitesI * xj * nSitesJ;
                if (weight < 1.0e-30) {
                    continue;
                }
                // Cross parameters (same combining rules as dispersion)
                double sigI = ci.getSigmaSAFTi();
                double sigJ = cj.getSigmaSAFTi();
                double sigIJ = (sigI + sigJ) / 2.0;
                double si3 = sigI * sigI * sigI;
                double sj3 = sigJ * sigJ * sigJ;
                double sij3 = sigIJ * sigIJ * sigIJ;
                double epsIJ_k = Math.sqrt(ci.getEpsikSAFT() * cj.getEpsikSAFT()) * Math.sqrt(si3 * sj3) / sij3;
                double lrIJ = 3.0 + Math.sqrt((ci.getLambdaRSAFTVRMie() - 3.0) * (cj.getLambdaRSAFTVRMie() - 3.0));
                double laIJ = 3.0 + Math.sqrt((ci.getLambdaASAFTVRMie() - 3.0) * (cj.getLambdaASAFTVRMie() - 3.0));
                double dIJ = ComponentSAFTVRMie.calcEffectiveDiameter(sigIJ, epsIJ_k, temperature, lrIJ, laIJ);
                double cMieIJ = ComponentSAFTVRMie.calcMiePrefactor(lrIJ, laIJ);
                double x0IJ = (dIJ > 0) ? sigIJ / dIJ : 1.0;
                double betaIJ = epsIJ_k / temperature;
                double zetaStIJ = etaVal * x0IJ * x0IJ * x0IJ;
                double gMieIJ = calcGMie(etaVal, zetaStIJ, lrIJ, laIJ, betaIJ, cMieIJ, x0IJ);
                lnGSum += weight * Math.log(gMieIJ);
                weightSum += weight;
            }
        }
        if (weightSum > 0.0) {
            return Math.exp(lnGSum / weightSum);
        }
        // Fallback to simple HS
        double om = 1.0 - etaVal;
        return (1.0 - etaVal / 2.0) / (om * om * om);
    }

    /**
     * Second derivative of ln(g_HS) with respect to packing fraction eta.
     *
     * @param eta packing fraction
     * @return d2(ln g)/d(eta)2
     */
    private double calcD2LngDeta2(double eta) {
        // ln(g) = ln(2-eta) - ln(2) - 3*ln(1 - eta)
        // d(ln g)/d(eta) = -1/(2-eta) + 3/(1-eta) = (5 - 2*eta)/((2-eta)*(1-eta))
        // d2(ln g)/d(eta)2: numerical for robustness
        double dE = Math.max(Math.abs(eta) * 1.0e-5, 1.0e-12);
        double eP = eta + dE;
        double eM = Math.max(eta - dE, 1.0e-15);
        dE = (eP - eM) / 2.0;
        double fP = (5.0 - 2.0 * eP) / ((2.0 - eP) * (1.0 - eP));
        double fM = (5.0 - 2.0 * eM) / ((2.0 - eM) * (1.0 - eM));
        return (fP - fM) / (2.0 * dE);
    }

    /**
     * Computes the association strength delta for all site-site pairs using Dufal 2015 I polynomial. Association cross
     * parameters: epsilon_HB_ij = (eps_i + eps_j)/2 (CR-1), K_HB_ij = sqrt(K_HB_i * K_HB_j) (geometric mean).
     *
     * <p>
     * Uses delta = (exp(eps_HB/RT) - 1) * NA * K_HB * I(Tr, rho*) where I is the orientationally averaged association
     * kernel from Dufal et al. (2015) Mol. Phys. 113(9-10), 948-984. The pair-specific reduced temperature Tr_ij = T /
     * eps_disp_ij uses the dispersion cross epsilon.
     * </p>
     */
    private void computeDeltaAssoc() {
        if (useASSOC == 0) {
            return;
        }
        double NA = ThermodynamicConstantsInterface.avagadroNumber;
        double RGas = ThermodynamicConstantsInterface.R;
        // Compute segment density and reduced density for I polynomial
        double totalSegMoles = 0.0;
        double sigma3x = 0.0;
        for (int i = 0; i < numberOfComponents; i++) {
            ComponentSAFTVRMie ci = (ComponentSAFTVRMie) getComponent(i);
            double ni = ci.getNumberOfMolesInPhase();
            double mi = ci.getmSAFTi();
            double xSi = ni * mi;
            totalSegMoles += xSi;
            double sigi = ci.getSigmaSAFTi();
            sigma3x += xSi * xSi * sigi * sigi * sigi;
        }
        if (totalSegMoles > 0) {
            sigma3x /= (totalSegMoles * totalSegMoles);
        }
        double rhoS = NA * totalSegMoles / volumeSAFT;
        double rhoStar = rhoS * sigma3x;
        for (int i = 0; i < numberOfComponents; i++) {
            int nSitesI = hasAssociationParams(i) ? getComponent(i).getNumberOfAssociationSites() : 0;
            for (int j = 0; j < numberOfComponents; j++) {
                int nSitesJ = hasAssociationParams(j) ? getComponent(j).getNumberOfAssociationSites() : 0;
                if (nSitesI == 0 || nSitesJ == 0) {
                    continue;
                }
                // Association cross parameters (CR-1 combining rule)
                // J/mol
                double epsHBI = getComponent(i).getAssociationEnergySAFTVRMie();
                double epsHBJ = getComponent(j).getAssociationEnergySAFTVRMie();
                double epsHBIJ = (epsHBI + epsHBJ) / 2.0;
                // K_HB bond volume (m^3); geometric mean for cross
                double khbI = getComponent(i).getAssociationVolumeSAFTVRMie();
                double khbJ = getComponent(j).getAssociationVolumeSAFTVRMie();
                double khbIJ = Math.sqrt(Math.abs(khbI) * Math.abs(khbJ));
                // Per-pair Dufal I using cross dispersion epsilon
                double epsDispI = ((ComponentSAFTVRMie) getComponent(i)).getEpsikSAFT();
                double epsDispJ = ((ComponentSAFTVRMie) getComponent(j)).getEpsikSAFT();
                double epsDispIJ = Math.sqrt(epsDispI * epsDispJ);
                double Tr_ij = temperature / epsDispIJ;
                double I_ij = calcDufalI(Tr_ij, rhoStar);
                // Delta = (exp(eps_HB/RT) - 1) * NA * K_HB * I
                double expTerm = Math.exp(epsHBIJ / (RGas * temperature)) - 1.0;
                double deltaBase = expTerm * NA * khbIJ * I_ij;
                // Temperature derivative: d(delta)/dT = dF/dT * NA * K_HB * I + F * NA * K_HB * dI/dT
                double dExpTermDT = -epsHBIJ / (RGas * temperature * temperature) * Math.exp(epsHBIJ / (RGas * temperature));
                double dIdT_ij = calcDufalIdTr(Tr_ij, rhoStar) / epsDispIJ;
                double deltadTBase = dExpTermDT * NA * khbIJ * I_ij + expTerm * NA * khbIJ * dIdT_ij;
                // Fill global site arrays with scheme indicator
                for (int a = 0; a < nSitesI; a++) {
                    for (int b = 0; b < nSitesJ; b++) {
                        int globalA = siteOffset[i] + a;
                        int globalB = siteOffset[j] + b;
                        deltaAssoc[globalA][globalB] = crossAssocScheme[i][j][a][b] * deltaBase;
                        deltadTAssoc[globalA][globalB] = crossAssocScheme[i][j][a][b] * deltadTBase;
                    }
                }
            }
        }
    }

    /**
     * Solves the association fraction X_A for all sites using successive substitution. X_A = 1 / (1 + (1/V) * sum_j nj *
     * sum_B delta_AB * X_B).
     *
     * @return true if converged
     */
    private boolean solveAssociation() {
        if (useASSOC == 0) {
            return true;
        }
        int maxIter = 500;
        double tol = 1.0e-12;
        for (int iter = 0; iter < maxIter; iter++) {
            double maxChange = 0.0;
            for (int i = 0; i < numberOfComponents; i++) {
                ComponentSAFTVRMie ci = (ComponentSAFTVRMie) getComponent(i);
                int nSitesI = hasAssociationParams(i) ? getComponent(i).getNumberOfAssociationSites() : 0;
                for (int a = 0; a < nSitesI; a++) {
                    double sum = 0.0;
                    for (int j = 0; j < numberOfComponents; j++) {
                        ComponentSAFTVRMie cj = (ComponentSAFTVRMie) getComponent(j);
                        int nSitesJ = hasAssociationParams(j) ? getComponent(j).getNumberOfAssociationSites() : 0;
                        double nj = cj.getNumberOfMolesInPhase();
                        for (int b = 0; b < nSitesJ; b++) {
                            int globalA = siteOffset[i] + a;
                            int globalB = siteOffset[j] + b;
                            sum += nj / volumeSAFT * deltaAssoc[globalA][globalB] * cj.getXsiteAssoc()[b];
                        }
                    }
                    double xNew = 1.0 / (1.0 + sum);
                    double xOld = ci.getXsiteAssoc()[a];
                    maxChange = Math.max(maxChange, Math.abs(xNew - xOld));
                    ci.setXsiteAssoc(a, xNew);
                }
            }
            if (maxChange < tol) {
                return true;
            }
        }
        // Did not converge
        return false;
    }

    /**
     * Calculates hcpatot = sum_i ni * sum_A (1 - X_Ai). Also computes T derivatives.
     */
    private void calcAssocHCPA() {
        if (useASSOC == 0) {
            hcpatot = 0.0;
            hcpatotdT = 0.0;
            hcpatotdTdT = 0.0;
            return;
        }
        hcpatot = 0.0;
        for (int i = 0; i < numberOfComponents; i++) {
            ComponentSAFTVRMie ci = (ComponentSAFTVRMie) getComponent(i);
            int nSites = hasAssociationParams(i) ? getComponent(i).getNumberOfAssociationSites() : 0;
            double ni = ci.getNumberOfMolesInPhase();
            for (int a = 0; a < nSites; a++) {
                hcpatot += ni * (1.0 - ci.getXsiteAssoc()[a]);
            }
        }
        // Temperature derivative of hcpatot: numerical (requires solving X at perturbed T)
        // For now, use analytical approximation through deltadT
        calcHcpatotDerivatives();
    }

    /**
     * Calculates temperature derivatives of hcpatot using perturbation of delta. dh/dT = sum_i ni * sum_A (-dX_A/dT),
     * where the XA T-derivative comes from implicit differentiation of the association equation.
     */
    private void calcHcpatotDerivatives() {
        // Numerical approach: perturb temperature, re-solve XA, take finite difference
        double dT = temperature * 1.0e-6;
        // Save current XA
        double[][] xSave = new double[numberOfComponents][];
        for (int i = 0; i < numberOfComponents; i++) {
            ComponentSAFTVRMie ci = (ComponentSAFTVRMie) getComponent(i);
            int nSites = hasAssociationParams(i) ? getComponent(i).getNumberOfAssociationSites() : 0;
            xSave[i] = new double[nSites];
            for (int a = 0; a < nSites; a++) {
                xSave[i][a] = ci.getXsiteAssoc()[a];
            }
        }
        // Perturb T+ : recompute delta and solve
        double origTemp = temperature;
        temperature = origTemp + dT;
        computeDeltaAssoc();
        solveAssociation();
        double hPlus = 0.0;
        for (int i = 0; i < numberOfComponents; i++) {
            ComponentSAFTVRMie ci = (ComponentSAFTVRMie) getComponent(i);
            int nSites = hasAssociationParams(i) ? getComponent(i).getNumberOfAssociationSites() : 0;
            for (int a = 0; a < nSites; a++) {
                hPlus += ci.getNumberOfMolesInPhase() * (1.0 - ci.getXsiteAssoc()[a]);
            }
        }
        // Restore and perturb T-
        for (int i = 0; i < numberOfComponents; i++) {
            ComponentSAFTVRMie ci = (ComponentSAFTVRMie) getComponent(i);
            for (int a = 0; a < xSave[i].length; a++) {
                ci.setXsiteAssoc(a, xSave[i][a]);
            }
        }
        temperature = origTemp - dT;
        computeDeltaAssoc();
        solveAssociation();
        double hMinus = 0.0;
        for (int i = 0; i < numberOfComponents; i++) {
            ComponentSAFTVRMie ci = (ComponentSAFTVRMie) getComponent(i);
            int nSites = hasAssociationParams(i) ? getComponent(i).getNumberOfAssociationSites() : 0;
            for (int a = 0; a < nSites; a++) {
                hMinus += ci.getNumberOfMolesInPhase() * (1.0 - ci.getXsiteAssoc()[a]);
            }
        }
        hcpatotdT = (hPlus - hMinus) / (2.0 * dT);
        hcpatotdTdT = (hPlus - 2.0 * hcpatot + hMinus) / (dT * dT);
        // Restore original state
        temperature = origTemp;
        computeDeltaAssoc();
        for (int i = 0; i < numberOfComponents; i++) {
            ComponentSAFTVRMie ci = (ComponentSAFTVRMie) getComponent(i);
            for (int a = 0; a < xSave[i].length; a++) {
                ci.setXsiteAssoc(a, xSave[i][a]);
            }
        }
        solveAssociation();
    }

    /**
     * Performs the full association calculation sequence: compute g and its derivatives, compute delta, solve for XA, and
     * compute hcpatot. Called inside the molarVolume solver at each iteration.
     */
    private void solveAssociationFull() {
        if (useASSOC == 0) {
            return;
        }
        initAssocGDerivatives();
        computeDeltaAssoc();
        solveAssociation();
        calcAssocHCPA();
    }

    // ===== Association Helmholtz free energy and derivatives =====
    public double F_ASSOC_SAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_ASSOC_SAFTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_ASSOC_SAFTdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Computes d2F_ASSOC/dV_SI2 numerically via cloned phases. Clones the phase, perturbs molar volume, runs volInit on
     * the clone (which re-solves XA), and takes central difference of F_ASSOC. This avoids corrupting the original phase
     * state.
     */
    private void computeAssocDVDV() {
        double vm = getMolarVolume();
        double dvm = vm * 1.0e-6;
        double n = numberOfMolesInPhase;
        double dVneq = dvm * n;
        double dVSI = dVneq * 1.0e-5;
        double F0 = F_ASSOC_SAFT();
        PhaseSAFTVRMie clonePlus = this.clone();
        clonePlus.setMolarVolume(vm + dvm);
        clonePlus.volInit();
        double FPlus = clonePlus.F_ASSOC_SAFT();
        PhaseSAFTVRMie cloneMinus = this.clone();
        cloneMinus.setMolarVolume(vm - dvm);
        cloneMinus.volInit();
        double FMinus = cloneMinus.F_ASSOC_SAFT();
        // Use fresh F0, not cachedFAssoc, to ensure consistency
        cacheddFAssocDVDV = (FPlus - 2.0 * F0 + FMinus) / (dVSI * dVSI);
        assocDVDVValid = true;
    }

    public double dF_ASSOC_SAFTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_ASSOC_SAFTdTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_ASSOC_SAFTdTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getTotalNumberOfAssociationSites() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getUseASSOC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getHcpatot() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGcpaAssoc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getCrossAssociationScheme(int comp1, int comp2, int site1, int site2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDeltaAssoc(int globalSiteA, int globalSiteB) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getSiteOffset(int compIndex) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ===== Helmholtz free energy and derivatives =====
    @Override
    public double getF() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdVdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double dFdTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ===== Hard-chain contribution =====
    public double F_HC_SAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_HC_SAFTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_HC_SAFTdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_HC_SAFTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_HC_SAFTdTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_HC_SAFTdTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ===== Dispersion contribution (Lafitte 2013) =====
    public double F_DISP_SAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_DISP_SAFTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_DISP_SAFTdVdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_DISP_SAFTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_DISP_SAFTdTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double dF_DISP_SAFTdTdV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ===== Molar volume solver =====
    @Override
    public double molarVolume(double pressure, double temperature, double A, double B, PhaseType pt) throws neqsim.util.exception.IsNaNException, neqsim.util.exception.TooManyIterationsException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ===== Composition helpers =====
    public double calcmSAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcmmin1SAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdSAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcdmeanSAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getdDSAFTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getd2DSAFTdTdT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ===== Legacy / compatibility getters needed by ComponentSAFTVRMie =====
    public double getDSAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDaHSSAFTdN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDgHSSAFTdN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getVolumeSAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getNSAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getmSAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getADispPerComp(int compIndex) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getGhsSAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getAHSSAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMmin1SAFT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getUseHS() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getUseDISP() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getA1Disp() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getA2Disp() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getA3Disp() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDa1DispDeta() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDa2DispDeta() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getDa3DispDeta() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getdDSAFTdTprime(double mi, double di, double nMoles) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // ===== Legacy dispersion getters (stubs for ComponentSAFTVRMie compatibility) =====
    // These are used by ComponentSAFTVRMie.Finit() in the old decomposed derivative approach.
    // With the new Lafitte formulation, dFdN is computed numerically in the component.
    public double getF1dispVolTerm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getF1dispSumTerm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getF2dispSumTerm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcF1dispI1dN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcF1dispI1dm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcF2dispI2dN() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcF2dispI2dm() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getF2dispZHC() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
