package model;

import java.util.List;

public interface Tree<T extends Comparable<T>> {
    void create();
    boolean insert(T value);
    boolean delete(T value);
    T search(T value);
    List<T> traverse(TraversalType type);
    boolean update(T current, T newVal);
    int size();
}
