import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

public class LRParser {
    // 产生式左部和右部长度（供语义分析器使用）
    public static final String[] PROD_LEFT = {
            "", "E", "E", "E", "T", "T", "T", "F", "F", "F"
    };
    public static final int[] PROD_RIGHT_LEN = {
            0, 3, 3, 1, 3, 3, 1, 1, 1, 3
    };

    // ---------- ACTION 表（完整） ----------
    private static final Map<Integer, Map<String, String>> ACTION = new HashMap<>();
    static {
        Map<String, String> m0 = new HashMap<>();
        m0.put("i", "s4"); m0.put("z", "s5"); m0.put("(", "s6");
        ACTION.put(0, m0);
        Map<String, String> m1 = new HashMap<>();
        m1.put("+", "s7"); m1.put("-", "s8"); m1.put("#", "acc");
        ACTION.put(1, m1);
        Map<String, String> m2 = new HashMap<>();
        m2.put("i", "r3"); m2.put("z", "r3"); m2.put("+", "r3");
        m2.put("-", "r3"); m2.put("*", "s9"); m2.put("/", "s10");
        m2.put(")", "r3"); m2.put("#", "r3");
        ACTION.put(2, m2);
        Map<String, String> m3 = new HashMap<>();
        m3.put("i", "r6"); m3.put("z", "r6"); m3.put("+", "r6");
        m3.put("-", "r6"); m3.put("*", "r6"); m3.put("/", "r6");
        m3.put("(", "r6"); m3.put(")", "r6"); m3.put("#", "r6");
        ACTION.put(3, m3);
        Map<String, String> m4 = new HashMap<>();
        m4.put("i", "r7"); m4.put("z", "r7"); m4.put("+", "r7");
        m4.put("-", "r7"); m4.put("*", "r7"); m4.put("/", "r7");
        m4.put("(", "r7"); m4.put(")", "r7"); m4.put("#", "r7");
        ACTION.put(4, m4);
        Map<String, String> m5 = new HashMap<>();
        m5.put("i", "r8"); m5.put("z", "r8"); m5.put("+", "r8");
        m5.put("-", "r8"); m5.put("*", "r8"); m5.put("/", "r8");
        m5.put("(", "r8"); m5.put(")", "r8"); m5.put("#", "r8");
        ACTION.put(5, m5);
        Map<String, String> m6 = new HashMap<>();
        m6.put("i", "s4"); m6.put("z", "s5"); m6.put("(", "s6");
        ACTION.put(6, m6);
        Map<String, String> m7 = new HashMap<>();
        m7.put("i", "s4"); m7.put("z", "s5"); m7.put("(", "s6");
        ACTION.put(7, m7);
        Map<String, String> m8 = new HashMap<>();
        m8.put("i", "s4"); m8.put("z", "s5"); m8.put("(", "s6");
        ACTION.put(8, m8);
        Map<String, String> m9 = new HashMap<>();
        m9.put("i", "s4"); m9.put("z", "s5"); m9.put("(", "s6");
        ACTION.put(9, m9);
        Map<String, String> m10 = new HashMap<>();
        m10.put("i", "s4"); m10.put("z", "s5"); m10.put("(", "s6");
        ACTION.put(10, m10);
        Map<String, String> m11 = new HashMap<>();
        m11.put("+", "s7"); m11.put("-", "s8"); m11.put(")", "s16");
        ACTION.put(11, m11);
        Map<String, String> m12 = new HashMap<>();
        m12.put("i", "r1"); m12.put("z", "r1"); m12.put("+", "r1");
        m12.put("-", "r1"); m12.put("*", "s9"); m12.put("/", "s10");
        m12.put(")", "r1"); m12.put("#", "r1");
        ACTION.put(12, m12);
        Map<String, String> m13 = new HashMap<>();
        m13.put("i", "r2"); m13.put("z", "r2"); m13.put("+", "r2");
        m13.put("-", "r2"); m13.put("*", "s9"); m13.put("/", "s10");
        m13.put(")", "r2"); m13.put("#", "r2");
        ACTION.put(13, m13);
        Map<String, String> m14 = new HashMap<>();
        m14.put("i", "r4"); m14.put("z", "r4"); m14.put("+", "r4");
        m14.put("-", "r4"); m14.put("*", "r4"); m14.put("/", "r4");
        m14.put("(", "r4"); m14.put(")", "r4");
        m14.put("#", "r4");
        ACTION.put(14, m14);
        Map<String, String> m15 = new HashMap<>();
        m15.put("i", "r5"); m15.put("z", "r5"); m15.put("+", "r5");
        m15.put("-", "r5");
        m15.put("*", "r5"); m15.put("/", "r5");
        m15.put("(", "r5"); m15.put(")", "r5");
        m15.put("#", "r5");
        ACTION.put(15, m15);
        Map<String, String> m16 = new HashMap<>();
        m16.put("i", "r9"); m16.put("z", "r9"); m16.put("+", "r9");
        m16.put("-", "r9"); m16.put("*", "r9"); m16.put("/", "r9");
        m16.put("(", "r9"); m16.put(")", "r9");
        m16.put("#", "r9");
        ACTION.put(16, m16);
    }

    // ---------- GOTO 表（完整） ----------
    private static final Map<Integer, Map<String, Integer>> GOTO = new HashMap<>();
    static {
        Map<String, Integer> g0 = new HashMap<>();
        g0.put("E", 1); g0.put("T", 2); g0.put("F", 3);
        GOTO.put(0, g0);
        Map<String, Integer> g6 = new HashMap<>();
        g6.put("E", 11); g6.put("T", 2); g6.put("F", 3);
        GOTO.put(6, g6);
        Map<String, Integer> g7 = new HashMap<>();
        g7.put("T", 12); g7.put("F", 3);
        GOTO.put(7, g7);
        Map<String, Integer> g8 = new HashMap<>();
        g8.put("T", 13); g8.put("F", 3);
        GOTO.put(8, g8);
        Map<String, Integer> g9 = new HashMap<>();
        g9.put("F", 14);
        GOTO.put(9, g9);
        Map<String, Integer> g10 = new HashMap<>();
        g10.put("F", 15);
        GOTO.put(10, g10);
    }

    // ---------- 成员变量 ----------
    private List<Token> tokens;
    private int ip;
    private Stack<Integer> stateStack;
    private SemanticAnalyzer semanticAnalyzer; // 独立的语义分析器
    private StringBuilder log;                 // 语法分析日志（成员变量）

    public LRParser(List<Token> tokens) {
        this.tokens = tokens;
        this.ip = 0;
        this.stateStack = new Stack<>();
        this.semanticAnalyzer = new SemanticAnalyzer();
        this.log = new StringBuilder();          // ✅ 初始化日志
    }

    public void setEnableConstantFolding(boolean enable) {
        semanticAnalyzer.setEnableConstantFolding(enable);
    }

    // Token → 终结符
    private String getTerminal(Token t) {
        int kind = t.getKind();
        String lex = t.getLexeme();
        if (kind == 2) return "i";
        if (kind == 3) return "z";
        if (lex.equals("+")) return "+";
        if (lex.equals("-")) return "-";
        if (lex.equals("*")) return "*";
        if (lex.equals("/")) return "/";
        if (lex.equals("(")) return "(";
        if (lex.equals(")")) return ")";
        if (lex.equals("#") || lex.equals("$")) return "#";
        throw new RuntimeException("未知终结符:" + lex);
    }

    // 主分析过程
    public void parse() {
        stateStack.push(0);
        log.append(String.format("%-6s %-18s %-35s %-30s %s\n",
                "step", "stateStack", "attrStack(属性值)", "remainingInput", "action"));
        int step = 1;

        while (true) {
            Token cur = (ip < tokens.size()) ? tokens.get(ip) : new Token(0, "#", -1);
            String a = getTerminal(cur);
            int state = stateStack.peek();
            Map<String, String> actMap = ACTION.get(state);
            if (actMap == null) {
                throw new RuntimeException("语法错误: 状态 " + state + " 无动作定义");
            }
            String action = actMap.get(a);
            if (action == null) {
                throw new RuntimeException("语法错误: 状态 " + state + " 遇到终结符[" + a + "]");
            }

            // 打印分析步骤（属性栈从语义分析器获取）
            StringBuilder stateStr = new StringBuilder();
            for (int s : stateStack) stateStr.append(s).append(" ");
            String attrStr = attrStackToString();
            String remain = remainingInputString();
            log.append(String.format("%-6d %-18s %-35s %-30s %s\n",
                    step++, stateStr.toString(), attrStr, remain, action));

            if (action.equals("acc")) {
                log.append("分析成功！\n");
                break;
            }

            if (action.startsWith("s")) {  // 移进
                int nextState = Integer.parseInt(action.substring(1));
                int curLine = cur.getLine();
                SemanticAnalyzer.Attribute attr;
                if (cur.getKind() == 3) {
                    attr = new SemanticAnalyzer.Attribute(new java.math.BigDecimal(cur.getLexeme()), curLine);
                } else if (cur.getKind() == 2) {
                    attr = new SemanticAnalyzer.Attribute(cur.getLexeme(), SemanticAnalyzer.Attribute.AttrType.ID, curLine);
                } else {
                    attr = new SemanticAnalyzer.Attribute(cur.getLexeme(), SemanticAnalyzer.Attribute.AttrType.OP, curLine);
                }
                semanticAnalyzer.getAttrStack().push(attr);
                semanticAnalyzer.getNodeStack().push(new SemanticAnalyzer.ASTNode(cur.getLexeme()));
                stateStack.push(nextState);
                ip++;
            } else if (action.startsWith("r")) {  // 归约
                int prodNum = Integer.parseInt(action.substring(1));
                int len = PROD_RIGHT_LEN[prodNum];
                // 弹出右部属性
                SemanticAnalyzer.Attribute[] rightAttrs = new SemanticAnalyzer.Attribute[len];
                for (int i = len - 1; i >= 0; i--) {
                    rightAttrs[i] = semanticAnalyzer.getAttrStack().pop();
                }
                SemanticAnalyzer.ASTNode[] rightNodes = new SemanticAnalyzer.ASTNode[len];
                for (int i = len - 1; i >= 0; i--) {
                    rightNodes[i] = semanticAnalyzer.getNodeStack().pop();
                }
                // 弹出状态
                for (int i = 0; i < len; i++) stateStack.pop();
                String left = PROD_LEFT[prodNum];
                int topState = stateStack.peek();
                int nextState = GOTO.get(topState).get(left);
                stateStack.push(nextState);
                // 调用语义动作
                SemanticAnalyzer.Attribute newAttr = semanticAnalyzer.semanticAction(prodNum, rightAttrs, rightNodes);
                semanticAnalyzer.getAttrStack().push(newAttr);
            }
        }
    }

    // 辅助：属性栈字符串
    private String attrStackToString() {
        StringBuilder sb = new StringBuilder();
        for (SemanticAnalyzer.Attribute a : semanticAnalyzer.getAttrStack()) {
            sb.append(a.getAttrText()).append(" ");
        }
        return sb.toString();
    }

    // 辅助：剩余输入字符串
    private String remainingInputString() {
        StringBuilder sb = new StringBuilder();
        for (int i = ip; i < tokens.size(); i++) {
            Token t = tokens.get(i);
            String term = getTerminal(t);
            if (term.equals("i") || term.equals("z")) sb.append(t.getLexeme());
            else sb.append(term);
            sb.append(" ");
        }
        sb.append("#");
        return sb.toString();
    }

    // ---------- 对外接口（委派给语义分析器） ----------
    public java.util.ArrayList<Quadruple> getQuadruples() {
        return semanticAnalyzer.getQuadruples();
    }

    public String getLog() {
        // 合并语法分析日志和语义分析日志
        return log.toString() + "\n" + semanticAnalyzer.getLog();
    }

    public SymbolTable getSymbolTable() {
        return semanticAnalyzer.getSymbolTable();
    }

    public SemanticAnalyzer.ASTNode getRootNode() {
        return semanticAnalyzer.getNodeStack().isEmpty() ? null : semanticAnalyzer.getNodeStack().peek();
    }

    public Object getResult() {
        return semanticAnalyzer.getResult();
    }
}