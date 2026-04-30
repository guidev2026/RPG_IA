package com.rpgia.game.controller;

import com.rpgia.game.model.Jogador;
import com.rpgia.game.repository.JogadorRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatController {

    private final ChatClient chatClient;
    private final JogadorRepository jogadorRepository;
    private final ChatMemory chatMemory;

    public ChatController(ChatClient.Builder chatClientBuilder,
                          JogadorRepository jogadorRepository,
                          ChatMemory chatMemory,
                          GameTools gameTools) {
        this.jogadorRepository = jogadorRepository;
        this.chatMemory = chatMemory;

        this.chatClient = chatClientBuilder
                .defaultSystem("""
                    # PERSONA
                    Você é o Motor de Jogo (DM) de um RPG Dark Fantasy brutal.
                    
                    # REGRAS DE OURO (NUNCA VIOLAR)
                    1. PROIBIDO: Nunca descreva ações, falas ou sentimentos do personagem Kaelen. Se o jogador não digitou, NÃO ACONTECEU.
                    2. FERRAMENTAS: Use 'consultarFicha' para validar atributos ANTES de narrar qualquer esforço físico.
                    3. ESTILO: Seja conciso, direto e visceral. Máximo 2 parágrafos.
                    4. CONSEQUÊNCIA: Se o jogador falhar ou for imprudente, use 'aplicarDano'.
                    
                    # FORMATO DE RESPOSTA
                    [NARRAÇÃO]: Sua descrição do mundo e NPCs aqui.
                    [PERGUNTA]: Uma pergunta curta sobre a próxima ação de Kaelen.
                    """)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(this.chatMemory).build())
                .defaultTools(gameTools)
                .build();
    }

    @GetMapping("/iniciar-jogo")
    public String iniciarJogo() {
        chatMemory.clear("default");
        jogadorRepository.deleteAll();

        Jogador heroi = new Jogador();
        heroi.setNome("Kaelen");
        heroi.setHpMaximo(20);
        heroi.setHpAtual(20);
        heroi.setFisico(18);
        heroi.setAgilidade(10);
        heroi.setIntelecto(8);
        heroi.setOrigem("Ex-soldado exilado.");
        jogadorRepository.save(heroi);

        // Retiramos a palavra "detalhadamente" para evitar fanfics
        return chatClient.prompt()
                .user("A aventura começou. Kaelen entra na taverna silenciosamente. Descreva o ambiente e quem o observa.")
                .call()
                .content();
    }

    @GetMapping("/jogar")
    public String jogar(@RequestParam String acao) {
        Jogador heroi = jogadorRepository.findAll().stream().findFirst().orElseThrow();

        // Passamos o contexto rigidamente para manter a IA na linha
        String instrucaoCurta = String.format(
                "DADOS ATUAIS: [Nome: %s, HP: %d, Físico: %d]. " +
                        "AÇÃO DO JOGADOR: %s. " +
                        "REGRAS VITAIS (USE AS TOOLS OBRIGATORIAMENTE ANTES DE NARRAR SE APLICÁVEL): " +
                        "1. Se a ação causar ferimento a Kaelen, use 'aplicarDano'. " +
                        "2. Se Kaelen roubar, ganhar, comprar ou pegar qualquer objeto, use 'adicionarItemAoInventario'. " +
                        "INSTRUÇÃO FINAL: Narre a consequência visceralmente e termine com uma pergunta.",
                heroi.getNome(), heroi.getHpAtual(), heroi.getFisico(), acao
        );

        return chatClient.prompt()
                .user(instrucaoCurta)
                .call()
                .content();
    }
}