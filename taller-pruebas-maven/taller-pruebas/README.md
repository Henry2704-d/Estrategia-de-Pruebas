# Taller de pruebas · ISWZ2202

Proyecto Maven de Diseño y Arquitectura de Software. Requiere JDK 21. Para usar los comandos en terminal, instala Maven 3.9 o utiliza el Maven integrado de IntelliJ IDEA. El ejercicio con PostgreSQL requiere Docker en ejecución.

## Abrir en IntelliJ IDEA

1. Extrae el ZIP y abre la carpeta `taller-pruebas` desde **File → Open**.
2. Abre el proyecto como Maven cuando IntelliJ detecte el `pom.xml`.
3. En **File → Project Structure → Project SDK**, selecciona Java 21.
4. En la ventana **Maven**, ejecuta el objetivo correspondiente o usa la terminal.

| Comando | Resultado |
| --- | --- |
| `mvn clean test` | Ejecuta las pruebas de comisión, el repositorio con H2 y las pruebas de Pact y WireMock. |
| `mvn -Ppostgres verify` | Ejecuta las pruebas anteriores y repite las del repositorio con PostgreSQL en Testcontainers. |
| `mvn test-compile org.pitest:pitest-maven:mutationCoverage` | Ejecuta el análisis de mutación sobre `CommissionService`. Abre `target/pit-reports/index.html`. |

## A. Comisión, Mockito y PIT

La captura no indica tasas ni umbrales. Para el ejercicio se eligieron estos valores:

| Monto en USD | Tasa |
| --- | --- |
| Desde 0 hasta menos de 1.000 | 2 % |
| Desde 1.000 hasta menos de 5.000 | 4 % |
| Desde 5.000 | 6 % |

Se aplica la tasa del tramo a todo el monto. El resultado se redondea a dos decimales con `HALF_UP`. Por ejemplo, USD 10,25 al 2 % da USD 0,205 y se reporta como USD 0,21. Las pruebas cubren ambos lados de los límites, los límites exactos, el redondeo y los montos inválidos. Mockito comprueba que el servicio utiliza la tasa devuelta por su dependencia.

## B. Consultas por rango de fechas

`TransactionRepository` consulta por `Instant` y usa el rango **[inicio, fin)**. Incluye una transacción registrada justo al inicio y excluye la que cae justo al fin. Si dos registros tienen la misma fecha, los ordena por ID. Los mismos casos de `@DataJpaTest` se ejecutan sobre H2 y sobre PostgreSQL 16. Failsafe escribe los resultados de PostgreSQL en `target/failsafe-reports`.

## C. Pact y WireMock

La captura indica la ruta y deja abierto el cuerpo de la solicitud. Se asumió este intercambio:

- `POST /payments/authorize` con `Content-Type: application/json`.
- Solicitud de ejemplo: `{"amount":25.50,"currency":"USD"}`.
- Respuesta HTTP 200 de ejemplo: `{"authorizationId":"auth-123","status":"APPROVED"}`.

`PaymentAuthorizationPactTest` ejecuta el cliente contra el servidor simulado de Pact y genera `target/pacts/Checkout-PaymentProvider.json`. Ese archivo se puede usar para verificar el proveedor cuando exista una implementación. `PaymentClientWireMockTest` simula un HTTP 503 y comprueba cómo lo expone el mismo cliente.
