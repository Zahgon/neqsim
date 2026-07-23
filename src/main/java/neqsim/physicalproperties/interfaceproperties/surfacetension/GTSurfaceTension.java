/*
 * GTSurfaceTension.java
 *
 * Created on 13. august 2001, 13:14
 */
package neqsim.physicalproperties.interfaceproperties.surfacetension;

import org.apache.commons.math3.ode.nonstiff.DormandPrince54Integrator;
import neqsim.thermo.system.SystemInterface;

/**
 * GTSurfaceTension class. Calculates the surfacetension using the Gradient Theory for mixtures. The method assumes the
 * number of components to be two or more, and that the species set is equal and in the same component order for both
 * phases.
 *
 * <p>
 * Near a fluid-fluid interface, we consider the variation of densities of chemical species, \f$\boldsymbol{n}(z)\f$, as
 * function of position, \f$z\f$, where element \f$k\f$ of the vector \f$\boldsymbol{n}(z)\f$ is the number density of
 * chemical species \f$k\f$ in the mixture. The surface tension is a functional of these densities as explained below.
 *
 * The density profiles near the interface are such that the total Helmholz energy of the system is minimized. The
 * effect of spatial density variations on the Helmholz energy is approximated by a second order Taylor series expansion
 * around the homogeneous fluid of the same composition.
 *
 * \f{equation}{ H=\int_{-\infty}^{\infty} h \, dz=\int_{-\infty}^{\infty} \left( h_0 + \frac{1}{2}\boldsymbol{n_z}^T
 * \boldsymbol{C} \boldsymbol{n_z} \right) dz \f}
 *
 * where \f$z\f$ is the spatial coordinate normal to the interface, \f$h_0\f$ is the Helmholz energy of the homogeneous
 * fluid, \f$\boldsymbol{n_z}=\frac{d\boldsymbol{n}}{dz}\f$ is the local density gradient and the matrix of influence
 * parameters \f$\boldsymbol{C}\f$ is the hessian of \f$h\f$ with respect to \f$\boldsymbol{n_z}\f$. The influence
 * parameters, \f$\boldsymbol{C}\f$, are normally assumed to be very weak functions of composition, often taken as
 * constant through the interface.
 *
 * The integral is at its minimum when the densities satisfy the Euler-Lagrange equation
 *
 * \f{equation}{ \boldsymbol{C}\frac{d^2\boldsymbol{n}}{dz^2} = \mu_0 \left( \boldsymbol{n} \right) - \mu_{\infty}
 * \equiv \Delta \mu \left( \boldsymbol{n} \right) \f}
 *
 * where \f$\mu_0\f$ is the chemical potential of the homogeneous fluid and \f$\mu_{\infty}\f$ is the chemical potential
 * far from the interface (on either side, as the two fluids in contact are assumed to be at equilibrium). Having solved
 * equation for the density profiles, \f$\boldsymbol{n}\left(z\right)\f$, the surface tension can be calculated from:
 * \f{equation}{ \sigma = \int_{-\infty}^{\infty} \boldsymbol{n_z}^T \boldsymbol{C} \boldsymbol{n_z} \, dz \f}
 *
 * The class uses two different methods based on the value of this.useFullGT. If this variable is set to 0, the surface
 * tension is calculated by solving set of differential algebraic equations using the component density of the highest
 * boiling component in the mixture as the integration variable. This method can only be used if the component density
 * varies monotonically over the interface and the binary interaction parameter for the influence parameter is such that
 *
 * \f{equation}{ \begin{cases} \beta_{ij} = 1 &amp; i = j\\ \beta_{ij} = 0 &amp; i\neq j \end{cases} \f}
 *
 * If these conditions are satisfied, this method is robust and has an acceptable numerical cost (order of seconds for
 * calculation).
 *
 * For the general case, where the monotonicity can not be guaranteed or where \f$\beta_{ij}\f$ is nonzero for \f$i\neq
 * j\f$ the full set of equations for the gradient theory must solved in the domain of the interface thickness. This is
 * significantly more numerically intensive but handles the general case. To calculate the surface tension by this
 * method, set the variable this.useFullGT=1
 *
 * @author Olaf Trygve Berglihn olaf.trygve.berglihn@sintef.no
 * @author John C. Morud john.c.morud@sintef.no
 * @version $Id: $Id
 */
public class GTSurfaceTension extends SurfaceTension {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    // 1 will use full gradient theory 0 - will use ODE solver and one component
    int useFullGT = 1;

    // assumed linear
    /**
     * Constructor for GTSurfaceTension.
     */
    public GTSurfaceTension() {
    }

    /**
     * Constructor for GTSurfaceTension.
     *
     * @param system a {@link neqsim.thermo.system.SystemInterface} object
     */
    public GTSurfaceTension(SystemInterface system) {
        super(system);
    }

    @Override
    public double calcSurfaceTension(int interface1, int interface2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double solveWithRefcomp(SystemInterface system, int interface1, int interface2, int refcompIndex) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static double solveFullDensityProfile(SystemInterface system, int interface1, int interface2) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
