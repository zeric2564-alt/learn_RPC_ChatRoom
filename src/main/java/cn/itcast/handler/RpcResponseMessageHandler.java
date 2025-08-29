package cn.itcast.handler;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import cn.itcast.message.RpcMessageTypeResponse;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.util.concurrent.Promise;
import io.netty.channel.ChannelHandler.Sharable;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Sharable
public class RpcResponseMessageHandler extends SimpleChannelInboundHandler<RpcMessageTypeResponse>{

    public static final Map<Integer,Promise<Object>> PROMISES = new ConcurrentHashMap<>();


    @Override
    protected void channelRead0(ChannelHandlerContext ctx, RpcMessageTypeResponse msg) throws Exception {
        log.debug("{}",msg);
        Promise<Object> promise = PROMISES.remove(msg.getSequenceId());
        if(promise!=null){
            Object returnValue = msg.getReturnValue();
            Exception exceptionValue = msg.getExceptionValue();
            if(exceptionValue!=null){
                promise.setFailure(exceptionValue);
            }else{
                promise.setSuccess(returnValue);
            }
        }
    }
    
}
