package hexlet.code;

import static org.assertj.core.api.Assertions.assertThat;

import hexlet.code.model.BaseEntity;
import hexlet.code.model.Label;
import hexlet.code.model.Task;
import hexlet.code.model.TaskStatus;
import hexlet.code.model.User;
import jakarta.persistence.EntityManagerFactory;
import java.util.HashSet;
import java.util.stream.Stream;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;

class EntityEqualityTest extends ApiTestSupport {
    @Autowired private EntityManagerFactory entityManagerFactory;

    static Stream<Class<? extends BaseEntity>> entityTypes() {
        return Stream.of(User.class, TaskStatus.class, Task.class, Label.class);
    }

    @ParameterizedTest
    @MethodSource("entityTypes")
    void transientInstancesAreDistinct(Class<? extends BaseEntity> type) {
        var entity = newEntity(type);
        assertThat(entity).isEqualTo(entity).isNotEqualTo(newEntity(type)).isNotEqualTo(null);
        assertThat(entity.equals("unrelated")).isFalse();
    }

    @ParameterizedTest
    @MethodSource("entityTypes")
    void separateLoadsOfSameRecordAreEqual(Class<? extends BaseEntity> type) {
        var entity = newEntity(type);
        persist(entity);
        var copy = load(type, entity.getId());
        copy.setUpdatedAt(copy.getUpdatedAt().plusDays(1));

        assertThat(copy).isNotSameAs(entity).isEqualTo(entity).hasSameHashCodeAs(entity);
        assertThat(entity).isEqualTo(copy);
        assertThat(newEntity(type)).isNotEqualTo(entity);
    }

    @ParameterizedTest
    @MethodSource("entityTypes")
    void hashSetRetainsEntityAfterIdGeneration(Class<? extends BaseEntity> type) {
        var entity = newEntity(type);
        var hash = entity.hashCode();
        var entities = new HashSet<BaseEntity>();
        entities.add(entity);

        persist(entity);

        assertThat(entity.getId()).isNotNull();
        assertThat(entity.hashCode()).isEqualTo(hash);
        assertThat(entities).contains(entity, load(type, entity.getId()));
    }

    @ParameterizedTest
    @MethodSource("entityTypes")
    void detachedProxyIsEqualWithoutInitialization(Class<? extends BaseEntity> type) {
        var entity = newEntity(type);
        persist(entity);
        BaseEntity proxy;
        try (var manager = entityManagerFactory.createEntityManager()) {
            proxy = manager.getReference(type, entity.getId());
        }

        assertThat(Hibernate.isInitialized(proxy)).isFalse();
        assertThat(entity).isEqualTo(proxy);
        assertThat(proxy).isEqualTo(entity).hasSameHashCodeAs(entity);
        var entities = new HashSet<BaseEntity>();
        entities.add(entity);
        assertThat(entities.contains(proxy)).isTrue();
        assertThat(Hibernate.isInitialized(proxy)).isFalse();
    }

    @Test
    void differentEntityTypesWithSameIdAreDistinct() {
        var user = newEntity(User.class);
        var label = newEntity(Label.class);
        user.setId(1L);
        label.setId(1L);
        assertThat(user).isNotEqualTo(label);
        assertThat(label).isNotEqualTo(user);
    }

    private BaseEntity newEntity(Class<? extends BaseEntity> type) {
        if (type == User.class) {
            return TestFixtures.user("john@example.com", encoder);
        }
        if (type == TaskStatus.class) {
            return TestFixtures.status();
        }
        if (type == Label.class) {
            return TestFixtures.label();
        }
        return TestFixtures.task("Fixture task", statuses.findBySlug("draft").orElseThrow(), admin);
    }

    private void persist(BaseEntity entity) {
        try (var manager = entityManagerFactory.createEntityManager()) {
            var transaction = manager.getTransaction();
            transaction.begin();
            try {
                manager.persist(entity);
                transaction.commit();
            } catch (RuntimeException exception) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw exception;
            }
        }
    }

    private BaseEntity load(Class<? extends BaseEntity> type, Long id) {
        try (var manager = entityManagerFactory.createEntityManager()) {
            return manager.find(type, id);
        }
    }
}
