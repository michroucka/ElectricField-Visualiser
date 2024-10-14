import javax.swing.JPanel;
import javax.swing.text.StringContent;
import java.awt.*;
import java.awt.font.GlyphVector;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;

public class DrawingPanel extends JPanel {

    double world_width, world_height, scale;
    int scenario;
    final double C = 50;
    private long startTime = System.currentTimeMillis();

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
        g2d.translate(this.getWidth() / 2, this.getHeight() / 2);
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        double scale_x = this.getWidth() / world_width;
        double scale_y = this.getHeight() / world_height;
        scale = Math.min(scale_x, scale_y);

        switch (scenario) {
            case 0:
                scene0(g2d);
                break;
            case 1:
                scene1(g2d);
                break;
            case 2:
                scene2(g2d);
                break;
            case 3:
                scene3(g2d);
                break;
        }

        drawProbe(g2d);
    }

    private void scene0(Graphics2D g2d) {
        double s_x = 0;
        double s_y = 0;
        double r = 1 * C;
        String s = "+1C";
        FontMetrics fm = g2d.getFontMetrics();
        float font_height = (fm.getHeight() - fm.getAscent()) * 1.5;

        g2d.setFont(new Font("Arial", Font.PLAIN, (int) Math.round(12 * scale)));

        g2d.draw(new Ellipse2D.Double(s_x - (r * scale) / 2, s_y - (r * scale) / 2, r * scale, r * scale));

        g2d.drawString(s, (float) s_x - ((float) g2d.getFontMetrics().stringWidth(s) / 2), (float) s_y + font_height);
        g2d.draw(new A)

    }

    private void scene1(Graphics2D g2d) {

    }

    private void scene2(Graphics2D g2d) {

    }

    private void scene3(Graphics2D g2d) {

    }

    private void drawProbe(Graphics2D g2d) {
        long curTime = System.currentTimeMillis();
        final int probeSize = 10;
        final double radius = 100 * scale;
        final double px = 0 - probeSize / 2;
        final double py = 0 - probeSize / 2;
        final double angularVelocity = Math.PI / 6;

        double angle = (curTime - startTime) * angularVelocity / 1000;

        AffineTransform at = g2d.getTransform();
        Stroke st = g2d.getStroke();
        Color c = g2d.getColor();

        g2d.setColor(Color.RED);
        g2d.setStroke(new BasicStroke(1, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        g2d.rotate(Math.PI / 4 - angle);

        g2d.fill(new Ellipse2D.Double(px + radius, py, probeSize, probeSize));


    }
}
