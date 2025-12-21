package model.rbt;

import java.io.Serializable;

public class RBNode<T extends Comparable<T>> implements Serializable {
    private static final long serialVersionUID = 5L;
    public T value;
    public RBNode<T> left, right, parent;
    public boolean red = true;
    public RBNode(T v){ this.value = v; }
}
