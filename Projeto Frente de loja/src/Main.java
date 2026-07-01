import service.AutenticacaoService;
import view.TelaLogin;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                AutenticacaoService authService = new AutenticacaoService();
                TelaLogin tela = new TelaLogin(authService);
                tela.setVisible(true);
            }
        });
    }
}
