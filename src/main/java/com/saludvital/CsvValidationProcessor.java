package com.saludvital;

import org.apache.camel.Exchange;
import org.apache.camel.Processor;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Set;

public class CsvValidationProcessor implements Processor {
    private static final String HEADER_ESPERADO = "patient_id,full_name,appointment_date,insurance_code";
    private static final Set<String> SEGUROS_VALIDOS = Set.of("IESS", "PRIVADO", "NINGUNO");

    @Override
    public void process(Exchange exchange) {
        String contenido = exchange.getIn().getBody(String.class);
        ResultadoValidacion resultado = validar(contenido);

        exchange.getIn().setHeader("csvValido", resultado.valido);
        exchange.getIn().setHeader("errorValidacion", resultado.mensaje);
    }

    private ResultadoValidacion validar(String contenido) {
        if (contenido == null || contenido.trim().isEmpty()) {
            return new ResultadoValidacion(false, "El archivo esta vacio");
        }

        String[] lineas = contenido.replace("\r\n", "\n").replace("\r", "\n").split("\n");

        if (lineas.length < 2) {
            return new ResultadoValidacion(false, "El archivo no tiene registros de pacientes");
        }

        if (!HEADER_ESPERADO.equals(lineas[0].trim())) {
            return new ResultadoValidacion(false, "El encabezado no coincide con las columnas requeridas");
        }

        for (int i = 1; i < lineas.length; i++) {
            String linea = lineas[i].trim();
            if (linea.isEmpty()) {
                continue;
            }

            String[] campos = linea.split(",", -1);
            if (campos.length != 4) {
                return new ResultadoValidacion(false, "La fila " + (i + 1) + " no tiene 4 columnas");
            }

            String patientId = campos[0].trim();
            String fullName = campos[1].trim();
            String appointmentDate = campos[2].trim();
            String insuranceCode = campos[3].trim();

            if (patientId.isEmpty() || fullName.isEmpty() || appointmentDate.isEmpty() || insuranceCode.isEmpty()) {
                return new ResultadoValidacion(false, "La fila " + (i + 1) + " tiene campos vacios");
            }

            if (!fechaValida(appointmentDate)) {
                return new ResultadoValidacion(false, "La fila " + (i + 1) + " tiene appointment_date invalido");
            }

            if (!SEGUROS_VALIDOS.contains(insuranceCode)) {
                return new ResultadoValidacion(false, "La fila " + (i + 1) + " tiene insurance_code no permitido");
            }
        }

        return new ResultadoValidacion(true, "Archivo CSV valido");
    }

    private boolean fechaValida(String valor) {
        try {
            LocalDate.parse(valor, DateTimeFormatter.ISO_LOCAL_DATE);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    private static class ResultadoValidacion {
        private final boolean valido;
        private final String mensaje;

        private ResultadoValidacion(boolean valido, String mensaje) {
            this.valido = valido;
            this.mensaje = mensaje;
        }
    }
}
