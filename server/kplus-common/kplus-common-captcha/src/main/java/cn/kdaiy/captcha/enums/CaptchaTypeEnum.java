package cn.kdaiy.captcha.enums;

/**
 * @author: Penghao
 * @date: 2024/10/9 10:13:08
 * @version: v1.0
 */
public enum CaptchaTypeEnum {

    /**
     * 旋转拼图.
     */
    ROTATEPUZZLE("rotatePuzzle","旋转拼图"),
    /**
     * 滑块拼图
     */
    BLOCKPUZZLE("blockPuzzle","滑块拼图"),
    /**
     * 文字点选.
     */
    CLICKWORD("clickWord","文字点选"),
    /**
     * 默认.
     */
    DEFAULT("default","默认");

    private String codeValue;
    private String codeDesc;

    CaptchaTypeEnum(String codeValue, String codeDesc) {
        this.codeValue = codeValue;
        this.codeDesc = codeDesc;
    }

    public String getCodeValue() {
        return this.codeValue;
    }

    public String getCodeDesc(){ return this.codeDesc;}

    //根据codeValue获取枚举
    public static CaptchaTypeEnum parseFromCodeValue(String codeValue){
        for (CaptchaTypeEnum e : CaptchaTypeEnum.values()){
            if(e.codeValue.equals(codeValue)){ return e;}
        }
        return null;
    }

    //验证codeValue是否有效
    public static boolean validateCodeValue(String codeValue){ return parseFromCodeValue(codeValue)!=null;}

    //列出所有值字符串
    public static String getString(){
        StringBuilder buffer = new StringBuilder();
        for (CaptchaTypeEnum e : CaptchaTypeEnum.values()){
            buffer.append(e.codeValue).append("--").append(e.getCodeDesc()).append(", ");
        }
        buffer.deleteCharAt(buffer.lastIndexOf(","));
        return buffer.toString().trim();
    }
}
