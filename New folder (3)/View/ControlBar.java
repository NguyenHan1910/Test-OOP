package View;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;

public class ControlBar extends JPanel {
	private static final long serialVersionUID = 1L;

    private JButton btnPlay = new JButton("Play");
    private JButton btnPause = new JButton("Pause");
    private JButton btnStepF = new JButton("Step >");
    private JButton btnStepB = new JButton("< Step");
    private JButton btnUndo = new JButton("Undo");
    private JButton btnRedo = new JButton("Redo");
    private JProgressBar progress = new JProgressBar(0,100);

    public ControlBar(){
        setLayout(new FlowLayout(FlowLayout.LEFT));
        add(btnPlay); add(btnPause); add(btnStepB); add(btnStepF); add(btnUndo); add(btnRedo); add(progress);
        progress.setPreferredSize(new Dimension(300,20));
    }
    public void onPlay(ActionListener a){ btnPlay.addActionListener(a); }
    public void onPause(ActionListener a){ btnPause.addActionListener(a); }
    public void onStepForward(ActionListener a){ btnStepF.addActionListener(a); }
    public void onStepBackward(ActionListener a){ btnStepB.addActionListener(a); }
    public void onUndo(ActionListener a){ btnUndo.addActionListener(a); }
    public void onRedo(ActionListener a){ btnRedo.addActionListener(a); }
    public void setProgress(int v){ progress.setValue(Math.max(0, Math.min(100, v))); }
}
