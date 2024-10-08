import javax.swing.JFrame;

public class Main {

    public static void main(String[] args) {
        JFrame okno = new JFrame();
        okno.setTitle("Vizualizace elektrostatickeho pole");
        okno.setSize(800, 600);

        // check if scenario is selected (program ran with argument)
        if (args.length == 0){
            okno.add(new DrawingPanel(0)); //if not -> select defaut scenario 0
        }
        // if it is -> sanity check
        else if (isInteger(args[0])){
            okno.add(new DrawingPanel(Integer.parseInt(args[0]))); //prida komponentu
        }
        else {
            // if argument not INT -> crash
            throw new IllegalArgumentException("Incorrect argument! Argument of type INT expected!");
        }
        okno.pack(); //udela resize okna dle komponent

        okno.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        okno.setLocationRelativeTo(null); //vycentrovat na obrazovce
        okno.setVisible(true);
    }

    public static boolean isInteger(String s) {
        try {
            Integer.parseInt(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
