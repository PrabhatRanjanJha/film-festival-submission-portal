package com.devconnect.DevConnect;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=10000",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.upload-dir=target/test-uploads",
        "app.seed.enabled=true"
})
@AutoConfigureMockMvc
class WorkflowIntegrationTests {

    @Autowired
    MockMvc mvc;

    String organizer, filmmaker, reviewer1, reviewer2;

    @BeforeEach
    void loginAll() throws Exception {
        organizer = login("organizer@fest.test");
        filmmaker = login("filmmaker@fest.test");
        reviewer1 = login("reviewer1@fest.test");
        reviewer2 = login("reviewer2@fest.test");
    }

    @Test
    void fullFlowAndAccessRules() throws Exception {
        long id = submittedEntry();
        send(put("/api/entries/" + id), filmmaker, """
                {"title":"Changed","category":"Documentary","screeningUrl":"https://example.com/x"}""", 409);

        assign(id, 201);
        assign(id, 409);

        send(get("/api/entries/" + id), reviewer2, null, 403);
        send(put("/api/reviewer/entries/" + id + "/score"), reviewer2, "{\"score\":5}", 403);
        send(put("/api/reviewer/entries/" + id + "/score"), reviewer1, "{\"score\":11}", 400);
        send(put("/api/reviewer/entries/" + id + "/score"), reviewer1, "{\"score\":8,\"notes\":\"Strong\"}", 200);
        send(put("/api/reviewer/entries/" + id + "/score"), reviewer1, "{\"score\":9}", 409);

        send(post("/api/entries/" + id + "/shortlist"), organizer, null, 200);
        send(put("/api/entries/" + id + "/decision"), organizer, "{\"decision\":\"SELECTED\"}", 200);

        String hidden = send(get("/api/entries/" + id), filmmaker, null, 200);
        assertNull(JsonPath.<String>read(hidden, "$.decision"));
        assertEquals(0, notificationsFor(id));

        send(post("/api/entries/" + id + "/publish"), organizer, null, 200);
        send(post("/api/entries/" + id + "/publish"), organizer, null, 200);

        String shown = send(get("/api/entries/" + id), filmmaker, null, 200);
        assertEquals("SELECTED", JsonPath.<String>read(shown, "$.decision"));
        assertEquals(1, notificationsFor(id));
        send(put("/api/reviewer/entries/" + id + "/score"), reviewer1, "{\"score\":2}", 409);
        send(put("/api/entries/" + id + "/decision"), organizer, "{\"decision\":\"DECLINED\"}", 409);
    }

    @Test
    void concurrentPublishCreatesOneNotification() throws Exception {
        long id = submittedEntry();
        send(put("/api/entries/" + id + "/decision"), organizer, "{\"decision\":\"DECLINED\"}", 200);
        Runnable publish = () -> {
            try {
                send(post("/api/entries/" + id + "/publish"), organizer, null, 200);
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        };
        CompletableFuture.allOf(CompletableFuture.runAsync(publish), CompletableFuture.runAsync(publish)).join();
        assertEquals(1, notificationsFor(id));
    }

    @Test
    void anonymousAndWrongRoleAreRejected() throws Exception {
        mvc.perform(get("/api/entries/mine")).andExpect(status().isUnauthorized());
        send(post("/api/entries/1/publish"), filmmaker, null, 403);
    }

    private long submittedEntry() throws Exception {
        long festivalId = number(send(get("/api/festivals"), filmmaker, null, 200), "$[0].id");
        String body = send(post("/api/entries"), filmmaker, """
                {"festivalId":%d,"title":"River Stories","category":"Documentary",
                 "screeningUrl":"https://example.com/river"}""".formatted(festivalId), 201);
        long id = number(body, "$.id");
        send(post("/api/entries/" + id + "/submit"), filmmaker, null, 409); // no poster yet
        byte[] png = {(byte) 0x89, 'P', 'N', 'G', 13, 10, 26, 10, 0, 0, 0, 0};
        mvc.perform(multipart("/api/entries/" + id + "/poster")
                        .file(new MockMultipartFile("file", "p.png", "image/png", png))
                        .header("Authorization", filmmaker))
                .andExpect(status().isOk());
        send(post("/api/entries/" + id + "/submit"), filmmaker, null, 200);
        return id;
    }

    private void assign(long entryId, int expected) throws Exception {
        String list = send(get("/api/users/reviewers"), organizer, null, 200);
        List<Number> ids = JsonPath.read(list, "$[?(@.email=='reviewer1@fest.test')].id");
        send(post("/api/entries/" + entryId + "/assignments"), organizer,
                "{\"reviewerId\":" + ids.get(0) + "}", expected);
    }

    private int notificationsFor(long entryId) throws Exception {
        String body = send(get("/api/notifications"), filmmaker, null, 200);
        List<Object> matches = JsonPath.read(body, "$[?(@.entryId==" + entryId + ")]");
        return matches.size();
    }

    private String login(String email) throws Exception {
        String body = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"Password123\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.<String>read(body, "$.token");
    }

    private String send(MockHttpServletRequestBuilder request, String token, String json, int expected)
            throws Exception {
        request.header("Authorization", token);
        if (json != null) request.contentType(MediaType.APPLICATION_JSON).content(json);
        return mvc.perform(request).andExpect(status().is(expected))
                .andReturn().getResponse().getContentAsString();
    }

    private static long number(String json, String path) {
        return JsonPath.<Number>read(json, path).longValue();
    }
}