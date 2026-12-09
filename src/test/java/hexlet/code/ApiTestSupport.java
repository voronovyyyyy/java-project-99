package hexlet.code;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import hexlet.code.component.DataInitializer;
import hexlet.code.model.Label;
import hexlet.code.model.Task;
import hexlet.code.model.User;
import hexlet.code.repository.LabelRepository;
import hexlet.code.repository.TaskRepository;
import hexlet.code.repository.TaskStatusRepository;
import hexlet.code.repository.UserRepository;
import hexlet.code.service.TokenService;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
abstract class ApiTestSupport {
    @Autowired protected MockMvc mvc;
    @Autowired protected ObjectMapper json;
    @Autowired protected UserRepository users;
    @Autowired protected TaskStatusRepository statuses;
    @Autowired protected LabelRepository labels;
    @Autowired protected TaskRepository tasks;
    @Autowired protected PasswordEncoder encoder;
    @Autowired protected TokenService tokens;
    @Autowired protected DataInitializer initializer;
    protected User admin;
    protected String authorization;

    @BeforeEach
    void prepareDatabase() {
        tasks.deleteAll();
        labels.deleteAll();
        statuses.deleteAll();
        users.deleteAll();
        initializer.run(new DefaultApplicationArguments());
        admin = users.findByEmail("hexlet@example.com").orElseThrow();
        authorization = "Bearer " + tokens.generate(admin);
    }

    protected User createUser(String email) {
        return users.saveAndFlush(TestFixtures.user(email, encoder));
    }

    protected Task createTask(String title, String status, User assignee, Label... taskLabels) {
        return tasks.saveAndFlush(
                TestFixtures.task(
                        title, statuses.findBySlug(status).orElseThrow(), assignee, taskLabels));
    }

    protected ObjectNode fixture(String name) {
        return TestFixtures.request(name);
    }

    protected JsonNode body(MvcResult result) throws Exception {
        return json.readTree(result.getResponse().getContentAsString());
    }
}
