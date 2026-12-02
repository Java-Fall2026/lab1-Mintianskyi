package ua.itsupport.repository;

@FunctionalInterface
public interface IdentityExtractor<T> {
    String identityOf(T item);
}