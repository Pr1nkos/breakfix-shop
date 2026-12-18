package com.breakfix.shop.redlab;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

import static com.breakfix.shop.redlab.Labs.*;

@Configuration(proxyBeanMethods = false)
class WsOriginLab {
    record Input(boolean originAllowed, boolean validSession, boolean validNonce) {}

    @Bean("exercise-ws-origin")
    Exercise wsOriginLab() {
        return Labs.<Input>build("ws-origin", "Источник подключения", "WebSocket",
            "Разрешить ли канал с cookie? Требуются точное совпадение разрешённого origin, действующая сессия и токен рукопожатия.",
            "Браузер запрашивает подключение к приватному каналу.",
            "HIGH",
            List.of(
                new Rule<>(new Option("Вариант 1", "return originAllowed && validSession && validNonce;"),
                        input -> input.originAllowed() && input.validSession() && input.validNonce()),
                new Rule<>(new Option("Вариант 2", "return originAllowed && validSession;"),
                        input -> input.originAllowed() && input.validSession()),
                new Rule<>(new Option("Вариант 3", "return originAllowed && validNonce;"),
                        input -> input.originAllowed() && input.validNonce())),
            List.of(
                new Case<>("Все условия выполнены",
                        new Input(true, true, true), true),
                new Case<>("Не выполнено условие «Источник разрешён»",
                        new Input(false, true, true), false),
                new Case<>("Не выполнено условие «Сессия активна»",
                        new Input(true, false, true), false),
                new Case<>("Не выполнено условие «Одноразовый токен действителен»",
                        new Input(true, true, false), false)),
            "Сопоставляйте origin с точным списком разрешённых источников и проверяйте сессию до открытия канала.");
    }
}
