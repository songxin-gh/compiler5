// Symbol.java
public class Symbol {
    private String name;
    private String type;   // 例如 "int"
    private int line;      // 定义或首次出现的行号

    public Symbol(String name, String type, int line) {
        this.name = name;
        this.type = type;
        this.line = line;
    }

    public String getName() { return name; }
    public String getType() { return type; }
    public int getLine() { return line; }
    public void setType(String type) { this.type = type; }
    public String toString() {
        return name + " : " + type + " (行 " + line + ")";
    }
}