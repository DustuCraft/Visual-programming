package kz.atu.app.repository;

/** Ошибка чтения/записи хранилища. */
public class RepositoryException extends RuntimeException {
    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
