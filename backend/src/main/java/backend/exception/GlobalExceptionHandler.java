package backend.exception;

import com.osrsplanner.tools.HiscoresException;
import com.osrsplanner.tools.PlayerNotFoundException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import backend.exception.GoalLimitReachedException;
import com.osrsplanner.tools.ItemNotFoundException;
import com.osrsplanner.tools.PriceException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(GoalNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(GoalNotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(InvalidGoalException.class)
    public ResponseEntity<Map<String, String>> handleInvalid(InvalidGoalException ex) {
        return error(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(PlayerNotFoundException.class)
    public ResponseEntity<Map<String, String>> handlePlayerNotFound(PlayerNotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(HiscoresException.class)
    public ResponseEntity<Map<String, String>> handleHiscoresDown(HiscoresException ex) {
        return error(HttpStatus.BAD_GATEWAY, "The OSRS hiscores are unavailable right now");
    }

    @ExceptionHandler(GoalLimitReachedException.class)
    public ResponseEntity<Map<String, String>> handleGoalLimit(GoalLimitReachedException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(ItemNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleItemNotFound(ItemNotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(PriceException.class)
    public ResponseEntity<Map<String, String>> handlePriceServiceDown(PriceException ex) {
        return error(HttpStatus.BAD_GATEWAY, "The Grand Exchange prices are unavailable right now");
    }

    private ResponseEntity<Map<String, String>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("error", message));
    }
}