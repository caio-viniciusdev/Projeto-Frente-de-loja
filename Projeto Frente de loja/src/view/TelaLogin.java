package view;

import controller.VendaController;
import java.awt.*;
import javax.swing.*;
import service.AutenticacaoService;

public class TelaLogin extends JFrame {

    private final AutenticacaoService authService;
    private JTextField txtUsuario;
    private JPasswordField txtSenha;
    private JButton btnLogin;

    public TelaLogin(AutenticacaoService authService) {
        this.authService = authService;

        setTitle("Login do Operador");
        setSize(340, 240);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        initUI();
    }

    private void initUI() {
        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Usuário:"));
        txtUsuario = new JTextField();
        panel.add(txtUsuario);

        panel.add(new JLabel("Senha:"));
        txtSenha = new JPasswordField();
        panel.add(txtSenha);

        JLabel lblDica = new JLabel("Use: admin / 1234 ou caixa1 / senha1");
        lblDica.setFont(new Font("Arial", Font.PLAIN, 11));
        panel.add(lblDica);
        panel.add(new JLabel());

        btnLogin = new JButton("Entrar");
        btnLogin.addActionListener(e -> realizarLogin());

        JButton btnSair = new JButton("Sair");
        btnSair.addActionListener(e -> System.exit(0));

        panel.add(btnLogin);
        panel.add(btnSair);

        add(panel, BorderLayout.CENTER);
        getRootPane().setDefaultButton(btnLogin);
    }

    private void realizarLogin() {
        String usuario = txtUsuario.getText();
        String senha = new String(txtSenha.getPassword());

        if (authService.login(usuario, senha)) {
            JOptionPane.showMessageDialog(this, "Bem-vindo(a), " + authService.getOperadorLogado().getNome() + "!");

            VendaController vendaController = new VendaController();
            vendaController.setOperadorResponsavel(authService.getOperadorLogado().getNome());
            TelaPDV telaPDV = new TelaPDV(vendaController);
            telaPDV.setVisible(true);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Usuário ou senha incorretos.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
