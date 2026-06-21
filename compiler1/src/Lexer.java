import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Lexer {
    private String source;
    private int pos;
    private int line;
    private List<Token> tokens;
    private static final Map<String, Integer> keywords = new HashMap<>();
    static {
        String[] kw = {"if", "int", "while", "do", "else", "return", "continue"};
        for (String k : kw) keywords.put(k, 1);
    }
    public Lexer(String source) {
        this.source = source;
        this.pos = 0;
        this.line = 1;
    }
    // 原有无参方法，兼容所有旧调用
    public List<Token> tokenize() {
        return tokenize(1);
    }
    // 新增重载：自定义初始行号（计算器调用）
    public List<Token> tokenize(int defaultLine) {
        this.pos = 0;
        this.line = defaultLine;
        this.tokens = new ArrayList<>();
        while (pos < source.length()) {
            char ch = source.charAt(pos);
            if (ch == ' ' || ch == '\t' || ch == '\r') { pos++; continue; }
            if (ch == '\n') { line++; pos++; continue; }
            // 单行注释 //
            if (ch == '/' && pos + 1 < source.length() && source.charAt(pos + 1) == '/') {
                while (pos < source.length() && source.charAt(pos) != '\n') pos++;
                continue;
            }
            if (Character.isLetter(ch)) {
                readIdentifierOrKeyword();
                continue;
            }
            if (Character.isDigit(ch) || ch == '.') {
                readNumber();
                continue;
            }
            if (isOperatorOrDelimiter(ch)) {
                readOperatorOrDelimiter();
                continue;
            }
            throw new RuntimeException("第 " + line + " 行: 非法字符 '" + ch + "'");
        }
        // 末尾自动追加结束符#
        tokens.add(new Token(0, "#", line));
        return tokens;
    }
    private void readIdentifierOrKeyword() {
        int start = pos;
        while (pos < source.length() && Character.isLetterOrDigit(source.charAt(pos))) pos++;
        String word = source.substring(start, pos);
        Integer kind = keywords.get(word);
        tokens.add(new Token(kind == null ? 2 : 1, word, line));
    }
    private void readNumber() {
        int start = pos;
        boolean hasDot = false;
        if (pos < source.length() && source.charAt(pos) == '.') {
            hasDot = true;
            pos++;
        }
        while (pos < source.length()) {
            char c = source.charAt(pos);
            if (Character.isDigit(c)) {
                pos++;
            } else if (c == '.') {
                if (hasDot) {
                    throw new RuntimeException("第 " + line + " 行: 数字格式错误，多个小数点");
                }
                hasDot = true;
                pos++;
            } else {
                break;
            }
        }
        if (hasDot && (pos == start + 1 || source.charAt(pos - 1) == '.')) {
            throw new RuntimeException("第 " + line + " 行: 小数点后必须跟数字");
        }
        if (pos < source.length() && Character.isLetter(source.charAt(pos))) {
            throw new RuntimeException("第 " + line + " 行: 数字后不能直接跟字母 '" + source.charAt(pos) + "'");
        }
        tokens.add(new Token(3, source.substring(start, pos), line));
    }
    private void readOperatorOrDelimiter() {
        char ch = source.charAt(pos);
        if (pos + 1 < source.length()) {
            String two = source.substring(pos, pos + 2);
            if (two.equals("<=") || two.equals(">=") || two.equals("!=")) {
                pos += 2;
                tokens.add(new Token(4, two, line));
                return;
            }
        }
        pos++;
        int kind = (ch == ',' || ch == ';' || ch == '{' || ch == '}' || ch == '(' || ch == ')') ? 5 : 4;
        tokens.add(new Token(kind, String.valueOf(ch), line));
    }
    private boolean isOperatorOrDelimiter(char ch) {
        return "+-*/=><,;{}()!".indexOf(ch) != -1;
    }
}