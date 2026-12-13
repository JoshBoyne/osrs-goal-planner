package backend.repository;

import backend.entity.Goal;
import backend.entity.GoalType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GoalRepository extends JpaRepository<Goal, Long> {
    List<Goal> findByType(GoalType type);
    List<Goal> findByCompleted(boolean completed);
    List<Goal> findByTypeAndCompleted(GoalType type, boolean completed);
}