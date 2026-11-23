import Vista.VentanaLogin;
import javax.swing.JFrame;

public class App {
    public static void main(String[] args) {

        VentanaLogin ventana = new VentanaLogin();
        
  
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventana.setSize(440, 260);          
        ventana.setLocationRelativeTo(null); 
        ventana.setResizable(false);                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                              
        ventana.setVisible(true);            // ¡La hace visible!
    }
}