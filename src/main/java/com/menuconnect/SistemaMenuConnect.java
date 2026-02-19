package com.menuconnect;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class SistemaMenuConnect extends Application {

    @Override
    public void start(Stage palcoPrincipal) throws Exception {
        // Carrega o arquivo visual FXML
        Parent raizVisual = FXMLLoader.load(getClass().getResource("TelaLogin.fxml"));
        
        // Cria a cena com o tamanho da janela (largura, altura)
        Scene cenaLogin = new Scene(raizVisual, 400, 450);
        
        // Configura o palco (Janela)
        palcoPrincipal.setTitle("Menu Connect");
        palcoPrincipal.setScene(cenaLogin);
        palcoPrincipal.setResizable(false); // Impede de redimensionar a janela
        palcoPrincipal.show(); // Exibe a tela
    }

    public static void main(String[] args) {
        // Inicia a aplicação JavaFX
        launch(args);
    }
}