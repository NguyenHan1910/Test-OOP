package View;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class CodePanel extends JPanel {
	private static final long serialVersionUID = 1L;

    private JTextArea textArea;
    public CodePanel(){
        setPreferredSize(new Dimension(300,0));
        setLayout(new BorderLayout());
        textArea = new JTextArea();
        textArea.setEditable(false);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        add(new JScrollPane(textArea), BorderLayout.CENTER);
    }

    public void setCodeLines(java.util.List<String> lines){
        StringBuilder sb = new StringBuilder();
        for(int i=0;i<lines.size();i++){
            sb.append(String.format("%2d: %s\n", i+1, lines.get(i)));
        }
        textArea.setText(sb.toString());
        textArea.setCaretPosition(0);
    }

    public void showCode(String key){
        
        java.util.List<String> lines = List.of("Pseudo not loaded");
        switch(key){
            case "insert":
                lines = List.of(
                    "1. start at root",
                    "2. compare value",
                    "3. go left or right",
                    "4. insert node",
                    "5. rebalance if needed"
                );
                break;
            case "delete":
                lines = List.of("1. find node", "2. remove/replace", "3. rebalance if needed");
                break;
            case "search":
                lines = List.of("1. compare", "2. go left/right", "3. return result");
                break;
            case "traverse":
                lines = List.of("1. start", "2. visit nodes", "3. finish");
                break;
            case "create":
                lines = List.of("1. allocate empty tree");
                break;
            default:
                lines = List.of("Operation...");
        }
        setCodeLines(lines);
    }

    public void highlightLine(int idx){
 
        try{
            int start = textArea.getLineStartOffset(idx);
            int end = textArea.getLineEndOffset(idx);
            textArea.select(start,end);
        } catch(Exception ex){

        }
    }
}
