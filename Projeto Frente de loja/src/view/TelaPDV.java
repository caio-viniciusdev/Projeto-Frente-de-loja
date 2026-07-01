package view;

import controller.VendaController;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Cliente;
import model.ItemVenda;
import model.Produto;
import model.Venda;

public class TelaPDV extends JFrame {

    private final VendaController controller;

    private JTextField txtCodigoProduto;
    private JTextField txtQuantidade;
    private JTextField txtCpfCliente;
    private JTextField txtDesconto;
    private JTextField txtBuscaProduto;
    private JTextField txtCodigoCadastro;
    private JTextField txtNomeCadastro;
    private JTextField txtPrecoCadastro;
    private JTextField txtEstoqueCadastro;
    private JTextField txtNomeClienteCadastro;
    private JTextField txtCpfClienteCadastro;

    private JTable tabelaCarrinho;
    private DefaultTableModel modeloTabela;
    private JTable tabelaProdutos;
    private DefaultTableModel modeloProdutos;
    private JTable tabelaHistorico;
    private DefaultTableModel modeloHistorico;
    private JTable tabelaCadProdutos;
    private DefaultTableModel modeloCadProdutos;
    private JTable tabelaCadClientes;
    private DefaultTableModel modeloCadClientes;

    private JLabel lblSubtotal;
    private JLabel lblDesconto;
    private JLabel lblTotal;
    private JTextField txtValorPago;
    private JLabel lblTroco;
    private JLabel lblResumoVendas;
    private JLabel lblReceita;
    private JLabel lblUltimaVenda;

    private JButton btnAdicionar;
    private JButton btnNovaVenda;
    private JButton btnFinalizarVenda;
    private JButton btnCancelarVenda;
    private JButton btnBuscarProduto;
    private JButton btnCadastrarProduto;
    private JButton btnCadastrarCliente;

    public TelaPDV(VendaController controller) {
        this.controller = controller;
        setTitle("Sistema de Frente de Loja (PDV)");
        setSize(1100, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initUI();
        alternarEstadoVenda(false);
        atualizarResumoFluxo();
        buscarProdutos();
        carregarCadastros();
    }

    private void initUI() {
        setLayout(new BorderLayout(10, 10));

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Caixa", criarAbaCaixa());
        abas.addTab("Cadastros", criarAbaCadastros());
        abas.addTab("Histórico de Vendas", criarAbaHistorico());
        abas.addTab("Fluxo do Caixa", criarAbaFluxo());

        add(abas, BorderLayout.CENTER);
    }

    private JPanel criarAbaCaixa() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel pnlTopo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnNovaVenda = new JButton("Nova Venda");
        btnNovaVenda.addActionListener(e -> iniciarNovaVenda());
        pnlTopo.add(btnNovaVenda);

        pnlTopo.add(new JLabel("CPF Cliente:"));
        txtCpfCliente = new JTextField(11);
        txtCpfCliente.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                formatarCpf(txtCpfCliente);
            }
        });
        pnlTopo.add(txtCpfCliente);
        JButton btnAssociar = new JButton("Associar Cliente");
        btnAssociar.addActionListener(e -> associarCliente());
        pnlTopo.add(btnAssociar);

        pnlTopo.add(new JLabel("Desconto (%):"));
        txtDesconto = new JTextField(5);
        pnlTopo.add(txtDesconto);
        JButton btnAplicarDesconto = new JButton("Aplicar");
        btnAplicarDesconto.addActionListener(e -> aplicarDesconto());
        pnlTopo.add(btnAplicarDesconto);

        painel.add(pnlTopo, BorderLayout.NORTH);

        JPanel pnlCentro = new JPanel(new BorderLayout(10, 10));

        JPanel pnlPesquisa = new JPanel(new BorderLayout(5, 5));
        pnlPesquisa.setBorder(BorderFactory.createTitledBorder("Pesquisar produto"));
        JPanel pnlBusca = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlBusca.add(new JLabel("Buscar por nome ou código:"));
        txtBuscaProduto = new JTextField(20);
        pnlBusca.add(txtBuscaProduto);
        btnBuscarProduto = new JButton("Pesquisar");
        btnBuscarProduto.addActionListener(e -> buscarProdutos());
        pnlBusca.add(btnBuscarProduto);
        pnlPesquisa.add(pnlBusca, BorderLayout.NORTH);

        modeloProdutos = new DefaultTableModel(new String[]{"Código", "Nome", "Preço", "Estoque"}, 0);
        tabelaProdutos = new JTable(modeloProdutos);
        tabelaProdutos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelaProdutos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabelaProdutos.getSelectedRow() >= 0) {
                int linha = tabelaProdutos.getSelectedRow();
                txtCodigoProduto.setText(String.valueOf(modeloProdutos.getValueAt(linha, 0)));
            }
        });
        pnlPesquisa.add(new JScrollPane(tabelaProdutos), BorderLayout.CENTER);

        pnlCentro.add(pnlPesquisa, BorderLayout.WEST);

        JPanel pnlDireita = new JPanel(new BorderLayout(10, 10));
        JPanel pnlVenda = new JPanel(new BorderLayout());
        pnlVenda.setBorder(BorderFactory.createTitledBorder("Carrinho"));

        JPanel pnlCampos = new JPanel(new GridLayout(3, 2, 5, 5));
        pnlCampos.add(new JLabel("Código:"));
        txtCodigoProduto = new JTextField();
        pnlCampos.add(txtCodigoProduto);
        pnlCampos.add(new JLabel("Quantidade:"));
        txtQuantidade = new JTextField("1");
        pnlCampos.add(txtQuantidade);
        btnAdicionar = new JButton("Adicionar ao Carrinho");
        btnAdicionar.addActionListener(e -> adicionarProduto());
        pnlCampos.add(btnAdicionar);
        pnlVenda.add(pnlCampos, BorderLayout.NORTH);

        modeloTabela = new DefaultTableModel(new String[]{"Código", "Produto", "Qtd", "Preço Un.", "Subtotal"}, 0);
        tabelaCarrinho = new JTable(modeloTabela);
        JScrollPane scrollCarrinho = new JScrollPane(tabelaCarrinho);
        pnlVenda.add(scrollCarrinho, BorderLayout.CENTER);

        JPanel pnlFinanceiro = new JPanel(new GridLayout(5, 2, 8, 8));
        pnlFinanceiro.setBorder(BorderFactory.createTitledBorder("Resumo Financeiro"));
        pnlFinanceiro.add(new JLabel("Subtotal:"));
        lblSubtotal = new JLabel("R$ 0,00");
        pnlFinanceiro.add(lblSubtotal);
        pnlFinanceiro.add(new JLabel("Desconto:"));
        lblDesconto = new JLabel("R$ 0,00");
        pnlFinanceiro.add(lblDesconto);
        pnlFinanceiro.add(new JLabel("Total:"));
        lblTotal = new JLabel("R$ 0,00");
        pnlFinanceiro.add(lblTotal);
        pnlFinanceiro.add(new JLabel("Valor Pago:"));
        txtValorPago = new JTextField();
        pnlFinanceiro.add(txtValorPago);
        pnlFinanceiro.add(new JLabel("Troco:"));
        lblTroco = new JLabel("R$ 0,00");
        pnlFinanceiro.add(lblTroco);

        JPanel pnlBotoes = new JPanel(new GridLayout(2, 1, 5, 5));
        btnFinalizarVenda = new JButton("Finalizar Venda");
        btnFinalizarVenda.setBackground(new Color(0, 140, 0));
        btnFinalizarVenda.setForeground(Color.WHITE);
        btnFinalizarVenda.addActionListener(e -> finalizarVenda());
        btnCancelarVenda = new JButton("Cancelar Venda");
        btnCancelarVenda.setBackground(new Color(180, 0, 0));
        btnCancelarVenda.setForeground(Color.WHITE);
        btnCancelarVenda.addActionListener(e -> cancelarVenda());
        pnlBotoes.add(btnFinalizarVenda);
        pnlBotoes.add(btnCancelarVenda);

        pnlDireita.add(pnlVenda, BorderLayout.CENTER);
        pnlDireita.add(pnlFinanceiro, BorderLayout.NORTH);
        pnlDireita.add(pnlBotoes, BorderLayout.SOUTH);

        pnlCentro.add(pnlDireita, BorderLayout.CENTER);
        painel.add(pnlCentro, BorderLayout.CENTER);

        return painel;
    }

    private JPanel criarAbaCadastros() {
        JPanel painel = new JPanel(new GridLayout(1, 2, 14, 14));
        painel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        painel.setBackground(new Color(245, 247, 250));

        JPanel pnlProdutos = new JPanel(new BorderLayout(10, 10));
        pnlProdutos.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(180, 190, 200)), "Cadastro de Produto"));
        pnlProdutos.setBackground(Color.WHITE);

        JPanel formProdutos = new JPanel(new GridBagLayout());
        formProdutos.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;

        adicionarCampo(formProdutos, gbc, 0, 0, "Código:", txtCodigoCadastro = new JTextField(16));
        adicionarCampo(formProdutos, gbc, 0, 1, "Nome:", txtNomeCadastro = new JTextField(16));
        adicionarCampo(formProdutos, gbc, 0, 2, "Preço (R$):", txtPrecoCadastro = new JTextField(16));
        adicionarCampo(formProdutos, gbc, 0, 3, "Estoque:", txtEstoqueCadastro = new JTextField(16));
        pnlProdutos.add(formProdutos, BorderLayout.NORTH);

        btnCadastrarProduto = new JButton("Salvar");
        btnCadastrarProduto.setPreferredSize(new Dimension(100, 30));
        btnCadastrarProduto.addActionListener(e -> cadastrarProduto());
        JPanel footerProdutos = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footerProdutos.setBackground(Color.WHITE);
        footerProdutos.add(btnCadastrarProduto);
        pnlProdutos.add(footerProdutos, BorderLayout.SOUTH);

        modeloCadProdutos = new DefaultTableModel(new String[]{"Código", "Nome", "Preço", "Estoque"}, 0);
        tabelaCadProdutos = new JTable(modeloCadProdutos);
        JScrollPane scrollProdutos = new JScrollPane(tabelaCadProdutos);
        pnlProdutos.add(scrollProdutos, BorderLayout.CENTER);

        JPanel pnlClientes = new JPanel(new BorderLayout(10, 10));
        pnlClientes.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(180, 190, 200)), "Cadastro de Cliente"));
        pnlClientes.setBackground(Color.WHITE);

        JPanel formClientes = new JPanel(new GridBagLayout());
        formClientes.setBackground(Color.WHITE);
        GridBagConstraints gbcCliente = new GridBagConstraints();
        gbcCliente.insets = new Insets(8, 8, 8, 8);
        gbcCliente.anchor = GridBagConstraints.WEST;

        adicionarCampo(formClientes, gbcCliente, 0, 0, "Nome:", txtNomeClienteCadastro = new JTextField(16));
        txtCpfClienteCadastro = new JTextField(16);
        txtCpfClienteCadastro.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                formatarCpf(txtCpfClienteCadastro);
            }
        });
        adicionarCampo(formClientes, gbcCliente, 0, 1, "CPF:", txtCpfClienteCadastro);
        pnlClientes.add(formClientes, BorderLayout.NORTH);

        btnCadastrarCliente = new JButton("Salvar");
        btnCadastrarCliente.setPreferredSize(new Dimension(100, 30));
        btnCadastrarCliente.addActionListener(e -> cadastrarCliente());
        JPanel footerClientes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footerClientes.setBackground(Color.WHITE);
        footerClientes.add(btnCadastrarCliente);
        pnlClientes.add(footerClientes, BorderLayout.SOUTH);

        modeloCadClientes = new DefaultTableModel(new String[]{"Nome", "CPF"}, 0);
        tabelaCadClientes = new JTable(modeloCadClientes);
        JScrollPane scrollClientes = new JScrollPane(tabelaCadClientes);
        pnlClientes.add(scrollClientes, BorderLayout.CENTER);

        painel.add(pnlProdutos);
        painel.add(pnlClientes);
        return painel;
    }

    private void adicionarCampo(JPanel painel, GridBagConstraints gbc, int coluna, int linha, String labelText, JTextField campo) {
        gbc.gridx = coluna;
        gbc.gridy = linha;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.WEST;
        painel.add(new JLabel(labelText), gbc);

        gbc.gridx = coluna + 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        painel.add(campo, gbc);
    }

    private void formatarCpf(JTextField campo) {
        String valor = campo.getText().replaceAll("\\D", "");
        StringBuilder cpfFormatado = new StringBuilder();

        for (int i = 0; i < valor.length() && i < 11; i++) {
            if (i == 3 || i == 6) {
                cpfFormatado.append('.');
            } else if (i == 9) {
                cpfFormatado.append('-');
            }
            cpfFormatado.append(valor.charAt(i));
        }

        campo.setText(cpfFormatado.toString());
        campo.setCaretPosition(campo.getText().length());
    }

    private JPanel criarAbaHistorico() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modeloHistorico = new DefaultTableModel(new String[]{"ID Produto", "Data/Hora", "Cliente", "Desconto", "Total (R$)", "Quem realizou"}, 0);
        tabelaHistorico = new JTable(modeloHistorico);
        carregarHistorico();
        painel.add(new JScrollPane(tabelaHistorico), BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarAbaFluxo() {
        JPanel painel = new JPanel(new BorderLayout(12, 12));
        painel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        painel.setBackground(new Color(245, 247, 250));

        JPanel cards = new JPanel(new GridLayout(3, 2, 12, 12));
        cards.setBackground(new Color(245, 247, 250));

        JPanel cardVendas = criarCardFluxo("Quantidade de vendas", "0", lblResumoVendas = new JLabel("0"));
        JPanel cardReceita = criarCardFluxo("Receita total em caixa", "R$ 0,00", lblReceita = new JLabel("R$ 0,00"));
        JPanel cardUltima = criarCardFluxo("Última venda", "Nenhuma venda registrada", lblUltimaVenda = new JLabel("Nenhuma venda registrada"));

        cards.add(cardVendas);
        cards.add(cardReceita);
        cards.add(cardUltima);
        cards.add(new JPanel());
        cards.add(new JPanel());
        cards.add(new JPanel());

        painel.add(cards, BorderLayout.CENTER);
        return painel;
    }

    private JPanel criarCardFluxo(String titulo, String valorPadrao, JLabel valorLabel) {
        JPanel card = new JPanel(new BorderLayout(6, 6));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 205, 210)),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        card.setBackground(Color.WHITE);

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 13));
        valorLabel.setFont(new Font("Arial", Font.BOLD, 20));
        valorLabel.setForeground(new Color(30, 100, 180));

        card.add(lblTitulo, BorderLayout.NORTH);
        card.add(valorLabel, BorderLayout.CENTER);
        return card;
    }

    private void alternarEstadoVenda(boolean emAndamento) {
        btnNovaVenda.setEnabled(!emAndamento);
        txtCpfCliente.setEnabled(emAndamento);
        txtDesconto.setEnabled(emAndamento);
        txtCodigoProduto.setEnabled(emAndamento);
        txtQuantidade.setEnabled(emAndamento);
        btnAdicionar.setEnabled(emAndamento);
        txtValorPago.setEnabled(emAndamento);
        btnFinalizarVenda.setEnabled(emAndamento);
        btnCancelarVenda.setEnabled(emAndamento);
        btnBuscarProduto.setEnabled(!emAndamento || true);

        if (!emAndamento) {
            limparCamposVenda();
            controller.cancelarVenda();
        }
    }

    private void limparCamposVenda() {
        if (txtCodigoProduto != null) txtCodigoProduto.setText("");
        if (txtQuantidade != null) txtQuantidade.setText("1");
        if (txtCpfCliente != null) txtCpfCliente.setText("");
        if (txtDesconto != null) txtDesconto.setText("");
        if (txtValorPago != null) txtValorPago.setText("");
        if (lblSubtotal != null) lblSubtotal.setText("R$ 0,00");
        if (lblDesconto != null) lblDesconto.setText("R$ 0,00");
        if (lblTotal != null) lblTotal.setText("R$ 0,00");
        if (lblTroco != null) lblTroco.setText("R$ 0,00");
        if (modeloTabela != null) modeloTabela.setRowCount(0);
    }

    private void iniciarNovaVenda() {
        controller.iniciarNovaVenda();
        alternarEstadoVenda(true);
        txtCodigoProduto.requestFocus();
    }

    private void adicionarProduto() {
        try {
            int codigo = Integer.parseInt(txtCodigoProduto.getText());
            int qtde = Integer.parseInt(txtQuantidade.getText());

            controller.adicionarProduto(codigo, qtde);

            atualizarCarrinho();
            txtCodigoProduto.setText("");
            txtQuantidade.setText("1");
            txtCodigoProduto.requestFocus();
            buscarProdutos();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Código e Quantidade devem ser numéricos.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void associarCliente() {
        try {
            String cpf = txtCpfCliente.getText();
            controller.associarClienteAVenda(cpf);
            JOptionPane.showMessageDialog(this, "Cliente associado com sucesso: " + controller.getVendaAtual().getCliente().getNome());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aplicarDesconto() {
        try {
            double desc = Double.parseDouble(txtDesconto.getText().replace(",", "."));
            controller.aplicarDesconto(desc);
            atualizarCarrinho();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Valor de desconto inválido.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarCarrinho() {
        if (modeloTabela == null) return;
        modeloTabela.setRowCount(0);

        if (controller.getVendaAtual() != null) {
            for (ItemVenda item : controller.getVendaAtual().getItens()) {
                modeloTabela.addRow(new Object[]{
                        item.getProduto().getCodigo(),
                        item.getProduto().getNome(),
                        item.getQuantidade(),
                        String.format("R$ %.2f", item.getProduto().getPreco()),
                        String.format("R$ %.2f", item.getSubtotal())
                });
            }

            double subtotal = controller.getVendaAtual().calcularSubtotal();
            double desconto = controller.getVendaAtual().calcularDesconto();
            double total = controller.getVendaAtual().calcularTotal();

            lblSubtotal.setText(String.format("R$ %.2f", subtotal));
            lblDesconto.setText(String.format("R$ %.2f", desconto));
            lblTotal.setText(String.format("R$ %.2f", total));
        }
    }

    private void finalizarVenda() {
        try {
            double valorPago = Double.parseDouble(txtValorPago.getText().replace(",", "."));
            double troco = controller.finalizarVenda(valorPago);
            Venda vendaFinalizada = controller.getVendaAtual();

            lblTroco.setText(String.format("R$ %.2f", troco));
            String textoRecibo = montarTextoRecibo(vendaFinalizada, valorPago, troco);
            exibirRecibo(textoRecibo);
            JOptionPane.showMessageDialog(this, "Venda finalizada!\nTroco: R$ " + String.format("%.2f", troco), "Sucesso", JOptionPane.INFORMATION_MESSAGE);

            alternarEstadoVenda(false);
            atualizarResumoFluxo();
            carregarHistorico();
            buscarProdutos();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Valor pago inválido.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cancelarVenda() {
        int resp = JOptionPane.showConfirmDialog(this, "Deseja realmente cancelar a venda?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (resp == JOptionPane.YES_OPTION) {
            alternarEstadoVenda(false);
        }
    }

    private String montarTextoRecibo(Venda venda, double valorPago, double troco) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== RECIBO DE COMPRA ===\n");
        sb.append("PDV - Sistema de Frente de Loja\n");
        sb.append("Data/Hora: ").append(venda.getDataHora().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("\n");
        sb.append("Operador: ").append(venda.getOperadorResponsavel() != null ? venda.getOperadorResponsavel() : "Sistema").append("\n");
        sb.append("Cliente: ").append(venda.getCliente() != null ? venda.getCliente().getNome() : "Sem cliente").append("\n");
        sb.append("CPF: ").append(venda.getCliente() != null ? venda.getCliente().getCpf() : "Não informado").append("\n");
        sb.append("--------------------------------\n");
        sb.append(String.format("%-18s %5s %10s\n", "Produto", "Qtd", "Subtotal"));

        for (ItemVenda item : venda.getItens()) {
            String nome = item.getProduto().getNome();
            if (nome.length() > 18) {
                nome = nome.substring(0, 18);
            }
            sb.append(String.format("%-18s %5d %10s\n", nome, item.getQuantidade(), String.format("R$ %.2f", item.getSubtotal())));
        }

        sb.append("--------------------------------\n");
        sb.append(String.format("%-20s %10s\n", "Subtotal:", String.format("R$ %.2f", venda.calcularSubtotal())));
        sb.append(String.format("%-20s %10s\n", "Desconto:", String.format("R$ %.2f", venda.calcularDesconto())));
        sb.append(String.format("%-20s %10s\n", "TOTAL:", String.format("R$ %.2f", venda.calcularTotal())));
        sb.append(String.format("%-20s %10s\n", "Valor Pago:", String.format("R$ %.2f", valorPago)));
        sb.append(String.format("%-20s %10s\n", "Troco:", String.format("R$ %.2f", troco)));
        sb.append("\nObrigado pela preferência!\n");
        return sb.toString();
    }

    private void exibirRecibo(String texto) {
        JTextArea areaRecibo = new JTextArea(texto);
        areaRecibo.setEditable(false);
        areaRecibo.setFont(new Font("Monospaced", Font.PLAIN, 12));
        areaRecibo.setLineWrap(false);

        JScrollPane scroll = new JScrollPane(areaRecibo);
        scroll.setPreferredSize(new Dimension(420, 420));

        JOptionPane.showMessageDialog(this, scroll, "Recibo de Compra", JOptionPane.INFORMATION_MESSAGE);
    }

    private void buscarProdutos() {
        if (modeloProdutos == null) return;
        modeloProdutos.setRowCount(0);
        List<Produto> produtos = controller.pesquisarProdutos(txtBuscaProduto != null ? txtBuscaProduto.getText() : "");
        for (Produto p : produtos) {
            modeloProdutos.addRow(new Object[]{p.getCodigo(), p.getNome(), String.format("R$ %.2f", p.getPreco()), p.getEstoque()});
        }
    }

    private void carregarCadastros() {
        if (modeloCadProdutos != null) {
            modeloCadProdutos.setRowCount(0);
            for (Produto produto : controller.getTodosProdutos()) {
                modeloCadProdutos.addRow(new Object[]{produto.getCodigo(), produto.getNome(), String.format("R$ %.2f", produto.getPreco()), produto.getEstoque()});
            }
        }

        if (modeloCadClientes != null) {
            modeloCadClientes.setRowCount(0);
            for (Cliente cliente : controller.getTodosClientes()) {
                modeloCadClientes.addRow(new Object[]{cliente.getNome(), cliente.getCpf()});
            }
        }
    }

    private void cadastrarProduto() {
        try {
            int codigo = Integer.parseInt(txtCodigoCadastro.getText());
            String nome = txtNomeCadastro.getText().trim();
            double preco = Double.parseDouble(txtPrecoCadastro.getText().replace(",", "."));
            int estoque = Integer.parseInt(txtEstoqueCadastro.getText());

            controller.cadastrarProduto(new Produto(codigo, nome, preco, estoque));
            JOptionPane.showMessageDialog(this, "Produto cadastrado com sucesso.");
            txtCodigoCadastro.setText("");
            txtNomeCadastro.setText("");
            txtPrecoCadastro.setText("");
            txtEstoqueCadastro.setText("");
            buscarProdutos();
            carregarCadastros();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Código, preço e estoque devem ser numéricos.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cadastrarCliente() {
        try {
            String nome = txtNomeClienteCadastro.getText().trim();
            String cpf = txtCpfClienteCadastro.getText().trim();
            if (nome.isBlank() || cpf.isBlank()) {
                throw new Exception("Nome e CPF são obrigatórios.");
            }
            controller.cadastrarCliente(new Cliente(cpf, nome));
            JOptionPane.showMessageDialog(this, "Cliente cadastrado com sucesso.");
            txtNomeClienteCadastro.setText("");
            txtCpfClienteCadastro.setText("");
            carregarCadastros();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void carregarHistorico() {
        if (modeloHistorico == null) return;
        modeloHistorico.setRowCount(0);
        for (Venda venda : controller.getHistoricoVendas()) {
            StringBuilder idsProdutos = new StringBuilder();
            for (ItemVenda item : venda.getItens()) {
                if (idsProdutos.length() > 0) idsProdutos.append(", ");
                idsProdutos.append(item.getProduto().getCodigo());
            }

            String cliente = venda.getCliente() != null ? venda.getCliente().getNome() : "Sem cliente";
            String desconto = String.format("%.2f%%", venda.getDescontoPercentual());
            String total = String.format("R$ %.2f", venda.calcularTotal());
            String operador = venda.getOperadorResponsavel() != null ? venda.getOperadorResponsavel() : "Sistema";
            String dataHora = venda.getDataHora().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));

            modeloHistorico.addRow(new Object[]{idsProdutos.toString(), dataHora, cliente, desconto, total, operador});
        }
    }

    private void atualizarResumoFluxo() {
        if (lblResumoVendas != null) lblResumoVendas.setText(String.valueOf(controller.getQuantidadeVendas()));
        if (lblReceita != null) lblReceita.setText(String.format("R$ %.2f", controller.getTotalEmCaixa()));
        if (lblUltimaVenda != null) {
            Venda ultima = controller.getUltimaVenda();
            if (ultima != null) {
                lblUltimaVenda.setText(ultima.getDataHora().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")) + " - " + (ultima.getCliente() != null ? ultima.getCliente().getNome() : "Sem cliente"));
            } else {
                lblUltimaVenda.setText("Nenhuma venda registrada");
            }
        }
    }
}
