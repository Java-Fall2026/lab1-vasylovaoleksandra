package ua.fitness.repository;

@FunctionalInterface
public interface IdentityExtractor<T> {
    String extract(T object);
}
