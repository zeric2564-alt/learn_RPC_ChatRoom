package cn.itcast.client;

import java.net.Socket;

import cn.itcast.handler.RpcResponseMessageHandler;
import cn.itcast.message.RpcMessageRequest;
import cn.itcast.protocol.MessageCodecSharable;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import cn.itcast.protocol.ProcotolFrameDecoder;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class RpcClient {
    public static void main(String[] args) {
        NioEventLoopGroup group = new NioEventLoopGroup();
        LoggingHandler loggingHandler = new LoggingHandler(LogLevel.DEBUG);
        MessageCodecSharable messageCodecSharable = new MessageCodecSharable();
        RpcResponseMessageHandler rpcResponsMessageHandler = new RpcResponseMessageHandler();

        try {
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
            Channel channel = bootstrap.connect("localhost",8070).sync().channel();
            ChannelFuture future = channel.writeAndFlush(new RpcMessageRequest(
                            "cn.itcast.server.service.HelloService", 
                            "sayHello", String.class, new Class[]{String.class}, new Object[]{"eric"})).addListener(promise->{
                                if (!promise.isSuccess()) {
                                    Throwable cause = promise.cause();
                                    log.error("error", cause);
                                }
                            });

            channel.closeFuture().sync();
        } catch (Exception e) {
            log.error("client error", e);
        }finally{
            group.shutdownGracefully();
        }
    }
}
