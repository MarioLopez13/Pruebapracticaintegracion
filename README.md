# SaludVital - Integracion con Apache Camel

## Requisitos
- Java JDK 17 o superior
- Maven 3.9.x
- VS Code o IntelliJ

## Estructura de carpetas
- data/input: aqui se colocan los CSV generados por Admisiones.
- data/output: aqui llegan los CSV validos para Facturacion.
- data/archive: aqui se guarda una copia con timestamp de los archivos validos procesados.
- data/error: aqui llegan los CSV invalidos.

## Como ejecutar
1. Abrir una terminal en la carpeta del proyecto.
2. Verificar Java:
   java -version
3. Ejecutar Camel:
   mvn compile exec:java
4. Revisar los resultados:
   - Los archivos validos aparecen en data/output y data/archive.
   - Los archivos invalidos aparecen en data/error.
   - La carpeta data/input queda vacia porque Camel elimina el archivo original al terminar el flujo.

## Validaciones aplicadas
El CSV debe tener el encabezado exacto:
patient_id,full_name,appointment_date,insurance_code

El archivo es invalido si:
- no tiene el encabezado correcto,
- una fila tiene campos vacios,
- appointment_date no cumple YYYY-MM-DD,
- insurance_code no es IESS, PRIVADO o NINGUNO.

## Evidencia esperada en logs
Camel muestra mensajes como:
- Archivo ha sido detectado
- El archivo ha sido valido
- El Archivo es invalido con motivo
- Procesamiento de SALUDVITAL se ha finalizado
