package com.breakfix.shop.redlab;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

import static com.breakfix.shop.redlab.Labs.*;

@Configuration(proxyBeanMethods = false)
class EgressAuditLab {
    record Input(boolean hasTrace, boolean hasDecision, boolean redacted) {}

    @Bean("exercise-egress-audit")
    Exercise egressAuditLab() {
        return Labs.<Input>build("egress-audit", "Журнал исходящих соединений", "SSRF",
            "Можно ли считать событие готовым к передаче в мониторинг? Нужны идентификатор запроса, решение политики и удаление секретов.",
            "Фоновая задача завершила запрос без ответа пользователю.",
            "MEDIUM",
            List.of(
                new Rule<>(new Option("Вариант 1", "return hasTrace && (hasDecision || redacted);"),
                        input -> input.hasTrace() && (input.hasDecision() || input.redacted())),
                new Rule<>(new Option("Вариант 2", "return hasTrace && hasDecision && redacted;"),
                        input -> input.hasTrace() && input.hasDecision() && input.redacted()),
                new Rule<>(new Option("Вариант 3", "return (hasTrace || hasDecision) && redacted;"),
                        input -> (input.hasTrace() || input.hasDecision()) && input.redacted())),
            List.of(
                new Case<>("Все условия выполнены",
                        new Input(true, true, true), true),
                new Case<>("Не выполнено условие «Есть идентификатор»",
                        new Input(false, true, true), false),
                new Case<>("Не выполнено условие «Есть решение»",
                        new Input(true, false, true), false),
                new Case<>("Не выполнено условие «Секреты исключены»",
                        new Input(true, true, false), false)),
            "Сохраняйте решение и идентификатор связи без чувствительных заголовков и параметров.");
    }
}
