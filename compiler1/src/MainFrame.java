import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.*;
import java.math.BigDecimal;
import java.util.List;          // 关键导入

public class MainFrame extends JFrame {
    private JTextArea sourceCodeArea;
    private JTable tokenTable;
    private JTextArea symbolTableArea;
    private JTree syntaxTreeView;
    private JTextArea processArea;
    private JTextArea quadrupleArea;
    private List<Token> lastTokens;

    private JTextField displayField;
    private StringBuilder expressionBuilder;
    private boolean resultDisplayed;


    public MainFrame() {
        setTitle("编译原理课程设计 - 简单编译器前端（计算器版）");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("文件");
        JMenuItem openItem = new JMenuItem("打开");
        JMenuItem saveItem = new JMenuItem("保存");
        fileMenu.add(openItem);
        fileMenu.add(saveItem);
        menuBar.add(fileMenu);

        JMenu runMenu = new JMenu("分析");
        JMenuItem lexerItem = new JMenuItem("词法分析");
        JMenuItem parserItem = new JMenuItem("语法分析");
        JMenuItem semItem = new JMenuItem("语义分析");
        JMenuItem calcItem = new JMenuItem("计算");
        runMenu.add(lexerItem);
        runMenu.add(parserItem);
        runMenu.add(semItem);
        runMenu.add(calcItem);
        menuBar.add(runMenu);
        setJMenuBar(menuBar);

        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        mainSplit.setDividerLocation(450);

        sourceCodeArea = new JTextArea();
        sourceCodeArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane leftScroll = new JScrollPane(sourceCodeArea);
        leftScroll.setBorder(BorderFactory.createTitledBorder("源代码"));

        JTabbedPane rightTab = new JTabbedPane();
        tokenTable = new JTable();
        rightTab.addTab("Token 流", new JScrollPane(tokenTable));
        symbolTableArea = new JTextArea();
        rightTab.addTab("符号表", new JScrollPane(symbolTableArea));
        syntaxTreeView = new JTree();
        rightTab.addTab("语法树", new JScrollPane(syntaxTreeView));
        processArea = new JTextArea();
        processArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        rightTab.addTab("分析过程", new JScrollPane(processArea));
        quadrupleArea = new JTextArea();
        quadrupleArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        rightTab.addTab("四元式", new JScrollPane(quadrupleArea));
        rightTab.addTab("计算器", createCalculatorPanel());

        mainSplit.setLeftComponent(leftScroll);
        mainSplit.setRightComponent(rightTab);
        add(mainSplit);

        openItem.addActionListener(e -> openFile());
        saveItem.addActionListener(e -> saveFile());
        lexerItem.addActionListener(e -> doLexicalAnalysis());
        parserItem.addActionListener(e -> doSyntaxAnalysis());
        semItem.addActionListener(e -> doSemanticAnalysis());
        calcItem.addActionListener(e -> doCalculate());
    }

    private JPanel createCalculatorPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        displayField = new JTextField();
        displayField.setEditable(false);
        displayField.setHorizontalAlignment(JTextField.RIGHT);
        displayField.setFont(new Font("微软雅黑", Font.BOLD, 40));
        displayField.setBackground(Color.WHITE);
        displayField.setBorder(BorderFactory.createLineBorder(Color.GRAY, 2));
        displayField.setPreferredSize(new Dimension(0, 100));
        panel.add(displayField, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(5, 4, 8, 8));
        String[] buttonLabels = {
                "7", "8", "9", "/",
                "4", "5", "6", "*",
                "1", "2", "3", "-",
                "0", ".", "(", ")",
                "C", "←", "=", "+"
        };

        expressionBuilder = new StringBuilder();
        resultDisplayed = false;

        for (String label : buttonLabels) {
            JButton btn = new JButton(label);
            btn.setFont(new Font("微软雅黑", Font.BOLD, 25));
            btn.setFocusPainted(false);
            btn.setBorder(BorderFactory.createRaisedBevelBorder());
            if (label.matches("[0-9.]")) {
                btn.setBackground(new Color(240, 240, 240));
            } else if (label.matches("[+\\-*/()]")) {
                btn.setBackground(new Color(255, 204, 102));
            } else if (label.equals("C") || label.equals("←")) {
                btn.setBackground(new Color(255, 102, 102));
            } else if (label.equals("=")) {
                btn.setBackground(new Color(102, 204, 255));
            }
            btn.addActionListener(this::onCalculatorButtonClick);
            buttonPanel.add(btn);
        }

        panel.add(buttonPanel, BorderLayout.CENTER);
        return panel;
    }

    private void onCalculatorButtonClick(ActionEvent e) {
        String cmd = e.getActionCommand();
        String currentExpr = expressionBuilder.toString();

        if (resultDisplayed && !cmd.equals("C") && !cmd.equals("←") && !cmd.equals("=")) {
            expressionBuilder.setLength(0);
            resultDisplayed = false;
            displayField.setText("");
            currentExpr = "";
        }

        switch (cmd) {
            case "C":
                expressionBuilder.setLength(0);
                displayField.setText("");
                resultDisplayed = false;
                break;
            case "←":
                if (expressionBuilder.length() > 0) {
                    expressionBuilder.deleteCharAt(expressionBuilder.length() - 1);
                    displayField.setText(expressionBuilder.toString());
                }
                break;
            case "=":
                currentExpr = expressionBuilder.toString();
                if (currentExpr.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "请输入表达式！", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                try {
                    Lexer lexer = new Lexer(currentExpr);
                    List<Token> tokens = lexer.tokenize(1);   // 此处 tokens 类型为 List<Token>
                    lastTokens = tokens;
                    LRParser parser = new LRParser(tokens);   // 正确
                    parser.setEnableConstantFolding(true);
                    parser.parse();
                    Object result = parser.getResult();
                    String resStr;
                    if (result instanceof BigDecimal) {
                        resStr = ((BigDecimal) result).stripTrailingZeros().toPlainString();
                    } else {
                        resStr = String.valueOf(result);
                    }
                    displayField.setText(currentExpr + " = " + resStr);
                    resultDisplayed = true;
                    sourceCodeArea.setText(currentExpr);
                } catch (Exception ex) {
                    String errMsg = ex.getMessage();
                    if (errMsg == null || errMsg.trim().isEmpty()) {
                        errMsg = "表达式语法错误，仅支持四则运算+括号";
                    }
                    JOptionPane.showMessageDialog(this, "计算错误：" + errMsg, "错误", JOptionPane.ERROR_MESSAGE);
                    resultDisplayed = true;
                }
                break;
            default:
                expressionBuilder.append(cmd);
                displayField.setText(expressionBuilder.toString());
                break;
        }
    }

    private void openFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("文本文件 (*.txt)", "txt"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                StringBuilder content = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    content.append(line).append("\n");
                }
                sourceCodeArea.setText(content.toString());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "读取文件失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void saveFile() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("文本文件 (*.txt)", "txt"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
                bw.write(sourceCodeArea.getText());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "保存文件失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void doLexicalAnalysis() {
        String code = sourceCodeArea.getText().trim();
        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请输入源代码/表达式！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Lexer lexer = new Lexer(code);
            lastTokens = lexer.tokenize();

            DefaultTableModel model = new DefaultTableModel(new String[]{"单词", "种别码", "行号"}, 0);
            for (Token t : lastTokens) {
                model.addRow(new Object[]{t.getLexeme(), t.getKind(), t.getLine()});
            }
            tokenTable.setModel(model);

            StringBuilder sb = new StringBuilder("词法分析完成，共 " + lastTokens.size() + " 个 Token\n\n标识符列表：\n");
            for (Token t : lastTokens) {
                if (t.getKind() == 2) sb.append(t.getLexeme()).append("\n");
            }
            symbolTableArea.setText(sb.toString());
            processArea.setText("");
            quadrupleArea.setText("");
        } catch (Exception ex) {
            String errMsg = ex.getMessage() == null ? "词法识别失败" : ex.getMessage();
            JOptionPane.showMessageDialog(this, "词法分析错误：" + errMsg, "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doSyntaxAnalysis() {
        if (lastTokens == null || lastTokens.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请先进行词法分析！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            LRParser parser = new LRParser(lastTokens);   // 正确
            parser.setEnableConstantFolding(false);
            parser.parse();

            processArea.setText(parser.getLog());

            StringBuilder qStr = new StringBuilder();
            for (Quadruple q : parser.getQuadruples()) {
                qStr.append(q.toString()).append("\n");
            }
            quadrupleArea.setText(qStr.toString());
            symbolTableArea.setText(parser.getSymbolTable().toText());

            SemanticAnalyzer.ASTNode root = parser.getRootNode();
            if (root != null) {
                DefaultMutableTreeNode jRoot = convertToTreeNode(root);
                syntaxTreeView.setModel(new DefaultTreeModel(jRoot));
                expandAllNodes(syntaxTreeView);
            } else {
                syntaxTreeView.setModel(new DefaultTreeModel(new DefaultMutableTreeNode("无语法树")));
            }
            JOptionPane.showMessageDialog(this, "语法分析完成！", "成功", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            String errMsg = ex.getMessage() == null ? "语法匹配失败" : ex.getMessage();
            JOptionPane.showMessageDialog(this, "语法分析错误：" + errMsg, "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doSemanticAnalysis() {
        if (lastTokens == null || lastTokens.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请先进行词法分析！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        doSyntaxAnalysis();
        JOptionPane.showMessageDialog(this, "语义分析完成：\n1. 基于S-属性文法完成属性计算\n2. 符号表已构建\n3. 四元式中间代码生成完毕", "成功", JOptionPane.INFORMATION_MESSAGE);
    }

    private void doCalculate() {
        if (lastTokens == null || lastTokens.isEmpty()) {
            JOptionPane.showMessageDialog(this, "请先进行词法分析！", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            LRParser parser = new LRParser(lastTokens);   // 正确
            parser.setEnableConstantFolding(true);
            parser.parse();
            Object result = parser.getResult();
            String msg;
            if (result instanceof BigDecimal) {
                BigDecimal bd = (BigDecimal) result;
                msg = "常量折叠计算结果：" + bd.stripTrailingZeros().toPlainString();
            } else {
                msg = "表达式包含变量，无法直接求值，已生成四元式";
            }
            JOptionPane.showMessageDialog(this, msg, "计算结果", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            String errMsg = ex.getMessage() == null ? "计算异常" : ex.getMessage();
            JOptionPane.showMessageDialog(this, "计算错误：" + errMsg, "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private DefaultMutableTreeNode convertToTreeNode(SemanticAnalyzer.ASTNode node) {
        DefaultMutableTreeNode treeNode = new DefaultMutableTreeNode(node.name);
        for (SemanticAnalyzer.ASTNode child : node.children) {   // 类型修正
            treeNode.add(convertToTreeNode(child));
        }
        return treeNode;
    }

    private void expandAllNodes(JTree tree) {
        for (int i = 0; i < tree.getRowCount(); i++) {
            tree.expandRow(i);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}