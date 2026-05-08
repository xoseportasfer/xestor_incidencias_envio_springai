package com.example.logistica.model;

import com.fasterxml.jackson.annotation.JsonEnumDefaultValue;
import com.fasterxml.jackson.annotation.JsonProperty;

public record IncidenciaEnvio(
        @JsonProperty("punto_fallo") PuntoFallo puntoFallo,
        @JsonProperty("tipo_problema") String tipoProblema,
        @JsonProperty("accion_solicitada") AccionSolicitada accionSolicitada,
        @JsonProperty("gravedad") Gravedad gravedad,
        @JsonProperty("resumen_ticket") String resumenTicket
) {

    public enum PuntoFallo {
        @JsonProperty("Almacén")
        ALMACEN("Almacén"),
        @JsonProperty("Transporte")
        TRANSPORTE("Transporte"),
        @JsonProperty("Última Milla")
        ULTIMA_MILLA("Última Milla"),
        @JsonEnumDefaultValue
        @JsonProperty("Desconocido")
        DESCONOCIDO("Desconocido");

        private final String label;

        PuntoFallo(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }

    public enum AccionSolicitada {
        @JsonProperty("Reembolso")
        REEMBOLSO("Reembolso"),
        @JsonProperty("Reenvío")
        REENVIO("Reenvío"),
        @JsonProperty("Información")
        INFORMACION("Información"),
        @JsonEnumDefaultValue
        @JsonProperty("Ninguna")
        NINGUNA("Ninguna");

        private final String label;

        AccionSolicitada(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }

    public enum Gravedad {
        @JsonProperty("Baja")
        BAJA("Baja"),
        @JsonEnumDefaultValue
        @JsonProperty("Media")
        MEDIA("Media"),
        @JsonProperty("Alta")
        ALTA("Alta");

        private final String label;

        Gravedad(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }
}
