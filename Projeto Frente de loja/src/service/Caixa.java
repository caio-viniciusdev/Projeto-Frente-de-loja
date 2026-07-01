package service;

import java.util.List;
import model.ItemVenda;
import model.Venda;

public class Caixa {

    public Caixa() {
    }

    public double calcularTroco(double valorPago, double total) {
        return valorPago - total;
    }

    public void registrarVenda(Venda venda) {
        for (ItemVenda item : venda.getItens()) {
            item.getProduto().baixarEstoque(item.getQuantidade());
        }

        DadosService.getInstancia().adicionarVenda(venda);
    }

    public double getTotalEmCaixa() {
        return DadosService.getInstancia().getHistoricoVendas().stream()
                .mapToDouble(Venda::calcularTotal)
                .sum();
    }

    public int getQuantidadeVendas() {
        return DadosService.getInstancia().getHistoricoVendas().size();
    }

    public Venda getUltimaVenda() {
        List<Venda> vendas = DadosService.getInstancia().getHistoricoVendas();
        return vendas.isEmpty() ? null : vendas.get(vendas.size() - 1);
    }
}
