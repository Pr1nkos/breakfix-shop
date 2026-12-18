package com.breakfix.shop.redlab;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

import static com.breakfix.shop.redlab.Labs.*;

@Configuration(proxyBeanMethods = false)
class AuthRememberLab {
    record Input(boolean unexpired, boolean recordMatches, boolean active) {}

    @Bean("exercise-auth-remember")
    Exercise authRememberLab() {
        return Labs.<Input>build("auth-remember", "Длительный вход", "Authentication",
            "Действителен ли токен длительного входа? Проверьте срок, совпадение серверной записи и отсутствие отзыва.",
            "После выхода прежнее устройство не должно восстанавливать сессию.",
            "MEDIUM",
            List.of(
                new Rule<>(new Option("Вариант 1", "return (unexpired || recordMatches) && active;"),
                        input -> (input.unexpired() || input.recordMatches()) && input.active()),
                new Rule<>(new Option("Вариант 2", "return unexpired && (recordMatches || active);"),
                        input -> input.unexpired() && (input.recordMatches() || input.active())),
                new Rule<>(new Option("Вариант 3", "return unexpired && recordMatches && active;"),
                        input -> input.unexpired() && input.recordMatches() && input.active())),
            List.of(
                new Case<>("Все условия выполнены",
                        new Input(true, true, true), true),
                new Case<>("Не выполнено условие «Срок не истёк»",
                        new Input(false, true, true), false),
                new Case<>("Не выполнено условие «Запись совпала»",
                        new Input(true, false, true), false),
                new Case<>("Не выполнено условие «Токен не отозван»",
                        new Input(true, true, false), false)),
            "Сохраняйте на сервере проверочное значение и обновляйте токен при использовании.");
    }
}
