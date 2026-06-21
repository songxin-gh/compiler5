import java.math.BigDecimal;
// 文法符号属性：综合属性载体
public class Attribute {
    // 属性类型：数值/变量名/临时变量
    public enum AttrType { VALUE, ID, TEMP }
    public AttrType type;
    // 数值属性（数字常量折叠用）
    public BigDecimal numVal;
    // 标识符/临时变量名字符串
    public String strVal;

    // 数字属性构造
    public Attribute(BigDecimal val) {
        this.type = AttrType.VALUE;
        this.numVal = val;
    }
    // 标识符/临时变量构造
    public Attribute(String s, AttrType t) {
        this.type = t;
        this.strVal = s;
    }
    // 获取属性对外字符串（打印分析日志用）
    public String getAttrText() {
        switch(type) {
            case VALUE: return numVal.stripTrailingZeros().toPlainString();
            case ID: return strVal;
            case TEMP: return strVal;
            default: return "";
        }
    }
}