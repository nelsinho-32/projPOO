package com.menuconnect;

public class Cupom {

    private int id;
    private String codigo;
    private double porcentagemDesconto;
    private boolean ativo;

    public Cupom() {
    }

    public Cupom(int id, String codigo, double porcentagemDesconto, boolean ativo) {
        this.id = id;
        this.codigo = codigo.toUpperCase(); // Forçamos o código a ficar sempre em maiúsculo
        this.porcentagemDesconto = porcentagemDesconto;
        this.ativo = ativo;
    }

    // --- Getters e Setters ---

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { 
        this.codigo = codigo.toUpperCase(); 
    }

    public double getPorcentagemDesconto() { return porcentagemDesconto; }
    public void setPorcentagemDesconto(double porcentagemDesconto) { this.porcentagemDesconto = porcentagemDesconto; }

    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
}