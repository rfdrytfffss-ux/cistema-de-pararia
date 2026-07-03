package view;

import model.User;
import service.SupermarketService;

import javax.swing.*;
import java.awt.*;

public class LoginView extends JDialog {
    private boolean authenticated = false;
    private User authenticatedUser;

    public LoginView(Frame parent, SupermarketService service) {
        super(parent, "Login", true);
        setSize(360, 240);
        setResizable(false);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Acesse sua conta", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setForeground(new Color(30, 58, 138));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        form.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        form.add(new JLabel("Usuário:"), gbc);
        JTextField usernameField = new JTextField();
        gbc.gridx = 1;
        form.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        form.add(new JLabel("Senha:"), gbc);
        JPasswordField passwordField = new JPasswordField();
        gbc.gridx = 1;
        form.add(passwordField, gbc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton loginBtn = new JButton("Entrar");
        JButton cancelBtn = new JButton("Cancelar");
        buttons.add(cancelBtn);
        buttons.add(loginBtn);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        form.add(buttons, gbc);

        add(form, BorderLayout.CENTER);

        loginBtn.addActionListener(e -> {
            String user = usernameField.getText().trim();
            String pass = new String(passwordField.getPassword());
            if (user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Por favor preencha usuário e senha.", "Erro", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (service.login(user, pass)) {
                authenticated = true;
                authenticatedUser = service.getCurrentUser();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Usuário ou senha incorretos.", "Erro", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> {
            authenticated = false;
            dispose();
        });
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

    public User getAuthenticatedUser() {
        return authenticatedUser;
    }
}
