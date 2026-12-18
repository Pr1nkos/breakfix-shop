package com.breakfix.shop.redlab;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

import static com.breakfix.shop.redlab.Labs.*;

@Configuration(proxyBeanMethods = false)
class AuthLinkLab {
    record Input(boolean configuredBase, boolean https, boolean approvedHost) {}

    @Bean("exercise-auth-link")
    Exercise authLinkLab() {
        return Labs.<Input>build("auth-link", "Адрес восстановления", "Authentication",
            "Можно ли отправить ссылку? Источник адреса — серверная конфигурация. Требуются HTTPS и утверждённый домен.",
            "Приложение готовит письмо восстановления для клиента.",
            "MEDIUM",
            List.of(
                new Rule<>(new Option("Вариант 1", "return configuredBase && (https || approvedHost);"),
                        input -> input.configuredBase() && (input.https() || input.approvedHost())),
                new Rule<>(new Option("Вариант 2", "return configuredBase && https && approvedHost;"),
                        input -> input.configuredBase() && input.https() && input.approvedHost()),
                new Rule<>(new Option("Вариант 3", "return (configuredBase || https) && approvedHost;"),
                        input -> (input.configuredBase() || input.https()) && input.approvedHost())),
            List.of(
                new Case<>("Все условия выполнены",
                        new Input(true, true, true), true),
                new Case<>("Не выполнено условие «Адрес из конфигурации»",
                        new Input(false, true, true), false),
                new Case<>("Не выполнено условие «Используется HTTPS»",
                        new Input(true, false, true), false),
                new Case<>("Не выполнено условие «Домен утверждён»",
                        new Input(true, true, false), false)),
            "Для ссылок восстановления берите базовый URL из доверенной конфигурации.");
    }
}
