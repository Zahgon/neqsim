package neqsim.blackoil;

import java.io.Serializable;

/**
 * Core Black-Oil flash calculator. Temperature dependence is assumed to be captured by the PVT table (single Tref)
 * unless you extend it.
 *
 * @author esol
 * @version 1.0
 */
public final class BlackOilFlash implements Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000L;

    private final BlackOilPVTTable pvt;

    /* Density oil at standard conditions (kg/m3) */
    private final double rho_o_sc;

    /* Density gas at standard conditions (kg/m3) */
    private final double rho_g_sc;

    /* Density water at standard conditions (kg/m3) */
    private final double rho_w_sc;

    /**
     * Constructor for BlackOilFlash.
     *
     * @param pvt a {@link neqsim.blackoil.BlackOilPVTTable} object
     * @param rho_o_sc density of oil at standard conditions (kg/m3)
     * @param rho_g_sc density of gas at standard conditions (kg/m3)
     * @param rho_w_sc density of water at standard conditions (kg/m3)
     */
    public BlackOilFlash(BlackOilPVTTable pvt, double rho_o_sc, double rho_g_sc, double rho_w_sc) {
        this.pvt = pvt;
        this.rho_o_sc = rho_o_sc;
        this.rho_g_sc = rho_g_sc;
        this.rho_w_sc = rho_w_sc;
    }

    public BlackOilFlashResult flash(double P, double T, double Otot_std, double Gtot_std, double W_std) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
