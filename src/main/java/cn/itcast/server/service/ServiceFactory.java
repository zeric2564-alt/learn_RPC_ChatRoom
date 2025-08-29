package cn.itcast.server.service;

public class ServiceFactory {
    
    // 约定：实现类名 = 接口名 + "Impl"
    public static Object getService(String interfaceName) throws Exception {
        String implClassName = interfaceName + "Impl";
        Class<?> implClass = Class.forName(implClassName);
        return implClass.newInstance();
    }
}