package com.breakfix.shop.redlab;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

import static com.breakfix.shop.redlab.Labs.*;

@Configuration(proxyBeanMethods = false)
class EgressRedirectLab {
    record Input(boolean redirectsAllowed, boolean targetChecked, boolean withinBudget) {}

    @Bean("exercise-egress-redirect")
    Exercise egressRedirectLab() {
        return Labs.<Input>build("egress-redirect", "Перенаправления", "SSRF",
            "Следовать ли перенаправлению? Оно должно быть разрешено правилами, новое назначение проверено, число переходов ограничено.",
            "Партнёр переместил ресурс на новый адрес.",
            "MEDIUM",
            List.of(
                new Rule<>(new Option("Вариант 1", "return (redirectsAllowed || targetChecked) && withinBudget;"),
                        input -> (input.redirectsAllowed() || input.targetChecked()) && input.withinBudget()),
                new Rule<>(new Option("Вариант 2", "return redirectsAllowed && (targetChecked || withinBudget);"),
                        input -> input.redirectsAllowed() && (input.targetChecked() || input.withinBudget())),
                new Rule<>(new Option("Вариант 3", "return redirectsAllowed && targetChecked && withinBudget;"),
                        input -> input.redirectsAllowed() && input.targetChecked() && input.withinBudget())),
            List.of(
                new Case<>("Все условия выполнены",
                        new Input(true, true, true), true),
                new Case<>("Не выполнено условие «Переходы разрешены»",
                        new Input(false, true, true), false),
                new Case<>("Не выполнено условие «Новая цель проверена»",
                        new Input(true, false, true), false),
                new Case<>("Не выполнено условие «Есть запас переходов»",
                        new Input(true, true, false), false)),
            "Отключите необязательные переходы. Для разрешённых переходов проверяйте каждое назначение заново.");
    }
}
