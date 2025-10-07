package calculator;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Stack;

public class App extends JFrame implements ActionListener {
    private JTextField textField;

   
    private final String[] buttonLabels = {
        "C", "(", ")", "←",
        "7", "8", "9", "÷",
        "4", "5", "6", "x",
        "1", "2", "3", "-",
        "+/-", "0", ".", "+",
        "%", "="
    };

    public App() {
        setTitle("Calculator");
        setSize(360, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Color.BLACK);
        setLayout(new BorderLayout(5, 5));

       
        textField = new JTextField();
        textField.setFont(new Font("Consolas", Font.BOLD, 36));
        textField.setHorizontalAlignment(SwingConstants.RIGHT);
        textField.setEditable(false);
        textField.setBackground(Color.BLACK);
        textField.setForeground(Color.GREEN);
        textField.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(textField, BorderLayout.NORTH);

        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.BLACK);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1;
        gbc.weighty = 1;

    
        int row = 0, col = 0;
        for (int i = 0; i < buttonLabels.length; i++) {
            JButton button = createButton(buttonLabels[i]);
            gbc.gridx = col;
            gbc.gridy = row;

            
            if (buttonLabels[i].equals("=")) {
                gbc.gridwidth = 2;
            } else {
                gbc.gridwidth = 1;
            }

            panel.add(button, gbc);

            col++;
            if (buttonLabels[i].equals("=")) {
             
                row++;
                col = 0;
            } else if (col == 4) {
                col = 0;
                row++;
            }
        }

        add(panel, BorderLayout.CENTER);
        setVisible(true);
    }

   
    private JButton createButton(String label) {
        JButton button = new JButton(label);
        button.setFont(new Font("Arial", Font.BOLD, 20));
        button.setFocusPainted(false);
        button.setForeground(Color.WHITE);
        button.setBorderPainted(false);

     
        if (label.equals("=")) {
            button.setBackground(new Color(0, 200, 0));
        } else if (label.equals("C") || label.equals("←")) {
            button.setBackground(new Color(90, 90, 90));
        } else if (label.equals("x") || label.equals("÷") || label.equals("+") || label.equals("-") || label.equals("%")) {
            button.setBackground(new Color(60, 60, 60));
        } else {
            button.setBackground(new Color(40, 40, 40));
        }

      
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(button.getBackground().brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(getButtonColor(label));
            }
        });

        button.addActionListener(this);
        return button;
    }


    private Color getButtonColor(String label) {
        if (label.equals("=")) return new Color(0, 200, 0);
        if (label.equals("C") || label.equals("←")) return new Color(90, 90, 90);
        if (label.equals("x") || label.equals("÷") || label.equals("+") || label.equals("-") || label.equals("%"))
            return new Color(60, 60, 60);
        return new Color(40, 40, 40);
    }

  
    @Override
    public void actionPerformed(ActionEvent e) {
        String command = e.getActionCommand();
        String current = textField.getText();

        switch (command) {
            case "C":
                textField.setText("");
                break;

            case "←":
                if (current.length() > 0)
                    textField.setText(current.substring(0, current.length() - 1));
                break;

            case "=":
                try {
                    String expr = current.replace("x", "*").replace("÷", "/");
                    double result = evaluate(expr);
                    if (Double.isNaN(result) || Double.isInfinite(result)) {
                        textField.setText("Eroare");
                    } else {
                        String res = (result == (int) result)
                                ? String.valueOf((int) result)
                                : String.valueOf(result);
                        textField.setText(res);
                    }
                } catch (Exception ex) {
                    textField.setText("Eroare");
                }
                break;

            case "+/-":
                if (!current.isEmpty()) {
                    try {
                        double val = Double.parseDouble(current);
                        val = -val;
                        textField.setText(String.valueOf(val));
                    } catch (Exception ignored) {
                    }
                }
                break;

            default:
                textField.setText(current + command);
                break;
        }
    }

 
    private double evaluate(String expression) {
        Stack<Double> values = new Stack<Double>();
        Stack<Character> ops = new Stack<Character>();
        char[] tokens = expression.toCharArray();

        for (int i = 0; i < tokens.length; i++) {
            if (tokens[i] == ' ') continue;

            if ((tokens[i] >= '0' && tokens[i] <= '9') || tokens[i] == '.') {
                StringBuilder sb = new StringBuilder();
                while (i < tokens.length && ((tokens[i] >= '0' && tokens[i] <= '9') || tokens[i] == '.')) {
                    sb.append(tokens[i++]);
                }
                values.push(Double.parseDouble(sb.toString()));
                i--;
            } else if (tokens[i] == '(') {
                ops.push(tokens[i]);
            } else if (tokens[i] == ')') {
                while (ops.peek() != '(') {
                    values.push(applyOp(ops.pop(), values.pop(), values.pop()));
                }
                ops.pop();
            } else if (tokens[i] == '+' || tokens[i] == '-' || tokens[i] == '*' || tokens[i] == '/' || tokens[i] == '%') {
                while (!ops.empty() && hasPrecedence(tokens[i], ops.peek())) {
                    values.push(applyOp(ops.pop(), values.pop(), values.pop()));
                }
                ops.push(tokens[i]);
            }
        }

        while (!ops.empty()) {
            values.push(applyOp(ops.pop(), values.pop(), values.pop()));
        }

        return values.pop();
    }

    private boolean hasPrecedence(char op1, char op2) {
        if (op2 == '(' || op2 == ')')
            return false;
        return (op1 != '*' && op1 != '/' && op1 != '%') || (op2 != '+' && op2 != '-');
    }

    private double applyOp(char op, double b, double a) {
        switch (op) {
            case '+': return a + b;
            case '-': return a - b;
            case '*': return a * b;
            case '/': return (b == 0) ? Double.NaN : a / b;
            case '%': return a % b;
        }
        return 0;
    }

    public static void main(String[] args) {
        new App();
    }
}
