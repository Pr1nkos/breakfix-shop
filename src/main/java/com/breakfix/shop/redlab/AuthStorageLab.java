package com.breakfix.shop.redlab;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

import static com.breakfix.shop.redlab.Labs.*;

@Configuration(proxyBeanMethods = false)
class AuthStorageLab {
    record Input(boolean approvedKdf, boolean uniqueSalt, boolean validCost) {}

    @Bean("exercise-auth-storage")
    Exercise authStorageLab() {
        return Labs.<Input>build("auth-storage", "Хранение паролей", "Authentication",
            "Соответствует ли новая запись политике хранения? Нужны одобренная функция выработки ключа, уникальная соль и проверенные параметры стоимости.",
            "Команда переводит старые учётные записи на новый формат.",
            "MEDIUM",
            List.of(
                new Rule<>(new Option("Вариант 1", "return approvedKdf && uniqueSalt && validCost;"),
                        input -> input.approvedKdf() && input.uniqueSalt() && input.validCost()),
                new Rule<>(new Option("Вариант 2", "return approvedKdf && (uniqueSalt || validCost);"),
                        input -> input.approvedKdf() && (input.uniqueSalt() || input.validCost())),
                new Rule<>(new Option("Вариант 3", "return (approvedKdf || uniqueSalt) && validCost;"),
                        input -> (input.approvedKdf() || input.uniqueSalt()) && input.validCost())),
            List.of(
                new Case<>("Все условия выполнены",
                        new Input(true, true, true), true),
                new Case<>("Не выполнено условие «Функция одобрена»",
                        new Input(false, true, true), false),
                new Case<>("Не выполнено условие «Соль уникальна»",
                        new Input(true, false, true), false),
                new Case<>("Не выполнено условие «Стоимость проверена»",
                        new Input(true, true, false), false)),
            "Используйте библиотечный PasswordEncoder и обновляйте устаревшие параметры после входа.");
    }
}
