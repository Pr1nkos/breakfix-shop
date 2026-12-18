package com.breakfix.shop.redlab;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

import static com.breakfix.shop.redlab.Labs.*;

@Configuration(proxyBeanMethods = false)
class ApiFieldsLab {
    record Input(boolean owner, boolean allowedFields, boolean serverPrice) {}

    @Bean("exercise-api-fields")
    Exercise apiFieldsLab() {
        return Labs.<Input>build("api-fields", "Разрешённые поля заказа", "API",
            "Можно ли сохранить заказ? Требуются владелец, только разрешённые поля и рассчитанная сервером цена.",
            "В форме есть системные и редактируемые поля. Клиент может менять только вторые.",
            "HIGH",
            List.of(
                new Rule<>(new Option("Вариант 1", "return owner && serverPrice;"),
                        input -> input.owner() && input.serverPrice()),
                new Rule<>(new Option("Вариант 2", "return allowedFields && serverPrice;"),
                        input -> input.allowedFields() && input.serverPrice()),
                new Rule<>(new Option("Вариант 3", "return owner && allowedFields && serverPrice;"),
                        input -> input.owner() && input.allowedFields() && input.serverPrice())),
            List.of(
                new Case<>("Все условия выполнены",
                        new Input(true, true, true), true),
                new Case<>("Не выполнено условие «Владелец заказа»",
                        new Input(false, true, true), false),
                new Case<>("Не выполнено условие «Только разрешённые поля»",
                        new Input(true, false, true), false),
                new Case<>("Не выполнено условие «Цена вычислена сервером»",
                        new Input(true, true, false), false)),
            "Выделите входной DTO и явно сопоставляйте изменяемые поля. Итоговую цену определяет сервер.");
    }
}
