import javax.swing.JPanel;
import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;

public class DrawingPanel extends JPanel {

    double world_width, world_height, scale;
    int scenario;

    final double C = 30; // size of point charge drawings (1 Coulomb)
    final double Z = 120; // 120 px = 1 on x/y axis
    final double epsilon = 8.854 * Math.pow(10, -12); // constant for intensity calculation
    private final long startTime = System.currentTimeMillis();

    final PointCharge[][] scenes = {
            {new PointCharge(0, 0, 1)},
            {new PointCharge(-1, 0, 1), new PointCharge(1, 0, 1)},
            {new PointCharge(-1, 0, -1), new PointCharge(1, 0, 2)},
            {new PointCharge(-1, -1, 1), new PointCharge(1, -1, 2),
                    new PointCharge(1, 1, -3), new PointCharge(-1, 1, -4)}
    };


    public DrawingPanel(int scenario) {
        this.setPreferredSize(new Dimension(800, 600));
        world_width = 800;
        world_height = 600;
        this.scenario = scenario;
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);

        Graphics2D g2d = (Graphics2D) g;

        // enable antialiasing for both shapes and text
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2d.translate(this.getWidth() / 2, this.getHeight() / 2); // moves coordinates (0,0) to center of window

        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        double scale_x = this.getWidth() / world_width;
        double scale_y = this.getHeight() / world_height;
        scale = Math.min(scale_x, scale_y);

        drawGrid(g2d); // draws the background grid

        drawPointCharge(scenes[scenario], g2d); // draws the point charges based on the selected scenario

        drawProbe(g2d); // draws the probe
    }

    // draws the grid background (each intersection of lines represents 1/4 length unit on each axis)
    private void drawGrid(Graphics2D g2d) {
        double width = this.getWidth(); // width of panel
        double height = this.getHeight(); // height of panel
        final double q = Z / 4 * scale; // size of side of one square

        Color color = g2d.getColor();
        Stroke stroke = g2d.getStroke();

        g2d.setColor(Color.lightGray);
        g2d.setStroke(new BasicStroke(1, BasicStroke.CAP_SQUARE, BasicStroke.JOIN_MITER));

        // draw the main axes x, y
        g2d.draw(new Line2D.Double(- width / 2, 0, width / 2, 0));
        g2d.draw(new Line2D.Double(0, - height / 2, 0, height / 2));

        // draw other horizontal lines in positive direction (down)
        for (double i = q; i < height / 2; i += q) {
            g2d.draw(new Line2D.Double(- width / 2, i, width / 2, i));
        }

        // draw other horizontal lines in negative direction (up)
        for (double i = -q; i > - height / 2; i -= q) {
            g2d.draw(new Line2D.Double(- width / 2, i, width / 2, i));
        }

        // draw other vertical lines in positive direction (right)
        for (double i = q; i < width / 2; i += q) {
            g2d.draw(new Line2D.Double(i, - height / 2, i, height / 2));
        }

        // draw other vertical lines in positive direction (left)
        for (double i = -q; i > - width / 2; i -= q) {
            g2d.draw(new Line2D.Double(i, - height / 2, i, height / 2));
        }

        // restore values
        g2d.setColor(color);
        g2d.setStroke(stroke);
    }

    private void drawPointCharge(PointCharge[] charges, Graphics2D g2d) {
        String s;
        double size;
        float font_height;
        FontMetrics fm;

        // storing old settings for reset at end of method
        Font font = g2d.getFont();
        Stroke stroke = g2d.getStroke();
        Color color = g2d.getColor();


        g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // draw all point charges
        for (PointCharge charge : charges) {
            size = charge.getSize();

            if (size >= 0) s = "+" + (int) size + "C"; // charge size is positive
            else s = (int) size + "C"; // charge size is negative

            size = Math.abs(size * C * scale); // scale up the size for drawing purposes

            g2d.setFont(new Font("Arial", Font.PLAIN, (int) Math.round(size / 3)));

            //calculate font height for centering text
            fm = g2d.getFontMetrics();
            font_height = (float) ((fm.getHeight() - fm.getAscent()) * 1.5);

            g2d.setPaint(new RadialGradientPaint(
                    (float) (charge.getX() * Z * scale + size / 4), (float) (charge.getY() * Z * scale + size / 4),
                    (float) size * 1.7f,
                    new float[] {0f, 0.5f, 0.6f, 1f},
                    new Color[] {new Color(148, 171, 255),
                            new Color(0, 100, 255),
                            new Color(0, 100, 255),
                            new Color(0, 19, 89)}
                    ));

            // draws the charge outline
            g2d.fill(new Ellipse2D.Double( charge.getX() * Z * scale - size, charge.getY() * Z * scale - size, 2 * size, 2* size));

            // draws the text to the center of the charge
            g2d.drawString(s, (float) (charge.getX() * Z * scale) - ((float) fm.stringWidth(s) / 2), (float) (charge.getY() * Z * scale) + font_height);

            // restore old settings
            g2d.setFont(font);
            g2d.setColor(color);
            g2d.setStroke(stroke);
        }
    }

    private void drawProbe(Graphics2D g2d) {
        long curTime = System.currentTimeMillis();
        double probeSize = 10 * scale;
        final double radius = 1; // radius of the circle path the probe follows
        final double px = 0; // x coordinate of center of circle path the probe follows
        final double py = 0; // y coordinate of center of circle path the probe follows
        final double angularVelocity = Math.PI / 6; // velocity the probe moves around the circle path

        double angle = (curTime - startTime) * angularVelocity / 1000; // for changing position of node based on timer and angular velocity of probe

        // storing old settings for reset at end of method
        Stroke stroke = g2d.getStroke();
        Color color = g2d.getColor();

        g2d.setColor(Color.RED);
        g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // Calculate the current position of the probe
        double probeX = (px + radius) * Math.cos(angle);
        double probeY = (py + radius) * Math.sin(angle);

        // calculate intensity vector in current location of probe and downscale it for drawing
        Vector v = downscale(calcIntensity(new Vector(probeX, probeY), scenes[scenario]));

        // adjust probe coordinates for drawing
        probeX *= Z * scale;
        probeY *= Z * scale;

        // calculate the vectors end coordinates (tip of the vector)
        double tipPosX = probeX + probeSize / 2 + v.getX() * scale;
        double tipPosY = probeY + probeSize / 2 + v.getY() * scale;

        //draw the probe as a filled circle
        g2d.fill(new Ellipse2D.Double(probeX, probeY, probeSize, probeSize)); // draws the probe

        // adjust probe coordinates to center of probe
        probeX += probeSize / 2;
        probeY += probeSize / 2;

        // draw the intensity direction as a vector
        g2d.draw(new Line2D.Double(probeX, probeY, tipPosX , tipPosY));

        // draw arrow head of vector
        drawArrowHead(probeX, probeY, tipPosX, tipPosY, g2d);

        // restore old settings
        g2d.setColor(color);
        g2d.setStroke(stroke);
    }

    private void drawArrowHead(double x1, double y1, double x2, double y2, Graphics2D g2d) {
        double arrowLength = 10 * scale; // length of each side of the arrowhead

        // calculate the angle of the line (vector direction)
        double angle = Math.atan2(y2 - y1, x2 - x1);

        // calculate the two points forming the base of the arrowhead (a triangle)
        double x3 = x2 - arrowLength * Math.cos(angle - Math.PI / 6);
        double y3 = y2 - arrowLength * Math.sin(angle - Math.PI / 6);

        double x4 = x2 - arrowLength * Math.cos(angle + Math.PI / 6);
        double y4 = y2 - arrowLength * Math.sin(angle + Math.PI / 6);

        // create a path for the arrowhead triangle
        Path2D.Double arrowHead = new Path2D.Double();
        arrowHead.moveTo(x2, y2); // move to the tip of the arrow
        arrowHead.lineTo(x3, y3); // draw one side of the arrowhead
        arrowHead.lineTo(x4, y4); // draw the other side of the arrowhead
        arrowHead.closePath();    // close the path to form the triangle

        // draw the arrowhead
        g2d.fill(arrowHead);      // fill the triangle to draw the arrowhead
    }

    private Vector calcIntensity(Vector v, PointCharge[] ch) {
        double resX = 0;
        double resY = 0;
        double norm;

        for (PointCharge charge : ch) {
            norm = Math.sqrt(Math.pow(v.getX() - charge.getX(), 2) + Math.pow(v.getY() - charge.getY(), 2));
            resX += charge.getSize() * ((v.getX() - charge.getX()) / Math.pow(norm, 3));
            resY += charge.getSize() * ((v.getY() - charge.getY()) / Math.pow(norm, 3));
        }

        resX /= 4 * Math.PI * epsilon;
        resY /= 4 * Math.PI * epsilon;

        return new Vector(resX, resY);
    }

    private Vector downscale(Vector v) {
        return new Vector(v.getX() / Math.pow(10, 9), v.getY() / Math.pow(10, 9));
    }

    private Vector normalise(Vector v) {
        double magnitude = Math.sqrt(Math.pow(v.getX(), 2) + Math.pow(v.getY(), 2)) * 2;
        if (magnitude == 0) return new Vector(0, 0);
        return new Vector(v.getX() / magnitude * scale, v.getY() / magnitude * scale);
    }
}
