package fr.em.gsbrh.dao;

import java.util.List;

// Contrat générique définissant les opérations CRUD communes à tous les DAO
public interface DAO<T, ID> {
    T selectParId(ID id);
    List<T> selectTous();
    boolean insert(T obj);
    boolean update(T obj);
    boolean delete(ID id);
}