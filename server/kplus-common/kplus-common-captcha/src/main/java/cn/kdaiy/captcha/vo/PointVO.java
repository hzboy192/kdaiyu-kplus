package cn.kdaiy.captcha.vo;

import lombok.Data;

/**
 * 验证坐标点位
 *
 * @author: nnd
 * @date: 2024/10/9 10:01:02
 * @version: v1.0
 */
@Data
public class PointVO {

    private String secretKey;

    public int x;

    public int y;
    
    public PointVO(){
        
    }

    public PointVO(int x, int y, String key) {
        this.x = x;
        this.y = y;
        this.secretKey = key;
    }
}
