package com.codistack.ollama.sb.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClient.CallResponseSpec;
import org.springframework.ai.chat.client.ChatClient.ChatClientRequestSpec;

@ExtendWith(MockitoExtension.class)
class AiServiceImplTest {

    @Mock
    private ChatClient.Builder chatClientBuilder;

    @Mock
    private ChatClient chatClient;

    @Mock
    private ChatClientRequestSpec requestSpec;

    @Mock
    private CallResponseSpec callResponseSpec;

    private AiServiceImpl aiService;

    @BeforeEach
    void setUp() {
        when(chatClientBuilder.build()).thenReturn(chatClient);
        when(chatClient.prompt()).thenReturn(requestSpec);
        when(requestSpec.system(anyString())).thenReturn(requestSpec);
        when(requestSpec.user(anyString())).thenReturn(requestSpec);
        when(requestSpec.call()).thenReturn(callResponseSpec);

        aiService = new AiServiceImpl(chatClientBuilder);
    }

    @Test
    void generateShouldCallChatClientWithSpanishProgrammingSystemPrompt() {
        String userPrompt = "Explica la inyección de dependencias en Spring";
        String expectedResponse = "La inyección de dependencias desacopla componentes.";
        when(callResponseSpec.content()).thenReturn(expectedResponse);

        String result = aiService.generate(userPrompt);

        assertThat(result).isEqualTo(expectedResponse);

        ArgumentCaptor<String> systemCaptor = ArgumentCaptor.forClass(String.class);
        verify(requestSpec).system(systemCaptor.capture());
        assertThat(systemCaptor.getValue())
                .contains("Eres un asistente experto en programación")
                .contains("Responde en español");
        verify(requestSpec).user(userPrompt);
        verify(requestSpec).call();
        verify(callResponseSpec).content();
    }

    @Test
    void greetingShouldCallChatClientWithMandarinSystemPromptAndPrefixedName() {
        String name = "Mesías";
        String expectedResponse = "你好，Mesías！\n...\nTraducción: Hola, Mesías.";
        when(callResponseSpec.content()).thenReturn(expectedResponse);

        String result = aiService.greeting(name);

        assertThat(result).isEqualTo(expectedResponse);

        ArgumentCaptor<String> systemCaptor = ArgumentCaptor.forClass(String.class);
        verify(requestSpec).system(systemCaptor.capture());
        assertThat(systemCaptor.getValue())
                .contains("Responde siempre en mandarín")
                .contains("Escribe cinco líneas")
                .contains("traducción al español");
        verify(requestSpec).user("Saluda a esta persona: Mesías");
        verify(requestSpec).call();
        verify(callResponseSpec).content();
    }

    @Test
    void askJavaSpringExpertShouldCallChatClientWithJavaSpringExpertSystemPrompt() {
        String userPrompt = "¿Cuál es la diferencia entre @Component y @Service?";
        String expectedResponse = "@Service es una especialización semántica de @Component para la capa de negocio.";
        when(callResponseSpec.content()).thenReturn(expectedResponse);

        String result = aiService.askJavaSpringExpert(userPrompt);

        assertThat(result).isEqualTo(expectedResponse);

        ArgumentCaptor<String> systemCaptor = ArgumentCaptor.forClass(String.class);
        verify(requestSpec).system(systemCaptor.capture());
        assertThat(systemCaptor.getValue())
                .contains("/no_think")
                .contains("Eres un experto en Java y Spring Boot. Responde de forma clara y simple.");
        verify(requestSpec).user(userPrompt);
        verify(requestSpec).call();
        verify(callResponseSpec).content();
    }
}
