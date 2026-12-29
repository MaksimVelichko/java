package com.example.timetracking.model;

/**
 * Базовая сущность: у всех записей есть числовой ID.
 * Нужна для универсального in-memory репозитория.
 */
public abstract class Entity {

    private int id;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
}
