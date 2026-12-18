package com.breakfix.shop.redlab;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

import static com.breakfix.shop.redlab.Labs.*;

@Configuration(proxyBeanMethods = false)
class WsHandshakeLab {
    record Input(boolean trustedProxy, boolean headersReplaced, boolean verifiedIdentity) {}

    @Bean("exercise-ws-handshake")
    Exercise wsHandshakeLab() {
        return Labs.<Input>build("ws-handshake", "Доверие к шлюзу", "WebSocket",
            "Доверять ли данным о клиенте? Их должен передать проверенный шлюз после очистки внешних заголовков и проверки идентичности.",
            "Сервис получает метаданные подключения от обратного прокси.",
            "HIGH",
            List.of(
                new Rule<>(new Option("Вариант 1", "return headersReplaced && verifiedIdentity;"),
                        input -> input.headersReplaced() && input.verifiedIdentity()),
                new Rule<>(new Option("Вариант 2", "return trustedProxy && headersReplaced && verifiedIdentity;"),
                        input -> input.trustedProxy() && input.headersReplaced() && input.verifiedIdentity()),
                new Rule<>(new Option("Вариант 3", "return trustedProxy && headersReplaced;"),
                        input -> input.trustedProxy() && input.headersReplaced())),
            List.of(
                new Case<>("Все условия выполнены",
                        new Input(true, true, true), true),
                new Case<>("Не выполнено условие «Прокси доверенный»",
                        new Input(false, true, true), false),
                new Case<>("Не выполнено условие «Заголовки заменены»",
                        new Input(true, false, true), false),
                new Case<>("Не выполнено условие «Личность подтверждена»",
                        new Input(true, true, false), false)),
            "Данные о клиенте принимаются только от проверенного шлюза. Проверку прав на сообщения выполняйте отдельно.");
    }
}
