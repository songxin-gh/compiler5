// Token.java
public class Token {
    private int kind;        // 种别码
    private String lexeme;   // 单词本身
    private int line;        // 所在行号（可选，用于错误报告）

    public Token(int kind, String lexeme, int line) {
        this.kind = kind;
        this.lexeme = lexeme;
        this.line = line;
    }

    public int getKind() { return kind; }
    public String getLexeme() { return lexeme; }
    public int getLine() { return line; }

    @Override
    public String toString() {
        return String.format("(%d, %s)", kind, lexeme);
    }
}