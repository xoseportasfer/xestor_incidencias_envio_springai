package com.example.logistica.service;

import com.example.logistica.model.IncidenciaEnvio;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class ClasificadorIncidenciasService {

    private static final String PROMPT_TEMPLATE = """
            Eres un coordinador de operaciones logisticas. Tu trabajo es analizar las reclamaciones de los clientes
            y determinar exactamente donde fallo el proceso y que solucion piden.

            GUIA DE PUNTOS DE FALLO:
            - Almacen: Productos faltantes, errores de picking, embalaje defectuoso.
            - Transporte: Retrasos en transito entre ciudades, paquetes retenidos en aduanas.
            - Ultima Milla: El repartidor no paso, direccion incorrecta, paquete dejado en lugar inseguro.

            Responde SOLO con JSON valido y sin texto adicional usando exactamente este esquema:
            {
              "punto_fallo": "Almacén|Transporte|Última Milla|Desconocido",
              "tipo_problema": "string",
              "accion_solicitada": "Reembolso|Reenvío|Información|Ninguna",
              "gravedad": "Baja|Media|Alta",
              "resumen_ticket": "maximo 10 palabras"
            }

            Reclamacion del Cliente:
            %s
            """;

    private final ChatClient chatClient;
    private final ObjectMapper objectMapper;

    public ClasificadorIncidenciasService(ChatClient.Builder chatClientBuilder, ObjectMapper objectMapper) {
        this.chatClient = chatClientBuilder.build();
        this.objectMapper = objectMapper;
    }

    public IncidenciaEnvio clasificar(String ticket) {
        String prompt = PROMPT_TEMPLATE.formatted(ticket);
        String response = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        try {
            return objectMapper.readValue(response, IncidenciaEnvio.class);
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo parsear la salida JSON del modelo: " + response, e);
        }
    }
}
