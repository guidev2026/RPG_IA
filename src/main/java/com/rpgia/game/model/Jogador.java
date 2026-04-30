package com.rpgia.game.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Jogador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Lore e Narrativa Básica
    private String nome;
    private String origem;

    // Hard Stats (Dados numéricos controlados pelo sistema para a IA ler)
    private int hpAtual;
    private int hpMaximo;

    // Atributos de Teste (1 a 20, por exemplo)
    private int fisico;
    private int agilidade;
    private int intelecto;

    // Construtor vazio obrigatório para o Spring/JPA
    public Jogador() {
    }

    // ==========================================
    // GETTERS E SETTERS
    // ==========================================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getOrigem() { return origem; }
    public void setOrigem(String origem) { this.origem = origem; }

    public int getHpAtual() { return hpAtual; }
    public void setHpAtual(int hpAtual) { this.hpAtual = hpAtual; }

    public int getHpMaximo() { return hpMaximo; }
    public void setHpMaximo(int hpMaximo) { this.hpMaximo = hpMaximo; }

    public int getFisico() { return fisico; }
    public void setFisico(int fisico) { this.fisico = fisico; }

    public int getAgilidade() { return agilidade; }
    public void setAgilidade(int agilidade) { this.agilidade = agilidade; }

    public int getIntelecto() { return intelecto; }
    public void setIntelecto(int intelecto) { this.intelecto = intelecto; }
}