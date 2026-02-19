package com.menuconnect;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexaoBancoDados {

    // Constantes com as informações do banco
    private static final String URL_BANCO = "jdbc:postgresql://localhost:5432/menu_connect";
    private static final String USUARIO_BANCO = "postgres"; 
    private static final String SENHA_BANCO = "postgres"; 

    // Método estático que devolve a conexão pronta
    public static Connection obterConexao() {
        try {
            return DriverManager.getConnection(URL_BANCO, USUARIO_BANCO, SENHA_BANCO);
        } catch (SQLException erro) {
            System.out.println("Erro crítico ao conectar no banco: " + erro.getMessage());
            return null;
        }
    }
}