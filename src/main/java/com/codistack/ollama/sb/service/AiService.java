package com.codistack.ollama.sb.service;

/**
 * Servicio de generación de texto mediante Spring AI y Ollama.
 */
public interface AiService {

    /**
     * Genera una respuesta técnica en español para el prompt proporcionado.
     *
     * @param prompt consulta o instrucción enviada por el usuario
     * @return texto generado por el modelo de lenguaje
     */
    String generate(String prompt);

    /**
     * Genera un saludo personalizado en mandarín seguido de su traducción al español.
     *
     * @param name nombre de la persona a saludar
     * @return saludo generado por el modelo de lenguaje
     */
    String greeting(String name);

    /**
     * Responde una consulta sobre Java y Spring Boot de forma clara y simple.
     *
     * @param userPrompt consulta o instrucción enviada por el usuario
     * @return respuesta generada por el modelo de lenguaje
     */
    String askJavaSpringExpert(String userPrompt);
}
