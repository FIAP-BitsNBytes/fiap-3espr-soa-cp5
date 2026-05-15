# Integrantes

| NOME | RM |
| ---- | -- |
| Gustavo Bezerra Assumção  | RM 553076 |
| Jó Sales                  | RM 552679 |
| Miguel Garcez de Carvalho | RM 553768 |
| Vinicius Souza e Silva    | RM 552781 |
| Edson Leonardo            | RM 553737 |

# Hotel Reservations API

API REST em Java para gestao de reservas de hotel, cobrindo o fluxo reserva -> check-in -> check-out.

## Stack

- Java 21
- Spring Boot 3.3.5
- Spring Web MVC
- Spring Data JPA / Hibernate
- Flyway
- Maven
- Banco escolhido: H2 em memoria por padrao, para execucao local simples e testes reprodutiveis

## Arquitetura

Arquitetura em 3 camadas MVC:

```text
HTTP / JSON
   |
Controllers: rotas, validacao de entrada, status HTTP e DTOs
   |
Services / Domain: regras de negocio, FSM e excecoes de dominio
   |
Repositories / DAO: Spring Data JPA, apenas persistencia
   |
H2 + Flyway migrations
```

Entidades JPA nao sao expostas pelos endpoints. A API usa DTOs separados de request e response em `src/main/java/com/example/hotel/dtos`.

## Pre-requisitos

- Java 21
- Maven 3.9+
- Git

Nao e necessario Docker para o perfil padrao, pois o H2 roda em memoria.

## Como rodar localmente

```bash
mvn test
mvn spring-boot:run
```

A aplicacao sobe em:

```text
http://localhost:8080
```

O console H2 fica em:

```text
http://localhost:8080/h2-console
```

Credenciais H2 padrao:

```text
JDBC URL: jdbc:h2:mem:hotel_db
User: sa
Password:
```

As migracoes Flyway rodam automaticamente ao iniciar a aplicacao. Elas estao em:

- `db/migrations/V1__init.sql`
- `db/migrations/V2__seed.sql`

## Configuracao

Valores padrao em `src/main/resources/application.properties`:

| Variavel | Padrao | Descricao |
| --- | --- | --- |
| `DB_URL` | `jdbc:h2:mem:hotel_db;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE` | URL JDBC |
| `DB_DRIVER` | `org.h2.Driver` | Driver JDBC |
| `DB_USERNAME` | `sa` | Usuario do banco |
| `DB_PASSWORD` | vazio | Senha do banco |
| `SERVER_PORT` | `8080` | Porta HTTP |



## Endpoints

| Metodo | Rota | Descricao | Sucesso |
| --- | --- | --- | --- |
| POST | `/api/guests` | Criar hospede | 201 |
| GET | `/api/guests` | Listar hospedes | 200 |
| GET | `/api/guests/{id}` | Buscar hospede | 200 |
| PUT | `/api/guests/{id}` | Atualizar hospede | 200 |
| DELETE | `/api/guests/{id}` | Remover hospede | 204 |
| POST | `/api/rooms` | Criar quarto | 201 |
| GET | `/api/rooms?status=ATIVO` | Listar quartos, com filtro opcional | 200 |
| GET | `/api/rooms/{id}` | Buscar quarto | 200 |
| PUT | `/api/rooms/{id}` | Atualizar quarto | 200 |
| DELETE | `/api/rooms/{id}` | Desativar quarto, soft delete | 204 |
| POST | `/api/reservations` | Criar reserva | 201 |
| GET | `/api/reservations` | Listar reservas | 200 |
| GET | `/api/reservations/{id}` | Buscar reserva | 200 |
| PUT | `/api/reservations/{id}` | Atualizar reserva enquanto `CREATED` | 200 |
| PATCH | `/api/reservations/{id}/checkin` | Realizar check-in | 200 |
| PATCH | `/api/reservations/{id}/checkout` | Realizar check-out | 200 |
| PATCH | `/api/reservations/{id}/cancel` | Cancelar reserva | 200 |

## cURL

Criar hospede:

```bash
curl -i -X POST http://localhost:8080/api/guests \
  -H "Content-Type: application/json" \
  -d '{"fullName":"Carla Lima","document":"55544433322","email":"carla@example.com","phone":"+55-11-97777-3333"}'
```

Criar quarto:

```bash
curl -i -X POST http://localhost:8080/api/rooms \
  -H "Content-Type: application/json" \
  -d '{"number":401,"type":"SUITE","capacity":4,"pricePerNight":650.00,"status":"ATIVO"}'
```

Criar reserva:

```bash
curl -i -X POST http://localhost:8080/api/reservations \
  -H "Content-Type: application/json" \
  -d '{"guestId":"22222222-2222-2222-2222-222222222222","roomId":"bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb","checkinExpected":"2025-12-01","checkoutExpected":"2025-12-04","guestCount":2}'
```

Listar reservas:

```bash
curl -i http://localhost:8080/api/reservations
```

Atualizar reserva antes do check-in:

```bash
curl -i -X PUT http://localhost:8080/api/reservations/{id} \
  -H "Content-Type: application/json" \
  -d '{"guestId":"22222222-2222-2222-2222-222222222222","roomId":"bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb","checkinExpected":"2025-12-01","checkoutExpected":"2025-12-04","guestCount":2}'
```

Check-in:

```bash
curl -i -X PATCH http://localhost:8080/api/reservations/{id}/checkin
```

Check-out:

```bash
curl -i -X PATCH http://localhost:8080/api/reservations/{id}/checkout
```

Cancelar reserva:

```bash
curl -i -X PATCH http://localhost:8080/api/reservations/{id}/cancel
```

Desativar quarto:

```bash
curl -i -X DELETE http://localhost:8080/api/rooms/{id}
```

## Payloads

Guest request:

```json
{
  "fullName": "Carla Lima",
  "document": "55544433322",
  "email": "carla@example.com",
  "phone": "+55-11-97777-3333"
}
```

Room request:

```json
{
  "number": 401,
  "type": "SUITE",
  "capacity": 4,
  "pricePerNight": 650.00,
  "status": "ATIVO"
}
```

Reservation request:

```json
{
  "guestId": "22222222-2222-2222-2222-222222222222",
  "roomId": "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb",
  "checkinExpected": "2025-12-01",
  "checkoutExpected": "2025-12-04",
  "guestCount": 2
}
```

Reservation response:

```json
{
  "id": "aaaaaaaa-1111-2222-3333-bbbbbbbbbbbb",
  "guestId": "22222222-2222-2222-2222-222222222222",
  "guestName": "Bruno Souza",
  "roomId": "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb",
  "roomNumber": 201,
  "roomType": "DELUXE",
  "checkinExpected": "2025-12-01",
  "checkoutExpected": "2025-12-04",
  "checkinAt": null,
  "checkoutAt": null,
  "status": "CREATED",
  "estimatedAmount": 1140.00,
  "finalAmount": null,
  "createdAt": "2026-05-12T21:00:00",
  "updatedAt": "2026-05-12T21:00:00"
}
```

Erro padronizado:

```json
{
  "timestamp": "2026-05-04T14:30:00Z",
  "status": 409,
  "error": "Conflict",
  "code": "ROOM_UNAVAILABLE",
  "message": "O quarto 101 nao esta disponivel no periodo solicitado.",
  "path": "/api/reservations"
}
```

## Regras de negocio

- `checkoutExpected` deve ser posterior a `checkinExpected`.
- Reserva nao pode sobrepor outra reserva ativa do mesmo quarto. Reservas `CANCELED` sao ignoradas.
- `guestCount` deve respeitar a capacidade do quarto.
- FSM: `CREATED -> CHECKED_IN`, `CREATED -> CANCELED`, `CHECKED_IN -> CHECKED_OUT`.
- Reservas so podem ser atualizadas enquanto estiverem em `CREATED`; a atualizacao revalida datas, capacidade e disponibilidade.
- Check-in so pode ocorrer na data de `checkinExpected`.
- Check-out calcula `finalAmount = max(1, dias entre checkinAt e checkoutAt) * pricePerNight`.
- Quartos usam soft delete: `DELETE /api/rooms/{id}` altera status para `INATIVO`.

## Testes

```bash
mvn test
```

A suite `ReservationBusinessRulesTest` cobre as 7 regras principais usando H2 e Flyway desde o schema vazio.

## ADRs

### ADR 1 - Banco H2 como padrao

H2 em memoria foi escolhido para simplificar a execucao local e os testes automatizados. O schema SQL foi mantido simples e portavel, sem extensoes especificas de fornecedor, para permitir migracao posterior para MySQL ou PostgreSQL com troca de driver e variaveis de ambiente.

### ADR 2 - Estado de reservas como FSM explicita

O estado da reserva foi modelado com enum `ReservationStatus` e transicoes aplicadas na camada service. Isso centraliza a regra de ciclo de vida e impede que controllers ou repositories alterem estados sem validar a maquina de estados.

## Contrato de API

O contrato OpenAPI 3.0 esta em:

```text
openapi.yaml
```

Ele cobre todos os endpoints, schemas, exemplos de request/response e payloads de erro.
