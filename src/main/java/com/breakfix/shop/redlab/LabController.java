package com.breakfix.shop.redlab;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.annotation.SessionScope;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.*;

import static org.springframework.http.HttpStatus.*;

@RestController
@SessionScope
@RequestMapping("/api")
public class LabController {
    record Attempt(@NotNull @Min(0) @Max(2) Integer choice) {}
    record Event(Instant time, String id, int choice, boolean passed) {}
    record State(List<Labs.Lesson> lessons, Set<String> completed, List<Event> events) {}
    record Finding(String project, String title, String severity, String note) {}
    private final List<Labs.Exercise> labs;

    public LabController(List<Labs.Exercise> labs) {
        this.labs = labs.stream().sorted(Comparator.comparing(e -> e.lesson().id())).toList();
    }

    private final Set<String> completed = new HashSet<>();
    private final Deque<Event> events = new ArrayDeque<>();

    @ModelAttribute
    void noCache(HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
    }

    @GetMapping("/labs")
    synchronized State state() {
        return new State(labs.stream().map(Labs.Exercise::lesson).toList(),
                Set.copyOf(completed), List.copyOf(events));
    }

    @PostMapping(value = "/labs/{id}/run", consumes = "application/json", headers = "X-RedLab=run")
    synchronized Labs.Result run(@PathVariable String id, @Valid @RequestBody Attempt attempt) {
        var result = exercise(id).run(attempt.choice());
        if (result.passed()) completed.add(id);
        if (events.size() == 30) events.removeLast();
        events.addFirst(new Event(Instant.now(), id, attempt.choice(), result.passed()));
        return result;
    }

    @GetMapping("/labs/{id}/finding")
    synchronized Finding finding(@PathVariable String id) {
        var lesson = exercise(id).lesson();
        if (events.stream().noneMatch(e -> e.id().equals(id) && !e.passed())) {
            throw new ResponseStatusException(CONFLICT);
        }
        return new Finding("RedLab Demo", "[Учебное] " + lesson.title(), lesson.severity(),
                "Синтетический сценарий. " + lesson.evidence() + " Критерий приёмки: " + lesson.task());
    }

    private Labs.Exercise exercise(String id) {
        return labs.stream().filter(l -> l.lesson().id().equals(id)).findFirst()
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }
}
