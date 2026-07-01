import javax.swing.*;
import model.User;
import service.SupermarketService;
import view.LoginView;
import view.MainView;

public class SupermarketProApp {
    public static void main(String[] args) {
        // Set Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            SupermarketService service = new SupermarketService();
            LoginView login = new LoginView(null, service);
            login.setVisible(true);
            if (!login.isAuthenticated()) {
                System.exit(0);
            }
            User currentUser = login.getAuthenticatedUser();
            if (currentUser != null) {
                service.setCurrentUser(currentUser);
            }
            new MainView(service).setVisible(true);
        });
    }
}
