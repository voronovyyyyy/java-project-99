package hexlet.code;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ListQueryControllerTest extends ApiTestSupport {
    @ParameterizedTest
    @ValueSource(strings = {"users", "tasks", "task_statuses", "labels"})
    void reversedRangeIsRejectedEvenBeyondLastRecord(String resource) throws Exception {
        mvc.perform(
                        get("/api/" + resource)
                                .header("Authorization", authorization)
                                .param("_start", "100")
                                .param("_end", "1"))
                .andExpect(status().isBadRequest());
    }

    @ParameterizedTest
    @ValueSource(strings = {"users", "tasks", "task_statuses", "labels"})
    void rangeBeyondLastRecordReturnsEmptyList(String resource) throws Exception {
        mvc.perform(
                        get("/api/" + resource)
                                .header("Authorization", authorization)
                                .param("_start", "100")
                                .param("_end", "101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }
}
