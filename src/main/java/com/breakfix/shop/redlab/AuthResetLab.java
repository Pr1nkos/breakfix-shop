package com.breakfix.shop.redlab;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

import static com.breakfix.shop.redlab.Labs.*;

@Configuration(proxyBeanMethods = false)
class AuthResetLab {
    record Input(boolean accountMatches, boolean fresh, boolean unused) {}

    @Bean("exercise-auth-reset")
    Exercise authResetLab() {
        return Labs.<Input>build("auth-reset", "Сброс пароля", "Authentication",
            "Принять ли заявку на сброс? Одноразовое подтверждение должно относиться к этой учётной записи, быть свежим и ещё не использованным.",
            "Два подтверждения пришли почти одновременно.",
            "MEDIUM",
            List.of(
                new Rule<>(new Option("Вариант 1", "return accountMatches && (fresh || unused);"),
                        input -> input.accountMatches() && (input.fresh() || input.unused())),
                new Rule<>(new Option("Вариант 2", "return accountMatches && fresh && unused;"),
                        input -> input.accountMatches() && input.fresh() && input.unused()),
                new Rule<>(new Option("Вариант 3", "return (accountMatches || fresh) && unused;"),
                        input -> (input.accountMatches() || input.fresh()) && input.unused())),
            List.of(
                new Case<>("Все условия выполнены",
                        new Input(true, true, true), true),
                new Case<>("Не выполнено условие «Запись совпала»",
                        new Input(false, true, true), false),
                new Case<>("Не выполнено условие «Срок не истёк»",
                        new Input(true, false, true), false),
                new Case<>("Не выполнено условие «Подтверждение не использовано»",
                        new Input(true, true, false), false)),
            "Проверяйте и погашайте подтверждение атомарно в одной транзакции.");
    }
}
