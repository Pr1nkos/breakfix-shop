package com.breakfix.shop.redlab;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

import static com.breakfix.shop.redlab.Labs.*;

@Configuration(proxyBeanMethods = false)
class ApiParametersLab {
    record Input(boolean knownKey, boolean singleValue, boolean encoded) {}

    @Bean("exercise-api-parameters")
    Exercise apiParametersLab() {
        return Labs.<Input>build("api-parameters", "Однозначность параметров", "API",
            "Принять ли параметры запроса? Имя должно быть известным, значение единственным и корректно закодированным для следующего сервиса.",
            "Два сервиса должны одинаково интерпретировать один и тот же параметр.",
            "HIGH",
            List.of(
                new Rule<>(new Option("Вариант 1", "return knownKey && singleValue && encoded;"),
                        input -> input.knownKey() && input.singleValue() && input.encoded()),
                new Rule<>(new Option("Вариант 2", "return knownKey && singleValue;"),
                        input -> input.knownKey() && input.singleValue()),
                new Rule<>(new Option("Вариант 3", "return singleValue && encoded;"),
                        input -> input.singleValue() && input.encoded())),
            List.of(
                new Case<>("Все условия выполнены",
                        new Input(true, true, true), true),
                new Case<>("Не выполнено условие «Известное имя»",
                        new Input(false, true, true), false),
                new Case<>("Не выполнено условие «Одно значение»",
                        new Input(true, false, true), false),
                new Case<>("Не выполнено условие «Кодирование выполнено»",
                        new Input(true, true, false), false)),
            "Отклоняйте неоднозначные значения до передачи данных дальше. Собирайте URI типизированным построителем.");
    }
}
