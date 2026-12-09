package hexlet.code.model;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.proxy.HibernateProxy;

@Getter
@Setter
@MappedSuperclass
public abstract class BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Сравнивает сохранённые сущности по типу и идентификатору, учитывая Hibernate-прокси. Разные
     * сущности без идентификатора не равны друг другу.
     *
     * @param other сравниваемый объект
     * @return принадлежат ли объекты одной записи в базе данных
     */
    @Override
    public final boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof BaseEntity entity) || entityClass(this) != entityClass(entity)) {
            return false;
        }
        return getId() != null && getId().equals(entity.getId());
    }

    /**
     * Возвращает стабильный хеш типа: назначение идентификатора не меняет положение в HashSet.
     *
     * @return хеш реального класса сущности
     */
    @Override
    public final int hashCode() {
        return entityClass(this).hashCode();
    }

    private static Class<?> entityClass(BaseEntity entity) {
        return entity instanceof HibernateProxy proxy
                ? proxy.getHibernateLazyInitializer().getPersistentClass()
                : entity.getClass();
    }
}
