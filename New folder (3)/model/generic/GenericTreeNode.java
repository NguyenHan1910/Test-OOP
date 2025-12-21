package model.generic;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class GenericTreeNode<T extends Comparable<T>> implements Serializable {
    private static final long serialVersionUID = 3L;
    public T value;
    public List<GenericTreeNode<T>> children = new ArrayList<>();
    public GenericTreeNode(T v){ this.value = v; }
}
