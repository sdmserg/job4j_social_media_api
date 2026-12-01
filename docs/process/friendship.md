## Основной сценарий L1

1. Алиса отправляет заявку в друзья Борису.
2. Система создаёт заявку в статусе `PENDING`.
3. Система создаёт подписку Алисы на Бориса.
4. Борис принимает заявку в друзья.
5. Система изменяет статус заявки на `ACCEPTED`.
6. Система создаёт дружбу между Алисой и Борисом.
7. Система создаёт обратную подписку Бориса на Алису.

## Альтернативный сценарий: отклонение заявки

1. Борис отклоняет заявку в друзья.
2. Система изменяет статус заявки на `REJECTED`.
3. Система не создаёт дружбу между Алисой и Борисом.
4. Подписка Алисы на Бориса сохраняется.

## Диаграмма последовательности принятия заявки

```plantuml
@startuml
title Принятие заявки в друзья
actor Борис
participant OfferFriendshipController
participant OfferFriendshipService
participant FriendshipService
participant SubscriptionService
participant OfferFriendshipRepository
participant FriendshipRepository
participant SubscriptionRepository
database DB

Борис -> OfferFriendshipController : Принять заявку в друзья
OfferFriendshipController -> OfferFriendshipService : accept(offerId, userId)

OfferFriendshipService -> OfferFriendshipRepository : findById(offerId)
OfferFriendshipRepository -> DB : SELECT offer_friendship
DB --> OfferFriendshipRepository : Заявка в друзья
OfferFriendshipRepository --> OfferFriendshipService : offerFriendship

alt заявка найдена, статус PENDING, userId == toUserId
    OfferFriendshipService -> OfferFriendshipService : offerFriendship.accept()
    OfferFriendshipService -> OfferFriendshipRepository: save(offerFriendship)
    OfferFriendshipRepository -> DB : UPDATE offer_friendship
    DB --> OfferFriendshipRepository : результат
    OfferFriendshipRepository --> OfferFriendshipService : Сохранённая заявка OfferFriendship

    OfferFriendshipService -> FriendshipService : createFriend(fromUserId, toUserId)
    FriendshipService -> FriendshipRepository : createFriend(fromUserId, toUserId)
    FriendshipRepository -> DB : INSERT friendship
    DB --> FriendshipRepository : результат
    FriendshipRepository --> FriendshipService : Friendship
    FriendshipService --> OfferFriendshipService : результат операции

    OfferFriendshipService -> SubscriptionService : subscribe(followerId, followedId)
    SubscriptionService -> SubscriptionRepository : subscribe(followerId, followedId)
    SubscriptionRepository -> DB : INSERT subscription
    DB --> SubscriptionRepository : результат
    SubscriptionRepository --> SubscriptionService : Subscription
    SubscriptionService --> OfferFriendshipService : результат операции

    OfferFriendshipService --> OfferFriendshipController : Заявка принята
    OfferFriendshipController --> Борис : Заявка принята
else заявка не найдена
    OfferFriendshipService --> OfferFriendshipController : 404 Not Found
    OfferFriendshipController --> Борис : Сообщение об ошибке
else userId не совпадает с получателем заявки
    OfferFriendshipService --> OfferFriendshipController : 403 Forbidden
    OfferFriendshipController --> Борис : Сообщение об ошибке
else статус ACCEPTED
    OfferFriendshipService --> OfferFriendshipController : 204 No Content
    OfferFriendshipController --> Борис : Заявка уже принята
else статус REJECTED
    OfferFriendshipService --> OfferFriendshipController : 409 Conflict
    OfferFriendshipController --> Борис : Сообщение об ошибке
end
@enduml
```

## OfferFriendship — таблица переходов состояний

| Команда | Исходное состояние | Новое состояние | Изменение подписки | Изменение дружбы                                 | Результат повторного вызова                                      |
|---|---|---|---|--------------------------------------------------|------------------------------------------------------------------|
| offerFriendship | Заявка отсутствует | PENDING | Инициатор подписывается на получателя | Без изменений                                    | 204 No Content, состояние не меняется                            |
| acceptFriendship | PENDING | ACCEPTED | Получатель подписывается на инициатора | Создаётся дружба между инициатором и получателем | 204 No Content, состояние не меняется                            |
| rejectFriendship | PENDING | REJECTED | Подписка инициатора на получателя сохраняется | без изменений, дружба не создаётся               | 204 No Content, состояние не меняется                            |
| offerFriendship | PENDING | PENDING | Без изменений | Без изменений                                    | 204 No Content, состояние не меняется                            |
| offerFriendship | ACCEPTED | ACCEPTED | Без изменений | Без изменений, дружба уже существует             | 204 No Content, состояние не меняется                            |
| offerFriendship | REJECTED | REJECTED | Без изменений | Без изменений                                    | 409 Conflict, исключение OfferFriendshipAlreadyRejectedException |
| acceptFriendship | ACCEPTED | ACCEPTED | Без изменений | Без изменений                                    | 204 No Content, состояние не меняется                            |
| rejectFriendship | ACCEPTED | ACCEPTED | Без изменений | Без изменений                                    | 409 Conflict, исключение OfferFriendshipAlreadyAcceptedException |
| acceptFriendship | REJECTED | REJECTED | Без изменений | Без изменений                                    | 409 Conflict, исключение OfferFriendshipAlreadyRejectedException |
| rejectFriendship | REJECTED | REJECTED | Без изменений | Без изменений                                    | 204 No Content, состояние не меняется                            |


## Таблица действий

| Действие                  | Инициатор | Предусловие                                                                                | Результат                                                                                           |
|---------------------------|---|--------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------|
| Отправить заявку в друзья | Алиса | Оба пользователя существуют, они разные, активная заявка той же направленности отсутствует | Создана заявка в статусе `PENDING`, Алиса подписана на Бориса                                       |
| Принять заявку            | Борис | Заявка существует и находится в статусе `PENDING`, Борис — получатель заявки               | Заявка в статусе `ACCEPTED`, создана дружба Алисы и Бориса, создана обратная подписка Бориса на Алису |
| Отклонить заявку          | Борис | Заявка существует и находится в статусе `PENDING`, Борис — получатель заявки               | Заявка в статусе `REJECTED`, дружба не создаётся, подписка Алисы на Бориса сохраняется               |


## Инварианты

1. Нельзя отправить заявку самому себе.
2. Нельзя создать две активные заявки одной направленности.
3. Дружба не может существовать только для одной стороны.
4. Принятие заявки должно создавать дружбу и обратную подписку атомарно.
5. Отклонение заявки не отменяет подписку инициатора.
6. Повтор команды не должен создавать дублирующие связи.