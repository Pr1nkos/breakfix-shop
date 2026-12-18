package com.breakfix.shop.redlab;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

import static com.breakfix.shop.redlab.Labs.*;

@Configuration(proxyBeanMethods = false)
class AuthChangeLab {
    record Input(boolean reauthenticated, boolean self, boolean withinLimit) {}

    @Bean("exercise-auth-change")
    Exercise authChangeLab() {
        return Labs.<Input>build("auth-change", "Смена пароля", "Authentication",
            "Разрешить ли смену пароля? Нужны актуальное подтверждение личности, собственная запись и доступный лимит попыток.",
            "Пользователь изменяет параметры безопасности.",
            "MEDIUM",
            List.of(
                new Rule<>(new Option("Вариант 1", "return reauthenticated && self && withinLimit;"),
                        input -> input.reauthenticated() && input.self() && input.withinLimit()),
                new Rule<>(new Option("Вариант 2", "return reauthenticated && (self || withinLimit);"),
                        input -> input.reauthenticated() && (input.self() || input.withinLimit())),
                new Rule<>(new Option("Вариант 3", "return (reauthenticated || self) && withinLimit;"),
                        input -> (input.reauthenticated() || input.self()) && input.withinLimit())),
            List.of(
                new Case<>("Все условия выполнены",
                        new Input(true, true, true), true),
                new Case<>("Не выполнено условие «Личность подтверждена повторно»",
                        new Input(false, true, true), false),
                new Case<>("Не выполнено условие «Своя запись»",
                        new Input(true, false, true), false),
                new Case<>("Не выполнено условие «Лимит не превышен»",
                        new Input(true, true, false), false)),
            "Смена пароля требует повторной проверки личности и отдельного контроля попыток.");
    }
}
