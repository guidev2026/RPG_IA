package com.rpgia.game.service;

import com.rpgia.game.model.Item;
import com.rpgia.game.model.Jogador;
import com.rpgia.game.repository.JogadorRepository;
import org.springframework.stereotype.Service;

@Service
public class JogadorService {

    private final JogadorRepository repo;

    public JogadorService(JogadorRepository repo) {
        this.repo = repo;
    }

    // 1. Regra de Dano (Movida para cá)
    public String processarDano(int dano, String motivo) {
        try {
            Jogador j = repo.findAll().stream().findFirst().orElseThrow();
            int novoHp = Math.max(0, j.getHpAtual() - dano);
            j.setHpAtual(novoHp);
            repo.save(j);

            if (novoHp == 0) {
                return "CRÍTICO: Dano de " + dano + " aplicado por '" + motivo + "'. O HP CHEGOU A ZERO! Kaelen caiu. Narre o nocaute ou a morte.";
            }
            return "Dano de " + dano + " aplicado com sucesso por '" + motivo + "'. HP restante: " + novoHp;
        } catch (Exception e) {
            return "Erro interno ao aplicar dano.";
        }
    }

    // 2. NOVA REGRA: Adicionar Item
    public String adicionarItem(String nomeItem, String descricao) {
        try {
            Jogador j = repo.findAll().stream().findFirst().orElseThrow();

            // Cria o item e joga na mochila do Kaelen
            Item novoItem = new Item(nomeItem, descricao, 1);
            j.getInventario().add(novoItem);

            repo.save(j); // O Hibernate salva o Kaelen e o Item no banco automaticamente (Cascade)

            return "O item '" + nomeItem + "' foi adicionado ao inventário de Kaelen com sucesso. Informe isso ao jogador na narração.";
        } catch (Exception e) {
            return "Erro ao adicionar item no banco de dados.";
        }
    }
}