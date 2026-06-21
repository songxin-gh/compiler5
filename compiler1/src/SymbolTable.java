// SymbolTable.java
import java.util.*;

public class SymbolTable {
    private Map<String, Symbol> table = new HashMap<>();

    // 添加符号，若已存在则忽略（只记录第一次）
    public void addSymbol(String name, String type, int line) {
        if (!table.containsKey(name)) {
            table.put(name, new Symbol(name, type, line));
        }
    }

    public Symbol getSymbol(String name) {
        return table.get(name);
    }

    public boolean contains(String name) {
        return table.containsKey(name);
    }

    public Collection<Symbol> getAllSymbols() {
        return table.values();
    }

    // 生成可读的表格文本
    public String toText() {
        StringBuilder sb = new StringBuilder();
        sb.append("符号表：\n");
        sb.append("--------------------------------\n");
        sb.append(String.format("%-10s %-10s %s\n", "名称", "类型", "行号"));
        for (Symbol s : getAllSymbols()) {
            sb.append(String.format("%-10s %-10s %d\n", s.getName(), s.getType(), s.getLine()));
        }
        return sb.toString();
    }
}