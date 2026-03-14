package tony.ai.claudereminder.exception;

public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }

    public DuplicateResourceException(String resourceName, String fieldName, Object value) {
        super(resourceName + "이(가) 이미 존재합니다. " + fieldName + ": " + value);
    }
}
