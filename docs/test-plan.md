# Plano de testes: services, entidades e controllers

## RoomServiceTest

| # | Teste | O que verificar |
|---|---|---|
| 1 | `save` cria a sala ativa | Com `ArgumentCaptor`, o `Room` salvo tem `status == ACTIVE`, além de `name` e `capacity` do DTO. |
| 2 | `findById` com sala inexistente | `Optional.empty()` do repository e `assertThrows(NotFoundException.class, ...)`. |
| 3 | `update` com sala inexistente | `NotFoundException` e `verify(repository, never()).save(any())`. |
| 4 | `update` altera os dados | O DTO devolvido tem o nome e a capacidade novos. |
| 5 | `deactivateRoom` com sala inexistente | `NotFoundException`. |
| 6 | `deactivateRoom` com sala ativa | O DTO devolvido vem com `INACTIVE` e o `save` foi chamado. |
| 7 | `activateRoom` com sala inexistente | `NotFoundException`. |

> Se o `status` for removido do `RoomRequestDto`, acrescente no teste 4 a verificação de que o status da sala não muda no `update`.

## UserServiceTest

| # | Teste | O que verificar |
|---|---|---|
| 1 | `save` devolve o DTO com os dados enviados | `name` e `email` do `UserResponseDto` batem com o request. Use `willAnswer` devolvendo o argumento. |
| 2 | `findById` com usuário inexistente | `NotFoundException`. |
| 3 | `update` com usuário inexistente | `NotFoundException` e `never()` no `save`. |
| 4 | `update` altera nome e e-mail | O DTO devolvido tem os valores novos. |

Pode pular `findAll` e `deleteById`, porque só repassam para o repository.

## ReservationServiceTest

Unitário, com `@ExtendWith(MockitoExtension.class)` e os três repositories (`ReservationRepository`, `RoomRepository`, `UserRepository`) mockados. Para a sala, prefira um `Room` real (`new Room(new RoomRequestDto("Sala-01", 10), RoomStatus.ACTIVE)`) e adicione reservas em `room.getReservations()`. Um `@Mock Room` devolve `capacity` nulo e lista de reservas vazia, o que esconde o motivo real da falha.

Nos testes abaixo, "data base" é um dia qualquer no futuro, por exemplo `2026-11-30`.

### save

Os testes 1 a 7 já existem em `ReservationServiceTest.java`. Acrescente `verify(reservationRepository, never()).save(any())` em todos os que esperam exceção.

| # | Teste | O que verificar |
|---|---|---|
| 1 | Reserva válida é salva como ativa | Com `ArgumentCaptor`, a `Reservation` salva tem `beginDate`, `endDate`, `numberOfPeople`, `user` e `room` do request e `status == ACTIVE`. (Já existe.) |
| 2 | Mesmo horário de uma reserva `ACTIVE` da sala | `ReservationException` com "Datas inválidas!". (Já existe.) |
| 3 | `beginDate` depois de `endDate` | "Datas inválidas!". (Já existe. A reserva adicionada na sala não é necessária para esse caso.) |
| 4 | Fora do horário 08h-22h | "Datas inválidas!". (Já existe. Hoje usa `@Mock Room`; o segundo caso cruza dois dias, então não testa só o limite das 22h.) |
| 5 | Mesmo horário de uma reserva `CANCELED` | Não lança exceção e o `save` é chamado. (Já existe.) |
| 6 | `numberOfPeople` maior que `capacity` | "Capacidade maior que a disponível para a sala!". (Já existe.) |
| 7 | Sala `INACTIVE` | "A sala está inativa no momento!". (Já existe.) |
| 8 | Sala inexistente | `NotFoundException` com "Nenhuma sala encontrada para o id: 1", `never()` no `userRepository.findById` e no `save`. |
| 9 | Usuário inexistente | Use `roomId = 1` e `userId = 2`. Espere "Nenhum usuário encontrado para o id: 2". Esse teste falha hoje, porque a mensagem usa `roomId` em vez de `userId` (bug no `save` e no `update`). |
| 10 | `beginDate` igual a `endDate` | "Datas inválidas!". |
| 11 | Começa exatamente às 08:00 | 08:00-10:00 é aceito e o `save` é chamado. |
| 12 | Termina exatamente às 22:00 | 20:00-22:00 é aceito. |
| 13 | Começa às 07:59 | 07:59-09:00 no mesmo dia lança "Datas inválidas!". |
| 14 | Termina às 22:01 | 20:00-22:01 no mesmo dia lança "Datas inválidas!". |
| 15 | Início e fim em dias diferentes | 10:00 de um dia até 12:00 do dia seguinte lança "Datas inválidas!", mesmo com os dois horários dentro de 08h-22h. |
| 16 | Reserva encostada na existente | Sala com reserva ativa 12:00-14:00. Nova reserva 14:00-16:00 é aceita. Também 10:00-12:00. |
| 17 | Sobreposição parcial | Sala com reserva ativa 12:00-14:00. 13:00-15:00 e 11:00-13:00 lançam "Datas inválidas!". |
| 18 | Reserva contida na existente | Sala com reserva ativa 12:00-14:00. 12:30-13:30 lança "Datas inválidas!". |
| 19 | Mesmo horário em outro dia | Sala com reserva ativa 12:00-14:00 da data base. 12:00-14:00 do dia seguinte é aceito. |
| 20 | `numberOfPeople` igual a `capacity` | É aceito. (O teste 1 já cobre com 10 de 10; deixe isso explícito no nome ou num teste separado.) |
| 21 | Ordem das validações | Sala `INACTIVE`, capacidade excedida e datas inválidas ao mesmo tempo. A mensagem é "Datas inválidas!", porque as datas são checadas primeiro. |

### findById

| # | Teste | O que verificar |
|---|---|---|
| 22 | Reserva inexistente | `NotFoundException` com "Nenhuma reserva encontrada para o id: 1". |
| 23 | Reserva existente | O DTO tem `id`, `beginDate`, `endDate`, `numberOfPeople` e `status` da reserva. |

### update

Monte a reserva atual com o construtor que recebe `id` e coloque-a em `room.getReservations()`, como aconteceria no banco.

| # | Teste | O que verificar |
|---|---|---|
| 24 | Reserva inexistente | `NotFoundException` com "Nenhuma reserva encontrada para o id: 1" e `never()` no `save`. |
| 25 | Sala inexistente | `NotFoundException` com "Nenhuma sala encontrada para o id: X" e `never()` no `save`. |
| 26 | Usuário inexistente | `NotFoundException` e `never()` no `save`. Mesmo bug da mensagem do teste 9. |
| 27 | Mantém as mesmas datas | A reserva atual está na lista da sala. O request repete as datas e muda `numberOfPeople`. Não lança exceção e o `save` é chamado. |
| 28 | Datas novas válidas | Os campos `beginDate`, `endDate`, `room`, `user` e `numberOfPeople` são atualizados no mesmo objeto. Verifique com `verify(reservationRepository).save(reservaAtual)` e confira o DTO devolvido. |
| 29 | Datas novas conflitando com outra reserva ativa | Sala com outra reserva 15:00-17:00. Mudar a reserva para 16:00-18:00 lança "Datas inválidas!" e não chama o `save`. |
| 30 | Datas novas fora do horário | 21:00-23:00 lança "Datas inválidas!". |
| 31 | Capacidade excedida | "Capacidade maior que a disponível para a sala!" e `never()` no `save`. |
| 32 | Sala `INACTIVE` | "A sala está inativa no momento!" e `never()` no `save`. |

> Observação sobre o `update`: a regra de datas só lança exceção se as datas forem inválidas **e** diferentes das atuais. Isso evita conflito da reserva com ela mesma, mas também deixa passar dois casos: manter datas originais fora de 08h-22h, e trocar a reserva para outra sala onde o mesmo horário já está ocupado. Se quiser registrar esse comportamento, escreva um teste para cada caso com o resultado que você considera correto (exceção). Eles vão falhar até a regra ser ajustada, por exemplo ignorando a própria reserva no filtro de `isValidDates`.

### cancelReservation

| # | Teste | O que verificar |
|---|---|---|
| 33 | Reserva inexistente | `NotFoundException` com "Nenhuma reserva encontrada para o id: 1". |
| 34 | Reserva ativa | O `ResponseEntity` tem status 200 e o corpo tem `status == CANCELED`. |
| 35 | Reserva já cancelada | `StatusException` com "Não é possível cancelar uma reserva que já está cancelada!". |

> Observação sobre o `cancelReservation`: o método não chama `repository.save` e o service não tem `@Transactional`. A entidade é alterada em memória, mas a mudança pode não ir para o banco. Compare com `RoomService.deactivateRoom`, que chama `save`. Se corrigir com `save`, acrescente `verify(reservationRepository).save(reservation)` no teste 34.

Pode pular `findAll` e `deleteById`, porque só repassam para o repository.

## Testes de controller

Use `@WebMvcTest(XController.class)`. Ele sobe só a camada web: o controller indicado, o `GlobalExceptionHandler` (`@RestControllerAdvice`), a conversão JSON e o `MockMvc`. Services e repositories não são carregados, então o service entra como `@MockitoBean`. O teste de controller verifica três coisas:

- O status HTTP.
- O JSON da resposta, com `jsonPath`.
- A chamada ao service com os dados certos (`verify` ou `ArgumentCaptor`).

As regras de negócio já são testadas nos services. No controller, basta simular o retorno ou a exceção do service.

Notas para Spring Boot 4:

- `@WebMvcTest` fica em `org.springframework.boot.webmvc.test.autoconfigure` (dependência `spring-boot-starter-webmvc-test`).
- `@MockitoBean` fica em `org.springframework.test.context.bean.override.mockito`. O antigo `@MockBean` não existe mais.
- Monte o corpo das requisições com text blocks (`"""..."""`). Isso evita depender da API do Jackson 3, que mudou de pacote.
- O `ReservationControllerTests.java` atual está vazio e usa `@SpringBootTest`, que sobe a aplicação inteira com banco. Troque por `@WebMvcTest(ReservationController.class)`.

Fatos que valem para os três controllers:

- Todos os endpoints devolvem 200, inclusive o `POST`. O `DELETE` devolve `void`, então é 200 sem corpo.
- Não há `@Valid` nem Bean Validation. Campos vazios ou nulos chegam ao service sem erro.
- Erros viram um `ResponseError` com os campos `httpStatus` (ex.: `"NOT_FOUND"`), `messsage` (com três "s", como está no record) e `errorTime`.
- `NotFoundException` vira 404. `ReservationException` e `StatusException` viram 400.
- JSON malformado no corpo ou id não numérico na URL (`/users/abc`) dá 400 pelo tratamento padrão do Spring, sem passar pelo service.

### UserControllerTest

| # | Teste | O que verificar |
|---|---|---|
| 1 | `POST /users` | Envia `{"name": ..., "email": ...}`. Status 200, `$.id`, `$.name` e `$.email` do DTO simulado. Com captor, o `UserRequestDto` passado ao `save` tem os valores enviados. |
| 2 | `GET /users` | Status 200, `$.length()` igual ao tamanho da lista simulada e `$[0].name` correto. |
| 3 | `GET /users` sem usuários | Status 200 e `[]`. |
| 4 | `GET /users/{id}` existente | Status 200 e campos do DTO. `verify(service).findById(1L)`. |
| 5 | `GET /users/{id}` inexistente | Service lança `NotFoundException`. Status 404, `$.httpStatus == "NOT_FOUND"` e `$.messsage` com a mensagem. |
| 6 | `PUT /users/{id}` | Status 200 e dados novos no JSON. `verify(service).update(eq(1L), any())` e captor com os valores enviados. |
| 7 | `PUT /users/{id}` inexistente | Status 404. |
| 8 | `DELETE /users/{id}` | Status 200, corpo vazio e `verify(service).deleteById(1L)`. |
| 9 | Id não numérico | `GET /users/abc` dá 400 e `verifyNoInteractions(service)`. |

### RoomControllerTest

| # | Teste | O que verificar |
|---|---|---|
| 1 | `POST /rooms` | Envia `{"name": ..., "capacity": ...}`. Status 200, `$.id`, `$.name`, `$.capacity` e `$.status == "ACTIVE"`. Captor com `name` e `capacity` enviados. |
| 2 | `GET /rooms` | Status 200 e lista com os campos certos. |
| 3 | `GET /rooms/{id}` existente | Status 200 e campos do DTO. |
| 4 | `GET /rooms/{id}` inexistente | Status 404 e `$.messsage` com "Nenhuma sala encontrada para o id: 1". |
| 5 | `PUT /rooms/{id}` | Status 200 e dados novos. `verify(service).update(eq(1L), any())`. |
| 6 | `PUT /rooms/{id}` inexistente | Status 404. |
| 7 | `DELETE /rooms/{id}` | Status 200, corpo vazio e `verify(service).deleteById(1L)`. |
| 8 | `PATCH /rooms/{id}/deactivate` | O service devolve um `ResponseEntity`, então simule com `willReturn(ResponseEntity.ok(dto))`. Status 200 e `$.status == "INACTIVE"`. |
| 9 | `PATCH /rooms/{id}/deactivate` em sala já inativa | Service lança `StatusException`. Status 400, `$.httpStatus == "BAD_REQUEST"` e a mensagem. |
| 10 | `PATCH /rooms/{id}/activate` | Status 200 e `$.status == "ACTIVE"`. |
| 11 | `PATCH /rooms/{id}/activate` em sala já ativa | Status 400. |
| 12 | `PATCH` em sala inexistente | Status 404. |

### ReservationControllerTest

As datas vão no JSON como texto ISO, por exemplo `"beginDate": "2026-11-30T12:00:00"`. O `ReservationResponseDto` tem `id`, `beginDate`, `endDate`, `numberOfPeople` e `status`; ele não traz `roomId` nem `userId`.

| # | Teste | O que verificar |
|---|---|---|
| 1 | `POST /reservations` | Envia `beginDate`, `endDate`, `roomId`, `userId` e `numberOfPeople`. Status 200, `$.status == "ACTIVE"` e `$.beginDate == "2026-11-30T12:00:00"`. Com captor, o `ReservationRequestDto` tem as datas convertidas para `LocalDateTime` e os ids certos. |
| 2 | `POST` com datas inválidas | Service lança `ReservationException("Datas inválidas!")`. Status 400, `$.httpStatus == "BAD_REQUEST"` e `$.messsage == "Datas inválidas!"`. |
| 3 | `POST` com sala ou usuário inexistente | Status 404. |
| 4 | `POST` com data em formato inválido | `"beginDate": "30/11/2026"` dá 400 e `verifyNoInteractions(service)`. |
| 5 | `GET /reservations` | Status 200 e lista com os campos certos. |
| 6 | `GET /reservations/{id}` existente | Status 200 e campos do DTO. |
| 7 | `GET /reservations/{id}` inexistente | Status 404 e `$.messsage` com "Nenhuma reserva encontrada para o id: 1". |
| 8 | `PUT /reservations/{id}` | Status 200 e dados novos. `verify(service).update(eq(1L), any())` e captor com os valores enviados. |
| 9 | `PUT /reservations/{id}` com capacidade excedida | Status 400 e a mensagem. |
| 10 | `DELETE /reservations/{id}` | Status 200, corpo vazio e `verify(service).deleteById(1L)`. |
| 11 | `PATCH /reservations/{id}/cancel` | Simule com `willReturn(ResponseEntity.ok(dto))`. Status 200 e `$.status == "CANCELED"`. |
| 12 | `PATCH /reservations/{id}/cancel` em reserva já cancelada | Service lança `StatusException`. Status 400. |
| 13 | `PATCH /reservations/{id}/cancel` inexistente | Status 404. |

## Testes de entidade (sem mock, sem Spring)

| Classe | Teste |
|---|---|
| `Room` | `deactivateRoom` em sala ativa muda para `INACTIVE` |
| `Room` | `deactivateRoom` em sala já inativa lança `StatusException` |
| `Room` | `activateRoom` em sala inativa muda para `ACTIVE` |
| `Room` | `activateRoom` em sala já ativa lança `StatusException` |
| `Reservation` | `cancelReservation` em reserva ativa muda para `CANCELED` |
| `Reservation` | `cancelReservation` em reserva já cancelada lança `StatusException` |
