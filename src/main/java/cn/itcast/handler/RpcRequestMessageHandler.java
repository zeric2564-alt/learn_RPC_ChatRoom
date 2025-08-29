package cn.itcast.handler;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import cn.itcast.message.RpcMessageRequest;
import cn.itcast.message.RpcMessageTypeResponse;
import cn.itcast.server.service.HelloService;
import cn.itcast.server.service.ServiceFactory;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.ChannelHandler.Sharable;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Sharable
public class RpcRequestMessageHandler extends SimpleChannelInboundHandler<RpcMessageRequest>{
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, RpcMessageRequest rpcMessageRequest) throws Exception {
        RpcMessageTypeResponse rpcMessageTypeResponse = new RpcMessageTypeResponse();
        rpcMessageTypeResponse.setSequenceId(rpcMessageRequest.getSequenceId());
        try {
            HelloService service = (HelloService) ServiceFactory.getService(rpcMessageRequest.getInterfaceName());
            Method method = service.getClass().getMethod(rpcMessageRequest.getMethodName(), rpcMessageRequest.getReturnType());
            Object invoke = method.invoke(service, rpcMessageRequest.getParameterValue());
            rpcMessageTypeResponse.setReturnValue(invoke);
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
            String msg = e.getCause().getMessage();
            rpcMessageTypeResponse.setExceptionValue(new Exception("远程调用出错"+msg));
        }
        ctx.writeAndFlush(rpcMessageTypeResponse);
    }
    // public static void main(String[] args) throws Exception {
    //     RpcMessageRequest rpcMessageRequest = new RpcMessageRequest("cn.itcast.server.service.HelloService", "sayHello", String.class, new Class[]{String.class}, new Object[]{"eric"});
    //     HelloService service = (HelloService) ServiceFactory.getService(rpcMessageRequest.getInterfaceName());
    //     Method method = service.getClass().getMethod(rpcMessageRequest.getMethodName(), rpcMessageRequest.getReturnType());
    //     Object invoke = method.invoke(service, rpcMessageRequest.getParameterValue());
    //     System.out.println(invoke);
    // }
}
