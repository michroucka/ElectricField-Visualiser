import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.text.DecimalFormat;

public class DrawingPanel extends JPanel {
    double world_width, world_height, scale;
    int scenario;
    double unit; // amount of pixels representing 1 on x/y-axis
    double C; // size of point charge drawings (1 Coulomb)
    final double epsilon = 8.854 * Math.pow(10, -12); // constant for intensity calculation
    double gridX, gridY;
    private final long startTime = System.currentTimeMillis();
    private PointCharge draggedCharge = null;
    private Point lastMousePosition = null;
    private Point2D.Double secondaryProbe = null;
    private JFreeChart chart;
    private XYSeries series;
    private Timer graphTimer;
    private JFrame currentGraphFrame = null;


    PointCharge[][] scenes = {
            {new PointCharge(0, 0, 1)},
            {new PointCharge(-1, 0, 1), new PointCharge(1, 0, 1)},
            {new PointCharge(-1, 0, -1), new PointCharge(1, 0, 2)},
            {new PointCharge(-1, -1, 1), new PointCharge(1, -1, 2),
                    new PointCharge(1, 1, -3), new PointCharge(-1, 1, -4)},
            {new PointCharge(-1, 0, 1, true, false),
                    new PointCharge(1, 0, 1, true, true),}
    };

    private boolean repaintBackground = true;
    private BufferedImage background;

    public DrawingPanel(int scenario, int gX, int gY) {
        this.setPreferredSize(new Dimension(800, 600));
        world_width = 800;
        world_height = 600;
        this.scenario = scenario;

        if (scenario == 3) unit = 100;
        else unit = 200;
        C = unit / 4;

        if (gX == 0 || gY == 0) {
            this.gridX = unit / 2;
            this.gridY = unit / 2;
        } else {
            this.gridX = gX;
            this.gridY = gY;
        }

        // MouseListener and MouseMotionListener for dragging
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                // Check if any point charge is clicked
                Point p = e.getPoint();
                for (PointCharge charge : scenes[scenario]) {
                    if (isPointInsideCharge(p, charge)) {
                        draggedCharge = charge;
                        lastMousePosition = p;
                        break;
                    }
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                draggedCharge = null; // Stop dragging when the mouse is released
            }


            @Override
            public void mouseClicked(MouseEvent e) {
                Point p = e.getPoint();
                if (e.getClickCount() == 2) { // reset position of charge by double-clicking it
                    for (PointCharge charge : scenes[scenario]) {
                        if (isPointInsideCharge(p, charge)) {
                            charge.reset();
                            repaintBackground = true;
                            break;
                        }
                    }
                } else if (e.getClickCount() == 1) { // add second probe by single clicking
                    boolean inCharge = false;
                    for (PointCharge charge : scenes[scenario]) {
                        if (isPointInsideCharge(p, charge)) {
                            inCharge = true;
                            break;
                        }
                    }
                    if (!inCharge) {
                        double px = (p.getX() - getWidth() / 2.) / (scale * unit);
                        double py = (-p.getY() + getHeight() / 2.) / (scale * unit);
                        if (secondaryProbe == null) {
                            secondaryProbe = new Point2D.Double(px, py);
                            createAndShowGraph();
                            startGraphTimer();
                        } else {
                            secondaryProbe = null;
                            if (graphTimer != null) {
                                graphTimer.stop();
                            }
                        }
                        repaintBackground = true;
                    }
                }
            }
        });

        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (draggedCharge != null) {
                    // Calculate the change in mouse position
                    Point p = e.getPoint();
                    double dx = p.getX() - lastMousePosition.getX();
                    double dy = p.getY() - lastMousePosition.getY();

                    // Update the position of the dragged charge
                    draggedCharge.setX(draggedCharge.getX() + dx / (unit * scale));
                    draggedCharge.setY(draggedCharge.getY() - dy / (unit * scale)); // negative sign for vertical movement

                    lastMousePosition = p;
                    repaintBackground = true; // Repaint the panel to reflect the new charge position
                }
            }
        });

        // mouse wheel listener for resizing charges
        addMouseWheelListener(new MouseAdapter() {
            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                Point p = e.getPoint();
                for (PointCharge charge : scenes[scenario]) {
                    if (isPointInsideCharge(p, charge)) {
                        if (e.getWheelRotation() > 0) {
                            charge.downSize();
                        } else if (e.getWheelRotation() < 0) {
                            charge.upSize();
                        }
                        repaintBackground = true;
                        break;
                    }
                }
                }
        });
    }

    private void createAndShowGraph() {
        if (currentGraphFrame != null) currentGraphFrame.dispose(); // close the old graph window if a new one is created

        series = new XYSeries("Intensity at Probe");

        XYSeriesCollection dataset = new XYSeriesCollection(series);
        chart = ChartFactory.createXYLineChart(
                "Electric Field Intensity Over Time",
                "Time (s)",
                "Intensity (GC)",
                dataset,
                PlotOrientation.VERTICAL, true, true, false
        );

        // Configure the plot and axis
        XYPlot plot = chart.getXYPlot();

        // Configure the Y-axis
        NumberAxis yAxis = (NumberAxis) plot.getRangeAxis();
        yAxis.setAutoRange(true);               // Automatically adjust the range of the Y-axis
        yAxis.setAutoRangeIncludesZero(false);  // Exclude zero from the range

        // Set a small margin around the data range for better readability
        yAxis.setUpperMargin(0.1);  // 10% margin above the maximum value
        yAxis.setLowerMargin(0.1);  // 10% margin below the minimum value

        // round the y-axis label to 2 decimal points
        yAxis.setNumberFormatOverride(new DecimalFormat("#.##"));

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Intensity Graph");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setLayout(new BorderLayout());
            frame.add(new ChartPanel(chart), BorderLayout.CENTER);
            frame.setSize(600, 400);
            frame.setVisible(true);

            // Update the reference to the current graph frame
            currentGraphFrame = frame;

            // Add a window listener to handle closing events
            frame.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    // Set the secondaryProbe to null when the graph window is closed
                    secondaryProbe = null;

                    // Trigger a repaint to reflect changes in the main panel
                    repaintBackground = true;
                    repaint();
                }
            });
        });
    }

    private void startGraphTimer() {
        long graphStartTime = System.currentTimeMillis();

        graphTimer = new Timer(500, e -> { // graph updates every 0.5 second
            if (secondaryProbe == null) {
                graphTimer.stop();
                return;
            }

            double elapsedTime = (System.currentTimeMillis() - graphStartTime) / 1000.0; // in seconds
            Vector intensity = calcIntensity(new Vector(secondaryProbe.getX(), secondaryProbe.getY()), scenes[scenario]);
            double magnitude = Math.sqrt(Math.pow(intensity.getX(), 2) + Math.pow(intensity.getY(), 2)) / Math.pow(10, 9);

            series.add(elapsedTime, magnitude);
        });
        graphTimer.start();
    }

    // Helper method to check if the mouse click is inside a charge's circle
    private boolean isPointInsideCharge(Point p, PointCharge charge) {
        double chargeX = charge.getX() * unit * scale + getWidth() / 2.;
        double chargeY = -charge.getY() * unit * scale + getHeight() / 2.;
        double radius = Math.abs(charge.getSize() * C * scale);

        // Calculate the distance from the mouse click to the center of the charge
        double distance = Math.sqrt(Math.pow(p.getX() - chargeX, 2) + Math.pow(p.getY() - chargeY, 2));

        return distance <= radius;
    }


    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g;

        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2d.translate(this.getWidth() / 2, this.getHeight() / 2); // moves coordinates (0,0) to center of window
        g2d.scale(1, -1); // mirrors the world by the x-axis so coordinates match standard x,y axes directions

        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        double scale_x = this.getWidth() / world_width;
        double scale_y = this.getHeight() / world_height;
        scale = Math.min(scale_x, scale_y);

        if (repaintBackground || scenario == 4) {
            background = new BufferedImage(this.getWidth(), this.getHeight(), BufferedImage.TYPE_INT_ARGB);
            Graphics2D bgG = background.createGraphics();

            bgG.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            bgG.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            bgG.translate(this.getWidth() / 2, this.getHeight() / 2); // move coordinates to center

            drawGradientMap(bgG);
            drawGrid(bgG); // draws the background grid
            drawPointCharge(scenes[scenario], bgG); // draws the point charges based on the selected scenario

            if (secondaryProbe != null) {
                drawStaticProbe(bgG, secondaryProbe.getX(), secondaryProbe.getY(), false);
            }

            drawLegend(bgG);

            bgG.dispose();
            repaintBackground = false;
        }
        if (background != null) {
            g2d.drawImage(background, - getWidth() / 2, - getHeight() / 2, this); // Draw the pre-rendered background
        }

        // Always redraw the moving probe, regardless of whether the background needs updating
        drawMainProbe(g2d);
    }

    private void drawGradientMap(Graphics2D g2d) {
        // Get the size of the component
        double width = this.getWidth();
        double height = this.getHeight();

        // Create a temporary offscreen image to avoid recalculating every pixel each frame
        BufferedImage gradientImage = new BufferedImage((int) width, (int) height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D gTemp = gradientImage.createGraphics();

        Color color = g2d.getColor();

        // Use super-sampling: calculate every n-th pixel
        int stepSize = 3;

        for (double px = -width / 2; px < width / 2; px += stepSize) {
            for (double py = -height / 2; py < height / 2; py += stepSize) {
                // Convert screen coordinates to world coordinates
                double wx = px / (unit * scale);
                double wy = py / (unit * scale);

                // Calculate intensity at the point
                Vector intensity = calcIntensity(new Vector(wx, wy), scenes[scenario]);
                double magnitude = Math.sqrt(Math.pow(intensity.getX(), 2) + Math.pow(intensity.getY(), 2));

                // Map intensity to color
                Color c = mapIntensityToColor(magnitude);

                // Set the color for this pixel in the offscreen image
                gTemp.setColor(c);
                gTemp.fillRect((int) (px + width / 2), (int) (py + height / 2), stepSize, stepSize);  // Fill a block of pixels
            }
        }

        // Now draw the cached image onto the main graphics context
        g2d.drawImage(gradientImage, (int) (-width / 2), (int) (-height / 2), null);

        // Restore original color
        g2d.setColor(color);
    }

    private Color mapIntensityToColor(double intensity) {
        double minIntensity = 0;
        double maxIntensity = 7E10; // 70 GC
        int red, green;

        double clampedIntensity = Math.min(maxIntensity, Math.max(minIntensity, intensity));

        double normalized = (clampedIntensity - minIntensity) / (maxIntensity - minIntensity);

        if (normalized >= 0.5) {
            normalized = (normalized - 0.5) * 2;
            red = 255;
            green = (int) (255 * (1 - normalized));
        } else {
            normalized = normalized * 2;
            red = (int) (255 * normalized);
            green = 255;
        }


        return new Color(red, green, 0);
    }

    private void drawLegend(Graphics2D g2d) {
        // Position for the legend (right side of the panel)
        double legendWidth = 10 * scale;
        double legendHeight = 150 * scale;
        double legendX = this.getWidth() / 2. - legendWidth - 10;
        double legendY = this.getHeight() / 2. - legendHeight - 10;

        Paint p = g2d.getPaint();
        Color c = g2d.getColor();
        Font f = g2d.getFont();

        g2d.scale(1, -1);

        float[] fractions = {0f, 0.5f, 1f};
        Color[] colors = {Color.red, Color.yellow, Color.green};

        // draw a border
        g2d.setColor(Color.black);
        g2d.fill(new Rectangle2D.Double(legendX - 1, legendY - 1, legendWidth + 2, legendHeight + 2));

        // draw the legend
        g2d.setPaint(new LinearGradientPaint(
                (float) legendX, (float) legendY,
                (float) legendX, (float) (legendY + legendHeight),
                fractions, colors
        ));
        g2d.fill(new Rectangle2D.Double(legendX, legendY, legendWidth, legendHeight));

        // draw the legend text labels
        g2d.setColor(Color.black);
        g2d.setFont(new Font("Arial", Font.BOLD, Math.min(16, Math.max(8, (int) (10 * scale)))));
        FontMetrics fm = g2d.getFontMetrics();

        g2d.drawString("0 C", (float) (legendX - fm.stringWidth("0 C") - 6), (float) (legendY + legendHeight - 2));
        g2d.drawString("70 GC", (float) (legendX - fm.stringWidth("70 GC") - 6), (float) (legendY + fm.getHeight() - 5));


        g2d.scale(1, -1);
        g2d.setPaint(p);
        g2d.setFont(f);
        g2d.setColor(c);
    }

    // draws the grid background (each intersection of lines represents 1/2 length unit on each axis)
    private void drawGrid(Graphics2D g2d) {
        double width = this.getWidth() * 1.2; // panel size * 1.2 so that vectors are drawn outside of visible window
        double height = this.getHeight() * 1.2;
        double gX = gridX * scale; // default distance between grid lines
        double gY = gridY * scale;

        Color color = g2d.getColor();
        Stroke stroke = g2d.getStroke();

        g2d.setColor(Color.lightGray);
        g2d.setStroke(new BasicStroke(1));

        // draw the main axes x, y
        g2d.draw(new Line2D.Double(- width / 2, 0, width / 2, 0));
        g2d.draw(new Line2D.Double(0, - height / 2, 0, height / 2));

        // draw other horizontal lines in positive direction (up)
        for (double i = gY; i < height / 2; i += gY) {
            g2d.draw(new Line2D.Double(- width / 2, i, width / 2, i));
        }

        // draw other horizontal lines in negative direction (down)
        for (double i = -gY; i > - height / 2; i -= gY) {
            g2d.draw(new Line2D.Double(- width / 2, i, width / 2, i));
        }

        // draw other vertical lines in positive direction (right)
        for (double i = gX; i < width / 2; i += gX) {
            g2d.draw(new Line2D.Double(i, - height / 2, i, height / 2));
        }

        // draw other vertical lines in positive direction (left)
        for (double i = -gX; i > - width / 2; i -= gX) {
            g2d.draw(new Line2D.Double(i, - height / 2, i, height / 2));
        }

        // highlight the center ((0, 0) coords)
        g2d.setColor(Color.black);
        g2d.draw(new Line2D.Double(- gX / 4, 0, gX / 4, 0));
        g2d.draw(new Line2D.Double(0, -gY / 4, 0, gY / 4));

        // draw the intensity vector in the center
        drawStaticVector(0, 0, g2d);

        // draw intensity vectors in upper right + both axes
        for (double i = 0; i < width / 2; i += gX) {
            for (double j = 0; j < height / 2; j += gY) {
                drawStaticVector(i, j, g2d);
            }
        }

        // bottom right vectors + bottom half of y-axis
        for (double i = 0; i < width / 2; i += gX) {
            for (double j = -gY; j > - height / 2; j -= gY) {
                drawStaticVector(i, j, g2d);
            }
        }

        // top left vectors + left half of x-axis
        for (double i = -gX; i > - width / 2; i -= gX) {
            for (double j = 0; j < height / 2; j += gY) {
                drawStaticVector(i, j, g2d);
            }
        }

        // bottom left vectors
        for (double i = -gX; i > - width / 2; i -= gX) {
            for (double j = -gY; j > - height / 2; j -= gY) {
                drawStaticVector(i, j, g2d);
            }
        }

        // restore values
        g2d.setColor(color);
        g2d.setStroke(stroke);
    }

    private void drawStaticVector(double x1, double y1, Graphics2D g2d) {
        Color color = g2d.getColor();
        Stroke stroke = g2d.getStroke();

        // calculate intensity vector in current location of probe and normalise it for drawing
        Vector v = calcIntensity(new Vector(x1 / (unit * scale), y1 / (unit * scale)), scenes[scenario]);
        Vector nv = normalise(v);


        // calculate the vectors end coordinates (tip of the vector)
        double x2 = x1 + nv.getX() * Math.min(gridX, gridY);
        double y2 = y1 + nv.getY() * Math.min(gridX, gridY);

        g2d.setColor(new Color(150, 150, 150));
        g2d.setStroke(new BasicStroke(Math.round(1.5 * scale), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // draw the intensity direction as a vector
        g2d.draw(new Line2D.Double(x1, y1, x2 , y2));

        // draw arrow head of vector
        drawArrowHead(x1, y1, x2, y2, g2d);

        g2d.setColor(color);
        g2d.setStroke(stroke);
    }

    private void drawPointCharge(PointCharge[] charges, Graphics2D g2d) {
        double size;
        char s;


        // storing old settings for reset at end of method
        Font font = g2d.getFont();
        Stroke stroke = g2d.getStroke();
        Color color = g2d.getColor();


        g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));


        // draw all point charges
        for (PointCharge charge : charges) {
            size = Math.abs(charge.getSize() * C * scale); // scale up the size for drawing purposes and get absolute value

            if (charge.getSize() >= 0) { // charge size is positive
                s = '+';
                // set paint to red (for positive charges)
                g2d.setPaint(new RadialGradientPaint(
                        (float) (charge.getX() * unit * scale + size / 4), (float) (charge.getY() * unit * scale + size / 4),
                        (float) size * 1.8f,
                        new float[]{0f, 0.5f, 0.6f, 1f},
                        new Color[]{
                                new Color(250, 152, 135),
                                new Color(255, 38, 0),
                                new Color(229, 17, 0),
                                new Color(84, 16, 0)}
                ));
            } else { // charge size is negative
                s = '-';
                // set paint to blue (for negative charges)
                g2d.setPaint(new RadialGradientPaint(
                        (float) (charge.getX() * unit * scale + size / 4), (float) (charge.getY() * unit * scale + size / 4),
                        (float) size * 1.8f,
                        new float[]{0f, 0.5f, 0.6f, 1f},
                        new Color[]{
                                new Color(156, 188, 253),
                                new Color(0, 100, 255),
                                new Color(0, 80, 200),
                                new Color(0, 16, 68)}
                ));
            }

            // draws the charge
            g2d.fill(new Ellipse2D.Double(charge.getX() * unit * scale - size, charge.getY() * unit * scale - size, 2 * size, 2 * size));

            // draws the sign of the charge around the charge
            g2d.setFont(new Font("SansSerif", Font.BOLD, Math.min(16, Math.max(8, (int) (14 * scale))))); // text size not smaller than 8 and not larger than 16
            g2d.setColor(Color.BLACK);
            FontMetrics metrics = g2d.getFontMetrics();
            double textRadius = size - Math.min(12, 8 * scale); // Slightly inside the circle, not more than 12 px smaller than charge radius
            double circumference = 2 * Math.PI * size;
            int repeatCount = (int) (circumference / (metrics.charWidth(s) + 15)); // how many signs to draw
            double angleStep = 2 * Math.PI / repeatCount; // Angle between characters

            for (int i = 0; i < repeatCount; i++) {
                // Calculate the angle for this character
                double angle = i * angleStep;

                // Character position on the circle
                double charX = (charge.getX() * unit * scale) + textRadius * Math.cos(angle);
                double charY = (charge.getY() * unit * scale) + textRadius * Math.sin(angle);

                // Rotate the character to align with the circle
                AffineTransform old = g2d.getTransform();
                g2d.translate(charX, charY);
                g2d.rotate(angle + Math.PI / 2); // Rotate to face outward
                g2d.drawString(String.valueOf(s), -metrics.charWidth(s) / 2, metrics.getAscent() / 2);
                g2d.setTransform(old); // Reset the transform
            }
        }

        // restore old settings
        g2d.setFont(font);
        g2d.setColor(color);
        g2d.setStroke(stroke);
    }

    private void drawStaticProbe(Graphics2D g2d, double x, double y, boolean main) {
        final double probeSize = unit / 14 * scale;

        // storing old settings for reset at end of method
        Stroke stroke = g2d.getStroke();
        Color color = g2d.getColor();
        Font font = g2d.getFont();

        // calculate intensity vector in current location of probe and normalise it for drawing
        Vector v = calcIntensity(new Vector(x, y), scenes[scenario]);
        Vector nv = normalise(v);

        // calculate the size of the intensity vector
        double magnitude = Math.sqrt(Math.pow(v.getX(), 2) + Math.pow(v.getY(), 2)) / Math.pow(10, 9);

        // adjust probe coordinates for drawing
        x = x * unit * scale - probeSize / 2;
        y = y * unit * scale - probeSize / 2;

        // calculate the vectors end coordinates (tip of the vector)
        double tipPosX = x + nv.getX() * unit;
        double tipPosY = y + nv.getY() * unit;

        // Get the screen boundaries
        double halfWidth = (double) this.getWidth() / 2;
        double halfHeight = (double) this.getHeight() / 2;

        // Clamp the vector's tip position to stay within the screen
        tipPosX = Math.max(-halfWidth, Math.min(tipPosX, halfWidth));
        tipPosY = Math.max(-halfHeight, Math.min(tipPosY, halfHeight));

        if (main) {
            g2d.setPaint(new RadialGradientPaint(
                    (float) (x + probeSize * 0.75), (float) (y + probeSize * 0.75),
                    (float) probeSize,
                    new float[]{0f, 0.5f, 0.6f, 1f},
                    new Color[]{
                            new Color(91, 91, 91),
                            new Color(35, 35, 35),
                            new Color(30, 30, 30),
                            new Color(9, 9, 9)}
            ));
        } else {
            g2d.setPaint(new RadialGradientPaint(
                    (float) (x + probeSize * 0.75), (float) (y + probeSize * 0.75),
                    (float) probeSize,
                    new float[]{0f, 0.5f, 1f},
                    new Color[]{
                            new Color(250, 152, 135),
                            new Color(255, 38, 0),
                            new Color(229, 17, 0)
                    }
            ));
        }

        g2d.setStroke(new BasicStroke(Math.round(3 * scale), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        //draw the probe as a filled circle
        g2d.fill(new Ellipse2D.Double(x, y, probeSize, probeSize)); // draws the probe

        // adjust probe coordinates to center of probe
        x += probeSize / 2;
        y += probeSize / 2;

        // draw the intensity direction as a vector
        g2d.draw(new Line2D.Double(x, y, tipPosX , tipPosY));

        // draw arrow head of vector
        drawArrowHead(x, y, tipPosX, tipPosY, g2d);

        // write the true size as text next to probe
        g2d.setFont(new Font("Arial", Font.BOLD, (int) Math.round(scale * 14)));
        g2d.setColor(Color.black);


        String text = String.format("%.1f", magnitude) + " GC"; //save the number into string for drawing rounded to 1 decimal point

        // get font metrics for text centering
        FontMetrics fm = g2d.getFontMetrics();
        float fontWidth =(float) (fm.stringWidth(text) / 2);

        // temporarily reverse the y-axis so the string is not upside down
        g2d.scale(1, -1);
        if (y > tipPosY) g2d.drawString(text, (float) (x - fontWidth), (float) -(y + 10 * scale)); // if the vector is pointing upwards, draw the text below probe
        else g2d.drawString(text, (float) (x - fontWidth), (float) -(y - 20 * scale)); // otherwise draw it above probe
        g2d.scale(1, -1); // revert back


        // restore old settings
        g2d.setColor(color);
        g2d.setStroke(stroke);
        g2d.setFont(font);
    }

    private void drawMainProbe(Graphics2D g2d) {
        long curTime = System.currentTimeMillis();
        final double radius = 1; // radius of the circle path the probe follows
        final double px = 0; // x coordinate of center of circle path the probe follows
        final double py = 0; // y coordinate of center of circle path the probe follows
        final double angularVelocity = Math.PI / 6; // velocity the probe moves around the circle path

        double angle = - (curTime - startTime) * angularVelocity / 1000; // for changing position of node based on timer and angular velocity of probe

        // Calculate the current position of the probe
        double probeX = px + radius * Math.cos(angle);
        double probeY = py + radius * Math.sin(angle);

        drawStaticProbe(g2d, probeX, probeY, true);
    }

    private void drawArrowHead(double x1, double y1, double x2, double y2, Graphics2D g2d) {
        double arrowLength = Math.min(Math.max(Math.sqrt(Math.pow(x2 - x1, 2) + Math.pow(y2 - y1, 2)) / 4, 6), 13); // length of each side of the arrowhead, min 6px max 13px

        // calculate the angle of the line (vector direction)
        double angle = Math.atan2(y2 - y1, x2 - x1);

        // calculate the two points forming the base of the arrowhead (a triangle)
        double x3 = x2 - arrowLength * Math.cos(angle - Math.PI / 8);
        double y3 = y2 - arrowLength * Math.sin(angle - Math.PI / 8);

        double x4 = x2 - arrowLength * Math.cos(angle + Math.PI / 8);
        double y4 = y2 - arrowLength * Math.sin(angle + Math.PI / 8);

        // create a path for the arrowhead triangle
        Path2D.Double arrowHead = new Path2D.Double();
        arrowHead.moveTo(x2, y2); // move to the tip of the arrow
        arrowHead.lineTo(x3, y3); // draw one side of the arrowhead
        arrowHead.lineTo(x4, y4); // draw the other side of the arrowhead
        arrowHead.closePath();    // close the path to form the triangle

        // draw the arrowhead
        g2d.draw(arrowHead);  // draw the outline of arrowhead
        g2d.fill(arrowHead);      // fill the triangle to draw the arrowhead
    }

    private Vector calcIntensity(Vector v, PointCharge[] ch) {
        double resX = 0;
        double resY = 0;
        double norm;

        // calculates the intensity vector from coulomb's law with multiple charges
        for (PointCharge charge : ch) {
            norm = Math.sqrt(Math.pow(v.getX() - charge.getX(), 2) + Math.pow(v.getY() - charge.getY(), 2));
            resX += charge.getSize() * ((v.getX() - charge.getX()) / Math.pow(norm, 3));
            resY += charge.getSize() * ((v.getY() - charge.getY()) / Math.pow(norm, 3));
        }

        resX /= 4 * Math.PI * epsilon;
        resY /= 4 * Math.PI * epsilon;

        return new Vector(resX, resY);
    }

    // normalises the vector
    private Vector normalise(Vector v) {
        double magnitude = Math.sqrt(Math.pow(v.getX(), 2) + Math.pow(v.getY(), 2)) * 2;
        if (magnitude == 0) return new Vector(0, 0);
        return new Vector(v.getX() / magnitude * scale, v.getY() / magnitude * scale);
    }

    public void setRepaintBackground(boolean repaintBackground) {
        this.repaintBackground = repaintBackground;
    }

    public PointCharge isMouseOverCharge(double mX, double mY) {
        for (PointCharge charge : scenes[scenario]) {
            double dX = mX - (charge.getX() * unit * scale);
            double dY = mY - (charge.getY() * unit * scale);
            double radius = Math.abs(charge.getSize() * C * scale);

            if (Math.sqrt(Math.pow(dX, 2) + Math.pow(dY, 2)) <= radius) return new PointCharge(charge.getX() * unit * scale, charge.getY() * unit * scale, radius);
        }
        return null;
    }
}
