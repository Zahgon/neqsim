/*
 * InterfaceProperties.java
 *
 * Created on 13. august 2001, 13:12
 */
package neqsim.physicalproperties.interfaceproperties;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.physicalproperties.interfaceproperties.solidadsorption.AdsorptionInterface;
import neqsim.physicalproperties.interfaceproperties.solidadsorption.BETAdsorption;
import neqsim.physicalproperties.interfaceproperties.solidadsorption.FreundlichAdsorption;
import neqsim.physicalproperties.interfaceproperties.solidadsorption.IsothermType;
import neqsim.physicalproperties.interfaceproperties.solidadsorption.LangmuirAdsorption;
import neqsim.physicalproperties.interfaceproperties.solidadsorption.PotentialTheoryAdsorption;
import neqsim.physicalproperties.interfaceproperties.solidadsorption.SipsAdsorption;
import neqsim.physicalproperties.interfaceproperties.surfacetension.CDFTSurfaceTension;
import neqsim.physicalproperties.interfaceproperties.surfacetension.FirozabadiRamleyInterfaceTension;
import neqsim.physicalproperties.interfaceproperties.surfacetension.GTSurfaceTension;
import neqsim.physicalproperties.interfaceproperties.surfacetension.GTSurfaceTensionSimple;
import neqsim.physicalproperties.interfaceproperties.surfacetension.LGTSurfaceTension;
import neqsim.physicalproperties.interfaceproperties.surfacetension.ParachorSurfaceTension;
import neqsim.physicalproperties.interfaceproperties.surfacetension.SurfaceTensionInterface;
import neqsim.thermo.phase.PhaseType;
import neqsim.thermo.system.SystemInterface;

/**
 * InterfaceProperties class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class InterfaceProperties implements InterphasePropertiesInterface, java.io.Serializable {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(InterfaceProperties.class);

    SystemInterface system;

    SurfaceTensionInterface gasLiquidSurfaceTensionCalc = null;

    SurfaceTensionInterface gasAqueousSurfaceTensionCalc = null;

    SurfaceTensionInterface liquidLiquidSurfaceTensionCalc = null;

    private AdsorptionInterface[] adsorptionCalc;

    double[] surfaceTension;

    int numberOfInterfaces = 1;

    private int interfacialTensionModel = 0;

    /**
     * Constructor for InterfaceProperties.
     */
    public InterfaceProperties() {
    }

    /**
     * Constructor for InterfaceProperties.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public InterfaceProperties(SystemInterface system) {
        numberOfInterfaces = system.getNumberOfPhases() - 1;
        this.system = system;
        // gasLiquidSurfaceTensionCalc = new ParachorSurfaceTension(system);
        // gasAqueousSurfaceTensionCalc = new ParachorSurfaceTension(system);
        // liquidLiquidSurfaceTensionCalc = new
        // FirozabadiRamleyInterfaceTension(system);
    }

    @Override
    public InterfaceProperties clone() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init(SystemInterface system) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void init() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initAdsorption() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void initAdsorption(IsothermType type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Create an adsorption model instance for the given isotherm type.
     *
     * @param type the isotherm type
     * @return a new adsorption model instance
     */
    private AdsorptionInterface createAdsorptionModel(IsothermType type) {
        switch(type) {
            case LANGMUIR:
            case EXTENDED_LANGMUIR:
                return new LangmuirAdsorption(system);
            case BET:
                return new BETAdsorption(system);
            case FREUNDLICH:
                return new FreundlichAdsorption(system);
            case SIPS:
                return new SipsAdsorption(system);
            case DRA:
            default:
                return new PotentialTheoryAdsorption(system);
        }
    }

    @Override
    public void setSolidAdsorbentMaterial(String material) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void calcAdsorption() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /*
   * public double getSurfaceTension(int numb) { if (numb >= numberOfInterfaces) { return 0.0; } else { return
   * surfaceTension[numb]; } }
   */
    @Override
    public double getSurfaceTension(int numb1, int numb2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // TODO: add unit conversion implementation to interfacial tension
    @Override
    public double getSurfaceTension(int numb1, int numb2, String unit) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public SurfaceTensionInterface getSurfaceTensionModel(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getInterfacialTensionModel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setInterfacialTensionModel(String phase1, String phase2, String model) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setInterfacialTensionModel(int interfacialTensionModel) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public AdsorptionInterface[] getAdsorptionCalc() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public AdsorptionInterface getAdsorptionCalc(String phaseName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setAdsorptionCalc(AdsorptionInterface[] adsorptionCalc) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
