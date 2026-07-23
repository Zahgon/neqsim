package neqsim.thermo.component;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import neqsim.thermo.ThermodynamicConstantsInterface;
import neqsim.thermo.phase.PhaseInterface;
import neqsim.thermo.phase.PhaseType;
import neqsim.util.database.NeqSimDataBase;

/**
 * ComponentHydrate class.
 *
 * @author esol
 * @version $Id: $Id
 */
public class ComponentHydrate extends Component {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(ComponentHydrate.class);

    // double[][] emptyHydrateVapourPressureConstant = {{17.6025820786,
    // -6056.0650578668},{17.332, -6017.6}}; //fitted
    // Sloan (1990)
    double[][] emptyHydrateVapourPressureConstant = { { 17.44, -6003.9 }, { 17.332, -6017.6 } };

    // double[][] emptyHydrateVapourPressureConstant = {{ 17.5061457754,
    // -6030.6886435166},{17.332, -6017.6}}; //fitted (1990)
    int hydrateStructure = 0;

    // [structure][cavitytype]
    double[][] coordNumb = new double[2][2];

    // [structure][cavitytype]
    double[][] cavRadius = new double[2][2];

    // [structure][cavitytype]
    double[][] cavNumb = new double[2][2];

    // [structure][cavitytype]
    double[][] cavprwat = new double[2][2];

    // double[] dGfHydrate = {-236539.2, -235614.0};
    // double[] dHfHydrate = {-292714.5, -292016.0};
    double[] dGfHydrate = { -235557, -235614 };

    double[] dHfHydrate = { -291786, -292016 };

    double[] reffug = new double[neqsim.thermo.ThermodynamicModelSettings.MAX_NUMBER_OF_COMPONENTS];

    private double sphericalCoreRadiusHydrate = 0.0;

    private double lennardJonesEnergyParameterHydrate = 0.0;

    private double lennardJonesMolecularDiameterHydrate = 0.0;

    /**
     * Reference phase containing only this single component, i.e., mixing rules are not relevant.
     */
    PhaseInterface refPhase = null;

    /**
     * Constructor for ComponentHydrate.
     *
     * @param name Name of component.
     * @param moles Total number of moles of component.
     * @param molesInPhase Number of moles in phase.
     * @param compIndex Index number of component in phase object component array.
     */
    public ComponentHydrate(String name, double moles, double molesInPhase, int compIndex) {
        super(name, moles, molesInPhase, compIndex);
        coordNumb[0][0] = 20.0;
        coordNumb[0][1] = 24.0;
        cavRadius[0][0] = 3.95;
        cavRadius[0][1] = 4.33;
        cavNumb[0][0] = 2.0;
        cavNumb[0][1] = 6.0;
        cavprwat[0][0] = 1.0 / 23.0;
        cavprwat[0][1] = 3.0 / 23.0;
        coordNumb[1][0] = 20.0;
        coordNumb[1][1] = 28.0;
        cavRadius[1][0] = 3.91;
        cavRadius[1][1] = 4.73;
        cavNumb[1][0] = 16.0;
        cavNumb[1][1] = 8.0;
        cavprwat[1][0] = 2.0 / 17.0;
        cavprwat[1][1] = 1.0 / 17.0;
        reffug[0] = 10.0;
        reffug[1] = 1.0;
        if (!name.equals("default")) {
            java.sql.ResultSet dataSet = null;
            try (neqsim.util.database.NeqSimDataBase database = new neqsim.util.database.NeqSimDataBase()) {
                try {
                    if (NeqSimDataBase.createTemporaryTables()) {
                        dataSet = database.getResultSet(("SELECT * FROM comptemp WHERE name='" + name + "'"));
                    } else {
                        dataSet = database.getResultSet(("SELECT * FROM comp WHERE name='" + name + "'"));
                    }
                    dataSet.next();
                    dataSet.getString("FORMULA");
                } catch (Exception ex) {
                    dataSet.close();
                    logger.info("no parameters in tempcomp -- trying comp.. " + name);
                    dataSet = database.getResultSet(("SELECT * FROM comp WHERE name='" + name + "'"));
                    dataSet.next();
                }
                // BF
                lennardJonesMolecularDiameterHydrate = Double.parseDouble(dataSet.getString("LJdiameterHYDRATE"));
                lennardJonesEnergyParameterHydrate = Double.parseDouble(dataSet.getString("LJepsHYDRATE"));
                sphericalCoreRadiusHydrate = Double.parseDouble(dataSet.getString("SphericalCoreRadiusHYDRATE"));
            } catch (Exception ex) {
                logger.error("error in comp");
            } finally {
                try {
                    if (dataSet != null) {
                        dataSet.close();
                    }
                } catch (Exception ex) {
                    logger.error("error closing database.....", ex);
                }
            }
        }
    }

    public void readHydrateParameters() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public double fugcoef(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double fugcoef(PhaseInterface phase, int numberOfComps, double temp, double pres) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setHydrateStructure(int structure) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getHydrateStructure() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEmptyHydrateStructureVapourPressure(int type, double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setEmptyHydrateVapourPressureConstant(int hydrateStructure, int parameterNumber, double value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getEmptyHydrateVapourPressureConstant(int hydrateStructure, int parameterNumber) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcChemPotEmpty(PhaseInterface phase, int numberOfComps, double temp, double pres, int hydrateStruct) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcChemPotIdealWater(PhaseInterface phase, int numberOfComps, double temp, double pres, int hydrateStruct) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcYKI(int stucture, int cavityType, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double calcCKI(int stucture, int cavityType, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setRefFug(int compNumbm, double val) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double potIntegral(int stucture, int cavityType, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getPot(double radius, int struccture, int cavityType, PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double delt(double n, double radius, int struccture, int cavityType, ComponentInterface comp) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getDGfHydrate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDGfHydrate(double[] dGfHydrate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDGfHydrate(double dGfHydrate, int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[] getDHfHydrate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDHfHydrate(double dHfHydrate, int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setDHfHydrate(double[] dHfHydrate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getMolarVolumeHydrate(int structure, double temperature) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getSphericalCoreRadiusHydrate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSphericalCoreRadiusHydrate(double sphericalCoreRadiusHydrate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLennardJonesEnergyParameterHydrate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLennardJonesEnergyParameterHydrate(double lennardJonesEnergyParameterHydrate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double getLennardJonesMolecularDiameterHydrate() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setLennardJonesMolecularDiameterHydrate(double lennardJonesMolecularDiameterHydrate) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setSolidRefFluidPhase(PhaseInterface phase) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    // public double dfugdt(PhaseInterface phase, int numberOfComps, double temp,
    // double pres){
    // if(componentName.equals("water")){
    // double solvol =
    // 1.0/getPureComponentSolidDensity(getMeltingPointTemperature())*molarMass;
    // dfugdt =
    // Math.log((getEmptyHydrateStructureVapourPressuredT(hydrateStructure,temp))/pres);
    // } else dfugdt=0;
    // return dfugdt;
    // }
    // public double getEmptyHydrateStructureVapourPressure2(int type, double
    // temperature){
    // double par1_struc1=4.6477;
    // double par2_struc1=-5242.979;
    // double par3_struc1=2.7789;
    // double par4_struc1=-8.7156e-3;
    // if(type==0){
    // return
    // Math.exp(par1_struc1*Math.log(temperature)+par2_struc1/temperature+par3_struc1+par4_struc1*temperature)/1.0e5;
    // }
    // if(type==1){
    // return
    // Math.exp(par1_struc2+par2_struc2/temperature)*ThermodynamicConstantsInterface.referencePressure;
    // } else return 0.0;
    // }
    // public double getEmptyHydrateStructureVapourPressure(int type, double
    // temperature){
    // if(type==0){
    // return
    // Math.exp(par1_struc1+par2_struc1/temperature)*ThermodynamicConstantsInterface.referencePressure;
    // }
    // if(type==1){
    // return
    // Math.exp(par1_struc2+par2_struc2/temperature)*ThermodynamicConstantsInterface.referencePressure;
    // } else return 0.0;
    // }
    // public double getEmptyHydrateStructureVapourPressuredT(int type, double
    // temperature){
    // if(type==0){
    // return
    // -par2_struc1/(temperature*temperature)*Math.exp(par1_struc1+par2_struc1/temperature);
    // }
    // if(type==1){
    // return
    // -par2_struc2/(temperature*temperature)*Math.exp(par1_struc2+par2_struc2/temperature);
    // } else return 0.0;
    // }
    public double getCavprwat(int structure, int cavityType) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public double[][] getCavprwat() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
