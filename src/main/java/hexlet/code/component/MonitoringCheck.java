package hexlet.code.component;

import io.sentry.Sentry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Отправляет проверочное исключение в коллектор только при явном включении monitoring-check. */
@Component
@Slf4j
@ConditionalOnProperty(name = "app.monitoring-check", havingValue = "true")
public class MonitoringCheck implements ApplicationRunner {
    @Override
    public void run(ApplicationArguments arguments) {
        var exception = new IllegalStateException("Task Manager: error tracking verification");
        log.error("Error tracking verification", exception);
        Sentry.captureException(exception);
    }
}
