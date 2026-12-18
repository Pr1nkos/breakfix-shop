package com.breakfix.shop.redlab;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

import static com.breakfix.shop.redlab.Labs.*;

@Configuration(proxyBeanMethods = false)
class AiActionsLab {
    record Input(boolean allowedTool, boolean canEdit, boolean confirmed) {}

    @Bean("exercise-ai-actions")
    Exercise aiActionsLab() {
        return Labs.<Input>build("ai-actions", "Подтверждение действий", "AI Security",
            "Можно ли выполнить действие от имени пользователя? Нужны разрешённый инструмент, право на объект и согласие на конкретное действие.",
            "Ассистент предлагает изменить данные в рабочем пространстве.",
            "HIGH",
            List.of(
                new Rule<>(new Option("Вариант 1", "return canEdit && confirmed;"),
                        input -> input.canEdit() && input.confirmed()),
                new Rule<>(new Option("Вариант 2", "return allowedTool && canEdit;"),
                        input -> input.allowedTool() && input.canEdit()),
                new Rule<>(new Option("Вариант 3", "return allowedTool && canEdit && confirmed;"),
                        input -> input.allowedTool() && input.canEdit() && input.confirmed())),
            List.of(
                new Case<>("Все условия выполнены",
                        new Input(true, true, true), true),
                new Case<>("Не выполнено условие «Инструмент разрешён»",
                        new Input(false, true, true), false),
                new Case<>("Не выполнено условие «Есть право изменения»",
                        new Input(true, false, true), false),
                new Case<>("Не выполнено условие «Действие подтверждено»",
                        new Input(true, true, false), false)),
            "Право вызова инструмента и подтверждение конкретной операции проверяет приложение независимо от текста модели.");
    }
}
