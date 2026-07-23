/*
 * EosMixingRuleHandler.java
 *
 * Created on 4. juni 2000, 12:38
 */
package neqsim.thermo.mixingrule;

import java.awt.BorderLayout;
import java.awt.Container;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.component.ComponentEos;
import neqsim.thermo.component.ComponentEosInterface;
import neqsim.thermo.component.ComponentGEInterface;
import neqsim.thermo.phase.PhaseCPAInterface;
import neqsim.thermo.phase.PhaseGE;
import neqsim.thermo.phase.PhaseGENRTLmodifiedHV;
import neqsim.thermo.phase.PhaseGEUnifac;
import neqsim.thermo.phase.PhaseGEUnifacPSRK;
import neqsim.thermo.phase.PhaseGEUnifacUMRPRU;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.phase.PhasePrCPA;
import neqsim.thermo.phase.PhaseSoreideWhitson;
import neqsim.thermo.phase.PhaseSrkCPA;
import neqsim.thermo.phase.PhaseType;
import neqsim.util.ExcludeFromJacocoGeneratedReport;
import neqsim.util.database.NeqSimDataBase;

/**
 * EosMixingRuleHandler class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class EosMixingRuleHandler extends MixingRuleHandler {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(EosMixingRuleHandler.class);

    public String mixingRuleGEModel = "NRTL";

    public double Atot = 0;

    public double Btot = 0;

    public double Ai = 0;

    public double Bi = 0;

    public double A;

    public double B;

    public double[][] intparam;

    public double[][] intparamT;

    public double[][] WSintparam;

    public double[][] intparamij;

    public double[][] intparamji;

    public int[][] intparamTType;

    double[][] HVDij;

    double[][] HVDijT;

    double[][] HValpha;

    double[][] NRTLDij;

    double[][] NRTLDijT;

    double[][] NRTLalpha;

    double[][][] wij;

    int[][] wijCalcOrFitted;

    String[][] classicOrHV;

    String[][] classicOrWS;

    public double nEOSkij = 3.0;

    /**
     * Constant <code>calcEOSInteractionParameters=false</code>.
     */
    public static boolean calcEOSInteractionParameters = false;

    private int bmixType = 0;

    /**
     * Constructor for EosMixingRules.
     */
    public EosMixingRuleHandler() {
        this.mixingRuleName = "no (kij=0)";
    }

    public EosMixingRulesInterface getMixingRule(int mr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public EosMixingRulesInterface getMixingRule(int mr, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public EosMixingRulesInterface resetMixingRule(int i, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Compares two numeric matrices using an absolute tolerance.
     *
     * @param firstMatrix the first matrix to compare, or {@code null}
     * @param secondMatrix the second matrix to compare, or {@code null}
     * @param tolerance the non-negative absolute tolerance for each element
     * @return {@code true} if both matrices have the same shape and all values differ by no more than {@code tolerance}
     */
    private static boolean areMatricesEqual(double[][] firstMatrix, double[][] secondMatrix, double tolerance) {
        if (firstMatrix == secondMatrix) {
            return true;
        }
        if (firstMatrix == null || secondMatrix == null || firstMatrix.length != secondMatrix.length) {
            return false;
        }
        for (int rowIndex = 0; rowIndex < firstMatrix.length; rowIndex++) {
            double[] firstRow = firstMatrix[rowIndex];
            double[] secondRow = secondMatrix[rowIndex];
            if (firstRow == secondRow) {
                continue;
            }
            if (firstRow == null || secondRow == null || firstRow.length != secondRow.length) {
                return false;
            }
            for (int columnIndex = 0; columnIndex < firstRow.length; columnIndex++) {
                if (Math.abs(firstRow[columnIndex] - secondRow[columnIndex]) > tolerance) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Calculates the largest absolute value in a numeric matrix.
     *
     * @param matrix the matrix to scan, or {@code null}
     * @return the maximum absolute value, or {@code 0.0} when the matrix has no values
     */
    private static double maxAbsoluteValue(double[][] matrix) {
        double maximumAbsoluteValue = 0.0;
        if (matrix == null) {
            return maximumAbsoluteValue;
        }
        for (int rowIndex = 0; rowIndex < matrix.length; rowIndex++) {
            double[] row = matrix[rowIndex];
            if (row == null) {
                continue;
            }
            for (int columnIndex = 0; columnIndex < row.length; columnIndex++) {
                maximumAbsoluteValue = Math.max(maximumAbsoluteValue, Math.abs(row[columnIndex]));
            }
        }
        return maximumAbsoluteValue;
    }

    @Override
    public EosMixingRuleHandler clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public class ClassicVdW implements EosMixingRulesInterface {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1000;

        @Override
        public String getName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public PhaseInterface getGEPhase() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setMixingRuleGEModel(java.lang.String GEmodel) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double getBinaryInteractionParameter(int i, int j) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double[][] getBinaryInteractionParameters() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void prettyPrintKij() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double getBinaryInteractionParameterT1(int i, int j) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public int getBmixType() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setBmixType(int bmixType2) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getbij(ComponentEosInterface compi, ComponentEosInterface compj) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setBinaryInteractionParameter(int i, int j, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setBinaryInteractionParameterij(int i, int j, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setBinaryInteractionParameterji(int i, int j, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setBinaryInteractionParameterT1(int i, int j, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setCalcEOSInteractionParameters(boolean CalcEOSInteractionParameters2) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setnEOSkij(double n) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getA() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getB() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcA(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcB(PhaseInterface phase, double T, double P, int n) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcBi(int i, PhaseInterface phase, double T, double P, int n) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double calcBFull(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcAi(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double calcBiFull(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double calcBi2(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcBij(int compNumb, int compNumbj, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcAiT(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcAij(int compNumb, int compNumbj, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcAT(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcATT(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public ClassicVdW clone() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public boolean equals(Object obj) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    public class ClassicSRK extends ClassicVdW {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1000;

        public double getkij(double temp, int i, int j) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcA(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcAi(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        // public double calcBi(int compNumb, PhaseInterface phase, double temperature,
        // double pressure, int numbcomp){
        // double Bi=0.0;
        // ComponentEosInterface[] compArray = (ComponentEosInterface[])
        // phase.getcomponentArray();
        // for (int j=0;j<numbcomp;j++){
        // Bi += compArray[j].getNumberOfMolesInPhase() *
        // (compArray[compNumb].getb()+compArray[j].getb())/2.0;
        // }
        // return (2*Bi-getB())/phase.getNumberOfMolesInPhase();
        // }
        // public double calcBij(int compNumb, int compNumbj, PhaseInterface phase,
        // double temperature, double pressure, int numbcomp){
        // ComponentEosInterface[] compArray = (ComponentEosInterface[])
        // phase.getcomponentArray();
        // double bij = (compArray[compNumb].getb()+compArray[compNumbj].getb())/2.0;
        // return (2*bij-phase.calcBi(compNumb, phase,temperature, pressure,
        // numbcomp)-calcBi(compNumbj, phase,temperature, pressure,
        // numbcomp))/phase.getNumberOfMolesInPhase();
        // }
        @Override
        public double calcAiT(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcAij(int compNumb, int compNumbj, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcAT(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcATT(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public ClassicSRK clone() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    public class ClassicSRKT extends ClassicSRK {

        int type = 0;

        public ClassicSRKT() {
        }

        public ClassicSRKT(int type) {
            this.type = type;
        }

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1000;

        @Override
        public double getkij(double temperature, int i, int j) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getkijdT(double temperature, int i, int j) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getkijdTdT(double temperature, int i, int j) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcAiT(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double calcAiTT(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcATT(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public ClassicSRKT clone() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    public class ClassicSRKT2x extends ClassicSRKT2 {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1000;

        public double getkij(PhaseInterface phase, double temperature, int i, int j) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getkijdn(int k, PhaseInterface phase, double temperature, int i, int j) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getkijdndn(int k, int l, PhaseInterface phase, double temperature, int i, int j) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcA(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcAi(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcAij(int compNumb, int compNumbj, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcAiT(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    public class ClassicSRKT2 extends ClassicSRKT {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1000;

        @Override
        public double getkij(double temperature, int i, int j) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double getkijdT(double temperature, int i, int j) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double getkijdTdT(double temperature, int i, int j) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public ClassicSRKT clone() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    public class WhitsonSoreideMixingRule extends ClassicSRK {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1000;

        public double getkijWhitsonSoreideAqueous(ComponentEosInterface[] compArray, double salinityConcentration, double temperature, int i, int j) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcA(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcAi(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcAiT(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcAij(int compNumb, int compNumbj, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcAT(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcATT(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    public class SRKHuronVidal extends ClassicSRK implements HVMixingRulesInterface {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1000;

        PhaseInterface orgPhase;

        PhaseGENRTLmodifiedHV gePhase;

        double hwfc = 0;

        // double[][] HValpha, HVgij;
        public SRKHuronVidal(PhaseInterface phase, double[][] HValpha, double[][] HVDij, String[][] mixRule) {
            ComponentEosInterface[] compArray = (ComponentEosInterface[]) phase.getcomponentArray();
            this.orgPhase = phase;
            hwfc = 1.0 / (compArray[0].getDeltaEosParameters()[1] - compArray[0].getDeltaEosParameters()[0]) * Math.log((1.0 + compArray[0].getDeltaEosParameters()[1]) / (1.0 + compArray[0].getDeltaEosParameters()[0]));
            gePhase = new PhaseGENRTLmodifiedHV(orgPhase, HValpha, HVDij, mixRule, intparam);
            gePhase.getExcessGibbsEnergy(phase, phase.getNumberOfComponents(), phase.getTemperature(), phase.getPressure(), PhaseType.GAS);
            gePhase.setProperties(phase);
        }

        public SRKHuronVidal(PhaseInterface phase, double[][] HValpha, double[][] HVDij, double[][] HVDijT, String[][] mixRule) {
            ComponentEosInterface[] compArray = (ComponentEosInterface[]) phase.getcomponentArray();
            this.orgPhase = phase;
            hwfc = 1.0 / (compArray[0].getDeltaEosParameters()[1] - compArray[0].getDeltaEosParameters()[0]) * Math.log((1.0 + compArray[0].getDeltaEosParameters()[1]) / (1.0 + compArray[0].getDeltaEosParameters()[0]));
            gePhase = new PhaseGENRTLmodifiedHV(orgPhase, HValpha, HVDij, HVDijT, mixRule, intparam);
            gePhase.getExcessGibbsEnergy(phase, phase.getNumberOfComponents(), phase.getTemperature(), phase.getPressure(), PhaseType.GAS);
            gePhase.setProperties(phase);
        }

        @Override
        public void setHVDijParameter(int i, int j, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double getHVDijParameter(int i, int j) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setHVDijTParameter(int i, int j, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double getHVDijTParameter(int i, int j) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setHValphaParameter(int i, int j, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double getHValphaParameter(int i, int j) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setClassicOrHV(int i, int j, String type) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double getKijWongSandler(int i, int j) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setKijWongSandler(int i, int j, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcA(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcAi(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcAiT(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcAT(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcAij(int compNumb, int compNumbj, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public boolean equals(Object obj) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    public class SRKHuronVidal2 extends ClassicSRK implements HVMixingRulesInterface {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1000;

        PhaseInterface orgPhase;

        PhaseGE gePhase;

        double Q = 0;

        double QT = 0;

        double DDE2;

        double alpha_mix = 0;

        double dadt = 0;

        double b_mix = 0;

        double dbdt = 0;

        double bdert = 0;

        double d2adt2 = 0;

        double d2bdt2 = 0;

        double[] ader;

        double[] adert;

        double[] qf1;

        double[] d2qp;

        double[] qPure;

        double[] qPuredT;

        double[] qPuredTdT;

        double[][] ad2;

        double[][] qf2;

        double[][] qft;

        double[][] bd2;

        double hwfc = 0;

        double gex = 0;

        double[] oneSubAlf;

        double[] abf;

        double[] bc;

        double[] abft2;

        double[] abft;

        double[] QFTD;

        double[] BDER;

        double[] BDERT;

        /**
         * Constructor for SRKHuronVidal2.
         *
         * @param phase the phase interface
         * @param HValpha the HV alpha parameter matrix
         * @param HVDij the HV Dij parameter matrix
         * @param mixRule the mixing rule matrix
         */
        public SRKHuronVidal2(PhaseInterface phase, double[][] HValpha, double[][] HVDij, String[][] mixRule) {
            this.orgPhase = phase;
            if (mixingRuleGEModel.equals("NRTL")) {
                gePhase = new PhaseGENRTLmodifiedHV(orgPhase, HValpha, HVDij, mixRule, intparam);
            } else if (mixingRuleGEModel.equals("NRTL_HV")) {
                gePhase = new PhaseGENRTLmodifiedHV(orgPhase, HValpha, HVDij, mixRule, intparam);
            } else if (mixingRuleGEModel.equals("UNIQUAQ")) {
                gePhase = new PhaseGENRTLmodifiedHV(orgPhase, HValpha, HVDij, mixRule, intparam);
            } else if (mixingRuleGEModel.equals("UNIFAC")) {
                gePhase = new PhaseGEUnifac(orgPhase, HValpha, HVDij, mixRule, intparam);
            } else if (mixingRuleGEModel.equals("UNIFAC_PSRK")) {
                gePhase = new PhaseGEUnifacPSRK(orgPhase, HValpha, HVDij, mixRule, intparam);
            } else if (mixingRuleGEModel.equals("UNIFAC_UMRPRU")) {
                gePhase = new PhaseGEUnifacUMRPRU(orgPhase, HValpha, HVDij, mixRule, intparam);
            } else {
                gePhase = new PhaseGEUnifac(orgPhase, HValpha, HVDij, mixRule, intparam);
            }
            gePhase.init(phase.getNumberOfMolesInPhase(), phase.getNumberOfComponents(), 0, phase.getType(), phase.getBeta());
            gePhase.setProperties(phase);
        }

        public SRKHuronVidal2(PhaseInterface phase, double[][] HValpha, double[][] HVDij, double[][] HVDijT, String[][] mixRule) {
            this.orgPhase = phase;
            if (mixingRuleGEModel.equals("NRTL")) {
                gePhase = new PhaseGENRTLmodifiedHV(orgPhase, HValpha, HVDij, HVDijT, mixRule, intparam);
            } else if (mixingRuleGEModel.equals("NRTL_HV")) {
                gePhase = new PhaseGENRTLmodifiedHV(orgPhase, HValpha, HVDij, mixRule, intparam);
            } else if (mixingRuleGEModel.equals("UNIQUAQ")) {
                gePhase = new PhaseGENRTLmodifiedHV(orgPhase, HValpha, HVDij, HVDijT, mixRule, intparam);
            } else if (mixingRuleGEModel.equals("UNIFAC")) {
                gePhase = new PhaseGEUnifac(orgPhase, HValpha, HVDij, mixRule, intparam);
            } else if (mixingRuleGEModel.equals("UNIFAC_PSRK")) {
                gePhase = new PhaseGEUnifacPSRK(orgPhase, HValpha, HVDij, mixRule, intparam);
            } else if (mixingRuleGEModel.equals("UNIFAC_UMRPRU")) {
                gePhase = new PhaseGEUnifacUMRPRU(orgPhase, HValpha, HVDij, mixRule, intparam);
            } else {
                gePhase = new PhaseGEUnifac(orgPhase, HValpha, HVDij, mixRule, intparam);
            }
            gePhase.setProperties(phase);
            // gePhase.init(phase.getNumberOfMolesInPhase() ,
            // phase.getNumberOfComponents(),0,phase.getType(),phase.getBeta());
        }

        public void init(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public PhaseInterface getGEPhase() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setHVDijParameter(int i, int j, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double getHVDijParameter(int i, int j) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setHVDijTParameter(int i, int j, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double getHVDijTParameter(int i, int j) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setHValphaParameter(int i, int j, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double getHValphaParameter(int i, int j) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setClassicOrHV(int i, int j, String type) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double getKijWongSandler(int i, int j) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setKijWongSandler(int i, int j, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcA(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcAi(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcAij(int compNumb, int compNumbj, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcAT(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcATT(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcAiT(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    public class WongSandlerMixingRule extends SRKHuronVidal2 {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1000;

        double Q = 0;

        double QT = 0;

        double DDE2;

        double alpha_mix = 0;

        double dadt = 0;

        double b_mix = 0;

        double dbdt = 0;

        double bdert = 0;

        double d2adt2 = 0;

        double d2bdt2 = 0;

        double[] ader;

        double[] adert;

        double[] qf1;

        double[] d2qp;

        double[] qPure;

        double[] qPuredT;

        double[] qPuredTdT;

        double[][] ad2;

        double[][] qf2;

        double[][] qft;

        double[][] bd2;

        double hwfc = 0;

        double gex = 0;

        double hex = 0;

        double cpex = 0;

        double[] oneSubAlf;

        double[] abf;

        double[] bc;

        double[] abft2;

        double[] abft;

        double[] QFTD;

        double[] BDER;

        double[] BDERT;

        public WongSandlerMixingRule(PhaseInterface phase, double[][] WSalpha, double[][] WSDij, String[][] mixRule) {
            super(phase, WSalpha, WSDij, mixRule);
        }

        public WongSandlerMixingRule(PhaseInterface phase, double[][] WSalpha, double[][] WSDij, double[][] WSDijT, String[][] mixRule) {
            super(phase, WSalpha, WSDij, WSDijT, mixRule);
        }

        @Override
        public void init(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcA(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcAi(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcAT(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcATT(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcAiT(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcAij(int compNumb, int compNumbj, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcB(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcBi(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double calcBT(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double calcBTT(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double calcBiT(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcBij(int compNumb, int compNumbj, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    public class ElectrolyteMixRule implements ElectrolyteMixingRulesInterface {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1000;

        /**
         * Flag to enable predictive descriptor-based Wij model. When true, uses solvent dielectric constant to compute Wij
         * parameters universally. When false (default), uses solvent-specific fitted parameter tables.
         */
        private boolean usePredictiveModel = false;

        @Override
        public String getName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public ElectrolyteMixRule(PhaseInterface phase) {
            calcWij(phase);
        }

        public void setUsePredictiveModel(boolean usePredictive) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public boolean isUsePredictiveModel() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void calcWij(PhaseInterface phase) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcWij(int compNumbi, int compNumj, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setWijParameter(int i, int j, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double getWijParameter(int i, int j) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setWijT1Parameter(int i, int j, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double gettWijT1Parameter(int i, int j) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setWijT2Parameter(int i, int j, double value) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double gettWijT2Parameter(int i, int j) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double getWij(int i, int j, double temperature) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double getWijT(int i, int j, double temperature) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double getWijTT(int i, int j, double temperature) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcW(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcWi(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcWiT(int compNumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcWT(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcWTT(PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    public ElectrolyteMixingRulesInterface getElectrolyteMixingRule(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public boolean isCalcEOSInteractionParameters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setCalcEOSInteractionParameters(boolean CalcEOSInteractionParameters2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public java.lang.String getMixingRuleName() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMixingRuleName(java.lang.String mixingRuleName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setMixingRuleGEModel(java.lang.String GEmodel) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getSRKbinaryInteractionParameters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getHVDij() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getHValpha() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getHVDijT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getNRTLDij() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getNRTLalpha() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getNRTLDijT() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getWSintparam() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public java.lang.String[][] getClassicOrHV() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public java.lang.String[][] getClassicOrWS() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public void displayInteractionCoefficients(String intType, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean equals(Object obj) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
