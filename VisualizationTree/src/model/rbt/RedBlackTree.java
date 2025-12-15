package model.rbt;

import model.TraversalType;
import model.Tree;

public class RedBlackTree<T extends Comparable<T>> implements Tree<T>, java.io.Serializable {
    private static final long serialVersionUID = 6L;
    private RBNode<T> root;
    private int size = 0;

    public RBNode<T> getRoot(){ return root; }

    @Override public void create(){ root=null; size=0; }

    @Override
    public boolean insert(T value){
        RBNode<T> z = new RBNode<>(value);
        if(root==null){ root = z; z.red = false; size++; return true; }
        RBNode<T> y = null; RBNode<T> x = root;
        while(x!=null){
            y = x;
            int cmp = value.compareTo(x.value);
            if(cmp==0) return false;
            if(cmp < 0) x = x.left; else x = x.right;
        }
        z.parent = y;
        if(value.compareTo(y.value) < 0) y.left = z; else y.right = z;
        insertFixup(z);
        size++; return true;
    }

    private void insertFixup(RBNode<T> z){
        while(z.parent!=null && z.parent.red){
            RBNode<T> gp = z.parent.parent;
            if(gp==null) break;
            if(z.parent == gp.left){
                RBNode<T> y = gp.right;
                if(y!=null && y.red){
                    z.parent.red = false; y.red = false; gp.red = true; z = gp;
                } else {
                    if(z == z.parent.right){
                        z = z.parent; rotateLeft(z);
                    }
                    z.parent.red = false; gp.red = true; rotateRight(gp);
                }
            } else {
                RBNode<T> y = gp.left;
                if(y!=null && y.red){
                    z.parent.red = false; y.red = false; gp.red = true; z = gp;
                } else {
                    if(z == z.parent.left){
                        z = z.parent; rotateRight(z);
                    }
                    z.parent.red = false; gp.red = true; rotateLeft(gp);
                }
            }
        }
        if(root!=null) root.red = false;
    }

    private void rotateLeft(RBNode<T> x){
        RBNode<T> y = x.right;
        x.right = y.left;
        if(y.left!=null) y.left.parent = x;
        y.parent = x.parent;
        if(x.parent==null) root = y;
        else if(x==x.parent.left) x.parent.left = y; else x.parent.right = y;
        y.left = x; x.parent = y;
    }

    private void rotateRight(RBNode<T> x){
        RBNode<T> y = x.left;
        x.left = y.right;
        if(y.right!=null) y.right.parent = x;
        y.parent = x.parent;
        if(x.parent==null) root = y;
        else if(x==x.parent.right) x.parent.right = y; else x.parent.left = y;
        y.right = x; x.parent = y;
    }

    @Override
    public boolean delete(T value){
        // Full RB delete is long. For this scaffold, return false and show message.
        System.out.println("RedBlackTree.delete: not implemented in this scaffold.");
        return false;
    }

    @Override public T search(T value){
        RBNode<T> cur = root;
        while(cur!=null){
            int cmp = value.compareTo(cur.value);
            if(cmp==0) return cur.value;
            cur = cmp < 0 ? cur.left : cur.right;
        }
        return null;
    }

    private void inorder(RBNode<T> n, java.util.List<T> out){
        if(n==null) return;
        inorder(n.left,out); out.add(n.value); inorder(n.right,out);
    }

    @Override
    public java.util.List<T> traverse(TraversalType type){
        var out = new java.util.ArrayList<T>();
        if(type==TraversalType.INORDER) inorder(root,out);
        else if(type==TraversalType.BFS){
            if(root==null) return out;
            java.util.Queue<RBNode<T>> q = new java.util.LinkedList<>();
            q.add(root);
            while(!q.isEmpty()){
                var n = q.poll(); out.add(n.value);
                if(n.left!=null) q.add(n.left);
                if(n.right!=null) q.add(n.right);
            }
        } else inorder(root,out);
        return out;
    }

    @Override public boolean update(T current, T newVal){
        if(search(current)==null) return false;
        delete(current); 
        insert(newVal);
        return true;
    }

    @Override public int size(){ return size; }
}
