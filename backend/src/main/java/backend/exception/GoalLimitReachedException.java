package backend.exception;

public class GoalLimitReachedException extends RuntimeException {

    public GoalLimitReachedException(long max) {
        super("Goal limit reached (" + max + "). Delete a goal before adding another.");
    }
}