# LLM Gateway

## Суть проекта

Это Spring Boot сервис-прослойка между клиентским кодом и разными LLM-провайдерами.
Главная первая цель: удобная работа с Gemini и использование его Free Trial лимитов.
Архитектура должна позволять постепенно добавлять другие провайдеры: OpenAI/ChatGPT,
DeepSeek и прочие.

Сервис пока находится на самом раннем этапе. На данный момент приложение только
запускает Spring Boot context через `ru.strukovd.llm.LlmApplication`; прикладных
HTTP API, клиентов провайдеров, роутинга запросов, лимитов, хранения истории или
fallback-логики еще нет.

## Текущий стек

- Java 25.
- Spring Boot 4.1.0.
- Spring AI 2.0.0 для интеграции с LLM-провайдерами.
- Maven wrapper: `./mvnw`.
- Подключены starters: Web MVC, Validation, Cache, Data JPA, Liquibase.
- Runtime драйвер: PostgreSQL.
- Lombok подключен как optional dependency и annotation processor.

## Конфигурация

Основные настройки лежат в:

- `src/main/resources/application.yml`
- `src/main/resources/application-prod.yml`

Сейчас Gemini настраивается через Spring AI:

```yaml
spring:
  ai:
    google:
      genai:
        api-key: ${GEMINI_API_KEY}
        chat:
          model: gemini-2.5-flash
    model:
      chat: google-genai
```

Локальные секреты задаются через `.env`; этот файл не должен попадать в git.
Публичный пример переменных лежит в `.env.example`.

Важно: не выводить реальные API-ключи в ответы, логи, тестовые fixtures или
коммиты.

## Желаемая архитектура

Проект стоит развивать через общий core и отдельные пакеты провайдеров.
Так слои приложения не смешиваются с адаптерами внешних LLM API.

Ориентировочная структура пакетов:

```text
ru.strukovd.llm
├── api
│   └── chat
│       ├── ChatController
│       ├── ChatRequest
│       └── ChatResponse
├── core
│   ├── model
│   │   ├── LlmMessage
│   │   ├── LlmRequest
│   │   └── LlmResponse
│   ├── provider
│   │   ├── LlmProvider
│   │   ├── LlmProviderClient
│   │   └── LlmProviderRegistry
│   └── service
│       └── ChatService
├── provider
│   ├── gemini
│   │   └── GeminiClient
│   ├── openai
│   │   └── ...
│   └── deepseek
│       └── ...
└── config
    └── LlmConfiguration
```

Роли слоев:

- `api` - внешний REST API, контроллеры и DTO входа/выхода.
- `core` - общие модели, контракты, роутинг и прикладная логика.
- `core.service` - application service под сценарии приложения, например chat completion.
- `core.provider` - общий контракт для LLM-провайдеров и registry выбора клиента.
- `provider.<name>` - адаптер конкретного внешнего LLM API. Для Gemini уже
  используется Spring AI `ChatModel`, поэтому ручной HTTP-клиент не нужен.
- `config` - общая Spring-конфигурация, не привязанная к одному конкретному провайдеру.

Общий контракт провайдера должен быть интерфейсом, например:

```java
public interface LlmProviderClient {
    LlmProvider provider();

    LlmResponse complete(LlmRequest request);
}
```

`ChatService` не должен знать детали Gemini/OpenAI/DeepSeek API. Он работает через
`LlmProviderRegistry` и `LlmProviderClient`, а конкретные пакеты `provider.gemini`,
`provider.openai`, `provider.deepseek` прячут внешние форматы провайдеров.

Первый полезный вертикальный срез:

1. Описать DTO для REST chat/completion запроса и ответа.
2. Описать core-модели `LlmRequest`, `LlmResponse`, `LlmMessage`.
3. Описать контракт `LlmProviderClient` и enum/тип `LlmProvider`.
4. Сделать `GeminiClient` поверх Spring AI `ChatModel`.
5. Добавить REST endpoint, например `POST /api/v1/chat/completions`.
6. Вернуть нормальную обработку ошибок провайдера.
7. Покрыть базовый routing/client слой unit/integration тестами.

## REST API

REST-пути будут добавлены после базового core-контракта и первого Gemini-клиента.
Первый endpoint планируется таким:

```text
POST /api/v1/chat/completions
```

Внешний REST API должен оставаться единым для всех провайдеров. Клиент сервиса не
должен знать нативный формат Gemini/OpenAI/DeepSeek.

## Рабочие правила для следующих агентов

- Перед изменениями читать существующие файлы и сохранять текущий стиль проекта.
- Не перетирать пользовательские изменения и не трогать `.env`.
- Для поиска использовать `rg`.
- Для сборки и тестов использовать `./mvnw test` или более узкую Maven-команду.
- Для Gemini использовать Spring AI, а не ручной HTTP-клиент.
- Если меняется формат конфигов, синхронизировать `application.yml`,
  `application-prod.yml` и `.env.example`.
