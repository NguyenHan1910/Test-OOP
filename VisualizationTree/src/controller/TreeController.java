package controller;

import View.TreeVisualizer;
import View.CodePanel;
import View.ControlBar;
import until.SerializerUtil;

import model.TraversalType;
import model.bst.BinarySearchTree;
import model.rbt.RedBlackTree;
import model.generic.GenericTree;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;

import javax.swing.JLabel;
import javax.swing.JOptionPane;

import javax.swing.Timer;
import javax.swing.BoxLayout;
import javax.swing.JTextField;
import javax.swing.JComboBox;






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


    private List<String> currentPseudo = new ArrayList<>();
    private int pseudoIndex = 0;
    private Timer playTimer;

    public TreeController(TreeVisualizer<T> viz, CodePanel cp, ControlBar cb, JFrame owner, Object parentApp){
        this.visualizer = viz;
        this.codePanel = cp;
        this.controlBar = cb;
        this.owner = owner;
        this.parentApp = parentApp;
        initControlBarActions();
    }

    public void setTreeType(String type){
        this.treeType = type;
        createEmptyTree();
    }

    private void initControlBarActions(){
        controlBar.onPlay(e -> startPlay());
        controlBar.onPause(e -> stopPlay());
        controlBar.onStepForward(e -> stepForward());
        controlBar.onStepBackward(e -> stepBackward());
        controlBar.onUndo(e -> undo());
        controlBar.onRedo(e -> redo());
    }

    public JPanel buildControlPanel(){
        JPanel p = new JPanel();
        BoxLayout bl = new BoxLayout(p, BoxLayout.Y_AXIS);
        p.setLayout(bl);
        p.setPreferredSize(new Dimension(240, 0));

        p.add(new JLabel("Operations"));
        JButton btnCreate = new JButton("Create");
        JButton btnInsert = new JButton("Insert");
        JButton btnDelete = new JButton("Delete");
        JButton btnUpdate = new JButton("Update");
        JButton btnTraverse = new JButton("Traverse");
        JButton btnSearch = new JButton("Search");

        p.add(btnCreate); p.add(btnInsert); p.add(btnDelete); p.add(btnUpdate); p.add(btnTraverse); p.add(btnSearch);

        // param fields
        JTextField tfParent = new JTextField();
        JTextField tfValue = new JTextField();
        JTextField tfNew = new JTextField();
        String[] traversals = {"BFS", "DFS"};
        JComboBox<String> cbTraversal = new JComboBox<>(traversals);

        p.add(new JLabel("Parent (for Generic)"));
        p.add(tfParent);
        p.add(new JLabel("Value"));
        p.add(tfValue);
        p.add(new JLabel("New value (for update)"));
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
            String parent = tfParent.getText().trim();
            String val = tfValue.getText().trim();
            if(val.isEmpty()){ JOptionPane.showMessageDialog(owner, "Enter value"); return; }
            pushUndo();
            codePanel.showCode("insert");
            simulatePseudo("insert");
            T parsed = parse(val);
            if("GENERIC".equals(treeType)){
                if(parent.isEmpty()){
                    
                    gtree.insert(parsed);
                } else {
                    T pVal = parse(parent);
                    gtree.insertUnder(pVal, parsed);
                }
                visualizer.setGeneric(gtree);
            } else if("BST".equals(treeType)){
                bst.insert(parsed);
                visualizer.setBST(bst);
            } else {
                rbt.insert(parsed);
                visualizer.setRBT(rbt);
            }
            controlBar.setProgress(100);
        });

        btnDelete.addActionListener(e -> {
            String val = tfValue.getText().trim();
            if(val.isEmpty()){ JOptionPane.showMessageDialog(owner, "Enter value"); return; }
            pushUndo();
            codePanel.showCode("delete");
            simulatePseudo("delete");
            T parsed = parse(val);
            boolean ok=false;
            if("GENERIC".equals(treeType)) ok = gtree.delete(parsed);
            else if("BST".equals(treeType)) ok = bst.delete(parsed);
            else ok = rbt.delete(parsed); // may be unimplemented
            JOptionPane.showMessageDialog(owner, ok? "Deleted":"Not found / not implemented");
            refreshVisualizer();
        });

        btnUpdate.addActionListener(e -> {
            String cur = tfValue.getText().trim();
            String nw = tfNew.getText().trim();
            if(cur.isEmpty() || nw.isEmpty()){ JOptionPane.showMessageDialog(owner, "Enter current and new value"); return; }
            pushUndo();
            codePanel.showCode("update");
            simulatePseudo("update");
            T c = parse(cur); T n = parse(nw);
            boolean ok=false;
            if("GENERIC".equals(treeType)) ok = gtree.update(c,n);
            else if("BST".equals(treeType)) ok = bst.update(c,n);
            else ok = rbt.update(c,n);
            JOptionPane.showMessageDialog(owner, ok? "Updated":"Not found");
            refreshVisualizer();
        });

        btnTraverse.addActionListener(e -> {
            String t = (String)cbTraversal.getSelectedItem();
            codePanel.showCode("traverse");
            simulatePseudo("traverse");
            java.util.List<T> list;
            if("GENERIC".equals(treeType)) list = gtree.traverse(t.equals("BFS")? TraversalType.BFS : TraversalType.PREORDER);
            else if("BST".equals(treeType)) list = bst.traverse(t.equals("BFS")? TraversalType.BFS : TraversalType.INORDER);
            else list = rbt.traverse(t.equals("BFS")? TraversalType.BFS : TraversalType.INORDER);

            new Thread(() -> {
                controlBar.setProgress(0);
                int n = list.size();
                for(int i=0;i<n;i++){
                    T v = list.get(i);
                    visualizer.setHighlights(Collections.singleton(v));
                    controlBar.setProgress((i+1)*100/n);
                    try{ Thread.sleep(450); } catch(Exception ex){}
                }
                visualizer.setHighlights(Collections.emptySet());
            }).start();
        });

        btnSearch.addActionListener(e -> {
            String v = tfValue.getText().trim();
            if(v.isEmpty()){ JOptionPane.showMessageDialog(owner, "Enter value"); return; }
            codePanel.showCode("search");
            simulatePseudo("search");
            T parsed = parse(v);
            T found = null;
            if("GENERIC".equals(treeType)) found = gtree.search(parsed);
            else if("BST".equals(treeType)) found = bst.search(parsed);
            else found = rbt.search(parsed);
            if(found!=null){
                visualizer.setHighlights(Collections.singleton(found));
                JOptionPane.showMessageDialog(owner, "Found: "+found);
            } else {
                JOptionPane.showMessageDialog(owner, "Not found");
            }
        });

        return p;
    }


    @SuppressWarnings("unchecked")
    private T parse(String s){

        return (T) Integer.valueOf(Integer.parseInt(s));
    }

    private void createEmptyTree(){
        if("GENERIC".equals(treeType)){
            gtree = new GenericTree<>();
            visualizer.setGeneric(gtree);
        } else if("BST".equals(treeType)){
            bst = new BinarySearchTree<>();
            visualizer.setBST(bst);
        } else {
            rbt = new RedBlackTree<>();
            visualizer.setRBT(rbt);
        }
    }

    private void refreshVisualizer(){
        if("GENERIC".equals(treeType)) visualizer.setGeneric(gtree);
        else if("BST".equals(treeType)) visualizer.setBST(bst);
        else visualizer.setRBT(rbt);
    }


    private void pushUndo(){
        try {
            byte[] snapshot = captureSnapshot();
            if(snapshot!=null){
                undoStack.push(snapshot);
                redoStack.clear();
            }
        } catch(Exception ex){ ex.printStackTrace();}
    }

    private byte[] captureSnapshot() throws IOException {
        Object model = null;
        if("GENERIC".equals(treeType)) model = gtree;
        else if("BST".equals(treeType)) model = bst;
        else model = rbt;
        if(model==null) return null;
        return SerializerUtil.serialize(model);
    }

    private void undo(){
        if(undoStack.isEmpty()){ JOptionPane.showMessageDialog(owner, "No more undo"); return; }
        try {
            byte[] cur = captureSnapshot();
            if(cur!=null) redoStack.push(cur);
            byte[] prev = undoStack.pop();
            Object restored = SerializerUtil.deserialize(prev);
            restoreModel(restored);
            refreshVisualizer();
        } catch(Exception ex){ ex.printStackTrace(); JOptionPane.showMessageDialog(owner, "Undo failed"); }
    }

    private void redo(){
        if(redoStack.isEmpty()){ JOptionPane.showMessageDialog(owner, "No more redo"); return; }
        try {
            byte[] cur = captureSnapshot();
            if(cur!=null) undoStack.push(cur);
            byte[] next = redoStack.pop();
            Object restored = SerializerUtil.deserialize(next);
            restoreModel(restored);
            refreshVisualizer();
        } catch(Exception ex){ ex.printStackTrace(); JOptionPane.showMessageDialog(owner, "Redo failed"); }
    }

    @SuppressWarnings("unchecked")
    private void restoreModel(Object o){
        if(o instanceof GenericTree) gtree = (GenericTree<T>) o;
        else if(o instanceof BinarySearchTree) bst = (BinarySearchTree<T>) o;
        else if(o instanceof RedBlackTree) rbt = (RedBlackTree<T>) o;
    }


    private void simulatePseudo(String op){
        currentPseudo.clear();
        pseudoIndex = 0;
        switch(op){
            case "insert":
                currentPseudo.add("1. Find position / parent");
                currentPseudo.add("2. Create new node");
                currentPseudo.add("3. Attach node");
                currentPseudo.add("4. Rebalance if needed");
                break;
            case "delete":
                currentPseudo.add("1. Find node");
                currentPseudo.add("2. Remove / transplant");
                currentPseudo.add("3. Rebalance if needed");
                break;
            case "search":
                currentPseudo.add("1. Compare with current");
                currentPseudo.add("2. Go left or right");
                currentPseudo.add("3. Return found or not found");
                break;
            case "traverse":
                currentPseudo.add("1. Start traversal");
                currentPseudo.add("2. Visit nodes in order");
                currentPseudo.add("3. End");
                break;
            default:
                currentPseudo.add("Running...");
        }
        codePanel.setCodeLines(currentPseudo);

        controlBar.setProgress(0);
    }

    private void startPlay(){
        stopPlay();
        playTimer = new Timer(500, e -> {
            if(pseudoIndex < currentPseudo.size()){
                codePanel.highlightLine(pseudoIndex);
                pseudoIndex++;
                controlBar.setProgress((int)(pseudoIndex*100.0/currentPseudo.size()));
            } else {
                stopPlay();
            }
        });
        playTimer.start();
    }
    private void stopPlay(){ if(playTimer!=null) playTimer.stop(); }
    private void stepForward(){
        if(pseudoIndex < currentPseudo.size()){
            codePanel.highlightLine(pseudoIndex);
            pseudoIndex++;
            controlBar.setProgress((int)(pseudoIndex*100.0/currentPseudo.size()));
        }
    }
    private void stepBackward(){
        if(pseudoIndex>0){
            pseudoIndex--;
            codePanel.highlightLine(pseudoIndex);
            controlBar.setProgress((int)(pseudoIndex*100.0/currentPseudo.size()));
        }
    }
}

