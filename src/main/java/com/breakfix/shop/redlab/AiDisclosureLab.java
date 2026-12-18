package com.breakfix.shop.redlab;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

import static com.breakfix.shop.redlab.Labs.*;

@Configuration(proxyBeanMethods = false)
class AiDisclosureLab {
    record Input(boolean canRead, boolean sameTenant, boolean publicField) {}

    @Bean("exercise-ai-disclosure")
    Exercise aiDisclosureLab() {
        return Labs.<Input>build("ai-disclosure", "Границы доступа ассистента", "AI Security",
            "Можно ли вернуть фрагмент документа? Требуются права читателя, его организация и разрешение на использование этого поля.",
            "Ассистент готовит ответ по внутреннему документу.",
            "HIGH",
            List.of(
                new Rule<>(new Option("Вариант 1", "return canRead && sameTenant && publicField;"),
                        input -> input.canRead() && input.sameTenant() && input.publicField()),
                new Rule<>(new Option("Вариант 2", "return canRead && publicField;"),
                        input -> input.canRead() && input.publicField()),
                new Rule<>(new Option("Вариант 3", "return sameTenant && publicField;"),
                        input -> input.sameTenant() && input.publicField())),
            List.of(
                new Case<>("Все условия выполнены",
                        new Input(true, true, true), true),
                new Case<>("Не выполнено условие «Есть право чтения»",
                        new Input(false, true, true), false),
                new Case<>("Не выполнено условие «Организация совпадает»",
                        new Input(true, false, true), false),
                new Case<>("Не выполнено условие «Поле разрешено для ответа»",
                        new Input(true, true, false), false)),
            "Фильтрация документов и полей выполняется до передачи контекста модели от имени текущего пользователя.");
    }
}
