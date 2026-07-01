package view;

import model.User;
import service.SupermarketService;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class UserManagementView extends JPanel {
    private SupermarketService service;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<User.Role> roleCombo;
    private JTable table;
    private DefaultTableModel model;

    public UserManagementView(SupermarketService service) {
        this.service = service;
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));

        // --- Form Panel ---
        JPanel formPanel = createFormPanel();

        // --- Toolbar ---
        add(createToolbar(), BorderLayout.NORTH);

        // --- Table Panel ---
        JPanel tablePanel = createTablePanel();

        // --- Split Pane ---
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, formPanel, tablePanel);
        split.setDividerLocation(250);
        split.setResizeWeight(0.3);
        add(split, BorderLayout.CENTER);

        updateTable();
    }

    private JPanel createToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        toolbar.setBackground(new Color(240, 240, 240));
        toolbar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY));

        JButton addBtn = new JButton("➕ Cadastrar");
        addBtn.setFont(new Font("Arial", Font.BOLD, 12));
        addBtn.addActionListener(e -> addUser());
        toolbar.add(addBtn);

        JButton clearBtn = new JButton("🧹 Limpar");
        clearBtn.setFont(new Font("Arial", Font.BOLD, 12));
        clearBtn.addActionListener(e -> clearForm());
        toolbar.add(clearBtn);

        boolean isAdmin = service.getCurrentUser() != null && service.getCurrentUser().getRole() == User.Role.ADMIN;
        addBtn.setEnabled(isAdmin);
        roleCombo.setEnabled(isAdmin);
        usernameField.setEnabled(isAdmin);
        passwordField.setEnabled(isAdmin);
        if (!isAdmin) {
            JLabel info = new JLabel("Somente ADMIN pode gerenciar usuários", SwingConstants.CENTER);
            info.setFont(new Font("Arial", Font.ITALIC, 12));
            info.setForeground(new Color(120, 0, 0));
            toolbar.add(info);
        }

        return toolbar;
    }

    private JPanel createFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(20, 20, 20, 20));
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Title
        JLabel title = new JLabel("Cadastro de Usuários", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(30, 58, 138));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        form.add(title, gbc);

        // Username
        gbc.gridy = 1; gbc.gridwidth = 2;
        usernameField = new JTextField();
        form.add(createFieldGroup("NOME DE USUÁRIO", usernameField), gbc);

        // Password
        gbc.gridy = 2;
        passwordField = new JPasswordField();
        form.add(createFieldGroup("SENHA", passwordField), gbc);

        // Role
        gbc.gridy = 3;
        roleCombo = new JComboBox<>(User.Role.values());
        form.add(createFieldGroup("NÍVEL DE ACESSO", roleCombo), gbc);

        return form;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        String[] cols = {"Usuário", "Nível de Acesso"};
        model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createFieldGroup(String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(new Font("Arial", Font.BOLD, 10));
        l.setForeground(new Color(30, 58, 138));
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));
        p.add(l, BorderLayout.NORTH);

        if (comp instanceof JTextField || comp instanceof JPasswordField) {
            ((JComponent) comp).setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
            ((JComponent) comp).setPreferredSize(new Dimension(0, 30));
        }
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private void updateTable() {
        model.setRowCount(0);
        for (User u : service.getUsers()) {
            model.addRow(new Object[]{u.getUsername(), u.getRole()});
        }
    }

    private void addUser() {
        if (usernameField.getText().trim().isEmpty() || passwordField.getPassword().length == 0) {
            JOptionPane.showMessageDialog(this, "Preencha todos os campos!");
            return;
        }
        try {
            User user = new User(
                usernameField.getText().trim(),
                new String(passwordField.getPassword()),
                (User.Role) roleCombo.getSelectedItem()
            );
            service.addUser(user);
            updateTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "Usuário Cadastrado com Sucesso!");
        } catch (IllegalStateException ise) {
            JOptionPane.showMessageDialog(this, ise.getMessage(), "Permissão Negada", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao cadastrar usuário!");
        }
    }

    private void clearForm() {
        usernameField.setText("");
        passwordField.setText("");
        roleCombo.setSelectedIndex(0);
    }
}
