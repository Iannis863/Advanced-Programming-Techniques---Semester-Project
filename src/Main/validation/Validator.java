package Main.validation;

public interface Validator<T> {
    void validate(T entity);
}
