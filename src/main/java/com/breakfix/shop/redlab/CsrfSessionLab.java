package com.breakfix.shop.redlab;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

import static com.breakfix.shop.redlab.Labs.*;

@Configuration(proxyBeanMethods = false)
class CsrfSessionLab {
    record Input(boolean activeSession, boolean isPost, boolean csrfMatches) {}

    @Bean("exercise-csrf-session")
    Exercise csrfSessionLab() {
        return Labs.<Input>build("csrf-session", "Изменение профиля", "CSRF",
            "Разрешить ли изменение адреса в приложении с cookie? Требуются активная сессия, POST и действующий CSRF-токен этой сессии.",
            "Запрос на изменение профиля поступил с сессионной cookie.",
            "MEDIUM",
            List.of(
                new Rule<>(new Option("Вариант 1", "return isPost && csrfMatches;"),
                        input -> input.isPost() && input.csrfMatches()),
                new Rule<>(new Option("Вариант 2", "return activeSession && csrfMatches;"),
                        input -> input.activeSession() && input.csrfMatches()),
                new Rule<>(new Option("Вариант 3", "return activeSession && isPost && csrfMatches;"),
                        input -> input.activeSession() && input.isPost() && input.csrfMatches())),
            List.of(
                new Case<>("Все условия выполнены",
                        new Input(true, true, true), true),
                new Case<>("Не выполнено условие «Сессия активна»",
                        new Input(false, true, true), false),
                new Case<>("Не выполнено условие «Используется POST»",
                        new Input(true, false, true), false),
                new Case<>("Не выполнено условие «Токен привязан к сессии»",
                        new Input(true, true, false), false)),
            "Для форм с cookie используйте встроенную защиту Spring Security. Один HTTP-метод не удостоверяет намерение пользователя.");
    }
}
