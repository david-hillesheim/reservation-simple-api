# Plano de testes: RoomService, UserService e entidades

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

## Testes de entidade (sem mock, sem Spring)

| Classe | Teste |
|---|---|
| `Room` | `deactivateRoom` em sala ativa muda para `INACTIVE` |
| `Room` | `deactivateRoom` em sala já inativa lança `StatusException` |
| `Room` | `activateRoom` em sala inativa muda para `ACTIVE` |
| `Room` | `activateRoom` em sala já ativa lança `StatusException` |
| `Reservation` | `cancelReservation` em reserva ativa muda para `CANCELED` |
| `Reservation` | `cancelReservation` em reserva já cancelada lança `StatusException` |

## Dicas rápidas

- Mock só as dependências (repositories). Entidades e DTOs são objetos reais.
- Stub do `save` quando o objeto é criado dentro do service: `given(repository.save(any(Room.class))).willAnswer(inv -> inv.getArgument(0));`
- Para conferir o que foi salvo, use `ArgumentCaptor`.
- Configure só os `given` que o fluxo do teste realmente usa, senão o `MockitoExtension` lança `UnnecessaryStubbingException`.
- Nomes de teste no padrão `shouldXWhenY`.
