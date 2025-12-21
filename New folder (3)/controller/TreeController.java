package controller;

import View.TreeVisualizer;
import View.CodePanel;
import View.ControlBar;
import until.SerializerUtil;

import model.TraversalType;
import model.bst.BinarySearchTree;
import model.rbt.RedBlackTree;
import model.generic.GenericTree;

import javax.swing.*;
import java.awt.Dimension;

import java.util.List;
import java.util.ArrayList;
import java.util.Deque;
import java.util.ArrayDeque;
import java.util.Collections;

import java.io.IOException;

public class TreeController<T extends Comparable<T>> {

    private TreeVisualizer<T> visualizer;
    private CodePanel codePanel;
    private ControlBar controlBar;
    private JFrame owner;
    private Object parentApp;

    private BinarySearchTree<T> bst;
    private RedBlackTree<T> rbt;
    private GenericTree<T> gtree;
    private String treeType = "BST";

    private Deque<byte[]> undoStack = new ArrayDeque<>();
    private Deque<byte[]> redoStack = new ArrayDeque<>();

    // Pseudo code
    private List<String> currentPseudo = new ArrayList<>();
    private int pseudoIndex = 0;
    private Timer playTimer;

    //Traversal control 
    private List<T> traversalList = new ArrayList<>();
    private int traversalIndex = 0;
    private boolean traversalPrepared = false;

    public TreeController(TreeVisualizer<T> viz, CodePanel cp, ControlBar cb, JFrame owner, Object parentApp) {
        this.visualizer = viz;
        this.codePanel = cp;
        this.controlBar = cb;
        this.owner = owner;
        this.parentApp = parentApp;
        initControlBarActions();
    }

    public void setTreeType(String type) {
        this.treeType = type;
        createEmptyTree();
    }

    private void initControlBarActions() {
        controlBar.onPlay(e -> startPlay());
        controlBar.onPause(e -> stopPlay());
        controlBar.onStepForward(e -> stepForward());
        controlBar.onStepBackward(e -> stepBackward());
        controlBar.onUndo(e -> undo());
        controlBar.onRedo(e -> redo());
    }

    public JPanel buildControlPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setPreferredSize(new Dimension(240, 0));

        p.add(new JLabel("Operations"));
        JButton btnCreate = new JButton("Create");
        JButton btnInsert = new JButton("Insert");
        JButton btnDelete = new JButton("Delete");
        JButton btnUpdate = new JButton("Update");
        JButton btnTraverse = new JButton("Traverse");
        JButton btnSearch = new JButton("Search");

        p.add(btnCreate);
        p.add(btnInsert);
        p.add(btnDelete);
        p.add(btnUpdate);
        p.add(btnTraverse);
        p.add(btnSearch);

        JTextField tfParent = new JTextField();
        JTextField tfValue = new JTextField();
        JTextField tfNew = new JTextField();
        JComboBox<String> cbTraversal =
                new JComboBox<>(new String[]{
                    "BFS",
                    "DFS - Inorder",
                    "DFS - Preorder",
                    "DFS - Postorder"
                });


        p.add(new JLabel("Parent (for Generic)"));
        p.add(tfParent);
        p.add(new JLabel("Value"));
        p.add(tfValue);
        p.add(new JLabel("New value"));
        p.add(tfNew);
        p.add(new JLabel("Traverse"));
        p.add(cbTraversal);

        btnCreate.addActionListener(e -> {
            pushUndo();
            createEmptyTree();
            codePanel.showCode("create");
            controlBar.setProgress(100);
        });

        btnInsert.addActionListener(e -> {
            String val = tfValue.getText().trim();
            if (val.isEmpty()) return;
            pushUndo();
            codePanel.showCode("insert");
            simulatePseudo("insert");

            T v = parse(val);
            if ("GENERIC".equals(treeType)) {
                String parent = tfParent.getText().trim();
                if (parent.isEmpty()) gtree.insert(v);
                else gtree.insertUnder(parse(parent), v);
                visualizer.setGeneric(gtree);
            } else if ("BST".equals(treeType)) {
                bst.insert(v);
                visualizer.setBST(bst);
            } else {
                rbt.insert(v);
                visualizer.setRBT(rbt);
            }
        });

        btnDelete.addActionListener(e -> {
            String val = tfValue.getText().trim();
            if (val.isEmpty()) return;
            pushUndo();
            codePanel.showCode("delete");
            simulatePseudo("delete");

            boolean ok;
            T v = parse(val);
            if ("GENERIC".equals(treeType)) ok = gtree.delete(v);
            else if ("BST".equals(treeType)) ok = bst.delete(v);
            else ok = rbt.delete(v);

            JOptionPane.showMessageDialog(owner, ok ? "Deleted" : "Not found");
            refreshVisualizer();
        });

        btnUpdate.addActionListener(e -> {
            String cur = tfValue.getText().trim();
            String nw = tfNew.getText().trim();
            if (cur.isEmpty() || nw.isEmpty()) return;
            pushUndo();
            codePanel.showCode("update");
            simulatePseudo("update");

            boolean ok;
            if ("GENERIC".equals(treeType))
                ok = gtree.update(parse(cur), parse(nw));
            else if ("BST".equals(treeType))
                ok = bst.update(parse(cur), parse(nw));
            else
                ok = rbt.update(parse(cur), parse(nw));

            JOptionPane.showMessageDialog(owner, ok ? "Updated" : "Not found");
            refreshVisualizer();
        });


        btnTraverse.addActionListener(e -> {
            String t = (String) cbTraversal.getSelectedItem();
            codePanel.showCode("traverse");
            simulatePseudo("traverse");

            TraversalType realType;
            switch (t) {
                case "BFS":
                    realType = TraversalType.BFS;
                    break;
                case "DFS - Preorder":
                    realType = TraversalType.PREORDER;
                    break;
                case "DFS - Postorder":
                    realType = TraversalType.POSTORDER;
                    break;
                default: // DFS - Inorder
                    realType = TraversalType.INORDER;
            }

            if ("GENERIC".equals(treeType)) {
                traversalList = gtree.traverse(realType);
            } else if ("BST".equals(treeType)) {
                traversalList = bst.traverse(realType);
            } else {
                traversalList = rbt.traverse(realType);
            }

            traversalIndex = 0;
            traversalPrepared = true;
            visualizer.setHighlights(Collections.emptySet());
            controlBar.setProgress(0);

            JOptionPane.showMessageDialog(owner,
                    "Traversal prepared. Press Play.");
        });
		return p;}


    @SuppressWarnings("unchecked")
    private T parse(String s) {
        return (T) Integer.valueOf(Integer.parseInt(s));
    }

    private void createEmptyTree() {
        if ("GENERIC".equals(treeType)) {
            gtree = new GenericTree<>();
            visualizer.setGeneric(gtree);
        } else if ("BST".equals(treeType)) {
            bst = new BinarySearchTree<>();
            visualizer.setBST(bst);
        } else {
            rbt = new RedBlackTree<>();
            visualizer.setRBT(rbt);
        }
    }

    private void refreshVisualizer() {
        if ("GENERIC".equals(treeType)) visualizer.setGeneric(gtree);
        else if ("BST".equals(treeType)) visualizer.setBST(bst);
        else visualizer.setRBT(rbt);
    }

    // UNDO / REDO 
    private void pushUndo() {
        try {
            byte[] snap = captureSnapshot();
            if (snap != null) {
                undoStack.push(snap);
                redoStack.clear();
            }
        } catch (Exception ignored) {}
    }

    private byte[] captureSnapshot() throws IOException {
        Object model =
                "GENERIC".equals(treeType) ? gtree :
                "BST".equals(treeType) ? bst : rbt;
        return model == null ? null : SerializerUtil.serialize(model);
    }

    private void undo() {
        if (undoStack.isEmpty()) return;
        try {
            redoStack.push(captureSnapshot());
            restoreModel(SerializerUtil.deserialize(undoStack.pop()));
            refreshVisualizer();
        } catch (Exception ignored) {}
    }

    private void redo() {
        if (redoStack.isEmpty()) return;
        try {
            undoStack.push(captureSnapshot());
            restoreModel(SerializerUtil.deserialize(redoStack.pop()));
            refreshVisualizer();
        } catch (Exception ignored) {}
    }

    @SuppressWarnings("unchecked")
    private void restoreModel(Object o) {
        if (o instanceof GenericTree) gtree = (GenericTree<T>) o;
        else if (o instanceof BinarySearchTree) bst = (BinarySearchTree<T>) o;
        else if (o instanceof RedBlackTree) rbt = (RedBlackTree<T>) o;
    }

    // PSEUDO 
    private void simulatePseudo(String op) {
        currentPseudo.clear();
        pseudoIndex = 0;
        if ("traverse".equals(op)) {
            currentPseudo.add("1. Start traversal");
            currentPseudo.add("2. Visit nodes");
            currentPseudo.add("3. End");
        }
        codePanel.setCodeLines(currentPseudo);
        controlBar.setProgress(0);
    }

    // PLAY / STEP CONTROL
    private void updateTraversalView() {
        if (!traversalPrepared || traversalIndex == 0) return;

        T current = traversalList.get(traversalIndex - 1);
        visualizer.setHighlights(
                java.util.Collections.singleton(current)
        );

        int progress = traversalList.isEmpty() ? 0 :
                (int) (traversalIndex * 100.0 / traversalList.size());
        controlBar.setProgress(progress);
    }


    private void startPlay() {
        if (!traversalPrepared) return;
        stopPlay();
        playTimer = new Timer(500, e -> {
            if (traversalIndex < traversalList.size()) {
                traversalIndex++;
                updateTraversalView();
            } else stopPlay();
        });
        playTimer.start();
    }

    private void stopPlay() {
        if (playTimer != null) playTimer.stop();
    }

    private void stepForward() {
        if (!traversalPrepared) return;
        if (traversalIndex < traversalList.size()) {
            traversalIndex++;
            updateTraversalView();
        }
    }

    private void stepBackward() {
        if (!traversalPrepared) return;
        if (traversalIndex > 0) {
            traversalIndex--;
            updateTraversalView();
        }
    }
}
