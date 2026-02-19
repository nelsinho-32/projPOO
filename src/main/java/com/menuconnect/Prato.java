package com.menuconnect;

public class Prato {
    
    // Atributos encapsulados (privados)
    private int id;
    private String nome;
    private String descricao;
    private double preco;
    private String categoria; 

    // Construtor vazio (necessário para algumas ferramentas do JavaFX)
    public Prato() {
    }

    // Construtor completo para facilitar a criação de pratos no código
    public Prato(int id, String nome, String descricao, double preco, String categoria) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.preco = preco;
        this.categoria = categoria;
    }

    // --- Métodos Getters e Setters (Para acessar e modificar os dados com segurança) ---

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public double getPreco() { return preco; }
    public void setPreco(double preco) { this.preco = preco; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
}
