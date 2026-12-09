package hexlet.code;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import hexlet.code.model.Label;
import hexlet.code.model.Task;
import hexlet.code.model.TaskStatus;
import hexlet.code.model.User;
import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Objects;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Загружает общие фикстуры и создаёт независимые экземпляры данных для каждого теста. */
final class TestFixtures {
    private static final JsonNode REQUESTS = loadRequests();

    private TestFixtures() {}

    static ObjectNode request(String name) {
        return ((ObjectNode) REQUESTS.required(name)).deepCopy();
    }

    static User user(String email, PasswordEncoder encoder) {
        var input = request("user-create");
        var user = new User();
        user.setEmail(email);
        user.setFirstName(input.required("firstName").asText());
        user.setLastName(input.required("lastName").asText());
        user.setPassword(encoder.encode(input.required("password").asText()));
        return user;
    }

    static Task task(String title, TaskStatus status, User assignee, Label... labels) {
        var input = request("task-persisted");
        var task = new Task();
        task.setName(title);
        task.setDescription(input.required("content").asText());
        task.setIndex(input.required("index").asInt());
        task.setTaskStatus(status);
        task.setAssignee(assignee);
        task.setLabels(new LinkedHashSet<>(Arrays.asList(labels)));
        return task;
    }

    static Label label() {
        var label = new Label();
        label.setName(request("dictionary-create").required("name").asText());
        return label;
    }

    static TaskStatus status() {
        var input = request("dictionary-create");
        var status = new TaskStatus();
        status.setName(input.required("name").asText());
        status.setSlug(input.required("slug").asText());
        return status;
    }

    private static JsonNode loadRequests() {
        try (var stream = TestFixtures.class.getResourceAsStream("/fixtures/requests.json")) {
            return new ObjectMapper().readTree(Objects.requireNonNull(stream));
        } catch (IOException exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }
}
