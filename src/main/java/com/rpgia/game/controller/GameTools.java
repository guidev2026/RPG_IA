package com.rpgia.game.controller;

import com.rpgia.game.model.Jogador;
import com.rpgia.game.repository.JogadorRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
public class GameTools {

    private final JogadorRepository repo;

    public GameTools(JogadorRepository repo) {
        this.repo = repo;
    }

    // ----------------------------------------------------------------------
    // TOOL 1: A Visão do Mestre
    // ----------------------------------------------------------------------
    @Tool(description = "Consulta a ficha completa do Kaelen (HP atual, Max e Atributos) no banco SQLite. USE ANTES DE NARRAR ESFORÇOS FÍSICOS.")
    public String consultarFicha() {
        Jogador j = repo.findAll().stream().findFirst().orElseThrow();

        return String.format("Ficha: Físico %d, Agilidade %d, Intelecto %d. HP Atual: %d de %d.",
                j.getFisico(), j.getAgilidade(), j.getIntelecto(), j.getHpAtual(), j.getHpMaximo());
    }

    // ----------------------------------------------------------------------
    // TOOL 2: A Mão Pesada do Mestre (Marco 4)
    // ----------------------------------------------------------------------
    @Tool(description = "Reduz o HP de Kaelen. USE SEMPRE que o jogador for ferido em combate, cair em armadilhas ou agir de forma imprudente.")
    public String aplicarDano(int dano, String motivo) {
        try {
            // Puxa o estado atual do banco
            Jogador j = repo.findAll().stream().findFirst().orElseThrow();

            // Calcula a nova vida e não deixa ficar abaixo de zero
            int novoHp = Math.max(0, j.getHpAtual() - dano);
            j.setHpAtual(novoHp);

            // Salva fisicamente no banco SQLite
            repo.save(j);

            // Verifica se o jogador morreu e avisa a IA para narrar a morte
            if (novoHp == 0) {
                return "CRÍTICO: Dano de " + dano + " aplicado por '" + motivo + "'. O HP CHEGOU A ZERO! Kaelen caiu. Narre o nocaute ou a morte do personagem.";
            }

            // Retorno padrão de sucesso
            return "Dano de " + dano + " aplicado com sucesso por '" + motivo + "'. O HP restante agora é " + novoHp + ".";

        } catch (Exception e) {
            return "Erro interno do sistema ao tentar aplicar dano.";
        }
    }
}