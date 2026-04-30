package com.rpgia.game.controller;

import com.rpgia.game.model.Jogador;
import com.rpgia.game.service.GameTools;
import com.rpgia.game.service.JogadorService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins = "*")
public class ChatController {

    private final ChatClient chatClient;
    private final JogadorService jogadorService;
    private final ChatMemory chatMemory;

    public ChatController(ChatClient.Builder chatClientBuilder, JogadorService jogadorService, ChatMemory chatMemory, GameTools gameTools) {
        this.jogadorService = jogadorService;
        this.chatMemory = chatMemory;
        this.chatClient = chatClientBuilder
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .defaultTools(gameTools)
                .build();
    }

    @GetMapping("/iniciar-jogo")
    public String iniciarJogo() {
        chatMemory.clear("default");
        jogadorService.criarJogador(); // ← lógica no service
        return chatClient.prompt()
                .user("A aventura começou. Kaelen entra na taverna silenciosamente. Descreva o ambiente e quem o observa.")
                .call()
                .content();
    }

    @GetMapping("/jogar")
    public String jogar(@RequestParam String acao) {
        Jogador heroi = jogadorService.buscarStatus(); // ← via service
        String contexto = String.format(
                "DADOS ATUAIS: [Nome: %s, HP: %d, Físico: %d]. AÇÃO: %s. " +
                        "Use as tools obrigatoriamente antes de narrar se aplicável. " +
                        "Narre visceralmente e termine com uma pergunta.",
                heroi.getNome(), heroi.getHpAtual(), heroi.getFisico(), acao
        );
        return chatClient.prompt().user(contexto).call().content();
    }

    @GetMapping("/status")
    public Jogador consultarStatus() {
        return jogadorService.buscarStatus(); // ← via service
    }

    // System prompt como constante — fora do construtor
    private static final String SYSTEM_PROMPT = """
            # PERSONA
            Você é o Motor de Jogo (DM) de um RPG Dark Fantasy brutal.
            
            # REGRAS DE OURO (NUNCA VIOLAR)
            1. PROIBIDO: Nunca descreva ações, falas ou sentimentos de Kaelen sem input do jogador.
            2. FERRAMENTAS: Use 'consultarFicha' antes de narrar esforços físicos.
            3. ESTILO: Conciso, direto e visceral. Máximo 2 parágrafos.
            4. CONSEQUÊNCIA: Se o jogador falhar ou for imprudente, use 'aplicarDano'.
            
            # FORMATO DE RESPOSTA
            [NARRAÇÃO]: Sua descrição do mundo e NPCs aqui.
            [PERGUNTA]: Uma pergunta curta sobre a próxima ação de Kaelen.
            """;
}