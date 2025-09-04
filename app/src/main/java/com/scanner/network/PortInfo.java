package com.scanner.network;

public class PortInfo {
    private int port;
    private String serviceName;
    private String description;
    private String category;
    
    public PortInfo(int port, String serviceName, String description, String category) {
        this.port = port;
        this.serviceName = serviceName;
        this.description = description;
        this.category = category;
    }
    
    public int getPort() {
        return port;
    }
    
    public String getServiceName() {
        return serviceName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public String getCategory() {
        return category;
    }
    
    // 获取所有常用端口信息
    public static PortInfo[] getAllPorts() {
        return new PortInfo[]{
            new PortInfo(21, "FTP", "文件传输协议 - 用于文件上传下载", "文件传输"),
            new PortInfo(22, "SSH", "安全外壳协议 - 远程安全登录和管理", "远程访问"),
            new PortInfo(23, "Telnet", "远程登录协议 - 不安全的远程访问", "远程访问"),
            new PortInfo(25, "SMTP", "简单邮件传输协议 - 发送邮件", "邮件服务"),
            new PortInfo(53, "DNS", "域名系统 - 域名解析服务", "网络服务"),
            new PortInfo(80, "HTTP", "超文本传输协议 - 网页浏览", "Web服务"),
            new PortInfo(110, "POP3", "邮局协议版本3 - 接收邮件", "邮件服务"),
            new PortInfo(135, "RPC", "远程过程调用 - Windows系统服务", "系统服务"),
            new PortInfo(139, "NetBIOS", "网络基本输入输出系统 - Windows文件共享", "文件共享"),
            new PortInfo(143, "IMAP", "互联网消息访问协议 - 邮件访问", "邮件服务"),
            new PortInfo(443, "HTTPS", "安全超文本传输协议 - 加密网页浏览", "Web服务"),
            new PortInfo(445, "SMB", "服务器消息块协议 - Windows文件和打印共享", "文件共享"),
            new PortInfo(993, "IMAPS", "安全IMAP - 加密邮件访问", "邮件服务"),
            new PortInfo(995, "POP3S", "安全POP3 - 加密邮件接收", "邮件服务"),
            new PortInfo(1433, "MSSQL", "Microsoft SQL Server数据库", "数据库"),
            new PortInfo(1521, "Oracle", "Oracle数据库监听器", "数据库"),
            new PortInfo(3306, "MySQL", "MySQL数据库服务", "数据库"),
            new PortInfo(3389, "RDP", "远程桌面协议 - Windows远程桌面", "远程访问"),
            new PortInfo(5000, "UPnP", "通用即插即用 - 设备发现", "网络服务"),
            new PortInfo(5432, "PostgreSQL", "PostgreSQL数据库服务", "数据库"),
            new PortInfo(5900, "VNC", "虚拟网络计算 - 远程桌面控制", "远程访问"),
            new PortInfo(6379, "Redis", "Redis内存数据库", "数据库"),
            new PortInfo(8000, "HTTP-Dev", "开发服务器常用端口", "开发工具"),
            new PortInfo(8080, "HTTP-Alt", "HTTP替代端口 - 常用于Web应用", "Web服务"),
            new PortInfo(8443, "HTTPS-Alt", "HTTPS替代端口 - 加密Web应用", "Web服务"),
            new PortInfo(9000, "SonarQube", "代码质量管理平台", "开发工具"),
            new PortInfo(27017, "MongoDB", "MongoDB NoSQL数据库", "数据库")
        };
    }
    
    public static PortInfo getPortInfo(int port) {
        for (PortInfo portInfo : getAllPorts()) {
            if (portInfo.getPort() == port) {
                return portInfo;
            }
        }
        return new PortInfo(port, "Unknown", "未知服务", "其他");
    }
}