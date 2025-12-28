package com.pocketj.message.handler;

import com.pocketj.message.config.NettyChannelManager;
import com.pocketj.message.config.UserAttr;
import com.pocketj.message.service.UserStatusService;
import com.pocketj.message.util.JwtProperties;
import com.pocketj.message.util.JwtUtil;
import io.jsonwebtoken.Claims;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.HttpHeaderNames;
import io.netty.handler.codec.http.HttpResponseStatus;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.http.DefaultFullHttpResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static io.netty.handler.codec.http.HttpVersion.HTTP_1_1;

@Slf4j
@Component
@ChannelHandler.Sharable
public class JwtAuthHandler extends SimpleChannelInboundHandler<FullHttpRequest> {

    @Autowired
    private NettyChannelManager channelManager;
    @Autowired
    private UserStatusService userStatusService;
    @Autowired
    private JwtProperties jwtProperties;

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, FullHttpRequest req) throws Exception {
        // 从请求头中获取 token
        String uri = req.uri();
        String token = null;

        // 检查 URL 是否包含 token 查询参数
        if (uri != null && uri.contains("token=")) {
            // 提取 token 参数值
            token = uri.substring(uri.indexOf("token=") + 6);
        }

        log.info("jwt校验:{}", token);
        if (token == null || token.isEmpty()) {
            log.error("WebSocket handshake failed: Missing token");
            sendUnauthorizedResponse(ctx);
            return;
        }

        String key = jwtProperties.getUserSecretKey();
        Claims claims = JwtUtil.parseJWT(key, token);
        String userId = String.valueOf(claims.get("userId").toString());
        log.info("Userid:{}", userId);

        try {
            ctx.channel().attr(UserAttr.USER_ID_KEY).set(userId);
            log.info("WebSocket handshake succeeded for user: {}", userId);
            userStatusService.setUserOnline(userId);
            log.info("设置用户{}上线",userId);
            channelManager.addChannel(userId, ctx.channel());
            log.info("用户 {} 的 Channel 已添加到 ChannelManager", userId);
            // 调用下一个处理器
            ctx.fireChannelRead(req.retain());
        } catch (Exception e) {
            log.error("WebSocket handshake failed",e);
            sendUnauthorizedResponse(ctx);
        }
    }

    private void sendUnauthorizedResponse(ChannelHandlerContext ctx) {
        DefaultFullHttpResponse response = new DefaultFullHttpResponse(
                HTTP_1_1,
                HttpResponseStatus.UNAUTHORIZED,
                Unpooled.wrappedBuffer("Unauthorized".getBytes())
        );
        response.headers().set(HttpHeaderNames.CONTENT_TYPE, "text/plain; charset=UTF-8");
        response.headers().set(HttpHeaderNames.CONTENT_LENGTH, response.content().readableBytes());
        ctx.writeAndFlush(response).addListener(future -> ctx.close());
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        log.error("Error in JwtAuthHandler", cause);
        ctx.close();
    }
}
