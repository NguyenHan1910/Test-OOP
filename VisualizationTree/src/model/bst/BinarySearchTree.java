package model.bst;

import model.TraversalType;
import model.Tree;
import java.util.*;

public class BinarySearchTree<T extends Comparable<T>> implements Tree<T>, java.io.Serializable {

    private static final long serialVersionUID = 2L;

    private BSTNode<T> root;
    private int size = 0;

    public BSTNode<T> getRoot() { return root; }

    @Override
    public void create() {
        root = null;
        size = 0;
    }


    @Override
    public boolean insert(T value) {
        BSTNode<T> node = new BSTNode<>(value);

        if (root == null) {
            root = node;
            size++;
            return true;
        }

        BSTNode<T> cur = root;
        while (true) {
            int cmp = value.compareTo(cur.value);
            if (cmp == 0) return false; // duplicate not allowed

            if (cmp < 0) {
                if (cur.left == null) {
                    cur.left = node;
                    node.parent = cur;
                    size++;
                    return true;
                }
                cur = cur.left;
            } else {
                if (cur.right == null) {
                    cur.right = node;
                    node.parent = cur;
                    size++;
                    return true;
                }
                cur = cur.right;
            }
        }
    }


    @Override
    public boolean delete(T value) {
        BSTNode<T> n = findNode(value);
        if (n == null) return false;

        deleteNode(n);
        size--;
        return true;
    }

    private void deleteNode(BSTNode<T> node) {
        if (node.left == null && node.right == null) {
            transplant(node, null);
        }
        else if (node.left == null) {
            transplant(node, node.right);
        }
        else if (node.right == null) {
            transplant(node, node.left);
        }
        else {
            BSTNode<T> succ = node.right;
            while (succ.left != null) succ = succ.left;

            if (succ.parent != node) {
                transplant(succ, succ.right);
                succ.right = node.right;
                if (succ.right != null) succ.right.parent = succ;
            }

            transplant(node, succ);
            succ.left = node.left;
            if (succ.left != null) succ.left.parent = succ;
        }
    }

    private void transplant(BSTNode<T> u, BSTNode<T> v) {
        if (u.parent == null) root = v;
        else if (u == u.parent.left) u.parent.left = v;
        else u.parent.right = v;

        if (v != null) v.parent = u.parent;
    }


    private BSTNode<T> findNode(T value) {
        BSTNode<T> cur = root;
        while (cur != null) {
            int cmp = value.compareTo(cur.value);
            if (cmp == 0) return cur;
            cur = (cmp < 0 ? cur.left : cur.right);
        }
        return null;
    }

    @Override
    public T search(T value) {
        BSTNode<T> n = findNode(value);
        return n == null ? null : n.value;
    }


    @Override
    public List<T> traverse(TraversalType type) {
        List<T> out = new ArrayList<>();

        switch (type) {
            case INORDER: inorder(root, out); break;
            case PREORDER: preorder(root, out); break;
            case POSTORDER: postorder(root, out); break;
            case BFS:
                if (root == null) return out;
                Queue<BSTNode<T>> q = new LinkedList<>();
                q.add(root);
                while (!q.isEmpty()) {
                    BSTNode<T> n = q.poll();
                    out.add(n.value);
                    if (n.left != null) q.add(n.left);
                    if (n.right != null) q.add(n.right);
                }
                break;
        }

        return out;
    }

    private void inorder(BSTNode<T> n, List<T> out) {
        if (n == null) return;
        inorder(n.left, out);
        out.add(n.value);
        inorder(n.right, out);
    }

    private void preorder(BSTNode<T> n, List<T> out) {
        if (n == null) return;
        out.add(n.value);
        preorder(n.left, out);
        preorder(n.right, out);
    }

    private void postorder(BSTNode<T> n, List<T> out) {
        if (n == null) return;
        postorder(n.left, out);
        postorder(n.right, out);
        out.add(n.value);
    }


    @Override
    public boolean update(T current, T newVal) {
        BSTNode<T> node = findNode(current);
        if (node == null) return false;


        if (current.compareTo(newVal) == 0)
            return true;


        T low = findLowerBound(node);
        T high = findUpperBound(node);

        boolean okLow = (low == null) || (low.compareTo(newVal) < 0);
        boolean okHigh = (high == null) || (newVal.compareTo(high) < 0);


        if (okLow && okHigh) {
            node.value = newVal;
            return true;
        }


        deleteNode(node);
        size--;
        insert(newVal);
        return true;
    }


    private T findLowerBound(BSTNode<T> node) {
        
        if (node.left != null) {
            BSTNode<T> t = node.left;
            while (t.right != null) t = t.right;
            return t.value;
        }


        BSTNode<T> p = node.parent;
        BSTNode<T> cur = node;
        while (p != null && p.right != cur) {
            cur = p;
            p = p.parent;
        }
        return (p == null) ? null : p.value;
    }

    private T findUpperBound(BSTNode<T> node) {

        if (node.right != null) {
            BSTNode<T> t = node.right;
            while (t.left != null) t = t.left;
            return t.value;
        }


        BSTNode<T> p = node.parent;
        BSTNode<T> cur = node;
        while (p != null && p.left != cur) {
            cur = p;
            p = p.parent;
        }
        return (p == null) ? null : p.value;
    }

    @Override
    public int size() {
        return size;
    }
}
