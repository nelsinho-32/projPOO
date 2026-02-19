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

public class ControladorDashboardAdmin implements Initializable {

    // VARIÁVEIS DO CARDÁPIO (Pratos)
    @FXML private TextField campoNomePrato;
    @FXML private TextField campoDescricaoPrato;
    @FXML private TextField campoPrecoPrato;
    @FXML private TextField campoCategoriaPrato;
    @FXML private Button botaoSalvarPrato;
    @FXML private Label rotuloMensagemSistema;

    @FXML private TableView<Prato> tabelaPratos;
    @FXML private TableColumn<Prato, Integer> colunaId;
    @FXML private TableColumn<Prato, String> colunaNome;
    @FXML private TableColumn<Prato, String> colunaDescricao;
    @FXML private TableColumn<Prato, Double> colunaPreco;
    @FXML private TableColumn<Prato, String> colunaCategoria;

    private PratoDAO bancoDeDadosPrato = new PratoDAO();
    private ObservableList<Prato> listaObservavelPratos;
    private int idPratoEmEdicao = 0;

    // VARIÁVEIS DO MARKETING (CUPONS)
    @FXML private TextField campoCodigoCupom;
    @FXML private TextField campoDescontoCupom;
    @FXML private Label rotuloMensagemCupom;

    @FXML private TableView<Cupom> tabelaCupons;
    @FXML private TableColumn<Cupom, String> colunaCodigoCupom;
    @FXML private TableColumn<Cupom, Double> colunaDescontoCupom;
    @FXML private TableColumn<Cupom, Boolean> colunaStatusCupom;

    private CupomDAO bancoDeDadosCupom = new CupomDAO();
    private ObservableList<Cupom> listaObservavelCupons;


    @Override
    public void initialize(URL localizacao, ResourceBundle recursos) {
        // Inicializa colunas de Pratos
        colunaId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colunaNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colunaDescricao.setCellValueFactory(new PropertyValueFactory<>("descricao"));
        colunaPreco.setCellValueFactory(new PropertyValueFactory<>("preco"));
        colunaCategoria.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        carregarTabelaPratos();

        // Inicializa colunas de Cupons (os nomes devem bater com a classe Cupom)
        colunaCodigoCupom.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colunaDescontoCupom.setCellValueFactory(new PropertyValueFactory<>("porcentagemDesconto"));
        colunaStatusCupom.setCellValueFactory(new PropertyValueFactory<>("ativo"));
        carregarTabelaCupons();
    }

    // MÉTODOS DO CARDÁPIO (Pratos)
    
    private void carregarTabelaPratos() {
        List<Prato> listaDoBanco = bancoDeDadosPrato.listarTodosPratos();
        listaObservavelPratos = FXCollections.observableArrayList(listaDoBanco);
        tabelaPratos.setItems(listaObservavelPratos);
    }

    @FXML
    public void acaoSalvarPrato(ActionEvent evento) {
        String nomeDigitado = campoNomePrato.getText();
        String descricaoDigitada = campoDescricaoPrato.getText();
        String precoTexto = campoPrecoPrato.getText();
        String categoriaDigitada = campoCategoriaPrato.getText();

        if (nomeDigitado.isEmpty() || precoTexto.isEmpty() || categoriaDigitada.isEmpty()) {
            rotuloMensagemSistema.setText("Erro: Preencha os campos obrigatórios!");
            rotuloMensagemSistema.setStyle("-fx-text-fill: red;");
            return;
        }

        try {
            double precoConvertido = Double.parseDouble(precoTexto.replace(",", "."));
            Prato pratoFormulario = new Prato(idPratoEmEdicao, nomeDigitado, descricaoDigitada, precoConvertido, categoriaDigitada);
            
            boolean sucesso = (idPratoEmEdicao == 0) ? bancoDeDadosPrato.cadastrarPrato(pratoFormulario) : bancoDeDadosPrato.atualizarPrato(pratoFormulario);

            if (sucesso) {
                rotuloMensagemSistema.setText("Prato salvo com sucesso!");
                rotuloMensagemSistema.setStyle("-fx-text-fill: green;");
                limparFormularioPrato();
                carregarTabelaPratos();
            }
        } catch (NumberFormatException e) {
            rotuloMensagemSistema.setText("Preço inválido.");
            rotuloMensagemSistema.setStyle("-fx-text-fill: red;");
        }
    }

    @FXML
    public void acaoEditarPrato(ActionEvent evento) {
        Prato pratoSelecionado = tabelaPratos.getSelectionModel().getSelectedItem();
        if (pratoSelecionado != null) {
            campoNomePrato.setText(pratoSelecionado.getNome());
            campoDescricaoPrato.setText(pratoSelecionado.getDescricao());
            campoPrecoPrato.setText(String.valueOf(pratoSelecionado.getPreco()));
            campoCategoriaPrato.setText(pratoSelecionado.getCategoria());
            idPratoEmEdicao = pratoSelecionado.getId();
        }
    }

    @FXML
    public void acaoExcluirPrato(ActionEvent evento) {
        Prato pratoSelecionado = tabelaPratos.getSelectionModel().getSelectedItem();
        if (pratoSelecionado != null) {
            if (bancoDeDadosPrato.excluirPrato(pratoSelecionado.getId())) {
                idPratoEmEdicao = 0;
                carregarTabelaPratos();
            }
        }
    }

    private void limparFormularioPrato() {
        campoNomePrato.clear();
        campoDescricaoPrato.clear();
        campoPrecoPrato.clear();
        campoCategoriaPrato.clear();
        idPratoEmEdicao = 0;
    }

    // NOVOS MÉTODOS DO MARKETING (CUPONS)

    private void carregarTabelaCupons() {
        List<Cupom> listaDeCupons = bancoDeDadosCupom.listarTodosCupons();
        listaObservavelCupons = FXCollections.observableArrayList(listaDeCupons);
        tabelaCupons.setItems(listaObservavelCupons);
    }

    @FXML
    public void acaoSalvarCupom(ActionEvent evento) {
        String codigoDigitado = campoCodigoCupom.getText();
        String descontoTexto = campoDescontoCupom.getText();

        if (codigoDigitado.isEmpty() || descontoTexto.isEmpty()) {
            rotuloMensagemCupom.setText("Erro: Preencha o código e o desconto!");
            rotuloMensagemCupom.setStyle("-fx-text-fill: red;");
            return;
        }

        try {
            double descontoConvertido = Double.parseDouble(descontoTexto.replace(",", "."));
            
            // Cria o objeto. O ID é 0 porque é novo, e ativo é true (verdadeiro) por padrão
            Cupom novoCupom = new Cupom(0, codigoDigitado, descontoConvertido, true);

            boolean sucesso = bancoDeDadosCupom.cadastrarCupom(novoCupom);

            if (sucesso) {
                rotuloMensagemCupom.setText("Cupom criado com sucesso!");
                rotuloMensagemCupom.setStyle("-fx-text-fill: green;");
                campoCodigoCupom.clear();
                campoDescontoCupom.clear();
                carregarTabelaCupons(); // Atualiza a tabela
            } else {
                rotuloMensagemCupom.setText("Erro ao salvar. Verifique se o código já existe.");
                rotuloMensagemCupom.setStyle("-fx-text-fill: red;");
            }
        } catch (NumberFormatException erro) {
            rotuloMensagemCupom.setText("Erro: Digite um valor numérico válido para o desconto.");
            rotuloMensagemCupom.setStyle("-fx-text-fill: red;");
        }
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