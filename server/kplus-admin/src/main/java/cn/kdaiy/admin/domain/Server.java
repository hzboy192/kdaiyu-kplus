package cn.kdaiy.admin.domain;

import cn.kdaiy.admin.domain.server.Cpu;
import cn.kdaiy.admin.domain.server.Jvm;
import cn.kdaiy.admin.domain.server.Mem;
import cn.kdaiy.admin.domain.server.Sys;
import cn.kdaiy.admin.domain.server.SysFile;
import cn.kdaiy.common.basic.utils.DateUtils;
import cn.kdaiy.common.basic.utils.MathUtils;
import cn.kdaiy.common.boot.utils.ip.IpUtils;
import lombok.Data;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.CentralProcessor.TickType;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.software.os.FileSystem;
import oshi.software.os.OSFileStore;
import oshi.software.os.OperatingSystem;
import oshi.util.Util;

import java.lang.management.ManagementFactory;
import java.util.LinkedList;
import java.util.List;
import java.util.Properties;

/**
 * 服务器相关信息
 */
@Data
public class Server
{
    private static final int OSHI_WAIT_SECOND = 1000;
    
    /**
     * CPU相关信息
     */
    private Cpu cpu = new Cpu();

    /**
     * 內存相关信息
     */
    private Mem mem = new Mem();

    /**
     * JVM相关信息
     */
    private Jvm jvm = new Jvm();

    /**
     * 服务器相关信息
     */
    private Sys sys = new Sys();

    /**
     * 磁盘相关信息
     */
    private List<SysFile> sysFiles = new LinkedList<SysFile>();


    public void copyTo() throws Exception
    {
        SystemInfo si = new SystemInfo();
        HardwareAbstractionLayer hal = si.getHardware();

        setCpuInfo(hal.getProcessor());

        setMemInfo(hal.getMemory());

        setSysInfo();

        setJvmInfo();

        setSysFiles(si.getOperatingSystem());
    }

    /**
     * 设置CPU信息
     */
    private void setCpuInfo(CentralProcessor processor) {
        // CPU信息
        long[] prevTicks = processor.getSystemCpuLoadTicks();
        Util.sleep(OSHI_WAIT_SECOND);
        long[] ticks = processor.getSystemCpuLoadTicks();
        long nice = ticks[TickType.NICE.getIndex()] - prevTicks[TickType.NICE.getIndex()];
        long irq = ticks[TickType.IRQ.getIndex()] - prevTicks[TickType.IRQ.getIndex()];
        long softirq = ticks[TickType.SOFTIRQ.getIndex()] - prevTicks[TickType.SOFTIRQ.getIndex()];
        long steal = ticks[TickType.STEAL.getIndex()] - prevTicks[TickType.STEAL.getIndex()];
        long cSys = ticks[TickType.SYSTEM.getIndex()] - prevTicks[TickType.SYSTEM.getIndex()];
        long user = ticks[TickType.USER.getIndex()] - prevTicks[TickType.USER.getIndex()];
        long iowait = ticks[TickType.IOWAIT.getIndex()] - prevTicks[TickType.IOWAIT.getIndex()];
        long idle = ticks[TickType.IDLE.getIndex()] - prevTicks[TickType.IDLE.getIndex()];
        long totalCpu = user + nice + cSys + idle + iowait + irq + softirq + steal;
        cpu.setCpuNum(processor.getLogicalProcessorCount());
        cpu.setTotal(MathUtils.round(MathUtils.mul(totalCpu * 1.0D, 100D), 2));
        cpu.setSys(MathUtils.round(MathUtils.mul(cSys * 1.0D / totalCpu, 100D), 2));
        cpu.setUsed(MathUtils.round(MathUtils.mul(user * 1.0D / totalCpu, 100D), 2));
        cpu.setWait(MathUtils.round(MathUtils.mul(iowait * 1.0D / totalCpu, 100D), 2));
        cpu.setFree(MathUtils.round(MathUtils.mul(idle * 1.0D / totalCpu, 100D), 2));
    }

    /**
     * 设置内存信息
     */
    private void setMemInfo(GlobalMemory memory)
    {
        mem.setTotal(MathUtils.div(memory.getTotal(), (1024 * 1024 * 1024), 2));
        mem.setUsed(MathUtils.div((memory.getTotal() - memory.getAvailable()), (1024 * 1024 * 1024), 2));
        mem.setFree(MathUtils.div(memory.getAvailable(), (1024 * 1024 * 1024), 2));
        mem.setUsage(MathUtils.mul(MathUtils.div(mem.getUsed(), mem.getTotal(), 4), 100));
    }

    /**
     * 设置服务器信息
     */
    private void setSysInfo()
    {
        Properties props = System.getProperties();
        sys.setComputerName(IpUtils.getHostName());
        sys.setComputerIp(IpUtils.getHostIp());
        sys.setOsName(props.getProperty("os.name"));
        sys.setOsArch(props.getProperty("os.arch"));
        sys.setUserDir(props.getProperty("user.dir"));
    }

    /**
     * 设置Java虚拟机
     */
    private void setJvmInfo()
    {
        Properties props = System.getProperties();
        jvm.setTotal(MathUtils.div(Runtime.getRuntime().totalMemory(), (1024 * 1024), 2));
        jvm.setMax(MathUtils.div(Runtime.getRuntime().maxMemory(), (1024 * 1024), 2));
        jvm.setFree(MathUtils.div(Runtime.getRuntime().freeMemory(), (1024 * 1024), 2));
        jvm.setUsed(jvm.getTotal() - jvm.getFree());
        jvm.setName(ManagementFactory.getRuntimeMXBean().getVmName());
        jvm.setUsage(MathUtils.mul(MathUtils.div(jvm.getTotal() - jvm.getFree(), jvm.getTotal(), 4), 100));
        jvm.setVersion(props.getProperty("java.version"));
        jvm.setHome(props.getProperty("java.home"));
        jvm.setStartTime(DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD_HH_MM_SS, DateUtils.getServerStartDate()));
        jvm.setRunTime(DateUtils.timeDistance(DateUtils.getNowDate(), DateUtils.getServerStartDate()));
        jvm.setInputArgs(ManagementFactory.getRuntimeMXBean().getInputArguments().toString());
    }

    /**
     * 设置磁盘信息
     */
    private void setSysFiles(OperatingSystem os)
    {
        FileSystem fileSystem = os.getFileSystem();
        List<OSFileStore> fsArray = fileSystem.getFileStores();
        for (OSFileStore fs : fsArray)
        {
            long free = fs.getUsableSpace();
            long total = fs.getTotalSpace();
            long used = total - free;
            SysFile sysFile = new SysFile();
            sysFile.setDirName(fs.getMount());
            sysFile.setSysTypeName(fs.getType());
            sysFile.setTypeName(fs.getName());
            sysFile.setTotal(convertFileSize(total));
            sysFile.setFree(convertFileSize(free));
            sysFile.setUsed(convertFileSize(used));
            sysFile.setUsage(MathUtils.mul(MathUtils.div(used, total, 4), 100));
            sysFiles.add(sysFile);
        }
    }

    /**
     * 字节转换
     * 
     * @param size 字节大小
     * @return 转换后值
     */
    public String convertFileSize(long size)
    {
        long kb = 1024;
        long mb = kb * 1024;
        long gb = mb * 1024;
        if (size >= gb)
        {
            return String.format("%.1f GB", (float) size / gb);
        }
        else if (size >= mb)
        {
            float f = (float) size / mb;
            return String.format(f > 100 ? "%.0f MB" : "%.1f MB", f);
        }
        else if (size >= kb)
        {
            float f = (float) size / kb;
            return String.format(f > 100 ? "%.0f KB" : "%.1f KB", f);
        }
        else
        {
            return String.format("%d B", size);
        }
    }
}
