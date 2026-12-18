package com.breakfix.shop.redlab;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

import static com.breakfix.shop.redlab.Labs.*;

@Configuration(proxyBeanMethods = false)
class EgressDefaultLab {
    record Input(boolean addressAllowed, boolean schemeAllowed, boolean portAllowed) {}

    @Bean("exercise-egress-default")
    Exercise egressDefaultLab() {
        return Labs.<Input>build("egress-default", "Запрет по умолчанию", "SSRF",
            "Можно ли разрешить запрос? Нужны явное разрешение адреса, подходящая схема и утверждённый порт.",
            "Администратор обновил правила доступа к партнёрам.",
            "MEDIUM",
            List.of(
                new Rule<>(new Option("Вариант 1", "return (addressAllowed || schemeAllowed) && portAllowed;"),
                        input -> (input.addressAllowed() || input.schemeAllowed()) && input.portAllowed()),
                new Rule<>(new Option("Вариант 2", "return addressAllowed && (schemeAllowed || portAllowed);"),
                        input -> input.addressAllowed() && (input.schemeAllowed() || input.portAllowed())),
                new Rule<>(new Option("Вариант 3", "return addressAllowed && schemeAllowed && portAllowed;"),
                        input -> input.addressAllowed() && input.schemeAllowed() && input.portAllowed())),
            List.of(
                new Case<>("Все условия выполнены",
                        new Input(true, true, true), true),
                new Case<>("Не выполнено условие «Адрес разрешён»",
                        new Input(false, true, true), false),
                new Case<>("Не выполнено условие «Схема разрешена»",
                        new Input(true, false, true), false),
                new Case<>("Не выполнено условие «Порт разрешён»",
                        new Input(true, true, false), false)),
            "Отсутствия явного запрета недостаточно. Доступ даётся конкретной комбинации назначения и протокола.");
    }
}
