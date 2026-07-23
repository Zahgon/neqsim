/*
 * CPAMixingRuleHandler.java
 *
 * Created on 4. juni 2000, 12:38
 */
package neqsim.thermo.mixingrule;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.component.ComponentEosInterface;
import neqsim.thermo.component.ComponentSrkCPA;
import neqsim.thermo.phase.PhaseCPAInterface;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.util.database.NeqSimDataBase;

/**
 * CPAMixingRules class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class CPAMixingRuleHandler extends MixingRuleHandler {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(CPAMixingRuleHandler.class);

    // 0- ER - 1 - CR1
    int[][] assosSchemeType = null;

    double[][] cpaBetaCross = null;

    double[][] cpaEpsCross = null;

    final int[] charge4C = { 1, 1, -1, -1 };

    final int[] charge1A = { -1 };

    final int[] charge2A = { -1, -1 };

    final int[] charge2B = { 1, -1 };

    /**
     * Constructor for CPAMixingRules.
     */
    public CPAMixingRuleHandler() {
        this.mixingRuleName = "CPA_Radoch";
    }

    public CPAMixingRulesInterface getMixingRule(MixingRuleTypeInterface mr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CPAMixingRulesInterface getMixingRule(int mr) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public CPAMixingRulesInterface getMixingRule(int mr, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public MixingRulesInterface resetMixingRule(int i, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public CPAMixingRuleHandler clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public abstract class CPA_Radoch_base implements CPAMixingRulesInterface {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1000;

        double eps = 12000.76;

        double beta = 0.03;

        protected double[][] epsab = { { 0, eps, eps, eps }, { eps, 0, eps, eps }, { eps, eps, 0, eps }, { eps, eps, eps, 0 } };

        protected double[][] betamat = { { 0, beta, beta, beta }, { beta, 0, beta, beta }, { beta, beta, 0, beta }, { beta, beta, beta, 0 } };

        public double calcXi(int siteNumber, int compnumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcXi(int[][][] assosScheme, int[][][][] assosScheme2, int siteNumber, int compnumb, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcDelta(int siteNumber1, int siteNumber2, int compnumb1, int compnumb2, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcDeltaNog(int siteNumber1, int siteNumber2, int compnumb1, int compnumb2, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcDeltadN(int derivativeComp, int siteNumber1, int siteNumber2, int compnumb1, int compnumb2, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcDeltadT(int siteNumber1, int siteNumber2, int compnumb1, int compnumb2, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcDeltadV(int siteNumber1, int siteNumber2, int compnumb1, int compnumb2, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcDeltadTdT(int siteNumber1, int siteNumber2, int compnumb1, int compnumb2, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcDeltadTdV(int siteNumber1, int siteNumber2, int compnumb1, int compnumb2, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    public class CPA_Radoch extends CPA_Radoch_base {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1000;

        @Override
        public String getName() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCrossAssociationEnergy(int compnumb1, int compnumb2, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCrossAssociationVolume(int compnumb1, int compnumb2, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcDelta(int siteNumber1, int siteNumber2, int compnumb1, int compnumb2, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double calcDelta(int compnumb1, int compnumb2, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcDeltaNog(int siteNumber1, int siteNumber2, int compnumb1, int compnumb2, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcDeltadN(int derivativeComp, int siteNumber1, int siteNumber2, int compnumb1, int compnumb2, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcDeltadT(int siteNumber1, int siteNumber2, int compnumb1, int compnumb2, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcDeltadV(int siteNumber1, int siteNumber2, int compnumb1, int compnumb2, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcDeltadTdV(int siteNumber1, int siteNumber2, int compnumb1, int compnumb2, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcDeltadTdT(int siteNumber1, int siteNumber2, int compnumb1, int compnumb2, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
        // public double calcXi(int siteNumber, int compnumb, PhaseInterface phase,
        // double temperature, double pressure, int numbcomp) {
        // //System.out.println("scheme " +
        // phase.getComponent(compnumb).getAssociationScheme());
        // double Xi=0.0;
        // double temp=0.0, temp2=0.0;
        // try{
        // for(int i=0;i<phase.getNumberOfComponents();i++){
        // temp2=0.0;
        // assosScheme = setAssociationScheme(i,phase);
        // for(int j=0;j<phase.getComponent(i).getNumberOfAssociationSites();j++){
        // double delatSite = 0.0;
        // // if(assosScheme[siteNumber][j]==0 && compnumb==i && compnumb==i){}
        // if(compnumb==i){
        // delatSite = assosScheme[siteNumber][j]*calcDelta(siteNumber,j,
        // compnumb,i,phase,temperature,pressure,numbcomp);
        // } else{
        // assosScheme2= setCrossAssociationScheme(compnumb,i,phase);
        // // elloit rule
        // if(crossAccociationScheme==0){
        // double sum1 =1.0,sum2=1.0;
        // sum1 = assosScheme2[siteNumber][j]*calcDelta(siteNumber,j,
        // i,i,phase,temperature,pressure,numbcomp);
        // sum2 = assosScheme2[siteNumber][j]*calcDelta(siteNumber,j,
        // compnumb,compnumb,phase,temperature,pressure,numbcomp);
        // delatSite = Math.sqrt(sum1*sum2);
        // }
        // // CR-1
        // else if(crossAccociationScheme==1){
        // delatSite = assosScheme2[siteNumber][j]*calcDelta(siteNumber,j,
        // compnumb,i,phase,temperature,pressure,numbcomp);
        // } else{
        // System.out.println("invalid crossassociation scheme..");
        // }
        // }
        // temp2
        // +=((ComponentCPAInterface)phase.getComponent(i)).getXsite()[j]*delatSite;
        // }
        // temp +=phase.getComponent(i).getNumberOfMolesInPhase()*temp2;
        // }
        // Xi = 1.0/(1.0+1.0/phase.getTotalVolume()*temp);
        // } catch(Exception ex){
        // logger.error(ex.getMessage(), ex);
        // }
        // return Xi;
        // }
    }

    public class PCSAFTa_Radoch extends CPA_Radoch {

        /**
         * Serialization version UID.
         */
        private static final long serialVersionUID = 1000;

        public double getCrossAssociationEnergy(int siteNumber1, int siteNumber2, int compnumb1, int compnumb2, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public double getCrossAssociationVolume(int siteNumber1, int siteNumber2, int compnumb1, int compnumb2, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public double calcDelta(int siteNumber1, int siteNumber2, int compnumb1, int compnumb2, PhaseInterface phase, double temperature, double pressure, int numbcomp) {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    public int[][] setAssociationScheme(int compnumb, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int[][] setCrossAssociationScheme(int compnumb, int compnumb2, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int[][] getInteractionMatrix(int[] comp1Scheme, int[] comp2Scheme) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
