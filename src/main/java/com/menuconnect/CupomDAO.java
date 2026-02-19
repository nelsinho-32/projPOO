package com.menuconnect;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CupomDAO {

    // Método para o Administrador criar uma nova campanha de marketing
    public boolean cadastrarCupom(Cupom novoCupom) {
        String comandoSql = "INSERT INTO cupons (codigo, porcentagem_desconto, ativo) VALUES (?, ?, ?)";

        try (Connection conexao = ConexaoBancoDados.obterConexao();
             PreparedStatement preparador = conexao.prepareStatement(comandoSql)) {

            preparador.setString(1, novoCupom.getCodigo());
            preparador.setDouble(2, novoCupom.getPorcentagemDesconto());
            preparador.setBoolean(3, novoCupom.isAtivo());

            int linhasAfetadas = preparador.executeUpdate();
            return linhasAfetadas > 0;

        } catch (SQLException erro) {
            System.out.println("Erro ao cadastrar o cupom: " + erro.getMessage());
            return false;
        }
    }

    // Método para o Cliente aplicar o desconto no carrinho
    public Cupom buscarCupomPorCodigo(String codigoDigitado) {
        // Busca o cupom garantindo que ele esteja ATIVO
        String comandoSql = "SELECT * FROM cupons WHERE codigo = ? AND ativo = true";

        try (Connection conexao = ConexaoBancoDados.obterConexao();
             PreparedStatement preparador = conexao.prepareStatement(comandoSql)) {

            preparador.setString(1, codigoDigitado.toUpperCase());

            ResultSet resultado = preparador.executeQuery();

            // Se encontrou o cupom no banco, transforma em um objeto Java e devolve
            if (resultado.next()) {
                return new Cupom(
                    resultado.getInt("id"),
                    resultado.getString("codigo"),
                    resultado.getDouble("porcentagem_desconto"),
                    resultado.getBoolean("ativo")
                );
            }

        } catch (SQLException erro) {
            System.out.println("Erro ao buscar o cupom: " + erro.getMessage());
        }

        // Se não achou ou se estiver inativo, retorna nulo (vazio)
        return null; 
    }

    // Método para listar todos os cupons na tabela do Administrador
    public List<Cupom> listarTodosCupons() {
        List<Cupom> listaDeCupons = new ArrayList<>();
        String comandoSql = "SELECT * FROM cupons ORDER BY id DESC"; // Traz os mais recentes primeiro

        try (Connection conexao = ConexaoBancoDados.obterConexao();
             PreparedStatement preparador = conexao.prepareStatement(comandoSql);
             ResultSet resultado = preparador.executeQuery()) {

            while (resultado.next()) {
                Cupom cupom = new Cupom(
                    resultado.getInt("id"),
                    resultado.getString("codigo"),
                    resultado.getDouble("porcentagem_desconto"),
                    resultado.getBoolean("ativo")
                );
                listaDeCupons.add(cupom);
            }

        } catch (SQLException erro) {
            System.out.println("Erro ao listar os cupons: " + erro.getMessage());
        }

        return listaDeCupons;
    }
}