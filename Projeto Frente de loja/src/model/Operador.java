package model;

import java.io.Serializable;

public class Operador implements Serializable {
    private String usuario;
    private String senha;
    private String nome;

    public Operador(String usuario, String senha, String nome) {
        this.usuario = usuario;
        this.senha = senha;
        this.nome = nome;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getSenha() {
        return senha;
    }

    public String getNome() {
        return nome;
    }
}
