package cn.kdaiy.common.basic.vo;

/**
 * 数据项目
 *
 * @author: Francis
 * @date: 2025/6/7 09:57:05
 * @version: v1.0
 */
public class DataItem implements java.io.Serializable {
    
    private static final long serialVersionUID = 39128729837234234L;
    
    private Integer key;
    
    private String label;
    
    private String value;

    public DataItem() {
    }

    public DataItem(Integer key, String label) {
        this.key = key;
        this.label = label;
    }

    public DataItem(String label, String value) {
        this.label = label;
        this.value = value;
    }

    public DataItem(Integer key, String label, String value) {
        this.key = key;
        this.label = label;
        this.value = value;
    }

    public Integer getKey() {
        return key;
    }

    public void setKey(Integer key) {
        this.key = key;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }
}
