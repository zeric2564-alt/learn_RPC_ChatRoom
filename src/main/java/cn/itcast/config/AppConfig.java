package cn.itcast.config;

import java.io.InputStream;
import java.util.Properties;

import cn.itcast.protocol.Serialize;

public class AppConfig {
    private static final Properties properties = new Properties();
    
    static {
        try (InputStream in = AppConfig.class.getResourceAsStream("/application.properties")) {
            if (in != null) {
                properties.load(in);
                System.out.println("配置文件加载成功，包含 " + properties.size() + " 个配置项");
            } else {
                System.err.println("警告: 未找到配置文件 application.properties，使用默认配置");
            }
        } catch (Exception e) {
            System.err.println("加载配置文件失败: " + e.getMessage());
            // 不要抛出异常，让程序继续运行使用默认配置
        }
    }
    
    public static Serialize.Algorithm getSerializerAlgorithm() {
        String value = properties.getProperty("serialization.algorithm");
        System.out.println("读取配置 serialization.algorithm: " + value);
        
        if (value == null || value.trim().isEmpty()) {
            return Serialize.Algorithm.JAVA;  // 默认值
        }
        
        try {
            return Serialize.Algorithm.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            System.err.println("无效的序列化算法配置: " + value + "，使用默认值 JAVA");
            return Serialize.Algorithm.JAVA;
        }
    }
}