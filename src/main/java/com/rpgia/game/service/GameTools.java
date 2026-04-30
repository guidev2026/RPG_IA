package com.rpgia.game.service;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

@Component
public class GameTools {

    private final JogadorService jogadorService;

    public GameTools(JogadorService jogadorService) {
        this.jogadorService = jogadorService;
    }

    @Tool(description = "Consulta a ficha completa do Kaelen. USE ANTES DE NARRAR ESFORÇOS FÍSICOS.")
    public String consultarFicha() {
        return jogadorService.consultarFicha();
    }

    @Tool(description = "Reduz o HP de Kaelen quando ferido em combate, armadilhas ou ações imprudentes.")
    public String aplicarDano(int dano, String motivo) {
        return jogadorService.processarDano(dano, motivo);
    }

    @Tool(description = "Adiciona item ao inventário de Kaelen quando ele saquear, comprar ou receber objetos.")
    public String adicionarItemAoInventario(String nomeItem, String descricao) {
        return jogadorService.adicionarItem(nomeItem, descricao);
    }
}