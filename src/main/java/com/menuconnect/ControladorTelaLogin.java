package com.menuconnect;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class ControladorTelaLogin {

    @FXML
    private TextField campoTextoUsuario;

    @FXML
    private PasswordField campoSenha;

    @FXML
    private Button botaoEntrar;

    @FXML
    private Label rotuloMensagem;

    // Criamos um objeto do nosso DAO para termos acesso aos métodos do banco de dados
    private UsuarioDAO bancoDeDadosUsuario = new UsuarioDAO();

    @FXML
    public void acaoBotaoEntrar(ActionEvent evento) {
        String nomeUsuarioDigitado = campoTextoUsuario.getText();
        String senhaDigitada = campoSenha.getText();

        if (nomeUsuarioDigitado.isEmpty() || senhaDigitada.isEmpty()) {
            rotuloMensagem.setText("Por favor, preencha todos os campos.");
            rotuloMensagem.setStyle("-fx-text-fill: red;");
            return; 
        }

        rotuloMensagem.setText("Consultando o banco de dados...");
        rotuloMensagem.setStyle("-fx-text-fill: blue;");

        // Chama o DAO para descobrir o cargo
        String cargoDoUsuario = bancoDeDadosUsuario.fazerLoginERetornarCargo(nomeUsuarioDigitado, senhaDigitada);

        // Se o cargo não for nulo, o login está correto!
        if (cargoDoUsuario != null) {
            
            try {
                // Variáveis para guardar qual tela vamos abrir
                String nomeArquivoFxml = "";
                String tituloDaJanela = "";

                // Verifica quem está logando para escolher a tela certa
                if (cargoDoUsuario.equals("ADMINISTRADOR")) {
                    nomeArquivoFxml = "DashboardAdmin.fxml";
                    tituloDaJanela = "Menu Connect - Administração";
                } else if (cargoDoUsuario.equals("CLIENTE")) {
                    nomeArquivoFxml = "TelaCardapioCliente.fxml";
                    tituloDaJanela = "Menu Connect - Fazer Pedido";
                }

                // Carrega o FXML escolhido
                javafx.fxml.FXMLLoader carregador = new javafx.fxml.FXMLLoader(getClass().getResource(nomeArquivoFxml));
                javafx.scene.Parent raizVisual = carregador.load();
                
                // Prepara a cena e atualiza a janela
                javafx.scene.Scene novaCena = new javafx.scene.Scene(raizVisual);
                javafx.stage.Stage janelaAtual = (javafx.stage.Stage) botaoEntrar.getScene().getWindow();
                
                janelaAtual.setScene(novaCena);
                janelaAtual.setTitle(tituloDaJanela);
                janelaAtual.centerOnScreen();
                
            } catch (Exception erro) {
                System.out.println("Erro ao abrir a nova tela: " + erro.getMessage());
                erro.printStackTrace();
            }
            
        } else {
            // Se o cargo for nulo, a senha ou usuário estão errados
            rotuloMensagem.setText("Usuário ou senha incorretos.");
            rotuloMensagem.setStyle("-fx-text-fill: red;");
        }
    }
}