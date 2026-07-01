package controller;

import java.util.List;
import java.util.Optional;
import model.Cliente;
import model.ItemVenda;
import model.Produto;
import model.Venda;
import service.Caixa;
import service.DadosService;

public class VendaController {
    private Venda vendaAtual;
    private Caixa caixa;
    private DadosService dadosService;
    private String operadorResponsavel;

    public VendaController() {
        this.caixa = new Caixa();
        this.dadosService = DadosService.getInstancia();
    }

    public void setOperadorResponsavel(String operadorResponsavel) {
        this.operadorResponsavel = operadorResponsavel;
    }

    public void iniciarNovaVenda() {
        this.vendaAtual = new Venda();
        if (operadorResponsavel != null && !operadorResponsavel.isBlank()) {
            this.vendaAtual.setOperadorResponsavel(operadorResponsavel);
        }
    }

    public Venda getVendaAtual() {
        return vendaAtual;
    }

    public Produto buscarProdutoPorCodigo(int codigo) throws Exception {
        Optional<Produto> produto = dadosService.buscarProdutoPorCodigo(codigo);
        if (produto.isPresent()) {
            return produto.get();
        } else {
            throw new Exception("Produto não encontrado.");
        }
    }

    public List<Produto> buscarProdutoPorNome(String nome) {
        return dadosService.buscarProdutoPorNome(nome);
    }

    public List<Produto> pesquisarProdutos(String texto) {
        if (texto == null || texto.isBlank()) {
            return getTodosProdutos();
        }

        try {
            int codigo = Integer.parseInt(texto.trim());
            Produto produto = buscarProdutoPorCodigo(codigo);
            return List.of(produto);
        } catch (NumberFormatException ex) {
            return buscarProdutoPorNome(texto);
        } catch (Exception ex) {
            return List.of();
        }
    }

    public void adicionarProduto(int codigo, int quantidade) throws Exception {
        if (vendaAtual == null) {
            iniciarNovaVenda();
        }

        Produto produto = buscarProdutoPorCodigo(codigo);

        if (quantidade <= 0) {
            throw new Exception("A quantidade deve ser maior que zero.");
        }

        if (produto.getEstoque() < quantidade) {
            throw new Exception("Estoque insuficiente. Estoque atual: " + produto.getEstoque());
        }

        ItemVenda item = new ItemVenda(produto, quantidade);
        vendaAtual.adicionarItem(item);
    }

    public Cliente buscarClientePorCpf(String cpf) throws Exception {
        Optional<Cliente> cliente = dadosService.buscarClientePorCpf(cpf);
        if (cliente.isPresent()) {
            return cliente.get();
        } else {
            throw new Exception("Cliente não encontrado.");
        }
    }

    public void associarClienteAVenda(String cpf) throws Exception {
        if (vendaAtual == null) iniciarNovaVenda();
        Cliente cliente = buscarClientePorCpf(cpf);
        vendaAtual.setCliente(cliente);
    }

    public void aplicarDesconto(double percentual) {
        if (vendaAtual != null) {
            vendaAtual.setDescontoPercentual(percentual);
        }
    }

    public double finalizarVenda(double valorPago) throws Exception {
        if (vendaAtual == null || vendaAtual.getItens().isEmpty()) {
            throw new Exception("Nenhum item na venda.");
        }

        double total = vendaAtual.calcularTotal();
        if (valorPago < total) {
            throw new Exception("Valor pago é insuficiente. Total: R$ " + String.format("%.2f", total));
        }

        if (operadorResponsavel != null && !operadorResponsavel.isBlank()) {
            vendaAtual.setOperadorResponsavel(operadorResponsavel);
        }

        double troco = caixa.calcularTroco(valorPago, total);
        caixa.registrarVenda(vendaAtual);

        return troco;
    }

    public void cancelarVenda() {
        this.vendaAtual = null;
    }

    public List<Produto> getTodosProdutos() {
        return dadosService.getProdutos();
    }

    public List<Cliente> getTodosClientes() {
        return dadosService.getClientes();
    }

    public double getTotalEmCaixa() {
        return caixa.getTotalEmCaixa();
    }

    public int getQuantidadeVendas() {
        return caixa.getQuantidadeVendas();
    }

    public Venda getUltimaVenda() {
        return caixa.getUltimaVenda();
    }

    public List<Venda> getHistoricoVendas() {
        return dadosService.getHistoricoVendas();
    }

    public void cadastrarProduto(Produto produto) throws Exception {
        if (produto == null) {
            throw new Exception("Produto inválido.");
        }
        if (produto.getNome() == null || produto.getNome().isBlank()) {
            throw new Exception("Nome do produto é obrigatório.");
        }
        if (dadosService.buscarProdutoPorCodigo(produto.getCodigo()).isPresent()) {
            throw new Exception("Já existe um produto com este código.");
        }
        dadosService.adicionarProduto(produto);
    }

    public void cadastrarCliente(Cliente cliente) throws Exception {
        if (cliente == null) {
            throw new Exception("Cliente inválido.");
        }
        if (cliente.getNome() == null || cliente.getNome().isBlank()) {
            throw new Exception("Nome do cliente é obrigatório.");
        }
        if (cliente.getCpf() == null || cliente.getCpf().isBlank()) {
            throw new Exception("CPF do cliente é obrigatório.");
        }
        if (dadosService.buscarClientePorCpf(cliente.getCpf()).isPresent()) {
            throw new Exception("Já existe um cliente com este CPF.");
        }
        dadosService.adicionarCliente(cliente);
    }
}
