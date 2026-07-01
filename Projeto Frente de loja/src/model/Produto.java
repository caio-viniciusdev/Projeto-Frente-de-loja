package model;

import java.io.Serializable;

public class Produto implements Serializable {
    private int codigo;
    private String nome;
    private double preco;
    private int estoque;

    public Produto(int codigo, String nome, double preco, int estoque) {
        this.codigo = codigo;
        this.nome = nome;
        this.preco = preco;
        this.estoque = estoque;
    }

    public int getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public double getPreco() {
        return preco;
    }

    public int getEstoque() {
        return estoque;
    }

    public void baixarEstoque(int quantidade) {
        if (this.estoque >= quantidade) {
            this.estoque -= quantidade;
        } else {
            throw new IllegalArgumentException("Estoque insuficiente para o produto: " + nome);
        }
    }

    @Override
    public String toString() {
        return codigo + " - " + nome + " (R$ " + String.format("%.2f", preco) + ") - Est: " + estoque;
    }
}
