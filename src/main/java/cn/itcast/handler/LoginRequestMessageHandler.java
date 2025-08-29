package cn.itcast.handler;

import cn.itcast.message.LoginRequestMessage;
import cn.itcast.message.LoginResponseMessage;
import cn.itcast.server.service.UserServiceFactory;
import cn.itcast.server.session.SessionFactory;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.channel.socket.SocketChannel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Sharable
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginRequestMessageHandler
        extends SimpleChannelInboundHandler<LoginRequestMessage> {
    private SocketChannel ch;

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, LoginRequestMessage msg)
            throws Exception {
        String username = msg.getUsername();
        String password = msg.getPassword();
        boolean login = UserServiceFactory.getUserService().login(username, password);
        LoginResponseMessage loginResponseMessage;
        if(login){
            SessionFactory.getSession().bind(ch, username);
            loginResponseMessage = new LoginResponseMessage(true,"login_success");
        }else{
            loginResponseMessage = new LoginResponseMessage(false,"login_failure");
        }
        ctx.writeAndFlush(loginResponseMessage);
    }
}