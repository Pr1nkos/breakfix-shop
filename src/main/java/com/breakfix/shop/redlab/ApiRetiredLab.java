package com.breakfix.shop.redlab;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

import static com.breakfix.shop.redlab.Labs.*;

@Configuration(proxyBeanMethods = false)
class ApiRetiredLab {
    record Input(boolean activeRoute, boolean allowedMethod, boolean canWrite) {}

    @Bean("exercise-api-retired")
    Exercise apiRetiredLab() {
        return Labs.<Input>build("api-retired", "Жизненный цикл метода", "API",
            "Доступен ли метод изменения каталога? Проверьте активность маршрута, разрешённый HTTP-метод и право записи.",
            "Старый маршрут исключён из новой версии контракта.",
            "HIGH",
            List.of(
                new Rule<>(new Option("Вариант 1", "return activeRoute && allowedMethod;"),
                        input -> input.activeRoute() && input.allowedMethod()),
                new Rule<>(new Option("Вариант 2", "return activeRoute && allowedMethod && canWrite;"),
                        input -> input.activeRoute() && input.allowedMethod() && input.canWrite()),
                new Rule<>(new Option("Вариант 3", "return allowedMethod && canWrite;"),
                        input -> input.allowedMethod() && input.canWrite())),
            List.of(
                new Case<>("Все условия выполнены",
                        new Input(true, true, true), true),
                new Case<>("Не выполнено условие «Маршрут активен»",
                        new Input(false, true, true), false),
                new Case<>("Не выполнено условие «Метод разрешён»",
                        new Input(true, false, true), false),
                new Case<>("Не выполнено условие «Есть право записи»",
                        new Input(true, true, false), false)),
            "Закрывайте выведенные из эксплуатации маршруты на сервере. Скрытия кнопки недостаточно.");
    }
}
