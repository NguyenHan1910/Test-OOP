package model.generic;

import model.TraversalType;
import model.Tree;
import java.util.*;

public class GenericTree<T extends Comparable<T>>
implements Tree<T>, java.io.Serializable {


    private static final long serialVersionUID = 4L;
    private GenericTreeNode<T> root;
    private int size = 0;

    @Override
    public void create(){
        root = null;
        size = 0;
    }

    public GenericTree(){
        create();
    }

    @Override
    public boolean insert(T value){
        if(root == null){
            root = new GenericTreeNode<>(value);
            size++;
            return true;
        }

        Queue<GenericTreeNode<T>> q = new LinkedList<>();
        q.add(root);

        while(!q.isEmpty()){
            GenericTreeNode<T> cur = q.poll();
            cur.children.add(new GenericTreeNode<>(value));
            size++;
            return true;
        }
        return false;
    }


    public boolean insertUnder(T parentVal, T newVal){
        if(root == null){
            root = new GenericTreeNode<>(newVal);
            size++;
            return true;
        }

        GenericTreeNode<T> p = find(root, parentVal);
        if(p == null) return false;

        p.children.add(new GenericTreeNode<>(newVal));
        size++;
        return true;
    }

    private GenericTreeNode<T> find(GenericTreeNode<T> node, T val){
        if(node == null) return null;
        if(Objects.equals(node.value, val)) return node;

        for(GenericTreeNode<T> ch : node.children){
            GenericTreeNode<T> r = find(ch, val);
            if(r != null) return r;
        }
        return null;
    }


    @Override
    public boolean delete(T value){
        if(root == null) return false;

        if(Objects.equals(root.value, value)){
            if(root.children.isEmpty()){
                root = null;
            } else {
                GenericTreeNode<T> newRoot = root.children.get(0);

                
                List<GenericTreeNode<T>> oldChildren =
                        new ArrayList<>(root.children.subList(1, root.children.size()));

                newRoot.children.addAll(oldChildren);
                root = newRoot;
            }
            size--;
            return true;
        }

        return deleteRec(root, value);
    }

    private boolean deleteRec(GenericTreeNode<T> parent, T val){
        Iterator<GenericTreeNode<T>> it = parent.children.iterator();

        while(it.hasNext()){
            GenericTreeNode<T> ch = it.next();
            if(Objects.equals(ch.value, val)){
                it.remove();
                parent.children.addAll(ch.children);
                size--;
                return true;
            }
            if(deleteRec(ch, val)) return true;
        }
        return false;
    }


    @Override
    public T search(T value){
        GenericTreeNode<T> n = find(root, value);
        return n == null ? null : n.value;
    }


    @Override
    public List<T> traverse(TraversalType type){
        List<T> out = new ArrayList<>();
        if(root == null) return out;

        if(type == TraversalType.BFS){
            Queue<GenericTreeNode<T>> q = new LinkedList<>();
            q.add(root);
            while(!q.isEmpty()){
                GenericTreeNode<T> n = q.poll();
                out.add(n.value);
                q.addAll(n.children);
            }
        } else {
            dfs(root, out);
        }
        return out;
    }

    private void dfs(GenericTreeNode<T> n, List<T> out){
        out.add(n.value);
        for(GenericTreeNode<T> ch : n.children){
            dfs(ch, out);
        }
    }

    @Override
    public boolean update(T current, T newVal){
        GenericTreeNode<T> n = find(root, current);
        if(n == null) return false;
        n.value = newVal;
        return true;
    }

    @Override
    public int size(){
        return size;
    }
}
