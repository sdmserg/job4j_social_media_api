# Операции с предложениями дружбы

## 1. Создание предложения дружбы

### API

`POST /api/offer-friendships/create`

### 1.1. Входные данные

**HTTP-запрос:**

```http
POST /api/offer-friendships/create
Content-Type: application/json
```

**JSON:**

```json
{
  "fromUserId": 1,
  "toUserId": 2
}
```

### 1.2. Успешный ответ

**HTTP-статус:**

```http
HTTP/1.1 201 Created
Content-Type: application/json
```

**JSON:**

```json
{
  "id": 1,
  "fromUserId": 1,
  "toUserId": 2,
  "status": "PENDING",
  "createdAt": "2026-11-28T19:00:00Z"
}
```

### 1.3. Возможные ошибки

#### 1.3.1. Предложение дружбы самому себе

```http
HTTP/1.1 422 Unprocessable Content
Content-Type: application/json
```

```json
{
  "status": 422,
  "error": "Unprocessable Content",
  "code": "SELF_OFFER_FRIENDSHIP_NOT_ALLOWED",
  "message": "Нельзя отправить предложение дружбы самому себе",
  "path": "/api/offer-friendships/create"
}
```

#### 1.3.2. Пользователь не найден

```http
HTTP/1.1 404 Not Found
Content-Type: application/json
```

```json
{
  "status": 404,
  "error": "Not Found",
  "code": "USER_NOT_FOUND",
  "message": "Пользователь не найден",
  "path": "/api/offer-friendships/create"
}
```


#### 1.3.3. Активное предложение уже существует (`PENDING`)

Не является ошибкой: желаемый результат уже достигнут, команда завершается успешно.
Подробнее в разделе 1.4.

```http
HTTP/1.1 204 No Content
```

#### 1.3.4. Повторная отправка отклонённого предложения

Если ранее созданное предложение находится в состоянии `REJECTED`, повторная отправка запрещена.

```http
HTTP/1.1 409 Conflict
Content-Type: application/json
```

```json
{
  "status": 409,
  "error": "Conflict",
  "code": "OFFER_FRIENDSHIP_ALREADY_REJECTED",
  "message": "Предложение о дружбе ранее было отклонено",
  "path": "/api/offer-friendships/create"
}
```

### 1.4. Поведение API при повторной отправке тех же данных

При повторной отправке предложения дружбы с теми же идентификаторами пользователей API проверяет состояние существующего предложения.

Если предложение находится в состоянии `PENDING` или `ACCEPTED`, API возвращает `204 No Content` без изменения состояния.

Если предложение находится в состоянии `REJECTED`, API возвращает `409 Conflict`.

Если существующее предложение отсутствует, создаётся новое предложение со статусом `PENDING`, возвращается `201 Created`.

| Состояние предложения | HTTP-ответ | Результат |
|-----------------------|-------------|-----------|
| Предложения нет | `201 Created` + JSON | Создаётся предложение в статусе `PENDING`, инициатор подписывается на получателя |
| `PENDING` | `204 No Content` | Предложение уже существует, состояние не изменяется |
| `ACCEPTED` | `204 No Content` | Дружба уже существует, повторное предложение не создаётся |
| `REJECTED` | `409 Conflict` + JSON | Повторная отправка запрещена: отклонённое предложение нельзя вернуть в состояние `PENDING` |


## 2. Принятие предложения дружбы

### API

`POST /api/offer-friendships/accept`

### 2.1. Входные данные

**HTTP-запрос:**

```http
POST /api/offer-friendships/accept
Content-Type: application/json
```

**JSON:**

```json
{
  "offerId": 1,
  "userId": 2
}
```

### 2.2. Успешный ответ

**HTTP-статус:**

```http
HTTP/1.1 200 OK
Content-Type: application/json
```

**JSON:**

```json
{
  "id": 1,
  "fromUserId": 1,
  "toUserId": 2,
  "status": "ACCEPTED",
  "createdAt": "2026-11-28T19:00:00Z"
}
```

При принятии предложения создаются дружба и взаимная подписка.

### 2.3. Возможные ошибки

#### 2.3.1. Предложение дружбы не найдено

Если предложение с указанным `offerId` не существует.

```http
HTTP/1.1 404 Not Found
Content-Type: application/json
```

```json
{
  "status": 404,
  "error": "Not Found",
  "code": "OFFER_FRIENDSHIP_NOT_FOUND",
  "message": "Предложение дружбы не найдено",
  "path": "/api/offer-friendships/accept"
}
```

#### 2.3.2. Пользователь не найден

Если пользователь с указанным `userId` не существует.

```http
HTTP/1.1 404 Not Found
Content-Type: application/json
```

```json
{
  "status": 404,
  "error": "Not Found",
  "code": "USER_NOT_FOUND",
  "message": "Пользователь не найден",
  "path": "/api/offer-friendships/accept"
}
```

#### 2.3.3. Пользователь не является получателем предложения

Если пользователь пытается принять предложение, которое было отправлено другому пользователю.

```http
HTTP/1.1 403 Forbidden
Content-Type: application/json
```

```json
{
  "status": 403,
  "error": "Forbidden",
  "code": "OFFER_FRIENDSHIP_ACCEPT_FORBIDDEN",
  "message": "Только получатель предложения может его принять",
  "path": "/api/offer-friendships/accept"
}
```

#### 2.3.4. Предложение о дружбе уже отклонено (`REJECTED`)

Если ранее предложение о дружбе было отклонено, повторное принятие запрещено.

```http
HTTP/1.1 409 Conflict
Content-Type: application/json
```

```json
{
  "status": 409,
  "error": "Conflict",
  "code": "OFFER_FRIENDSHIP_ALREADY_REJECTED",
  "message": "Предложение о дружбе ранее было отклонено",
  "path": "/api/offer-friendships/accept"
}
```

#### 2.3.5. Повторное принятие предложения (`ACCEPTED`)

Если предложение уже принято, повторная операция не изменяет состояние предложения.

```http
HTTP/1.1 204 No Content
```

Тело ответа отсутствует.

### 2.4. Поведение API при повторной отправке тех же данных

При повторной отправке принятия предложения о дружбе API проверяет состояние существующего предложения. Вторая дружба и вторая подписка не создаются.

| Состояние предложения | HTTP-ответ | Результат |
|-----------------------|------------|-----------|
| `PENDING` | `200 OK` + JSON | Предложение переходит в `ACCEPTED`, создаются дружба и взаимная подписка |
| `ACCEPTED` | `204 No Content` | Предложение уже принято, состояние не изменяется |
| `REJECTED` | `409 Conflict` + JSON | Повторное принятие запрещено, предложение ранее было отклонено |


## 3. Отклонение предложения дружбы

### API

`POST /api/offer-friendships/reject`

### 3.1. Входные данные

**HTTP-запрос:**

```http
POST /api/offer-friendships/reject
Content-Type: application/json
```

**JSON:**

```json
{
  "offerId": 1,
  "userId": 2
}
```

### 3.2. Успешный ответ

**HTTP-статус:**

```http
HTTP/1.1 200 OK
Content-Type: application/json
```

**JSON:**

```json
{
  "id": 1,
  "fromUserId": 1,
  "toUserId": 2,
  "status": "REJECTED",
  "createdAt": "2026-11-28T19:00:00Z"
}
```

При отклонении предложения дружба не создаётся, подписка инициатора на получателя сохраняется.

### 3.3. Возможные ошибки

#### 3.3.1. Предложение дружбы не найдено

Если предложение с указанным `offerId` не существует.

```http
HTTP/1.1 404 Not Found
Content-Type: application/json
```

```json
{
  "status": 404,
  "error": "Not Found",
  "code": "OFFER_FRIENDSHIP_NOT_FOUND",
  "message": "Предложение дружбы не найдено",
  "path": "/api/offer-friendships/reject"
}
```

#### 3.3.2. Пользователь не найден

Если пользователь с указанным `userId` не существует.

```http
HTTP/1.1 404 Not Found
Content-Type: application/json
```

```json
{
  "status": 404,
  "error": "Not Found",
  "code": "USER_NOT_FOUND",
  "message": "Пользователь не найден",
  "path": "/api/offer-friendships/reject"
}
```

#### 3.3.3. Пользователь не является получателем предложения

Если пользователь пытается отклонить предложение, которое было отправлено другому пользователю.

```http
HTTP/1.1 403 Forbidden
Content-Type: application/json
```

```json
{
  "status": 403,
  "error": "Forbidden",
  "code": "OFFER_FRIENDSHIP_REJECT_FORBIDDEN",
  "message": "Только получатель предложения может его отклонить",
  "path": "/api/offer-friendships/reject"
}
```

#### 3.3.4. Предложение о дружбе уже принято (`ACCEPTED`)

Если ранее предложение о дружбе было принято, отклонить его запрещено.

```http
HTTP/1.1 409 Conflict
Content-Type: application/json
```

```json
{
  "status": 409,
  "error": "Conflict",
  "code": "OFFER_FRIENDSHIP_ALREADY_ACCEPTED",
  "message": "Предложение о дружбе ранее было принято",
  "path": "/api/offer-friendships/reject"
}
```

#### 3.3.5. Повторное отклонение предложения (`REJECTED`)

Если предложение уже отклонено, повторное отклонение не изменяет состояние предложения.

```http
HTTP/1.1 204 No Content
```

Тело ответа отсутствует.

### 3.4. Поведение API при повторной отправке тех же данных

При повторной отправке отклонения API проверяет состояние существующего предложения. Состояние не меняется, дружба не создаётся, подписка инициатора сохраняется.

| Состояние предложения | HTTP-ответ | Результат |
|-----------------------|------------|-----------|
| `PENDING` | `200 OK` + JSON | Предложение переходит в `REJECTED`, дружба не создаётся, подписка сохраняется |
| `ACCEPTED` | `409 Conflict` + JSON | Отклонение запрещено, предложение ранее было принято |
| `REJECTED` | `204 No Content` | Предложение уже отклонено, состояние не изменяется |


## 4. Просмотр входящих предложений дружбы

### API

`GET /api/offer-friendships/incoming`

Возвращает список входящих предложений дружбы текущего пользователя, то есть предложений в состоянии `PENDING`.

### 4.1. Входные данные

**HTTP-запрос:**

```http
GET /api/offer-friendships/incoming
```

### 4.2. Успешный ответ

**HTTP-статус:**

```http
HTTP/1.1 200 OK
Content-Type: application/json
```

**JSON:**

```json
[
  {
    "id": 1,
    "fromUserId": 1,
    "toUserId": 2,
    "status": "PENDING",
    "createdAt": "2026-11-28T19:00:00Z"
  },
  {
    "id": 5,
    "fromUserId": 3,
    "toUserId": 2,
    "status": "PENDING",
    "createdAt": "2026-11-28T19:10:00Z"
  }
]
```

Если входящих предложений нет, API возвращает `200 OK` и пустой список:

```json
[]
```

### 4.3. Возможные ошибки

#### 4.3.1. Пользователь не авторизован

```http
HTTP/1.1 401 Unauthorized
Content-Type: application/json
```

```json
{
  "status": 401,
  "error": "Unauthorized",
  "code": "UNAUTHORIZED",
  "message": "Требуется авторизация",
  "path": "/api/offer-friendships/incoming"
}
```

### 4.4. Поведение API при повторной отправке тех же данных

Запрос только читает данные и не изменяет состояние, поэтому повторная отправка безопасна. Каждый вызов возвращает актуальный список входящих предложений на момент запроса.


## 5. Просмотр исходящих предложений дружбы

### API

`GET /api/offer-friendships/outgoing`

Возвращает список исходящих предложений дружбы текущего пользователя, то есть предложений в состоянии `PENDING`.

### 5.1. Входные данные

**HTTP-запрос:**

```http
GET /api/offer-friendships/outgoing
```

### 5.2. Успешный ответ

**HTTP-статус:**

```http
HTTP/1.1 200 OK
Content-Type: application/json
```

**JSON:**

```json
[
  {
    "id": 1,
    "fromUserId": 1,
    "toUserId": 2,
    "status": "PENDING",
    "createdAt": "2026-11-28T19:00:00Z"
  },
  {
    "id": 7,
    "fromUserId": 1,
    "toUserId": 4,
    "status": "PENDING",
    "createdAt": "2026-11-28T19:20:00Z"
  }
]
```

Если исходящих предложений нет, API возвращает `200 OK` и пустой список:

```json
[]
```

### 5.3. Возможные ошибки

#### 5.3.1. Пользователь не авторизован


```http
HTTP/1.1 401 Unauthorized
Content-Type: application/json
```

```json
{
  "status": 401,
  "error": "Unauthorized",
  "code": "UNAUTHORIZED",
  "message": "Требуется авторизация",
  "path": "/api/offer-friendships/outgoing"
}
```

### 5.4. Поведение API при повторной отправке тех же данных

Запрос только читает данные и не изменяет состояние, поэтому повторная отправка безопасна. Каждый вызов возвращает актуальный список исходящих предложений на момент запроса.
