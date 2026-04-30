package com.rpgia.game.controller;

import com.rpgia.game.repository.JogadorRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

// Usamos @Component para o Spring gerenciar esta classe
@Component
public class GameTools {

    private final JogadorRepository repo;

    public GameTools(JogadorRepository repo) {
        this.repo = repo;
    }

    // A anotação @Tool avisa a IA que ela pode chamar este método
    @Tool(description = "Consulta o HP e a Força atual do personagem no banco SQLite")
    public String consultarFicha() {
        var j = repo.findById(1L).orElseThrow();
        return "HP: " + j.getHpAtual() + ", FORÇA: " + j.getFisico();
    }

    @Tool(description = "Reduz o HP do personagem. O parâmetro é a quantidade de dano.")
    public String aplicarDano(int dano) {
        var j = repo.findById(1L).orElseThrow();
        j.setHpAtual(Math.max(0, j.getHpAtual() - dano));
        repo.save(j);
        return "Dano aplicado no banco de dados. O novo HP é: " + j.getHpAtual();
    }
}