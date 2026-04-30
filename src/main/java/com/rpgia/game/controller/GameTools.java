package com.rpgia.game.controller;

import com.rpgia.game.model.Jogador;
import com.rpgia.game.repository.JogadorRepository;
import com.rpgia.game.service.JogadorService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
public class GameTools {

    private final JogadorRepository repo; // Mantemos só para a consulta rápida
    private final JogadorService jogadorService; // Injetamos o cérebro

    public GameTools(JogadorRepository repo, JogadorService jogadorService) {
        this.repo = repo;
        this.jogadorService = jogadorService;
    }

    @Tool(description = "Consulta a ficha completa do Kaelen (HP e Atributos). USE ANTES DE NARRAR ESFORÇOS FÍSICOS.")
    public String consultarFicha() {
        Jogador j = repo.findAll().stream().findFirst().orElseThrow();
        return String.format("Ficha: Físico %d, Agilidade %d, Intelecto %d. HP Atual: %d de %d.",
                j.getFisico(), j.getAgilidade(), j.getIntelecto(), j.getHpAtual(), j.getHpMaximo());
    }

    @Tool(description = "Reduz o HP de Kaelen. USE SEMPRE que o jogador for ferido em combate, cair em armadilhas ou agir de forma imprudente.")
    public String aplicarDano(int dano, String motivo) {
        return jogadorService.processarDano(dano, motivo);
    }

    // 🔥 NOVA TOOL: IA manipulando o inventário 🔥
    @Tool(description = "Adiciona um novo item ao inventário de Kaelen. USE ESTA FERRAMENTA QUANDO o personagem saquear inimigos, receber recompensas, comprar algo ou encontrar objetos úteis.")
    public String adicionarItemAoInventario(String nomeItem, String descricao) {
        return jogadorService.adicionarItem(nomeItem, descricao);
    }
}