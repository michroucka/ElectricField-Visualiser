import javax.swing.JFrame;
import java.util.Timer;
import java.util.TimerTask;

public class Main {

    public static void main(String[] args) {
        JFrame okno = new JFrame();
        okno.setTitle("Vizualizace elektrostatickeho pole");
        okno.setSize(800, 600);
        DrawingPanel panel;

        int scenario = 0, gX = 0, gY = 0;
        String g = "";

        // check if scenario is selected (program ran with argument), if it is -> sanity check
        if (args.length > 0 && isInteger(args[0]) && 0 <= Integer.parseInt(args[0]) && Integer.parseInt(args[0]) <= 4){
            scenario = Integer.parseInt(args[0]);
            // check if second argument for grid distance is selected
            if (args.length == 2 && args[1].startsWith("-g")) {
                g = args[1].substring(2); // save the -g values
            }
            // check if argument for grid distance is selected
        } else if (args.length == 1 && args[0].startsWith("-g")) {
            g = args[0].substring(2); // save the g values
        } else if (args.length != 0) {
            // if argument not INT or greater than 4 (invalid scenario) and not -g parameter -> crash
            throw new IllegalArgumentException("Incorrect argument! Argument of type INT in range <0, 4> or -g<gX>x<gY> expected!");
        }

        if (!g.isEmpty()) {
            String[] gs = g.split("x");
            if (gs.length == 2) {
                try {
                    // assign the grid distances
                    gX = Integer.parseInt(gs[0]);
                    gY = Integer.parseInt(gs[1]);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Invalid argument format for -g. Expected format: -g<gX>x<gY>");
                }
            } else throw new IllegalArgumentException("Invalid argument format for -g. Expected format: -g<gX>x<gY>");
        }

        panel = new DrawingPanel(scenario, gX, gY);
        okno.add(panel);
        okno.pack(); // resize the window to the component size

        okno.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        okno.setLocationRelativeTo(null); // center the window
        okno.setVisible(true);

        // timer for repainting the window
        Timer tm = new Timer();
        tm.schedule(new TimerTask() {

            @Override
            public void run() {
                panel.repaint();
            }
        }, 0, 1000 / 30); // window is repainted 60 times per second

        // Listen for window resize to trigger background repaint
        okno.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                panel.setRepaintBackground(true); // Trigger background repaint on window resize
                panel.repaint(); // Repaint the entire panel (including background)
            }
        });
    }


    /**
     * @param s string to check whether it is an integer
     * @return true if the String is an integer, else false
     */
    public static boolean isInteger(String s) {
        try {
            Integer.parseInt(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
