/*
 * GERG2004EOS.java
 *
 * Created on 19. september 2006, 12:18
 */
package neqsim.thermo.util.jni;

import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * GERG2004EOS class.
 *
 * @author ESOL
 * @version $Id: $Id
 */
public class GERG2004EOS {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * POTDX.
     *
     * @param c1 a double
     * @param c2 a double
     * @param c3 a double
     * @param c4 a double
     * @param c5 a double
     * @param c6 a double
     * @param c7 a double
     * @param c8 a double
     * @param c9 a double
     * @param c10 a double
     * @param c11 a double
     * @param c12 a double
     * @param c13 a double
     * @param c14 a double
     * @param c15 a double
     * @param c16 a double
     * @param c17 a double
     * @param c18 a double
     * @param c19 a double
     * @param c20 a double
     * @return a double
     */
    public static native double POTDX(double c1, double c2, double c3, double c4, double c5, double c6, double c7, double c8, double c9, double c10, double c11, double c12, double c13, double c14, double c15, double c16, double c17, double c18, double c19, double c20);

    /**
     * ZOTPX.
     *
     * @param c1 a double
     * @param c2 a double
     * @param c3 a double
     * @param c4 a double
     * @param c5 a double
     * @param c6 a double
     * @param c7 a double
     * @param c8 a double
     * @param c9 a double
     * @param c10 a double
     * @param c11 a double
     * @param c12 a double
     * @param c13 a double
     * @param c14 a double
     * @param c15 a double
     * @param c16 a double
     * @param c17 a double
     * @param c18 a double
     * @param c19 a double
     * @param c20 a double
     * @param IPHASE a int
     * @return a double
     */
    public static native double ZOTPX(double c1, double c2, double c3, double c4, double c5, double c6, double c7, double c8, double c9, double c10, double c11, double c12, double c13, double c14, double c15, double c16, double c17, double c18, double c19, double c20, int IPHASE);

    /**
     * HOTPX.
     *
     * @param c1 a double
     * @param c2 a double
     * @param c3 a double
     * @param c4 a double
     * @param c5 a double
     * @param c6 a double
     * @param c7 a double
     * @param c8 a double
     * @param c9 a double
     * @param c10 a double
     * @param c11 a double
     * @param c12 a double
     * @param c13 a double
     * @param c14 a double
     * @param c15 a double
     * @param c16 a double
     * @param c17 a double
     * @param c18 a double
     * @param c19 a double
     * @param c20 a double
     * @param IPHASE a int
     * @return a double
     */
    public static native double HOTPX(double c1, double c2, double c3, double c4, double c5, double c6, double c7, double c8, double c9, double c10, double c11, double c12, double c13, double c14, double c15, double c16, double c17, double c18, double c19, double c20, int IPHASE);

    /**
     * SOTPX.
     *
     * @param c1 a double
     * @param c2 a double
     * @param c3 a double
     * @param c4 a double
     * @param c5 a double
     * @param c6 a double
     * @param c7 a double
     * @param c8 a double
     * @param c9 a double
     * @param c10 a double
     * @param c11 a double
     * @param c12 a double
     * @param c13 a double
     * @param c14 a double
     * @param c15 a double
     * @param c16 a double
     * @param c17 a double
     * @param c18 a double
     * @param c19 a double
     * @param c20 a double
     * @param IPHASE a int
     * @return a double
     */
    public static native double SOTPX(double c1, double c2, double c3, double c4, double c5, double c6, double c7, double c8, double c9, double c10, double c11, double c12, double c13, double c14, double c15, double c16, double c17, double c18, double c19, double c20, int IPHASE);

    /**
     * CPOTPX.
     *
     * @param c1 a double
     * @param c2 a double
     * @param c3 a double
     * @param c4 a double
     * @param c5 a double
     * @param c6 a double
     * @param c7 a double
     * @param c8 a double
     * @param c9 a double
     * @param c10 a double
     * @param c11 a double
     * @param c12 a double
     * @param c13 a double
     * @param c14 a double
     * @param c15 a double
     * @param c16 a double
     * @param c17 a double
     * @param c18 a double
     * @param c19 a double
     * @param c20 a double
     * @param IPHASE a int
     * @return a double
     */
    public static native double CPOTPX(double c1, double c2, double c3, double c4, double c5, double c6, double c7, double c8, double c9, double c10, double c11, double c12, double c13, double c14, double c15, double c16, double c17, double c18, double c19, double c20, int IPHASE);

    /**
     * WOTPX.
     *
     * @param c1 a double
     * @param c2 a double
     * @param c3 a double
     * @param c4 a double
     * @param c5 a double
     * @param c6 a double
     * @param c7 a double
     * @param c8 a double
     * @param c9 a double
     * @param c10 a double
     * @param c11 a double
     * @param c12 a double
     * @param c13 a double
     * @param c14 a double
     * @param c15 a double
     * @param c16 a double
     * @param c17 a double
     * @param c18 a double
     * @param c19 a double
     * @param c20 a double
     * @param IPHASE a int
     * @return a double
     */
    public static native double WOTPX(double c1, double c2, double c3, double c4, double c5, double c6, double c7, double c8, double c9, double c10, double c11, double c12, double c13, double c14, double c15, double c16, double c17, double c18, double c19, double c20, int IPHASE);

    /**
     * RJTOTPX.
     *
     * @param c1 a double
     * @param c2 a double
     * @param c3 a double
     * @param c4 a double
     * @param c5 a double
     * @param c6 a double
     * @param c7 a double
     * @param c8 a double
     * @param c9 a double
     * @param c10 a double
     * @param c11 a double
     * @param c12 a double
     * @param c13 a double
     * @param c14 a double
     * @param c15 a double
     * @param c16 a double
     * @param c17 a double
     * @param c18 a double
     * @param c19 a double
     * @param c20 a double
     * @param IPHASE a int
     * @return a double
     */
    public static native double RJTOTPX(double c1, double c2, double c3, double c4, double c5, double c6, double c7, double c8, double c9, double c10, double c11, double c12, double c13, double c14, double c15, double c16, double c17, double c18, double c19, double c20, int IPHASE);

    /**
     * GOTPX.
     *
     * @param c1 a double
     * @param c2 a double
     * @param c3 a double
     * @param c4 a double
     * @param c5 a double
     * @param c6 a double
     * @param c7 a double
     * @param c8 a double
     * @param c9 a double
     * @param c10 a double
     * @param c11 a double
     * @param c12 a double
     * @param c13 a double
     * @param c14 a double
     * @param c15 a double
     * @param c16 a double
     * @param c17 a double
     * @param c18 a double
     * @param c19 a double
     * @param c20 a double
     * @param IPHASE a int
     * @return a double
     */
    public static native double GOTPX(double c1, double c2, double c3, double c4, double c5, double c6, double c7, double c8, double c9, double c10, double c11, double c12, double c13, double c14, double c15, double c16, double c17, double c18, double c19, double c20, int IPHASE);

    /**
     * UOTPX.
     *
     * @param c1 a double
     * @param c2 a double
     * @param c3 a double
     * @param c4 a double
     * @param c5 a double
     * @param c6 a double
     * @param c7 a double
     * @param c8 a double
     * @param c9 a double
     * @param c10 a double
     * @param c11 a double
     * @param c12 a double
     * @param c13 a double
     * @param c14 a double
     * @param c15 a double
     * @param c16 a double
     * @param c17 a double
     * @param c18 a double
     * @param c19 a double
     * @param c20 a double
     * @param IPHASE a int
     * @return a double
     */
    public static native double UOTPX(double c1, double c2, double c3, double c4, double c5, double c6, double c7, double c8, double c9, double c10, double c11, double c12, double c13, double c14, double c15, double c16, double c17, double c18, double c19, double c20, int IPHASE);

    /**
     * AOTPX.
     *
     * @param c1 a double
     * @param c2 a double
     * @param c3 a double
     * @param c4 a double
     * @param c5 a double
     * @param c6 a double
     * @param c7 a double
     * @param c8 a double
     * @param c9 a double
     * @param c10 a double
     * @param c11 a double
     * @param c12 a double
     * @param c13 a double
     * @param c14 a double
     * @param c15 a double
     * @param c16 a double
     * @param c17 a double
     * @param c18 a double
     * @param c19 a double
     * @param c20 a double
     * @param IPHASE a int
     * @return a double
     */
    public static native double AOTPX(double c1, double c2, double c3, double c4, double c5, double c6, double c7, double c8, double c9, double c10, double c11, double c12, double c13, double c14, double c15, double c16, double c17, double c18, double c19, double c20, int IPHASE);

    /**
     * SFUGOTPX.
     *
     * @param c1 a double
     * @param c2 a double
     * @param c3 a double
     * @param c4 a double
     * @param c5 a double
     * @param c6 a double
     * @param c7 a double
     * @param c8 a double
     * @param c9 a double
     * @param c10 a double
     * @param c11 a double
     * @param c12 a double
     * @param c13 a double
     * @param c14 a double
     * @param c15 a double
     * @param c16 a double
     * @param c17 a double
     * @param c18 a double
     * @param c19 a double
     * @param c20 a double
     * @param IPHASE a int
     * @return an array of type double
     */
    public static native double[] SFUGOTPX(double c1, double c2, double c3, double c4, double c5, double c6, double c7, double c8, double c9, double c10, double c11, double c12, double c13, double c14, double c15, double c16, double c17, double c18, double c19, double c20, int IPHASE);

    /**
     * SPHIOTPX.
     *
     * @param c1 a double
     * @param c2 a double
     * @param c3 a double
     * @param c4 a double
     * @param c5 a double
     * @param c6 a double
     * @param c7 a double
     * @param c8 a double
     * @param c9 a double
     * @param c10 a double
     * @param c11 a double
     * @param c12 a double
     * @param c13 a double
     * @param c14 a double
     * @param c15 a double
     * @param c16 a double
     * @param c17 a double
     * @param c18 a double
     * @param c19 a double
     * @param c20 a double
     * @param IPHASE a int
     * @return an array of type double
     */
    public static native double[] SPHIOTPX(double c1, double c2, double c3, double c4, double c5, double c6, double c7, double c8, double c9, double c10, double c11, double c12, double c13, double c14, double c15, double c16, double c17, double c18, double c19, double c20, int IPHASE);

    /**
     * CVOTPX.
     *
     * @param c1 a double
     * @param c2 a double
     * @param c3 a double
     * @param c4 a double
     * @param c5 a double
     * @param c6 a double
     * @param c7 a double
     * @param c8 a double
     * @param c9 a double
     * @param c10 a double
     * @param c11 a double
     * @param c12 a double
     * @param c13 a double
     * @param c14 a double
     * @param c15 a double
     * @param c16 a double
     * @param c17 a double
     * @param c18 a double
     * @param c19 a double
     * @param c20 a double
     * @param IPHASE a int
     * @return a double
     */
    public static native double CVOTPX(double c1, double c2, double c3, double c4, double c5, double c6, double c7, double c8, double c9, double c10, double c11, double c12, double c13, double c14, double c15, double c16, double c17, double c18, double c19, double c20, int IPHASE);

    /**
     * SALLOTPX.
     *
     * @param c1 a double
     * @param c2 a double
     * @param c3 a double
     * @param c4 a double
     * @param c5 a double
     * @param c6 a double
     * @param c7 a double
     * @param c8 a double
     * @param c9 a double
     * @param c10 a double
     * @param c11 a double
     * @param c12 a double
     * @param c13 a double
     * @param c14 a double
     * @param c15 a double
     * @param c16 a double
     * @param c17 a double
     * @param c18 a double
     * @param c19 a double
     * @param c20 a double
     * @param IPHASE a int
     * @return an array of type double
     */
    public static native double[] SALLOTPX(double c1, double c2, double c3, double c4, double c5, double c6, double c7, double c8, double c9, double c10, double c11, double c12, double c13, double c14, double c15, double c16, double c17, double c18, double c19, double c20, int IPHASE);

    public String[] nameList = { "methane", "nitrogen", "CO2", "ethane", "propane", "n-butane", "i-butane", "n-pentane", "i-pentane", "n-hexane", "n-heptane", "n-octane", "hydrogen", "oxygen", "CO", "water", "helium", "argon" };

    /**
     * Constructor for GERG2004EOS.
     */
    public GERG2004EOS() {
        // TODO: does not work
        System.loadLibrary("test2");
    }

    @SuppressWarnings("unused")
    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String[] getNameList() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
