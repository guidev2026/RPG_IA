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
    private final ChatMemory chatMemory; // Guardamos a memória para poder limpá-la ao reiniciar

    public ChatController(ChatClient.Builder chatClientBuilder,
                          JogadorRepository jogadorRepository,
                          ChatMemory chatMemory,
                          GameTools gameTools) {
        this.jogadorRepository = jogadorRepository;
        this.chatMemory = chatMemory;

        this.chatClient = chatClientBuilder
                // Advisor usando o builder() para respeitar as regras do Spring 4
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(this.chatMemory).build())
                // Passamos o objeto inteiro para a IA ler as anotações @Tool
                .defaultTools(gameTools)
                .build();
    }

    @GetMapping("/iniciar-jogo")
    public String iniciarJogo() {
        // Limpa a memória da IA para começar uma nova sessão limpa
        chatMemory.clear("default");

        // Limpa o banco e recria o Kaelen para evitar IDs duplicados nos testes
        jogadorRepository.deleteAll();

        Jogador heroi = new Jogador();
        heroi.setNome("Kaelen");
        heroi.setHpMaximo(20);
        heroi.setHpAtual(20);
        heroi.setFisico(18);
        heroi.setAgilidade(10);
        heroi.setIntelecto(8);
        heroi.setOrigem("Ex-soldado exilado que busca redenção.");

        jogadorRepository.save(heroi);

        return chatClient.prompt()
                .system("És um Mestre de RPG Dark Fantasy. Narre a entrada do Kaelen na taverna e termine perguntando o que ele faz.")
                .call()
                .content();
    }

    @GetMapping("/jogar")
    public String jogar(@RequestParam String acao) {
        // Busca o Kaelen (agora temos certeza que ele existe graças ao /iniciar-jogo)
        Jogador heroi = jogadorRepository.findAll().stream().findFirst().orElseThrow();

        return chatClient.prompt()
                .system("""
                    És um Mestre de RPG Dark Fantasy.
                    REGRAS:
                    1. Usa a ferramenta 'consultarFicha' para ler atributos do SQLite sempre que necessário.
                    2. Usa a ferramenta 'aplicarDano' para registrar ferimentos.
                    3. Nunca narre as ações de Kaelen por ele.
                    """)
                .user("Ação de " + heroi.getNome() + ": " + acao)
                .call()
                .content();
    }
}