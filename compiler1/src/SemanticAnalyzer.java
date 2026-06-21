import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Stack;

public class SemanticAnalyzer {
    // 属性定义（与原来相同）
    public static class Attribute {
        public enum AttrType { VALUE, ID, TEMP, OP }
        public AttrType type;
        public BigDecimal numVal;
        public String strVal;
        public int lineNo;

        public Attribute(BigDecimal val, int line) {
            this.type = AttrType.VALUE;
            this.numVal = val;
            this.strVal = "";
            this.lineNo = line;
        }
        public Attribute(String s, AttrType t, int line) {
            this.type = t;
            this.strVal = s;
            this.numVal = BigDecimal.ZERO;
            this.lineNo = line;
        }
        public String getAttrText() {
            switch (type) {
                case VALUE: return numVal.stripTrailingZeros().toPlainString();
                case ID:
                case TEMP: return strVal;
                default: return "";
            }
        }
    }

    // 语法树节点
    public static class ASTNode {
        public String name;
        public ArrayList<ASTNode> children = new ArrayList<>();
        public ASTNode(String name) { this.name = name; }
        public void addChild(ASTNode child) { children.add(child); }
    }

    // 产生式左部和右部长度（与LRParser共享）
    private static final String[] PROD_LEFT = {
            "", "E", "E", "E", "T", "T", "T", "F", "F", "F"
    };
    private static final int[] PROD_RIGHT_LEN = {
            0, 3, 3, 1, 3, 3, 1, 1, 1, 3
    };

    // 语义分析数据结构
    private Stack<Attribute> attrStack = new Stack<>();
    private Stack<ASTNode> nodeStack = new Stack<>();
    private ArrayList<Quadruple> quadruples = new ArrayList<>();
    private SymbolTable symbolTable = new SymbolTable();
    private int tempCounter = 1;
    private StringBuilder log = new StringBuilder();
    private boolean enableConstantFolding = true;
    private static final MathContext MATH_CONTEXT = new MathContext(10, RoundingMode.HALF_UP);

    public void setEnableConstantFolding(boolean enable) {
        this.enableConstantFolding = enable;
    }

    public Stack<Attribute> getAttrStack() { return attrStack; }
    public Stack<ASTNode> getNodeStack() { return nodeStack; }
    public ArrayList<Quadruple> getQuadruples() { return quadruples; }
    public SymbolTable getSymbolTable() { return symbolTable; }
    public String getLog() { return log.toString(); }
    public Object getResult() {
        if (!attrStack.isEmpty()) {
            Attribute attr = attrStack.peek();
            if (attr.type == Attribute.AttrType.VALUE) return attr.numVal;
            else return attr.strVal;
        }
        return null;
    }

    // 执行语义动作（供LRParser调用）
    public Attribute semanticAction(int prodNum, Attribute[] rightAttrs, ASTNode[] rightNodes) {
        // 构建AST父节点
        ASTNode parent = new ASTNode(PROD_LEFT[prodNum]);
        for (ASTNode child : rightNodes) if (child != null) parent.addChild(child);
        nodeStack.push(parent);

        switch (prodNum) {
            case 1: // E->E+T
                log.append("【属性文法规则】E.val = E₁.val + T.val\n");
                Attribute e1Add = rightAttrs[0];
                Attribute tAdd = rightAttrs[2];
                log.append(String.format("E₁属性：%s  T属性：%s\n", e1Add.getAttrText(), tAdd.getAttrText()));
                if (enableConstantFolding && e1Add.type == Attribute.AttrType.VALUE && tAdd.type == Attribute.AttrType.VALUE) {
                    BigDecimal res = e1Add.numVal.add(tAdd.numVal);
                    log.append("常量折叠，E新属性：" + res.stripTrailingZeros().toPlainString() + "\n\n");
                    return new Attribute(res, e1Add.lineNo);
                } else {
                    String temp = "t" + tempCounter++;
                    quadruples.add(new Quadruple("+", e1Add.getAttrText(), tAdd.getAttrText(), temp));
                    log.append("生成四元式，E属性=" + temp + "\n\n");
                    return new Attribute(temp, Attribute.AttrType.TEMP, e1Add.lineNo);
                }
            case 2: // E->E-T
                log.append("【属性文法规则】E.val = E₁.val - T.val\n");
                Attribute e1Sub = rightAttrs[0];
                Attribute tSub = rightAttrs[2];
                log.append(String.format("E₁属性：%s  T属性：%s\n", e1Sub.getAttrText(), tSub.getAttrText()));
                if (enableConstantFolding && e1Sub.type == Attribute.AttrType.VALUE && tSub.type == Attribute.AttrType.VALUE) {
                    BigDecimal res = e1Sub.numVal.subtract(tSub.numVal);
                    log.append("常量折叠，E新属性：" + res.stripTrailingZeros().toPlainString() + "\n\n");
                    return new Attribute(res, e1Sub.lineNo);
                } else {
                    String temp = "t" + tempCounter++;
                    quadruples.add(new Quadruple("-", e1Sub.getAttrText(), tSub.getAttrText(), temp));
                    log.append("生成四元式，E属性=" + temp + "\n\n");
                    return new Attribute(temp, Attribute.AttrType.TEMP, e1Sub.lineNo);
                }
            case 3: // E->T
                log.append("【属性文法规则】E.val = T.val\n");
                Attribute t3 = rightAttrs[0];
                log.append("复制T属性：" + t3.getAttrText() + "\n\n");
                return t3;
            case 4: // T->T*F
                log.append("【属性文法规则】T.val = T₁.val * F.val\n");
                Attribute t1Mul = rightAttrs[0];
                Attribute fMul = rightAttrs[2];
                log.append(String.format("T₁属性：%s  F属性：%s\n", t1Mul.getAttrText(), fMul.getAttrText()));
                if (enableConstantFolding && t1Mul.type == Attribute.AttrType.VALUE && fMul.type == Attribute.AttrType.VALUE) {
                    BigDecimal res = t1Mul.numVal.multiply(fMul.numVal);
                    log.append("常量折叠，T新属性：" + res.stripTrailingZeros().toPlainString() + "\n\n");
                    return new Attribute(res, t1Mul.lineNo);
                } else {
                    String temp = "t" + tempCounter++;
                    quadruples.add(new Quadruple("*", t1Mul.getAttrText(), fMul.getAttrText(), temp));
                    log.append("生成四元式，T属性=" + temp + "\n\n");
                    return new Attribute(temp, Attribute.AttrType.TEMP, t1Mul.lineNo);
                }
            case 5: // T->T/F
                log.append("【属性文法规则】T.val = T₁.val / F.val\n");
                Attribute t1Div = rightAttrs[0];
                Attribute fDiv = rightAttrs[2];
                log.append(String.format("T₁属性：%s  F属性：%s\n", t1Div.getAttrText(), fDiv.getAttrText()));
                if (enableConstantFolding && t1Div.type == Attribute.AttrType.VALUE && fDiv.type == Attribute.AttrType.VALUE) {
                    if (fDiv.numVal.compareTo(BigDecimal.ZERO) == 0) throw new RuntimeException("除零错误");
                    BigDecimal res = t1Div.numVal.divide(fDiv.numVal, MATH_CONTEXT);
                    log.append("常量折叠，T新属性：" + res.stripTrailingZeros().toPlainString() + "\n\n");
                    return new Attribute(res, t1Div.lineNo);
                } else {
                    String temp = "t" + tempCounter++;
                    quadruples.add(new Quadruple("/", t1Div.getAttrText(), fDiv.getAttrText(), temp));
                    log.append("生成四元式，T属性=" + temp + "\n\n");
                    return new Attribute(temp, Attribute.AttrType.TEMP, t1Div.lineNo);
                }
            case 6: // T->F
                log.append("【属性文法规则】T.val = F.val\n");
                Attribute f6 = rightAttrs[0];
                log.append("复制F属性：" + f6.getAttrText() + "\n\n");
                return f6;
            case 7: // F->i
                log.append("【属性文法规则】F.val = i.标识符名，录入符号表\n");
                Attribute idAttr = rightAttrs[0];
                int realLine = idAttr.lineNo;
                symbolTable.addSymbol(idAttr.strVal, "double", realLine);
                log.append("标识符" + idAttr.strVal + " 行号:" + realLine + " F属性:" + idAttr.strVal + "\n\n");
                return idAttr;
            case 8: // F->z
                log.append("【属性文法规则】F.val = z.数字常量\n");
                Attribute numAttr = rightAttrs[0];
                log.append("数字属性：" + numAttr.getAttrText() + "\n\n");
                return numAttr;
            case 9: // F->(E)
                log.append("【属性文法规则】F.val = E.val\n");
                Attribute e9 = rightAttrs[1];
                log.append("复制E属性：" + e9.getAttrText() + "\n\n");
                return e9;
            default:
                return new Attribute("", Attribute.AttrType.OP, 0);
        }
    }
}