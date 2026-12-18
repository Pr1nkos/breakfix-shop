package com.breakfix.shop.redlab;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

import static com.breakfix.shop.redlab.Labs.*;

@Configuration(proxyBeanMethods = false)
class AiScannerLab {
    record Input(boolean trustedSource, boolean redacted, boolean approved) {}

    @Bean("exercise-ai-scanner")
    Exercise aiScannerLab() {
        return Labs.<Input>build("ai-scanner", "Публикация отчёта сканера", "AI Security",
            "Выпустить ли отчёт? Проверьте источник, удаление чувствительных данных и утверждение публикации человеком.",
            "Результат автоматического анализа подготовлен к публикации.",
            "HIGH",
            List.of(
                new Rule<>(new Option("Вариант 1", "return trustedSource && approved;"),
                        input -> input.trustedSource() && input.approved()),
                new Rule<>(new Option("Вариант 2", "return trustedSource && redacted && approved;"),
                        input -> input.trustedSource() && input.redacted() && input.approved()),
                new Rule<>(new Option("Вариант 3", "return trustedSource && redacted;"),
                        input -> input.trustedSource() && input.redacted())),
            List.of(
                new Case<>("Все условия выполнены",
                        new Input(true, true, true), true),
                new Case<>("Не выполнено условие «Источник проверен»",
                        new Input(false, true, true), false),
                new Case<>("Не выполнено условие «Секреты исключены»",
                        new Input(true, false, true), false),
                new Case<>("Не выполнено условие «Публикация одобрена»",
                        new Input(true, true, false), false)),
            "Проверяйте выходные данные отдельным механизмом. Заключение модели не заменяет контроль публикации.");
    }
}
