/*
 * graph2b.java
 *
 * Created on 17. juni 2000, 17:16
 */
package neqsim.datapresentation.jfreechart;

import java.awt.Color;
import java.awt.image.BufferedImage;
import javax.swing.BorderFactory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.CategoryDataset;
import org.jfree.data.xy.XYDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import neqsim.util.ExcludeFromJacocoGeneratedReport;

/**
 * graph2b class.
 *
 * @author Even Solbraa
 * @version $Id: $Id
 */
public class Graph2b extends javax.swing.JFrame {

    /**
     * Serialization version UID.
     */
    private static final long serialVersionUID = 1000;

    /**
     * Logger object for class.
     */
    static Logger logger = LogManager.getLogger(Graph2b.class);

    XYDataset xyData;

    String titl;

    String xaxtitle;

    String yaxtitle;

    /**
     * Constructor for graph2b.
     */
    public Graph2b() {
        initComponents();
        pack();
    }

    /**
     * Constructor for graph2b.
     *
     * @param points an array of type double
     */
    public Graph2b(double[][] points) {
        String[] seriesNames = new String[points.length];
        for (int i = 0; i < points.length; i++) {
            seriesNames[i] = "";
        }
        String tit = "";
        String xaxis = "";
        String yaxis = "";
        titl = tit;
        xaxtitle = xaxis;
        yaxtitle = yaxis;
        XYSeriesCollection seriesCol = new XYSeriesCollection();
        for (int serLen = 0; serLen < points.length / 2; serLen++) {
            XYSeries series = new XYSeries(seriesNames[serLen]);
            for (int i = 0; i < points[2 * serLen].length; i++) {
                series.add(points[2 * serLen][i], points[2 * serLen + 1][i]);
            }
            seriesCol.addSeries(series);
        }
        chart = ChartFactory.createScatterPlot(tit, xaxtitle, yaxtitle, seriesCol, org.jfree.chart.plot.PlotOrientation.VERTICAL, true, false, false);
        // StandardTitle title = (StandardTitle)chart.getTitle();
        // title.setTitle(titl);
        // chart.setBackgroundPaint(java.awt.P)ackgroundPaint(new GradientPaint(0, 0,
        // Color.white,0, 1000, Color.white));
        // org.jfree.chart.plot.Plot myPlot = chart.getPlot();
        chartPanel4 = new ChartPanel(chart);
        chartPanel4.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4), BorderFactory.createLineBorder(Color.darkGray, 1)));
        initComponents();
        getContentPane().add(chartPanel4, java.awt.BorderLayout.WEST);
        pack();
    }

    /**
     * Constructor for graph2b.
     *
     * @param points an array of type double
     * @param seriesNames an array of {@link java.lang.String} objects
     * @param tit a {@link java.lang.String} object
     * @param xaxis a {@link java.lang.String} object
     * @param yaxis a {@link java.lang.String} object
     */
    public Graph2b(double[][] points, String[] seriesNames, String tit, String xaxis, String yaxis) {
        XYSeriesCollection seriesCol = new XYSeriesCollection();
        for (int serLen = 0; serLen < points.length / 2; serLen++) {
            XYSeries series = new XYSeries(seriesNames[serLen]);
            for (int i = 0; i < points[2 * serLen].length; i++) {
                series.add(points[2 * serLen][i], points[2 * serLen + 1][i]);
                // System.out.println(points[2*serLen][i]+" "+points[2*serLen+1][i]);
            }
            seriesCol.addSeries(series);
        }
        chart = ChartFactory.createScatterPlot(tit, xaxis, yaxis, seriesCol, org.jfree.chart.plot.PlotOrientation.VERTICAL, true, false, false);
        // StandardTitle title = (StandardTitle)chart.getTitle();
        // title.setTitle(titl);
        chart.setBackgroundPaint(Color.white);
        // ChartBackgroundPaint(new GradientPaint(0, 0, Color.white,0, 1000,
        // Color.blue));
        // org.jfree.chart.plot.Plot myPlot = chart.getPlot();
        chartPanel4 = new ChartPanel(chart);
        chartPanel4.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4), BorderFactory.createLineBorder(Color.darkGray, 1)));
        chartPanel4.setBackground(Color.white);
        initComponents();
        getContentPane().add(chartPanel4, java.awt.BorderLayout.WEST);
        pack();
    }

    /**
     * Constructor for graph2b.
     *
     * @param xpoints an array of type double
     * @param points an array of type double
     * @param seriesNames an array of {@link java.lang.String} objects
     * @param tit a {@link java.lang.String} object
     * @param xaxis a {@link java.lang.String} object
     * @param yaxis a {@link java.lang.String} object
     */
    public Graph2b(double[][] xpoints, double[][] points, String[] seriesNames, String tit, String xaxis, String yaxis) {
        XYSeriesCollection seriesCol = new XYSeriesCollection();
        for (int serLen = 0; serLen < points.length; serLen++) {
            XYSeries series = new XYSeries(seriesNames[serLen]);
            for (int i = 0; i < points[serLen].length; i++) {
                series.add(xpoints[serLen][i], points[serLen][i]);
                // System.out.println(points[2*serLen][i]+" "+points[2*serLen+1][i]);
            }
            seriesCol.addSeries(series);
        }
        chart = ChartFactory.createScatterPlot(tit, xaxis, yaxis, seriesCol, org.jfree.chart.plot.PlotOrientation.VERTICAL, true, false, false);
        // StandardTitle title = (StandardTitle)chart.getTitle();
        // title.setTitle(titl);
        chart.setBackgroundPaint(Color.white);
        // ChartBackgroundPaint(new GradientPaint(0, 0, Color.white,0, 1000,
        // Color.blue));
        // org.jfree.chart.plot.Plot myPlot = chart.getPlot();
        chartPanel4 = new ChartPanel(chart);
        chartPanel4.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4), BorderFactory.createLineBorder(Color.darkGray, 1)));
        chartPanel4.setBackground(Color.white);
        initComponents();
        getContentPane().add(chartPanel4, java.awt.BorderLayout.WEST);
        pack();
    }

    public void saveFigure(String fileName) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public BufferedImage getBufferedImage() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * This method is called from within the constructor to initialize the form. WARNING: Do NOT modify this code. The
     * content of this method is always regenerated by the FormEditor.
     */
    private void initComponents() {
        // GEN-BEGIN:initComponents
        jTextPane1 = new javax.swing.JTextPane();
        jPanel1 = new javax.swing.JPanel();
        addWindowListener(new java.awt.event.WindowAdapter() {

            @Override
            public void windowClosing(java.awt.event.WindowEvent evt) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }

            @Override
            public void windowClosed(java.awt.event.WindowEvent evt) {
                throw new UnsupportedOperationException("STUB: not implemented");
            }
        });
        jTextPane1.setFont(new java.awt.Font("Arial", 1, 16));
        jTextPane1.setText("2D-plot");
        jTextPane1.setSelectedTextColor(java.awt.Color.red);
        getContentPane().add(jTextPane1, java.awt.BorderLayout.NORTH);
        getContentPane().add(jPanel1, java.awt.BorderLayout.CENTER);
    }

    // GEN-END:initComponents
    private void exit(java.awt.event.WindowEvent evt) {
        // GEN-FIRST:event_exit
        // Add your handling code here:
    }

    // GEN-LAST:event_exit
    private void buttonclick(java.awt.event.MouseEvent evt) {
        // GEN-FIRST:event_buttonclick
        // Add your handling code here:
        this.setVisible(false);
    }

    // GEN-LAST:event_buttonclick
    public CategoryDataset createCategoryDataSource() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Exit the Application.
     *
     * @param evt The event to exit the form
     */
    private void exitForm(java.awt.event.WindowEvent evt) {
        // GEN-FIRST:event_exitForm
        this.removeAll();
    }

    // GEN-LAST:event_exitForm
    public ChartPanel getChartPanel() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @ExcludeFromJacocoGeneratedReport
    public static void main(String[] args) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public JFreeChart getChart() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setChart(JFreeChart chart) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private CategoryDataset categoryData;

    private JFreeChart chart;

    private ChartPanel chartPanel4;

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextPane jTextPane1;

    private javax.swing.JPanel jPanel1;
    // End of variables declaration//GEN-END:variables
}
