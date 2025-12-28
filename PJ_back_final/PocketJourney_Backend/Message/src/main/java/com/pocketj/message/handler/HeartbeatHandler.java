package com.pocketj.message.handler;


import com.pocketj.message.config.NettyChannelManager;
import com.pocketj.message.config.UserAttr;
import com.pocketj.message.service.UserStatusService;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ChannelHandler.Sharable
public class HeartbeatHandler extends ChannelInboundHandlerAdapter {
    @Autowired
    private NettyChannelManager channelManager;
    @Autowired
    private UserStatusService userStatusService;
    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt instanceof IdleStateEvent) {
            IdleStateEvent event = (IdleStateEvent) evt;
            if (event.state() == IdleState.READER_IDLE) {
                log.warn("No heartbeat from client, closing connection ...");
                String userId = ctx.channel().attr(UserAttr.USER_ID_KEY).get();
                channelManager.removeChannel(userId);
                userStatusService.setUserOffline(userId);
                log.info("HeartBeatHandler: 用户 {} 已下线", userId);
                ctx.close();
            }
        } else {
            super.userEventTriggered(ctx, evt);
        }
    }
}
