package com.breakfix.shop.redlab;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

import static com.breakfix.shop.redlab.Labs.*;

@Configuration(proxyBeanMethods = false)
class EgressOriginLab {
    record Input(boolean validUri, boolean exactHost, boolean allAddressesAllowed) {}

    @Bean("exercise-egress-origin")
    Exercise egressOriginLab() {
        return Labs.<Input>build("egress-origin", "Проверка назначения", "SSRF",
            "Принять ли URI партнёра? Требуются однозначный разбор, точное совпадение имени и проверка всех разрешённых DNS-адресов.",
            "В системе действует единый справочник партнёров.",
            "MEDIUM",
            List.of(
                new Rule<>(new Option("Вариант 1", "return validUri && exactHost && allAddressesAllowed;"),
                        input -> input.validUri() && input.exactHost() && input.allAddressesAllowed()),
                new Rule<>(new Option("Вариант 2", "return validUri && (exactHost || allAddressesAllowed);"),
                        input -> input.validUri() && (input.exactHost() || input.allAddressesAllowed())),
                new Rule<>(new Option("Вариант 3", "return (validUri || exactHost) && allAddressesAllowed;"),
                        input -> (input.validUri() || input.exactHost()) && input.allAddressesAllowed())),
            List.of(
                new Case<>("Все условия выполнены",
                        new Input(true, true, true), true),
                new Case<>("Не выполнено условие «URI разобран»",
                        new Input(false, true, true), false),
                new Case<>("Не выполнено условие «Имя совпало»",
                        new Input(true, false, true), false),
                new Case<>("Не выполнено условие «Все адреса разрешены»",
                        new Input(true, true, false), false)),
            "Применяйте одну семантику разбора при проверке и подключении. Контролируйте конечный адрес соединения.");
    }
}
