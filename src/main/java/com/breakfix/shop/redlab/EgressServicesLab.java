package com.breakfix.shop.redlab;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

import static com.breakfix.shop.redlab.Labs.*;

@Configuration(proxyBeanMethods = false)
class EgressServicesLab {
    record Input(boolean registered, boolean authorized, boolean allowedOperation) {}

    @Bean("exercise-egress-services")
    Exercise egressServicesLab() {
        return Labs.<Input>build("egress-services", "Границы сервисов", "SSRF",
            "Разрешить ли связь сервисов? Нужны зарегистрированная цель, право вызывающего сервиса и разрешённая операция.",
            "Склад запрашивает состояние заказа.",
            "MEDIUM",
            List.of(
                new Rule<>(new Option("Вариант 1", "return registered && (authorized || allowedOperation);"),
                        input -> input.registered() && (input.authorized() || input.allowedOperation())),
                new Rule<>(new Option("Вариант 2", "return registered && authorized && allowedOperation;"),
                        input -> input.registered() && input.authorized() && input.allowedOperation()),
                new Rule<>(new Option("Вариант 3", "return (registered || authorized) && allowedOperation;"),
                        input -> (input.registered() || input.authorized()) && input.allowedOperation())),
            List.of(
                new Case<>("Все условия выполнены",
                        new Input(true, true, true), true),
                new Case<>("Не выполнено условие «Цель зарегистрирована»",
                        new Input(false, true, true), false),
                new Case<>("Не выполнено условие «Сервис авторизован»",
                        new Input(true, false, true), false),
                new Case<>("Не выполнено условие «Операция разрешена»",
                        new Input(true, true, false), false)),
            "Используйте реестр сервисов и отдельные права для вызывающей стороны.");
    }
}
