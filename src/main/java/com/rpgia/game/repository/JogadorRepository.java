package com.rpgia.game.repository;

import com.rpgia.game.model.Jogador;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface JogadorRepository extends JpaRepository<Jogador, Long> {
    // Evita carregar todos os jogadores só para pegar o primeiro
    Optional<Jogador> findTopByOrderByIdAsc();
}