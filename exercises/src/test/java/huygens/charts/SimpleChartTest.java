package huygens.charts;

import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SimpleChartTest {

    @Test
    public void testPointsWithTheSameNameBecomeOneLine() {
        SimpleChart chart = new SimpleChart("Test");
        chart.setXAxis("People");
        chart.addPoint("Line", 2, 5);
        chart.addPoint("Line", 1, 7);
        chart.addPoint("Dot", 3, 3);

        XYPlot plot = chart.createChart().getXYPlot();
        assertEquals("People", plot.getDomainAxis().getLabel());
        assertEquals(2, plot.getDataset().getSeriesCount());
        assertEquals(2, plot.getDataset().getItemCount(0));
        assertEquals(1, plot.getDataset().getXValue(0, 1));
        assertEquals(7, plot.getDataset().getYValue(0, 1));
    }

    @Test
    public void testOnePointIsADot() {
        SimpleChart chart = new SimpleChart("Test");
        chart.addPoint("Line", 1, 1);
        chart.addPoint("Line", 2, 2);
        chart.addPoint("Dot", 3, 3);

        XYLineAndShapeRenderer renderer = (XYLineAndShapeRenderer) chart.createChart().getXYPlot().getRenderer();
        assertFalse(renderer.getSeriesShapesVisible(0));
        assertTrue(renderer.getSeriesShapesVisible(1));
    }
}
