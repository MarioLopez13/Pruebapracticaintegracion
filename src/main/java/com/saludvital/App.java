package com.saludvital;

import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.main.Main;

public class App {
    public static void main(String[] args) throws Exception {
        Main main = new Main();

        main.configure().addRoutesBuilder(new RouteBuilder() {
            @Override
            public void configure() {

                from("file:data/input?include=.*\\.csv&delete=true&readLock=changed")
                    .routeId("procesar-pre-registros-saludvital")
                    .log("Archivo ha sido detectado: ${header.CamelFileName}")
                    .convertBodyTo(String.class)
                    .process(new CsvValidationProcessor())
                    .choice()
                        .when(header("csvValido").isEqualTo(true))
                            .log("El archivo ha sido valido: ${header.CamelFileName}")
                            .toD("file:data/output?fileName=${header.CamelFileName}")
                            .toD("file:data/archive?fileName=${date:now:yyyy-MM-dd_HHmmss}_${header.CamelFileName}")
                        .otherwise()
                            .log("El Archivo es invalido: ${header.CamelFileName}. Motivo: ${header.errorValidacion}")
                            .toD("file:data/error?fileName=${date:now:yyyy-MM-dd_HHmmss}_${header.CamelFileName}")
                    .end()
                    .log("Procesamiento de SALUDVITAL se ha finalizado: ${header.CamelFileName}");
            }
        });

        main.run(args);
    }
}