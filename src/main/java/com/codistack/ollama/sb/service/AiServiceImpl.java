package com.codistack.ollama.sb.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

/**
 * Implementación por defecto de {@link AiService} respaldada por
 * {@link ChatClient}.
 */
@Service
public class AiServiceImpl implements AiService {

    private final ChatClient chatClient;

    public AiServiceImpl(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @Override
    public String generate(String prompt) {
        return chatClient.prompt()
                .system("""
                        /no_think
                        Eres un asistente experto en programación. Responde en español.
                        Sé claro, preciso y didáctico. Evita razonamientos innecesariamente extensos.
                        """)
                .user(prompt)
                .call()
                .content();
    }

    @Override
    public String greeting(String name) {
        return chatClient.prompt()
                .system("""
                        /no_think
                        Responde siempre en mandarín. Escribe cinco líneas.
                        Después presenta la traducción al español.
                        """)
                .user("Saluda a esta persona: " + name)
                .call()
                .content();
    }

    @Override
    public String askJavaSpringExpert(String userPrompt) {
        return chatClient.prompt()
                .system("""
                        /no_think
                        Eres un experto en Java y Spring Boot. Responde de forma clara y simple.
                        """)
                .user(userPrompt)
                .call()
                .content();
    }
}
