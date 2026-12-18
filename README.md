# RedLab · Java Security

Локальный тренажёр по проверке правил безопасности на Java 21 и Spring Boot. Выберите вариант кода и сопоставьте результаты четырёх тестов с требованиями. Сервер выполняет заранее определённые функции на синтетических данных. Произвольный код не принимается.

## Запуск

Задайте JAVA_HOME для JDK 21. В корне проекта выполните `./mvnw clean test spring-boot:run` или `.\mvnw.cmd clean test spring-boot:run` в PowerShell. Если Maven установлен отдельно, используйте `mvn clean test spring-boot:run`. Откройте http://127.0.0.1:8091/. Для остановки нажмите Ctrl+C.

В каждой ветке lab/* доступно только одно упражнение, в main — весь каталог. При смене веток выполняйте clean, чтобы исключить старые классы. Прогресс хранится на сервере до перезапуска или 60 минут бездействия. Журнал содержит последние 30 решений в сессии.

## Что проверяет стенд

У каждого упражнения есть три политики. При выполнении сервер сравнивает решения с ожидаемыми на одном положительном и трёх отрицательных примерах. После неудачной попытки можно скачать JSON с полями project, title, severity, note для POST /api/findings в SecureTrack. Передача ручная, используйте тестовую организацию. RedLab не запрашивает токены SecureTrack.

Темы выбраны по отметкам о прохождении в Obsidian. Упражнения самостоятельные, не воспроизводят задания или ответы сторонней платформы. Локальные тесты подтверждают поведение правил только на заданных примерах.

## Границы

Не выставляйте учебный сервер в интернет. Старые контроллеры breakfix-shop оставлены вне области сканирования Spring. Для работы RedLab исходные сценарии из exploits не нужны. Внешние системы не сканируются. Журнал событий и простые правила не заменяют мониторинг рабочего приложения.

## 23 лаборатории

В каталоге 6 упражнений по аутентификации, 4 по API, 1 по CSRF, 7 по контролю исходящих запросов, 3 по ИИ и 2 по WebSocket. Источник тем — лабораторные работы с отметкой [x] в трекерах Obsidian. Теоретические материалы в подсчёт не входят.

| Упражнение | Отдельная ветка | Проверка |
|---|---|---|
| [Подтверждение действий](docs/ai-actions.md) | [lab/ai-actions](https://github.com/Pr1nkos/breakfix-shop/tree/lab/ai-actions) | [AiActionsLabTest](src/test/java/com/breakfix/shop/redlab/AiActionsLabTest.java) |
| [Границы доступа ассистента](docs/ai-disclosure.md) | [lab/ai-disclosure](https://github.com/Pr1nkos/breakfix-shop/tree/lab/ai-disclosure) | [AiDisclosureLabTest](src/test/java/com/breakfix/shop/redlab/AiDisclosureLabTest.java) |
| [Публикация отчёта сканера](docs/ai-scanner.md) | [lab/ai-scanner](https://github.com/Pr1nkos/breakfix-shop/tree/lab/ai-scanner) | [AiScannerLabTest](src/test/java/com/breakfix/shop/redlab/AiScannerLabTest.java) |
| [Права на административный метод](docs/api-admin.md) | [lab/api-admin](https://github.com/Pr1nkos/breakfix-shop/tree/lab/api-admin) | [ApiAdminLabTest](src/test/java/com/breakfix/shop/redlab/ApiAdminLabTest.java) |
| [Разрешённые поля заказа](docs/api-fields.md) | [lab/api-fields](https://github.com/Pr1nkos/breakfix-shop/tree/lab/api-fields) | [ApiFieldsLabTest](src/test/java/com/breakfix/shop/redlab/ApiFieldsLabTest.java) |
| [Однозначность параметров](docs/api-parameters.md) | [lab/api-parameters](https://github.com/Pr1nkos/breakfix-shop/tree/lab/api-parameters) | [ApiParametersLabTest](src/test/java/com/breakfix/shop/redlab/ApiParametersLabTest.java) |
| [Жизненный цикл метода](docs/api-retired.md) | [lab/api-retired](https://github.com/Pr1nkos/breakfix-shop/tree/lab/api-retired) | [ApiRetiredLabTest](src/test/java/com/breakfix/shop/redlab/ApiRetiredLabTest.java) |
| [Смена пароля](docs/auth-change.md) | [lab/auth-change](https://github.com/Pr1nkos/breakfix-shop/tree/lab/auth-change) | [AuthChangeLabTest](src/test/java/com/breakfix/shop/redlab/AuthChangeLabTest.java) |
| [Счётчик отказов](docs/auth-counter.md) | [lab/auth-counter](https://github.com/Pr1nkos/breakfix-shop/tree/lab/auth-counter) | [AuthCounterLabTest](src/test/java/com/breakfix/shop/redlab/AuthCounterLabTest.java) |
| [Адрес восстановления](docs/auth-link.md) | [lab/auth-link](https://github.com/Pr1nkos/breakfix-shop/tree/lab/auth-link) | [AuthLinkLabTest](src/test/java/com/breakfix/shop/redlab/AuthLinkLabTest.java) |
| [Длительный вход](docs/auth-remember.md) | [lab/auth-remember](https://github.com/Pr1nkos/breakfix-shop/tree/lab/auth-remember) | [AuthRememberLabTest](src/test/java/com/breakfix/shop/redlab/AuthRememberLabTest.java) |
| [Сброс пароля](docs/auth-reset.md) | [lab/auth-reset](https://github.com/Pr1nkos/breakfix-shop/tree/lab/auth-reset) | [AuthResetLabTest](src/test/java/com/breakfix/shop/redlab/AuthResetLabTest.java) |
| [Хранение паролей](docs/auth-storage.md) | [lab/auth-storage](https://github.com/Pr1nkos/breakfix-shop/tree/lab/auth-storage) | [AuthStorageLabTest](src/test/java/com/breakfix/shop/redlab/AuthStorageLabTest.java) |
| [Изменение профиля](docs/csrf-session.md) | [lab/csrf-session](https://github.com/Pr1nkos/breakfix-shop/tree/lab/csrf-session) | [CsrfSessionLabTest](src/test/java/com/breakfix/shop/redlab/CsrfSessionLabTest.java) |
| [Журнал исходящих соединений](docs/egress-audit.md) | [lab/egress-audit](https://github.com/Pr1nkos/breakfix-shop/tree/lab/egress-audit) | [EgressAuditLabTest](src/test/java/com/breakfix/shop/redlab/EgressAuditLabTest.java) |
| [Запрет по умолчанию](docs/egress-default.md) | [lab/egress-default](https://github.com/Pr1nkos/breakfix-shop/tree/lab/egress-default) | [EgressDefaultLabTest](src/test/java/com/breakfix/shop/redlab/EgressDefaultLabTest.java) |
| [Локальные адреса](docs/egress-local.md) | [lab/egress-local](https://github.com/Pr1nkos/breakfix-shop/tree/lab/egress-local) | [EgressLocalLabTest](src/test/java/com/breakfix/shop/redlab/EgressLocalLabTest.java) |
| [Проверка назначения](docs/egress-origin.md) | [lab/egress-origin](https://github.com/Pr1nkos/breakfix-shop/tree/lab/egress-origin) | [EgressOriginLabTest](src/test/java/com/breakfix/shop/redlab/EgressOriginLabTest.java) |
| [Перенаправления](docs/egress-redirect.md) | [lab/egress-redirect](https://github.com/Pr1nkos/breakfix-shop/tree/lab/egress-redirect) | [EgressRedirectLabTest](src/test/java/com/breakfix/shop/redlab/EgressRedirectLabTest.java) |
| [Изоляция обработчика](docs/egress-runtime.md) | [lab/egress-runtime](https://github.com/Pr1nkos/breakfix-shop/tree/lab/egress-runtime) | [EgressRuntimeLabTest](src/test/java/com/breakfix/shop/redlab/EgressRuntimeLabTest.java) |
| [Границы сервисов](docs/egress-services.md) | [lab/egress-services](https://github.com/Pr1nkos/breakfix-shop/tree/lab/egress-services) | [EgressServicesLabTest](src/test/java/com/breakfix/shop/redlab/EgressServicesLabTest.java) |
| [Доверие к шлюзу](docs/ws-handshake.md) | [lab/ws-handshake](https://github.com/Pr1nkos/breakfix-shop/tree/lab/ws-handshake) | [WsHandshakeLabTest](src/test/java/com/breakfix/shop/redlab/WsHandshakeLabTest.java) |
| [Источник подключения](docs/ws-origin.md) | [lab/ws-origin](https://github.com/Pr1nkos/breakfix-shop/tree/lab/ws-origin) | [WsOriginLabTest](src/test/java/com/breakfix/shop/redlab/WsOriginLabTest.java) |

## Проверка сборки

На JDK 21 выполнено 30 тестов общей сборки. Из них 23 проверяют правила отдельных лабораторий, 4 — общую механику, 2 — состав каталога и отключение старых контроллеров, 1 — привязку к loopback. Проверки отдельных веток повторяют общие тесты. Их нельзя суммировать как уникальные тесты.

Для воспроизведения запустите `./mvnw clean verify`. Проверка интерфейса вручную — выберите неполное правило, изучите расхождение, скачайте JSON, исправьте выбор и обновите страницу. Прогресс должен сохраниться в той же сессии, в новой сессии список пройденных упражнений пуст.
