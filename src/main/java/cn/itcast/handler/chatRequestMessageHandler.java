package cn.itcast.handler;

import cn.itcast.message.ChatRequestMessage;
import cn.itcast.message.ChatResponseMessage;
import cn.itcast.server.session.SessionFactory;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.ChannelHandler.Sharable;
import lombok.extern.slf4j.Slf4j;

@Sharable
@Slf4j
public class chatRequestMessageHandler extends SimpleChannelInboundHandler<ChatRequestMessage>{
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, ChatRequestMessage msg) throws Exception {
       String from = msg.getFrom();
       String to = msg.getTo();
       String content = msg.getContent();
       ChatResponseMessage chatResponseMessage = new ChatResponseMessage(from, content);
       Channel channel = SessionFactory.getSession().getChannel(to);
       ChannelFuture future = channel.writeAndFlush(chatResponseMessage);
       if (future.isSuccess()) {
            log.debug("发送成功");
       }else{
            ctx.writeAndFlush(new ChatResponseMessage(false,"发送失败"));
            log.debug("发送失败");
       }
    }
}
