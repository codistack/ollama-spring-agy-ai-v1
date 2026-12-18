package com.codistack.ollama.sb.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.codistack.ollama.sb.service.AiService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AiController.class)
class AiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AiService aiService;

    @Test
    void generateShouldReturnServiceResponseWithCustomPrompt() throws Exception {
        String customPrompt = "¿Qué es Java 25?";
        String expected = "Java 25 es la versión LTS más reciente.";
        when(aiService.generate(customPrompt)).thenReturn(expected);

        mockMvc.perform(get("/api/ai/generate").param("prompt", customPrompt))
                .andExpect(status().isOk())
                .andExpect(content().string(expected));

        verify(aiService).generate(customPrompt);
    }

    @Test
    void generateShouldUseDefaultPromptWhenMissing() throws Exception {
        String defaultPrompt = "¿Qué es Spring AI?";
        String expected = "Spring AI facilita la integración de modelos de IA en Spring.";
        when(aiService.generate(defaultPrompt)).thenReturn(expected);

        mockMvc.perform(get("/api/ai/generate"))
                .andExpect(status().isOk())
                .andExpect(content().string(expected));

        verify(aiService).generate(defaultPrompt);
    }

    @Test
    void greetingShouldReturnServiceResponseWithCustomName() throws Exception {
        String customName = "Ana";
        String expected = "你好，Ana！";
        when(aiService.greeting(customName)).thenReturn(expected);

        mockMvc.perform(get("/api/ai/greeting").param("name", customName))
                .andExpect(status().isOk())
                .andExpect(content().string(expected));

        verify(aiService).greeting(customName);
    }

    @Test
    void greetingShouldUseDefaultNameWhenMissing() throws Exception {
        String defaultName = "Mesías";
        String expected = "你好，Mesías！";
        when(aiService.greeting(defaultName)).thenReturn(expected);

        mockMvc.perform(get("/api/ai/greeting"))
                .andExpect(status().isOk())
                .andExpect(content().string(expected));

        verify(aiService).greeting(defaultName);
    }

    @Test
    void askJavaSpringExpertShouldReturnServiceResponseForPlainTextPost() throws Exception {
        String userPrompt = "¿Qué es un record en Java 25?";
        String expected = "Un record es una clase inmutable concisa para transportar datos.";
        when(aiService.askJavaSpringExpert(userPrompt)).thenReturn(expected);

        mockMvc.perform(post("/api/ai/expert")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(userPrompt))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
                .andExpect(content().string(expected));

        verify(aiService).askJavaSpringExpert(userPrompt);
    }
}
