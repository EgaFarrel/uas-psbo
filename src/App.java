import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import view.LoginForm;

// Pintu masuk aplikasi GUI. Main.java tetap demo konsol Hari 1.
public class App {
    public static void main(String[] args) throws Exception {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}
