package com.carrental.interfaces;

import java.util.List;
import java.util.Optional;

/** Generic data access contract; services depend on this, never on JDBC. */
public interface IRepository<T> {
    Optional<T> findById(int id);

    List<T> findAll();

    /** Inserts the entity and returns it with its generated id. */
    T add(T entity);

    void update(T entity);

    void delete(int id);
}
