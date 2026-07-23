/*
 * =============== JFreeChart Demo =============== Version 1.4; (C) Copyright 2000, Simba Management
 * Limited; Contact: David Gilbert (david.gilbert@bigfoot.com);
 *
 * This program is free software; you can redistribute it and/or modify it under the terms of the
 * GNU General Public License as published by the Free Software Foundation; either version 2 of the
 * License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without
 * even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along with this program; if
 * not, write to the Free Software Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA
 * 02111-1307, USA.
 */
package neqsim.datapresentation;

/**
 * A dummy data source for an XY plot.
 *
 * <p>
 * Note that the aim of this class is to create a self-contained data source for demo purposes - it is NOT intended to
 * show how you should go about writing your own data sources.
 * </p>
 *
 * @author Even Solbraa
 */
public class SampleXYDataSource {

    double[][] points;

    int numberOfSeries;

    int[] items = new int[10];

    String[] seriesName;

    /**
     * Constructor for SampleXYDataSource.
     *
     * @param p an array of type double
     * @param name an array of {@link java.lang.String} objects
     * @param title a {@link java.lang.String} object
     * @param xaxis a {@link java.lang.String} object
     * @param yaxsis a {@link java.lang.String} object
     */
    public SampleXYDataSource(double[][] p, String[] name, String title, String xaxis, String yaxsis) {
        // items = p[0].length;
        numberOfSeries = p.length / 2;
        for (int i = 0; i < numberOfSeries; i++) {
            items[i] = p[i * 2].length;
            System.out.println("items =" + items[i]);
        }
        System.out.println("series =" + numberOfSeries);
        seriesName = name;
        points = p;
    }

    public int getItemCount(int series) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getSeriesCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public String getSeriesName(int series) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Number getXValue(int series, int item) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public Number getYValue(int series, int item) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
