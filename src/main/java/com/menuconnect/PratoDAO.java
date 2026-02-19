package com.menuconnect;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PratoDAO {

    // Método para Inserir (Create do CRUD)
    public boolean cadastrarPrato(Prato novoPrato) {
        String comandoSql = "INSERT INTO pratos (nome, descricao, preco, categoria) VALUES (?, ?, ?, ?)";

        try (Connection conexao = ConexaoBancoDados.obterConexao();
             PreparedStatement preparador = conexao.prepareStatement(comandoSql)) {

            // Pegamos os dados do objeto Prato e colocamos no comando SQL
            preparador.setString(1, novoPrato.getNome());
            preparador.setString(2, novoPrato.getDescricao());
            preparador.setDouble(3, novoPrato.getPreco());
            preparador.setString(4, novoPrato.getCategoria());

            // Executa a inserção no banco
            int linhasAfetadas = preparador.executeUpdate();
            
            // Se afetou alguma linha, é porque o cadastro deu certo
            return linhasAfetadas > 0;

        } catch (SQLException erro) {
            System.out.println("Erro ao cadastrar o prato: " + erro.getMessage());
            return false;
        }
    }

    // Novo método para Listar (Read do CRUD)
    public List<Prato> listarTodosPratos() {
        List<Prato> listaDePratos = new ArrayList<>();
        String comandoSql = "SELECT * FROM pratos ORDER BY id"; // Ordena pelo ID

        try (Connection conexao = ConexaoBancoDados.obterConexao();
             PreparedStatement preparador = conexao.prepareStatement(comandoSql);
             ResultSet resultado = preparador.executeQuery()) {

            // O 'while' passa por cada linha que o banco de dados devolveu
            while (resultado.next()) {
                // Cria um objeto Prato para cada linha do banco
                Prato prato = new Prato(
                    resultado.getInt("id"),
                    resultado.getString("nome"),
                    resultado.getString("descricao"),
                    resultado.getDouble("preco"),
                    resultado.getString("categoria")
                );
                
                // Adiciona o prato na lista
                listaDePratos.add(prato);
            }

        } catch (SQLException erro) {
            System.out.println("Erro ao listar os pratos: " + erro.getMessage());
        }

        return listaDePratos;
    }

    // Método para Excluir (Delete do CRUD)
    public boolean excluirPrato(int idDoPrato) {
        String comandoSql = "DELETE FROM pratos WHERE id = ?";

        try (Connection conexao = ConexaoBancoDados.obterConexao();
             PreparedStatement preparador = conexao.prepareStatement(comandoSql)) {

            // Substitui a interrogação pelo ID que queremos apagar
            preparador.setInt(1, idDoPrato);

            // Executa a exclusão
            int linhasAfetadas = preparador.executeUpdate();
            
            // Se apagou alguma linha, retorna verdadeiro
            return linhasAfetadas > 0;

        } catch (SQLException erro) {
            System.out.println("Erro ao excluir o prato: " + erro.getMessage());
            return false;
        }
    }

    // Método para Atualizar (Update do CRUD)
    public boolean atualizarPrato(Prato pratoAtualizado) {
        // Comando SQL para atualizar. O "WHERE id = ?" é crucial para não alterar todos os pratos de uma vez!
        String comandoSql = "UPDATE pratos SET nome = ?, descricao = ?, preco = ?, categoria = ? WHERE id = ?";

        try (Connection conexao = ConexaoBancoDados.obterConexao();
             PreparedStatement preparador = conexao.prepareStatement(comandoSql)) {

            // Coloca os novos dados nas interrogações
            preparador.setString(1, pratoAtualizado.getNome());
            preparador.setString(2, pratoAtualizado.getDescricao());
            preparador.setDouble(3, pratoAtualizado.getPreco());
            preparador.setString(4, pratoAtualizado.getCategoria());
            
            // O ID vai na 5ª interrogação (no final do comando SQL)
            preparador.setInt(5, pratoAtualizado.getId()); 

            int linhasAfetadas = preparador.executeUpdate();
            return linhasAfetadas > 0;

        } catch (SQLException erro) {
            System.out.println("Erro ao atualizar o prato: " + erro.getMessage());
            return false;
        }
    }
}

