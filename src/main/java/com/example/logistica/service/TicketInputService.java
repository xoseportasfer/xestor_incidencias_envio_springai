package com.example.logistica.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Service
public class TicketInputService {

    private final ResourceLoader resourceLoader;
    private final ObjectMapper objectMapper;

    public TicketInputService(ResourceLoader resourceLoader, ObjectMapper objectMapper) {
        this.resourceLoader = resourceLoader;
        this.objectMapper = objectMapper;
    }

    public List<String> loadTickets(String inputPath) {
        Resource resource = resourceLoader.getResource(inputPath);
        if (!resource.exists()) {
            throw new IllegalArgumentException("No existe el fichero de tickets: " + inputPath);
        }

        String lower = inputPath.toLowerCase();
        if (lower.endsWith(".json")) {
            return loadFromJson(resource);
        }
        if (lower.endsWith(".csv")) {
            return loadFromCsv(resource);
        }
        throw new IllegalArgumentException("Formato no soportado. Usa .json o .csv: " + inputPath);
    }

    private List<String> loadFromJson(Resource resource) {
        try (InputStream is = resource.getInputStream()) {
            JsonNode root = objectMapper.readTree(is);
            List<String> tickets = new ArrayList<>();

            if (!root.isArray()) {
                throw new IllegalArgumentException("El JSON debe ser un array.");
            }

            Iterator<JsonNode> iterator = root.elements();
            while (iterator.hasNext()) {
                JsonNode node = iterator.next();
                if (node.isTextual()) {
                    tickets.add(node.asText());
                } else if (node.isObject() && node.hasNonNull("ticket")) {
                    tickets.add(node.get("ticket").asText());
                } else {
                    throw new IllegalArgumentException("Elemento JSON invalido. Usa string o {\"ticket\":\"...\"}.");
                }
            }
            return tickets;
        } catch (Exception e) {
            throw new IllegalStateException("Error leyendo JSON de tickets.", e);
        }
    }

    private List<String> loadFromCsv(Resource resource) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            List<String> tickets = new ArrayList<>();
            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }

                if (firstLine && (trimmed.equalsIgnoreCase("ticket") || trimmed.startsWith("ticket,"))) {
                    firstLine = false;
                    continue;
                }
                firstLine = false;

                String ticket = parseCsvFirstColumn(trimmed);
                if (!ticket.isBlank()) {
                    tickets.add(ticket);
                }
            }
            return tickets;
        } catch (Exception e) {
            throw new IllegalStateException("Error leyendo CSV de tickets.", e);
        }
    }

    private String parseCsvFirstColumn(String line) {
        String value = line;
        int commaPos = line.indexOf(',');
        if (commaPos >= 0) {
            value = line.substring(0, commaPos);
        }
        value = value.trim();

        if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
            value = value.substring(1, value.length() - 1).replace("\"\"", "\"");
        }
        return value;
    }
}
