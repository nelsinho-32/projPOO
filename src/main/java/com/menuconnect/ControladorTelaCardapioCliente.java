package com.menuconnect;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class ControladorTelaCardapioCliente implements Initializable {

    // --- Componentes da Tela ---
    @FXML private Label rotuloMensagemCliente;
    @FXML private Label rotuloValorTotal;

    // --- Tabela do Cardápio ---
    @FXML private TableView<Prato> tabelaCardapio;
    @FXML private TableColumn<Prato, String> colunaNomeCardapio;
    @FXML private TableColumn<Prato, String> colunaDescricaoCardapio;
    @FXML private TableColumn<Prato, Double> colunaPrecoCardapio;

    // --- Tabela do Carrinho ---
    @FXML private TableView<Prato> tabelaCarrinho;
    @FXML private TableColumn<Prato, String> colunaNomeCarrinho;
    @FXML private TableColumn<Prato, Double> colunaPrecoCarrinho;

    // --- Listas Observáveis e Banco ---
    private PratoDAO bancoDeDadosPrato = new PratoDAO();
    private ObservableList<Prato> listaCardapio;
    private ObservableList<Prato> listaCarrinho; // Começa vazia

    // --- Componentes do Cupom ---
    @FXML private TextField campoCupom;
    @FXML private Label rotuloDesconto;

    private CupomDAO bancoDeDadosCupom = new CupomDAO();
    private double porcentagemDescontoAtual = 0.0;
    
    private double valorTotalDoPedido = 0.0;

    @Override
    public void initialize(URL localizacao, ResourceBundle recursos) {
        // 1. Configurar as colunas do Cardápio
        colunaNomeCardapio.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colunaDescricaoCardapio.setCellValueFactory(new PropertyValueFactory<>("descricao"));
        colunaPrecoCardapio.setCellValueFactory(new PropertyValueFactory<>("preco"));

        // 2. Configurar as colunas do Carrinho
        colunaNomeCarrinho.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colunaPrecoCarrinho.setCellValueFactory(new PropertyValueFactory<>("preco"));

        // 3. Inicializar a lista do carrinho vazia
        listaCarrinho = FXCollections.observableArrayList();
        tabelaCarrinho.setItems(listaCarrinho);

        // 4. Carregar os pratos do banco de dados
        carregarCardapio();
    }

    private void carregarCardapio() {
        List<Prato> listaDoBanco = bancoDeDadosPrato.listarTodosPratos();
        listaCardapio = FXCollections.observableArrayList(listaDoBanco);
        tabelaCardapio.setItems(listaCardapio);
    }

    @FXML
    public void acaoAdicionarAoCarrinho(ActionEvent evento) {
        Prato pratoSelecionado = tabelaCardapio.getSelectionModel().getSelectedItem();

        if (pratoSelecionado != null) {
            // Adiciona a cópia do prato na lista do carrinho
            listaCarrinho.add(pratoSelecionado);
            
            // Recalcula o total
            atualizarValorTotal();
            
            rotuloMensagemCliente.setText(pratoSelecionado.getNome() + " adicionado ao carrinho!");
            rotuloMensagemCliente.setStyle("-fx-text-fill: green;");
        } else {
            rotuloMensagemCliente.setText("Selecione um prato do cardápio primeiro.");
            rotuloMensagemCliente.setStyle("-fx-text-fill: red;");
        }
    }

    @FXML
    public void acaoRemoverDoCarrinho(ActionEvent evento) {
        Prato pratoSelecionadoNoCarrinho = tabelaCarrinho.getSelectionModel().getSelectedItem();

        if (pratoSelecionadoNoCarrinho != null) {
            // Remove o prato da lista do carrinho
            listaCarrinho.remove(pratoSelecionadoNoCarrinho);
            
            // Recalcula o total
            atualizarValorTotal();
            
            rotuloMensagemCliente.setText(pratoSelecionadoNoCarrinho.getNome() + " removido.");
            rotuloMensagemCliente.setStyle("-fx-text-fill: orange;");
        }
    }

    private void atualizarValorTotal() {
        double subtotal = 0.0;
        
        // Soma o preço de todos os pratos
        for (Prato prato : listaCarrinho) {
            subtotal += prato.getPreco();
        }
        
        // Calcula o valor em Reais (R$) do desconto
        double valorDescontoEmReais = subtotal * (porcentagemDescontoAtual / 100.0);
        
        // O valor final é o subtotal menos o desconto
        valorTotalDoPedido = subtotal - valorDescontoEmReais;
        
        // Atualiza os textos na tela
        if (porcentagemDescontoAtual > 0) {
            rotuloDesconto.setText(String.format("Desconto (%.1f%%): - R$ %.2f", porcentagemDescontoAtual, valorDescontoEmReais));
        } else {
            rotuloDesconto.setText("Desconto: R$ 0.00");
        }
        
        rotuloValorTotal.setText(String.format("R$ %.2f", valorTotalDoPedido));
    }

    @FXML
    public void acaoFinalizarPedido(ActionEvent evento) {
        if (listaCarrinho.isEmpty()) {
            rotuloMensagemCliente.setText("Seu carrinho está vazio!");
            rotuloMensagemCliente.setStyle("-fx-text-fill: red;");
            return;
        }

        // TODO: Futuramente, salvaremos este pedido no banco de dados aqui.
        
        rotuloMensagemCliente.setText("Pedido realizado com sucesso! Total: " + String.format("R$ %.2f", valorTotalDoPedido));
        rotuloMensagemCliente.setStyle("-fx-text-fill: blue;");
        
        // Limpa o carrinho após a compra
        listaCarrinho.clear();
        atualizarValorTotal();
    }

    @FXML
    public void acaoAplicarCupom(ActionEvent evento) {
        String codigoDigitado = campoCupom.getText();

        if (codigoDigitado.isEmpty()) {
            porcentagemDescontoAtual = 0.0;
            atualizarValorTotal();
            return;
        }

        // Chama o nosso DAO de Marketing
        Cupom cupomEncontrado = bancoDeDadosCupom.buscarCupomPorCodigo(codigoDigitado);

        if (cupomEncontrado != null) {
            // Se achou, guarda a porcentagem (ex: 10.0) na memória da tela
            porcentagemDescontoAtual = cupomEncontrado.getPorcentagemDesconto();
            rotuloMensagemCliente.setText("Cupom '" + cupomEncontrado.getCodigo() + "' aplicado com sucesso!");
            rotuloMensagemCliente.setStyle("-fx-text-fill: green;");
        } else {
            // Se for inválido ou inativo
            porcentagemDescontoAtual = 0.0;
            rotuloMensagemCliente.setText("Cupom inválido ou expirado.");
            rotuloMensagemCliente.setStyle("-fx-text-fill: red;");
            campoCupom.clear();
        }

        // Recalcula o carrinho imediatamente para mostrar o novo preço
        atualizarValorTotal();
    }

    @FXML
    public void acaoSair(ActionEvent evento) {
        try {
            // 1. Carrega o arquivo visual da Tela de Login
            javafx.fxml.FXMLLoader carregador = new javafx.fxml.FXMLLoader(getClass().getResource("TelaLogin.fxml"));
            javafx.scene.Parent raizVisualLogin = carregador.load();
            
            // 2. Cria a cena com o tamanho exato da janela de login (400x450)
            javafx.scene.Scene cenaLogin = new javafx.scene.Scene(raizVisualLogin, 400, 450);
            
            // 3. Pega a Janela (Stage) atual a partir do botão que foi clicado
            javafx.scene.Node botaoClicado = (javafx.scene.Node) evento.getSource();
            javafx.stage.Stage janelaAtual = (javafx.stage.Stage) botaoClicado.getScene().getWindow();
            
            // 4. Aplica a cena de login na janela e centraliza
            janelaAtual.setScene(cenaLogin);
            janelaAtual.setTitle("Menu Connect");
            janelaAtual.centerOnScreen();
            
        } catch (Exception erro) {
            System.out.println("Erro ao tentar fazer logout: " + erro.getMessage());
            erro.printStackTrace();
        }
    }
}