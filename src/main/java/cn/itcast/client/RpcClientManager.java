package cn.itcast.client;

import java.lang.reflect.Proxy;
import java.net.Socket;

import cn.itcast.handler.RpcRequestMessageHandler;
import cn.itcast.handler.RpcResponseMessageHandler;
import cn.itcast.message.RpcMessageRequest;
import cn.itcast.message.RpcMessageTypeResponse;
import cn.itcast.protocol.MessageCodecSharable;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import cn.itcast.protocol.ProcotolFrameDecoder;
import cn.itcast.protocol.SequenceIdGenerator;
import cn.itcast.server.service.HelloService;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import io.netty.util.concurrent.DefaultPromise;
import lombok.Builder.Default;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class RpcClientManager {
    private static Channel channel = null;
    private static final Object LOCK = new Object();
    public static void main(String[] args) {
        HelloService proxyService = getProxyService(HelloService.class);
        System.out.println(proxyService.sayHello("eric"));
        System.out.println(proxyService.sayHello("rr"));
    }

    //创建代理类
    public static <T> T getProxyService(Class<T> serviceClass){
        ClassLoader loader = serviceClass.getClassLoader();
        Class<?>[] interfaces = new Class[]{serviceClass};
        Object o =Proxy.newProxyInstance(loader, interfaces,(proxy,method,args)->{
            //1.将方法调用转换成消息对象
            int sequenceId = SequenceIdGenerator.nextId();
            RpcMessageRequest msg = new RpcMessageRequest(sequenceId,serviceClass.getName(), method.getName(), method.getReturnType(), method.getParameterTypes(),args);
            //2.将消息对象发出
            getChannel().writeAndFlush(msg);

            //3.准备好空PROMISE对象来接受结果
            DefaultPromise<Object> promise = new DefaultPromise<>(getChannel().eventLoop());
            RpcResponseMessageHandler.PROMISES.put(sequenceId,promise);
            promise.await();
            if(promise.isSuccess()){
                return promise.getNow();
            }else{
                throw new Exception(promise.cause());
            }
        });
        return (T) o;
    }
 
    private static Channel getChannel(){
        if(channel == null){
            synchronized(LOCK){
                if(channel == null){
                    initChannel();
                }
            }
        }
        return channel;
    }
    private static void initChannel() {
        NioEventLoopGroup group = new NioEventLoopGroup();
        LoggingHandler loggingHandler = new LoggingHandler(LogLevel.DEBUG);
        MessageCodecSharable messageCodecSharable = new MessageCodecSharable();
        RpcResponseMessageHandler rpcResponsMessageHandler = new RpcResponseMessageHandler();

        Bootstrap bootstrap = new Bootstrap();
        bootstrap.channel(NioSocketChannel.class);
        bootstrap.group(group);
        bootstrap.handler(new ChannelInitializer<SocketChannel>() {
            @Override
            protected void initChannel(SocketChannel ch) throws Exception {
                ch.pipeline().addLast(new ProcotolFrameDecoder());
                ch.pipeline().addLast(loggingHandler);
                ch.pipeline().addLast(messageCodecSharable);
                ch.pipeline().addLast(rpcResponsMessageHandler);
            }
        });
        try {
            channel = bootstrap.connect("localhost",8070).sync().channel();
            channel.closeFuture().addListener(future->{
                group.shutdownGracefully();
            });
        } catch (Exception e) {
            log.error("client error", e);
        }
    }
}
