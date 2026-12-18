package com.breakfix.shop.redlab;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

import static com.breakfix.shop.redlab.Labs.*;

@Configuration(proxyBeanMethods = false)
class EgressRuntimeLab {
    record Input(boolean patched, boolean noShell, boolean limitedNetwork) {}

    @Bean("exercise-egress-runtime")
    Exercise egressRuntimeLab() {
        return Labs.<Input>build("egress-runtime", "Изоляция обработчика", "SSRF",
            "Допустить ли обработчик к развёртыванию? Требуются обновлённая среда, отсутствие запуска командной оболочки и ограниченный сетевой доступ.",
            "Проверка конфигурации фонового обработчика перед выпуском.",
            "MEDIUM",
            List.of(
                new Rule<>(new Option("Вариант 1", "return patched && noShell && limitedNetwork;"),
                        input -> input.patched() && input.noShell() && input.limitedNetwork()),
                new Rule<>(new Option("Вариант 2", "return patched && (noShell || limitedNetwork);"),
                        input -> input.patched() && (input.noShell() || input.limitedNetwork())),
                new Rule<>(new Option("Вариант 3", "return (patched || noShell) && limitedNetwork;"),
                        input -> (input.patched() || input.noShell()) && input.limitedNetwork())),
            List.of(
                new Case<>("Все условия выполнены",
                        new Input(true, true, true), true),
                new Case<>("Не выполнено условие «Среда обновлена»",
                        new Input(false, true, true), false),
                new Case<>("Не выполнено условие «Оболочка не вызывается»",
                        new Input(true, false, true), false),
                new Case<>("Не выполнено условие «Доступ ограничен»",
                        new Input(true, true, false), false)),
            "Используйте библиотечный HTTP-клиент, поддерживаемую среду исполнения и ограниченные права процесса.");
    }
}
