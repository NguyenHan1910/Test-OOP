package model.bst;

import java.io.Serializable;

public class BSTNode<T extends Comparable<T>> implements Serializable {
    private static final long serialVersionUID = 1L;
    public T value;
    public BSTNode<T> left;
    public BSTNode<T> right;
    public BSTNode<T> parent;
    public BSTNode(T v){ this.value = v; }
}

