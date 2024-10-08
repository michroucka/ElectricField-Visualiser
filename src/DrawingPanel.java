import javax.swing.JPanel;
import java.awt.*;
import java.awt.geom.Ellipse2D;

public class DrawingPanel extends JPanel {

    double world_width, world_height, scale;
    int scenario;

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
        g2d.setColor(Color.BLACK);

        double scale_x = this.getWidth() / world_width;
        double scale_y = this.getHeight() / world_height;
        scale = Math.min(scale_x, scale_y);

        switch (scenario) {
            case 0:
                scene0(g2d);
                break;
            case 1:
                scene1(g2d, scale);
                break;
            case 2:
                scene2(g2d, scale);
                break;
            case 3:
                scene3(g2d, scale);
                break;
        }
    }

    private double getCoordsX(double x) {
        return (double) this.getWidth() / 2 + x;
    }

    private double getCoordsY(double y) {
        return (double) this.getHeight() / 2 + y;
    }

    private void scene0(Graphics2D g2d) {
        double s_x = getCoordsX(0);
        double s_y = getCoordsY(0);
        double r = 100;

        g2d.draw(new Ellipse2D.Double(s_x - (r * scale) / 2, s_y - (r * scale) / 2, r * scale, r * scale));
    }

    private void scene1(Graphics2D g2d, double scale) {

    }

    private void scene2(Graphics2D g2d, double scale) {

    }

    private void scene3(Graphics2D g2d, double scale) {

    }
}
