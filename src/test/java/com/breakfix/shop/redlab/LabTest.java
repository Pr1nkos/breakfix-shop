package com.breakfix.shop.redlab;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.*;
import java.net.http.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LabTest {
    @LocalServerPort int port;
    private final HttpClient client = HttpClient.newBuilder().cookieHandler(new CookieManager()).build();

    private HttpResponse<String> send(String path, String json) throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/api/labs" + path));
        if (json != null) request.header("Content-Type","application/json").header("X-RedLab","run")
                .POST(HttpRequest.BodyPublishers.ofString(json));
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }


    @Autowired List<Labs.Exercise> labs;

    @Test
    void allExercisesHaveOneSolution() {
        for (var lab : labs) {
            assertEquals(1, java.util.stream.IntStream.range(0, 3).filter(i -> lab.run(i).passed()).count());
        }
    }

    @Test
    void exportAndProgressBelongToSession() throws Exception {
        var lab = labs.getFirst();
        String id = lab.lesson().id();
        String path = "/" + id;
        int correct = java.util.stream.IntStream.range(0,3).filter(i -> lab.run(i).passed()).findFirst().orElseThrow();
        int wrong = (correct + 1) % 3;
        assertEquals(409, send(path + "/finding", null).statusCode());
        assertTrue(send(path + "/run", "{\"choice\":" + wrong + "}").body().contains("\"passed\":false"));
        assertTrue(send(path + "/finding", null).body().contains("RedLab Demo"));
        assertEquals(200, send(path + "/run", "{\"choice\":" + correct + "}").statusCode());
        assertTrue(send("", null).body().contains("\"completed\":[\"" + id + "\"]"));
        ((CookieManager) client.cookieHandler().orElseThrow()).getCookieStore().removeAll();
        assertTrue(send("", null).body().contains("\"completed\":[]"));
        assertEquals(409, send(path + "/finding", null).statusCode());
    }

    @Test
    void invalidInputCannotCreateProgress() throws Exception {
        for (String body : List.of("{}", "{\"choice\":-1}", "{\"choice\":3}"))
            assertEquals(400, send("/" + labs.getFirst().lesson().id() + "/run", body).statusCode());
        assertEquals(404, send("/missing/run", "{\"choice\":0}").statusCode());
        assertTrue(send("", null).body().contains("\"events\":[]"));
    }

    @Test
    void boundedLogDoesNotEraseCompletion() {
        var controller = new LabController(labs);
        String id = labs.getFirst().lesson().id();
        for (int i = 0; i < 3; i++) controller.run(id, new LabController.Attempt(i));
        for (int i = 0; i < 35; i++) controller.run(id, new LabController.Attempt(0));
        assertEquals(30, controller.state().events().size());
        assertTrue(controller.state().completed().contains(id));
    }
}
