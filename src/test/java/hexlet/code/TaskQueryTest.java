package hexlet.code;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class TaskQueryTest extends ApiTestSupport {
    @Autowired private EntityManager entityManager;
    @Autowired private EntityManagerFactory entityManagerFactory;

    @Test
    void listLoadsRelationsWithoutPerTaskQueries() throws Exception {
        var bug = labels.findByName("bug").orElseThrow();
        createTask("First", "draft", admin, bug);
        createTask("Second", "to_review", null, bug);
        createTask("Third", "published", null);
        entityManager.flush();
        entityManager.clear();

        var statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        var wasEnabled = statistics.isStatisticsEnabled();
        statistics.setStatisticsEnabled(true);
        statistics.clear();
        try {
            mvc.perform(get("/api/tasks").header("Authorization", authorization))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(3))
                    .andExpect(jsonPath("$[0].status").value("draft"))
                    .andExpect(jsonPath("$[0].taskLabelIds[0]").value(bug.getId()))
                    .andExpect(jsonPath("$[1].status").value("to_review"))
                    .andExpect(jsonPath("$[2].status").value("published"))
                    .andExpect(jsonPath("$[2].taskLabelIds").isEmpty());
            assertThat(statistics.getPrepareStatementCount()).isEqualTo(1);
        } finally {
            statistics.setStatisticsEnabled(wasEnabled);
        }
    }
}
