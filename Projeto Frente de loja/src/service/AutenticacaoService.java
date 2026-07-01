package service;

import model.Operador;
import java.util.Optional;

public class AutenticacaoService {
    
    private Operador operadorLogado;

    public AutenticacaoService() {
    }

    public boolean login(String usuario, String senha) {
        Optional<Operador> op = DadosService.getInstancia().getOperadores()
            .stream()
            .filter(o -> o.getUsuario().equals(usuario) && o.getSenha().equals(senha))
            .findFirst();
            
        if (op.isPresent()) {
            this.operadorLogado = op.get();
            return true;
        }
        return false;
    }

    public Operador getOperadorLogado() {
        return operadorLogado;
    }

    public void logout() {
        this.operadorLogado = null;
    }
}
