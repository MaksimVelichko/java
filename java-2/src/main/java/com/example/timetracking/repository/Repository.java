package com.example.timetracking.repository;

import com.example.timetracking.model.Entity;

import java.util.List;
import java.util.Optional;

/**
 * Базовый CRUD-контракт репозитория.
 *
 * <p>Сервис зависит от интерфейса и не знает, где лежат данные.
 * Сейчас это память, позже можно сделать JDBC-реализацию.</p>
 */
public interface Repository<T extends Entity> {

    /** Создаёт сущность и присваивает ей ID. */
    T save(T entity);

    Optional<T> findById(int id);

    List<T> findAll();

    /** @return true, если запись с таким ID существует и обновлена. */
    boolean update(T entity);

    boolean deleteById(int id);
}
