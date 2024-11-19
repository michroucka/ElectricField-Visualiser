import javax.swing.JFrame;
import java.util.Timer;
import java.util.TimerTask;

public class Main {

    public static void main(String[] args) {
        JFrame okno = new JFrame();
        okno.setTitle("Vizualizace elektrostatickeho pole");
        okno.setSize(800, 600);
        DrawingPanel panel;

        // check if scenario is selected (program ran with argument)
        if (args.length == 0){
            panel = new DrawingPanel(0);
            okno.add(panel); //if not -> select defaut scenario 0
        }
        // if it is -> sanity check
        else if (isInteger(args[0]) && 0 <= Integer.parseInt(args[0]) && Integer.parseInt(args[0]) <= 3){
            panel = new DrawingPanel(Integer.parseInt(args[0]));
            okno.add(panel); //prida komponentu
        }
        else {
            // if argument not INT or greater than 3 (invalid scenario) -> crash
            throw new IllegalArgumentException("Incorrect argument! Argument of type INT in range <0, 3> expected!");
        }
        okno.pack(); //udela resize okna dle komponent

        okno.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        okno.setLocationRelativeTo(null); //vycentrovat na obrazovce
        okno.setVisible(true);

        // timer for repainting the window
        Timer tm = new Timer();
        tm.schedule(new TimerTask() {

            @Override
            public void run() {
                panel.repaint();
            }
        }, 0, 1000 / 60); // window is repainted 60 times per second

        // Listen for window resize to trigger background repaint
        okno.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                panel.setRepaintBackground(true); // Trigger background repaint on window resize
                panel.repaint(); // Repaint the entire panel (including background)
            }
        });
    }

    // checks if argument is integer
    public static boolean isInteger(String s) {
        try {
            Integer.parseInt(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
