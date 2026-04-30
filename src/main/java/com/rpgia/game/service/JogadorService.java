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

    // Método helper privado — elimina o findAll().stream().findFirst() repetido
    private Jogador buscarJogador() {
        return repo.findTopByOrderByIdAsc()
                .orElseThrow(() -> new IllegalStateException("Nenhum jogador encontrado."));
    }

    public Jogador criarJogador() {
        repo.deleteAll();
        Jogador heroi = new Jogador();
        heroi.setNome("Kaelen");
        heroi.setHpMaximo(20);
        heroi.setHpAtual(20);
        heroi.setFisico(18);
        heroi.setAgilidade(10);
        heroi.setIntelecto(8);
        heroi.setOrigem("Ex-soldado exilado.");
        return repo.save(heroi);
    }

    public Jogador buscarStatus() {
        return buscarJogador();
    }

    public String processarDano(int dano, String motivo) {
        Jogador j = buscarJogador();
        int novoHp = Math.max(0, j.getHpAtual() - dano);
        j.setHpAtual(novoHp);
        repo.save(j);

        if (novoHp == 0) {
            return "CRÍTICO: Dano de " + dano + " por '" + motivo + "'. HP ZERADO! Narre a queda de Kaelen.";
        }
        return "Dano de " + dano + " por '" + motivo + "'. HP restante: " + novoHp;
    }

    public String adicionarItem(String nomeItem, String descricao) {
        Jogador j = buscarJogador();
        j.getInventario().add(new Item(nomeItem, descricao, 1));
        repo.save(j);
        return "Item '" + nomeItem + "' adicionado ao inventário. Informe ao jogador na narração.";
    }

    public String consultarFicha() {
        Jogador j = buscarJogador();
        return String.format("Ficha: Físico %d, Agilidade %d, Intelecto %d. HP: %d/%d.",
                j.getFisico(), j.getAgilidade(), j.getIntelecto(), j.getHpAtual(), j.getHpMaximo());
    }
}