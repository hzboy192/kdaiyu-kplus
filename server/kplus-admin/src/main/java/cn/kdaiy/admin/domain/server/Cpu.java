package cn.kdaiy.admin.domain.server;


import lombok.Data;

/**
 * CPU相关信息
 */
@Data
public class Cpu
{
    /**
     * 核心数
     */
    private int cpuNum;

    /**
     * CPU总的使用率
     */
    private double total;

    /**
     * CPU系统使用率
     */
    private double sys;

    /**
     * CPU用户使用率
     */
    private double used;

    /**
     * CPU当前等待率
     */
    private double wait;

    /**
     * CPU当前空闲率
     */
    private double free;

    // public void setCpuNum(int cpuNum) {
    //     this.cpuNum = cpuNum;
    // }
    //
    // public void setTotal(double total) {
    //     this.total = total;
    // }
    //
    // public void setSys(double sys) {
    //     this.sys = sys;
    // }
    //
    // public void setUsed(double used) {
    //     this.used = used;
    // }
    //
    // public void setWait(double wait) {
    //     this.wait = wait;
    // }
    //
    // public void setFree(double free) {
    //     this.free = free;
    // }
    //
    // @JSONField
    // public double getTotal() {
    //     return MathUtils.round(MathUtils.mul(total, 100), 2);
    // }
    //
    // @JSONField
    // public double getSys()
    // {
    //     return MathUtils.round(MathUtils.mul(sys / total, 100), 2);
    // }
    //
    // @JSONField
    // public double getUsed()
    // {
    //     return MathUtils.round(MathUtils.mul(used / total, 100), 2);
    // }
    //
    // @JSONField
    // public double getWait()
    // {
    //     return MathUtils.round(MathUtils.mul(wait / total, 100), 2);
    // }
    //
    // @JSONField
    // public double getFree()
    // {
    //     return MathUtils.round(MathUtils.mul(free / total, 100), 2);
    // }

}
