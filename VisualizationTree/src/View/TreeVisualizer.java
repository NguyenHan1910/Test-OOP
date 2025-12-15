package View;

import javax.swing.*;

import model.bst.BinarySearchTree;
import model.generic.GenericTree;
import model.rbt.RedBlackTree;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

import java.util.*;

public class TreeVisualizer<T extends Comparable<T>> extends JPanel {
	private static final long serialVersionUID = 1L;


    private BinarySearchTree<T> bst = null;
    private RedBlackTree<T> rbt = null;
    private GenericTree<T> gtree = null;

    private String mode = "BST"; // "GENERIC", "BST", "RBT"
    private Set<T> highlights = new HashSet<>();

    private Map<Object, NodePos> positions = new HashMap<>();
    private int horizontalSpacing = 60;
    private int verticalSpacing = 80;
    private int nextX;

    public TreeVisualizer(){
        setPreferredSize(new Dimension(1000,700));
        setBackground(Color.WHITE);
    }

    public void setBST(BinarySearchTree<T> tree){
        this.bst = tree;
        this.mode="BST";
        repaint();
    }

    public void setRBT(RedBlackTree<T> tree){
        this.rbt = tree;
        this.mode="RBT";
        repaint();
    }

    public void setGeneric(GenericTree<T> tree){
        this.gtree = tree;
        this.mode="GENERIC";
        repaint();
    }

    public void setHighlights(Collection<T> vals){
        highlights.clear();
        highlights.addAll(vals);
        repaint();
    }

   
    private static class NodePos {
        int x, y;
        Object node;

        NodePos(Object node, int x, int y){
            this.node = node;
            this.x = x;
            this.y = y;
        }
    }

    @Override
    protected void paintComponent(Graphics g){
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        if("BST".equals(mode) && bst != null){
            positions.clear();
            nextX = 60;
            computePositions(bst.getRoot(), 0);
            drawTree(g2, bst.getRoot());
        }
        else if("RBT".equals(mode) && rbt != null){
            positions.clear();
            nextX = 60;
            computePositions(rbt.getRoot(), 0);
            drawTree(g2, rbt.getRoot());
        }
        else if("GENERIC".equals(mode) && gtree != null){
            positions.clear();
            nextX = 60;
            Object root = getGenericRoot();
            computeGenericPositions(root, 0);
            drawGenericTree(g2, root);
        }

    }

    private void computePositions(Object root, int depth){
        if(root == null) return;

        try {
            var leftF = root.getClass().getDeclaredField("left");
            var rightF = root.getClass().getDeclaredField("right");
            leftF.setAccessible(true);
            rightF.setAccessible(true);

            Object left = leftF.get(root);
            Object right = rightF.get(root);

            computePositions(left, depth + 1);

            int x = nextX;
            int y = depth * verticalSpacing + 80;
            positions.put(root, new NodePos(root, x, y));

            nextX += horizontalSpacing;

            computePositions(right, depth + 1);

        } catch(Exception e){
            e.printStackTrace();
        }
    }

    
    private void drawTree(Graphics2D g, Object root){
        if(root == null) return;

        try {
            NodePos pos = positions.get(root);
            int x = pos.x;
            int y = pos.y;

            var leftF = root.getClass().getDeclaredField("left");
            var rightF = root.getClass().getDeclaredField("right");
            var valF = root.getClass().getDeclaredField("value");

            leftF.setAccessible(true);
            rightF.setAccessible(true);
            valF.setAccessible(true);

            Object left = leftF.get(root);
            Object right = rightF.get(root);
            Object val = valF.get(root);

            int radius = 18;

            

            if(left != null){
                drawTree(g, left); 
                NodePos lc = positions.get(left);
                g.setColor(Color.BLACK);
                g.drawLine(
                	    x, y + radius,
                	    lc.x, lc.y - radius
                	);

            }

            if(right != null){
                drawTree(g, right); 
                NodePos rc = positions.get(right);
                g.setColor(Color.BLACK);
                g.drawLine(
                	    x, y + radius,
                	    rc.x, rc.y - radius
                	);

            }

            
            if("RBT".equals(mode)){
                try {
                    var redF = root.getClass().getDeclaredField("red");
                    redF.setAccessible(true);
                    boolean isRed = redF.getBoolean(root);
                    g.setColor(isRed ? Color.RED : Color.BLACK);
                } catch(Exception ex){
                    g.setColor(Color.BLACK);
                }
            } else {
                g.setColor(Color.BLACK);
            }

            g.fillOval(x - radius, y - radius, radius * 2, radius * 2);

        
            if(highlights.contains(val)){
                g.setColor(new Color(255,255,0,100));
                g.fillOval(x - radius - 4, y - radius - 4, (radius+4)*2, (radius+4)*2);
            }

           
            g.setColor(Color.WHITE);
            FontMetrics fm = g.getFontMetrics();
            String s = String.valueOf(val);
            int tx = x - fm.stringWidth(s) / 2;
            int ty = y + fm.getAscent() / 2 - 2;
            g.drawString(s, tx, ty);


        } catch(Exception ex){
            ex.printStackTrace();
        }
    }
    private Object getGenericRoot(){
        try{
            var f = gtree.getClass().getDeclaredField("root");
            f.setAccessible(true);
            return f.get(gtree);
        }catch(Exception e){
            return null;
        }
    }
    private void computeGenericPositions(Object node, int depth){
        if(node == null) return;

        try{
            var childrenF = node.getClass().getDeclaredField("children");
            childrenF.setAccessible(true);
            List<?> children = (List<?>) childrenF.get(node);

            int startX = nextX;

            for(Object ch : children){
                computeGenericPositions(ch, depth + 1);
            }

            int x;
            if(children.isEmpty()){
                x = nextX;
                nextX += horizontalSpacing;
            } else {
                int endX = nextX - horizontalSpacing;
                x = (startX + endX) / 2;
            }

            int y = depth * verticalSpacing + 80;
            positions.put(node, new NodePos(node, x, y));

        }catch(Exception e){
            e.printStackTrace();
        }
    }
    private void drawGenericTree(Graphics2D g, Object node){
        if(node == null) return;

        try{
            NodePos pos = positions.get(node);
            if(pos == null) return;

            int x = pos.x;
            int y = pos.y;
            int radius = 18;

            var childrenF = node.getClass().getDeclaredField("children");
            var valueF = node.getClass().getDeclaredField("value");
            childrenF.setAccessible(true);
            valueF.setAccessible(true);

            Object val = valueF.get(node);
            List<?> children = (List<?>) childrenF.get(node);

           
            for(Object ch : children){
                drawGenericTree(g, ch);
                NodePos cp = positions.get(ch);
                if(cp != null){
                    g.setColor(Color.BLACK);
                    g.drawLine(
                        x, y + radius,
                        cp.x, cp.y - radius
                    );
                }
            }

         
            if(highlights.contains(val)){
                g.setColor(new Color(255,255,0,120));
                g.fillOval(
                    x-radius-4, y-radius-4,
                    (radius+4)*2, (radius+4)*2
                );
            }

            
            g.setColor(Color.BLACK);
            g.fillOval(
                x-radius, y-radius,
                radius*2, radius*2
            );

          
            g.setColor(Color.WHITE);
            FontMetrics fm = g.getFontMetrics();
            String s = String.valueOf(val);
            int tx = x - fm.stringWidth(s)/2;
            int ty = y + fm.getAscent()/2 - 2;
            g.drawString(s, tx, ty);

        }catch(Exception e){
            e.printStackTrace();
        }
    }

}
