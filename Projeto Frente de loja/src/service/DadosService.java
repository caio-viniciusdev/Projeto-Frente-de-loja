package service;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import model.Cliente;
import model.Operador;
import model.Produto;
import model.Venda;

public class DadosService {
    private static DadosService instancia;
    private static final String ARQUIVO_DADOS = "dados" + File.separator + "pdv-data.ser";

    private List<Produto> produtos;
    private List<Cliente> clientes;
    private List<Operador> operadores;
    private List<Venda> historicoVendas;

    private DadosService() {
        produtos = new ArrayList<>();
        clientes = new ArrayList<>();
        operadores = new ArrayList<>();
        historicoVendas = new ArrayList<>();
        carregarDados();
    }

    public static DadosService getInstancia() {
        if (instancia == null) {
            instancia = new DadosService();
        }
        return instancia;
    }

    private void carregarDados() {
        File arquivo = new File(ARQUIVO_DADOS);
        if (arquivo.exists()) {
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(arquivo))) {
                DadosPersistidos dados = (DadosPersistidos) in.readObject();
                produtos = dados.produtos != null ? dados.produtos : new ArrayList<>();
                clientes = dados.clientes != null ? dados.clientes : new ArrayList<>();
                operadores = dados.operadores != null ? dados.operadores : new ArrayList<>();
                historicoVendas = dados.historicoVendas != null ? dados.historicoVendas : new ArrayList<>();
                return;
            } catch (Exception ex) {
                System.out.println("Erro ao carregar dados persistidos: " + ex.getMessage());
            }
        }

        carregarDadosIniciais();
        salvarDados();
    }

    private void carregarDadosIniciais() {
        produtos.add(new Produto(1, "Refrigerante", 7.50, 20));
        produtos.add(new Produto(2, "Chocolate", 4.00, 35));
        produtos.add(new Produto(3, "Água", 2.50, 50));

        clientes.add(new Cliente("111.111.111-11", "João Silva"));
        clientes.add(new Cliente("222.222.222-22", "Maria Oliveira"));

        operadores.add(new Operador("admin", "1234", "Administrador"));
        operadores.add(new Operador("caixa1", "senha1", "Operador de Caixa 1"));
    }

    private void salvarDados() {
        File arquivo = new File(ARQUIVO_DADOS);
        File pasta = arquivo.getParentFile();
        if (pasta != null && !pasta.exists()) {
            pasta.mkdirs();
        }

        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(arquivo))) {
            out.writeObject(new DadosPersistidos(produtos, clientes, operadores, historicoVendas));
        } catch (IOException ex) {
            System.out.println("Erro ao salvar dados: " + ex.getMessage());
        }
    }

    public List<Produto> getProdutos() {
        return produtos;
    }

    public Optional<Produto> buscarProdutoPorCodigo(int codigo) {
        return produtos.stream().filter(p -> p.getCodigo() == codigo).findFirst();
    }

    public List<Produto> buscarProdutoPorNome(String nome) {
        return produtos.stream().filter(p -> p.getNome().toLowerCase().contains(nome.toLowerCase())).toList();
    }

    public List<Cliente> getClientes() {
        return clientes;
    }

    public Optional<Cliente> buscarClientePorCpf(String cpf) {
        return clientes.stream().filter(c -> c.getCpf().equals(cpf)).findFirst();
    }

    public void adicionarCliente(Cliente cliente) {
        if (cliente != null) {
            clientes.add(cliente);
            salvarDados();
        }
    }

    public void adicionarProduto(Produto produto) {
        if (produto != null) {
            produtos.add(produto);
            salvarDados();
        }
    }

    public List<Operador> getOperadores() {
        return operadores;
    }

    public List<Venda> getHistoricoVendas() {
        return historicoVendas;
    }

    public void adicionarVenda(Venda venda) {
        if (venda != null) {
            historicoVendas.add(venda);
            salvarDados();
        }
    }

    private static class DadosPersistidos implements Serializable {
        private final List<Produto> produtos;
        private final List<Cliente> clientes;
        private final List<Operador> operadores;
        private final List<Venda> historicoVendas;

        private DadosPersistidos(List<Produto> produtos, List<Cliente> clientes, List<Operador> operadores, List<Venda> historicoVendas) {
            this.produtos = produtos;
            this.clientes = clientes;
            this.operadores = operadores;
            this.historicoVendas = historicoVendas;
        }
    }
}
