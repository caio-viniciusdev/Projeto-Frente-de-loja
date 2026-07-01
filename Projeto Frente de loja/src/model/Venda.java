package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class Venda implements Serializable {
    private ArrayList<ItemVenda> itens;
    private Cliente cliente;
    private double descontoPercentual;
    private LocalDateTime dataHora;
    private String operadorResponsavel;

    public Venda() {
        this.itens = new ArrayList<>();
        this.dataHora = LocalDateTime.now();
        this.descontoPercentual = 0.0;
    }

    public void adicionarItem(ItemVenda item) {
        itens.add(item);
    }

    public double calcularSubtotal() {
        double subtotal = 0;
        for (ItemVenda item : itens) {
            subtotal += item.getSubtotal();
        }
        return subtotal;
    }

    public double calcularDesconto() {
        return calcularSubtotal() * (descontoPercentual / 100.0);
    }

    public double calcularTotal() {
        return calcularSubtotal() - calcularDesconto();
    }

    public ArrayList<ItemVenda> getItens() {
        return itens;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public double getDescontoPercentual() {
        return descontoPercentual;
    }

    public void setDescontoPercentual(double descontoPercentual) {
        this.descontoPercentual = descontoPercentual;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public String getOperadorResponsavel() {
        return operadorResponsavel;
    }

    public void setOperadorResponsavel(String operadorResponsavel) {
        this.operadorResponsavel = operadorResponsavel;
    }
}
