package com.example.logistica;

import com.example.logistica.model.IncidenciaEnvio;
import com.example.logistica.service.ClasificadorIncidenciasService;
import com.example.logistica.service.TicketInputService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.beans.factory.annotation.Value;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

@SpringBootApplication
public class XestorIncidenciasEnvioSpringAiApplication {

    public static void main(String[] args) {
        forceUtf8Console();
        SpringApplication.run(XestorIncidenciasEnvioSpringAiApplication.class, args);
    }

    private static void forceUtf8Console() {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));
    }

    @Bean
    CommandLineRunner run(ClasificadorIncidenciasService clasificador,
                          TicketInputService ticketInputService,
                          @Value("${app.tickets.input-path}") String inputPath) {
        return args -> {
            List<String> incidenciasData = ticketInputService.loadTickets(inputPath);

            System.out.printf("--- Procesando tickets de incidencias logisticas desde %s ---%n%n", inputPath);

            for (int i = 0; i < incidenciasData.size(); i++) {
                int ticketNumero = i + 1;
                String ticket = incidenciasData.get(i);
                try {
                    IncidenciaEnvio resultado = clasificador.clasificar(ticket);
                    System.out.printf("TICKET #%d:%n", ticketNumero);
                    System.out.printf("   - Punto de Fallo: %s%n", resultado.puntoFallo().label());
                    System.out.printf("   - Accion:         %s%n", resultado.accionSolicitada().label());
                    System.out.printf("   - Problema:       %s%n", resultado.tipoProblema());
                    System.out.printf("   - Gravedad:       %s%n", resultado.gravedad().label());
                    System.out.printf("   - Resumen:        %s%n", resultado.resumenTicket());
                    System.out.println("-------------------------------------------------------");
                } catch (Exception e) {
                    System.out.printf("Error en Ticket #%d: %s%n", ticketNumero, e.getMessage());
                }
            }
        };
    }
}
