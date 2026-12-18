package com.breakfix.shop.redlab;

import java.util.List;
import java.util.function.Predicate;

final class Labs {
    record Option(String label, String code) {}
    record Lesson(String id, String title, String category, String task, String evidence,
                  String severity, List<Option> options) {}
    record Check(String name, boolean passed, String observed, String expected) {}
    record Result(boolean passed, List<Check> checks, String feedback) {}
    record Case<T>(String name, T input, boolean expected) {}
    record Rule<T>(Option option, Predicate<T> evaluate) {}

    interface Exercise {
        Lesson lesson();
        Result run(int choice);
    }

    static <T> Exercise build(String id, String title, String category, String task,
                                      String evidence, String severity, List<Rule<T>> rules,
                                      List<Case<T>> cases, String explanation) {
        Lesson lesson = new Lesson(id, title, category, task, evidence, severity,
                rules.stream().map(Rule::option).toList());
        return new Exercise() {
            public Lesson lesson() { return lesson; }

            public Result run(int choice) {
                var policy = rules.get(choice).evaluate();
                var checks = cases.stream().map(c -> {
                    boolean actual = policy.test(c.input());
                    return new Check(c.name(), actual == c.expected(),
                            decision(actual), decision(c.expected()));
                }).toList();
                boolean passed = checks.stream().allMatch(Check::passed);
                return new Result(passed, checks, passed ? explanation :
                        "Сравните фактическое решение с ожидаемым. Выберите другую политику и повторите проверку.");
            }
        };
    }

    private static String decision(boolean yes) { return yes ? "Да" : "Нет"; }
}
