package com.menuconnect;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioDAO {

    // Agora o método retorna uma String (o cargo do usuário)
    public String fazerLoginERetornarCargo(String nomeUsuarioDigitado, String senhaDigitada) {
        // Pedimos especificamente a coluna 'cargo' no SELECT
        String comandoSql = "SELECT cargo FROM usuarios WHERE nome_usuario = ? AND senha = ?";

        try (Connection conexao = ConexaoBancoDados.obterConexao();
             PreparedStatement preparador = conexao.prepareStatement(comandoSql)) {

            preparador.setString(1, nomeUsuarioDigitado);
            preparador.setString(2, senhaDigitada);

            ResultSet resultado = preparador.executeQuery();

            // Se achou o usuário, pegamos o texto que está na coluna 'cargo' e devolvemos
            if (resultado.next()) {
                String cargoDoUsuario = resultado.getString("cargo");
                return cargoDoUsuario; 
            }

        } catch (SQLException erro) {
            System.out.println("Erro ao buscar o cargo do usuário: " + erro.getMessage());
        }
        
        // Se a senha estiver errada ou der erro, retorna nulo (vazio)
        return null; 
    }
}