package Main.filter;

public interface AbstractFilter<T> {
    boolean test(T item);
}
