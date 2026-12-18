package com.breakfix.shop.redlab;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

import static com.breakfix.shop.redlab.Labs.*;

@Configuration(proxyBeanMethods = false)
class ApiAdminLab {
    record Input(boolean authenticated, boolean admin, boolean sameTenant) {}

    @Bean("exercise-api-admin")
    Exercise apiAdminLab() {
        return Labs.<Input>build("api-admin", "Права на административный метод", "API",
            "Разрешить ли изменение пользователя? Операция требует подтверждённой сессии, административного права и совпадения организации.",
            "Операция описана в справочнике API. Документация сама по себе не даёт прав.",
            "HIGH",
            List.of(
                new Rule<>(new Option("Вариант 1", "return authenticated && admin && sameTenant;"),
                        input -> input.authenticated() && input.admin() && input.sameTenant()),
                new Rule<>(new Option("Вариант 2", "return admin && sameTenant;"),
                        input -> input.admin() && input.sameTenant()),
                new Rule<>(new Option("Вариант 3", "return authenticated && admin;"),
                        input -> input.authenticated() && input.admin())),
            List.of(
                new Case<>("Все условия выполнены",
                        new Input(true, true, true), true),
                new Case<>("Не выполнено условие «Сессия подтверждена»",
                        new Input(false, true, true), false),
                new Case<>("Не выполнено условие «Есть право администратора»",
                        new Input(true, false, true), false),
                new Case<>("Не выполнено условие «Организация совпадает»",
                        new Input(true, true, false), false)),
            "Проверяйте доступ к операции и объекту на сервере независимо от того, где описан метод.");
    }
}
