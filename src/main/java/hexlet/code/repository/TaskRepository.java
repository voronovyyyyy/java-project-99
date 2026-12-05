package hexlet.code.repository;

import hexlet.code.model.Task;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TaskRepository extends JpaRepository<Task, Long>, JpaSpecificationExecutor<Task> {
    /**
     * Загружает статусы и метки вместе с задачами, исключая отдельные запросы для каждой задачи.
     *
     * @param specification условия фильтрации задач
     * @param sort порядок сортировки
     * @return задачи с загруженными статусами и метками
     */
    @Override
    @EntityGraph(attributePaths = {"taskStatus", "labels"})
    List<Task> findAll(Specification<Task> specification, Sort sort);

    boolean existsByAssigneeId(Long id);

    boolean existsByTaskStatusId(Long id);

    boolean existsByLabelsId(Long id);
}
