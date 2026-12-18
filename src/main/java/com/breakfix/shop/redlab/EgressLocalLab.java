package com.breakfix.shop.redlab;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

import static com.breakfix.shop.redlab.Labs.*;

@Configuration(proxyBeanMethods = false)
class EgressLocalLab {
    record Input(boolean approved, boolean nonLocal, boolean policyAllows) {}

    @Bean("exercise-egress-local")
    Exercise egressLocalLab() {
        return Labs.<Input>build("egress-local", "Локальные адреса", "SSRF",
            "Разрешить ли исходящий запрос? Назначение должно быть утверждено, находиться вне локального узла и пройти проверку сетевой политики.",
            "Сервис запрашивает изображение из каталога.",
            "MEDIUM",
            List.of(
                new Rule<>(new Option("Вариант 1", "return (approved || nonLocal) && policyAllows;"),
                        input -> (input.approved() || input.nonLocal()) && input.policyAllows()),
                new Rule<>(new Option("Вариант 2", "return approved && (nonLocal || policyAllows);"),
                        input -> input.approved() && (input.nonLocal() || input.policyAllows())),
                new Rule<>(new Option("Вариант 3", "return approved && nonLocal && policyAllows;"),
                        input -> input.approved() && input.nonLocal() && input.policyAllows())),
            List.of(
                new Case<>("Все условия выполнены",
                        new Input(true, true, true), true),
                new Case<>("Не выполнено условие «Назначение утверждено»",
                        new Input(false, true, true), false),
                new Case<>("Не выполнено условие «Внешний узел»",
                        new Input(true, false, true), false),
                new Case<>("Не выполнено условие «Сеть разрешена»",
                        new Input(true, true, false), false)),
            "Ограничьте исходящие подключения сетевой политикой и проверяйте фактическое назначение.");
    }
}
