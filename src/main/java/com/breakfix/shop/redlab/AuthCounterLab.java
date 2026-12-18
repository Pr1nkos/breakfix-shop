package com.breakfix.shop.redlab;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

import static com.breakfix.shop.redlab.Labs.*;

@Configuration(proxyBeanMethods = false)
class AuthCounterLab {
    record Input(boolean sameAccount, boolean validPassword, boolean secondStepComplete) {}

    @Bean("exercise-auth-counter")
    Exercise authCounterLab() {
        return Labs.<Input>build("auth-counter", "Счётчик отказов", "Authentication",
            "Можно ли очистить счётчик отказов учётной записи? Нужен успешный вход именно в эту запись с завершением всех этапов.",
            "Последний вход успешен, но относится к другой учётной записи.",
            "MEDIUM",
            List.of(
                new Rule<>(new Option("Вариант 1", "return sameAccount && validPassword;"),
                        input -> input.sameAccount() && input.validPassword()),
                new Rule<>(new Option("Вариант 2", "return sameAccount && validPassword && secondStepComplete;"),
                        input -> input.sameAccount() && input.validPassword() && input.secondStepComplete()),
                new Rule<>(new Option("Вариант 3", "return sameAccount && secondStepComplete;"),
                        input -> input.sameAccount() && input.secondStepComplete())),
            List.of(
                new Case<>("Все условия выполнены",
                        new Input(true, true, true), true),
                new Case<>("Не выполнено условие «Та же запись»",
                        new Input(false, true, true), false),
                new Case<>("Не выполнено условие «Пароль подтверждён»",
                        new Input(true, false, true), false),
                new Case<>("Не выполнено условие «Второй этап завершён»",
                        new Input(true, true, false), false)),
            "Счётчик привязан к учётной записи. События других пользователей не меняют её состояние.");
    }
}
