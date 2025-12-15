package app;

import javax.swing.*;

import controller.TreeController;
import View.TreeVisualizer;
import View.CodePanel;
import View.ControlBar;

import java.awt.*;
import java.awt.event.ActionEvent;
public class MainApp {
    private JFrame frame;
    private JPanel mainMenu;
    private JPanel vizScreen;
    private TreeController<Integer> controller;

    public MainApp() {
        frame = new JFrame("Tree Visualizer");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1100, 760);
        frame.setLocationRelativeTo(null);
        initMainMenu();
        frame.setVisible(true);
    }

    private void initMainMenu(){
        mainMenu = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Tree Visualization Project", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        mainMenu.add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(3,1,10,10));
        JButton btnGeneric = new JButton("Generic Tree");
        JButton btnBST = new JButton("Binary Search Tree");
        JButton btnRBT = new JButton("Red-Black Tree");
        center.add(btnGeneric); center.add(btnBST); center.add(btnRBT);
        mainMenu.add(center, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        JButton help = new JButton("Help");
        JButton quit = new JButton("Quit");
        bottom.add(help); bottom.add(quit);
        mainMenu.add(bottom, BorderLayout.SOUTH);

        frame.getContentPane().removeAll();
        frame.getContentPane().add(mainMenu);
        frame.revalidate(); frame.repaint();

        btnGeneric.addActionListener(e -> openVisualizer("GENERIC"));
        btnBST.addActionListener(e -> openVisualizer("BST"));
        btnRBT.addActionListener(e -> openVisualizer("RBT"));

        help.addActionListener(e -> {
            String msg = "This project visualizes tree operations (Generic / BST / Red-Black).\n"
                    + "You can Create, Insert, Delete, Update, Traverse (BFS/DFS), Search.\n"
                    + "Use the bottom control bar to play, pause, step, undo, redo.";
            JOptionPane.showMessageDialog(frame, msg, "Help", JOptionPane.INFORMATION_MESSAGE);
        });

        quit.addActionListener((ActionEvent e) -> {
            int r = JOptionPane.showConfirmDialog(frame, "Quit application?", "Confirm", JOptionPane.YES_NO_OPTION);
            if(r==JOptionPane.YES_OPTION) System.exit(0);
        });
    }

    private void openVisualizer(String type){
        
        vizScreen = new JPanel(new BorderLayout());
        TreeVisualizer<Integer> visualizer = new TreeVisualizer<>();
        CodePanel codePanel = new CodePanel();
        ControlBar controlBar = new ControlBar();

      
        controller = new TreeController<>(visualizer, codePanel, controlBar, frame, this);
        controller.setTreeType(type);


        JPanel left = controller.buildControlPanel();
        vizScreen.add(left, BorderLayout.WEST);
        vizScreen.add(visualizer, BorderLayout.CENTER);
        vizScreen.add(codePanel, BorderLayout.EAST);
        vizScreen.add(controlBar, BorderLayout.SOUTH);


        JButton back = new JButton("Back");
        back.addActionListener(e -> {

            int r = JOptionPane.showConfirmDialog(frame, "Return to Main Menu? All current session data will be lost.", "Confirm", JOptionPane.YES_NO_OPTION);
            if(r==JOptionPane.YES_OPTION) initMainMenu();
        });
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(back);
        vizScreen.add(top, BorderLayout.NORTH);

        frame.getContentPane().removeAll();
        frame.getContentPane().add(vizScreen);
        frame.revalidate(); frame.repaint();
    }

    public static void main(String[] args){
        SwingUtilities.invokeLater(MainApp::new);
    }
}
