package com.pocketj.message.config;

import com.pocketj.message.handler.HeartbeatHandler;
import com.pocketj.message.handler.JwtAuthHandler;
import com.pocketj.message.handler.WebSocketServerHandler;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.stream.ChunkedWriteHandler;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class NettyWebSocketInitializer extends ChannelInitializer<SocketChannel> {

    @Autowired
    private WebSocketServerHandler webSocketServerHandler;

    @Autowired
    private HeartbeatHandler heartbeatHandler;

    @Autowired
    private JwtAuthHandler jwtAuthHandler;

    @Override
    protected void initChannel(SocketChannel ch) throws Exception {
        ChannelPipeline pipeline = ch.pipeline();
        pipeline.addLast(new HttpServerCodec())
                .addLast(new HttpObjectAggregator(65536))
                .addLast(new ChunkedWriteHandler())
                // 心跳处理器(可以使用 Netty IdleStateHandler 等)
//                .addLast(jwtAuthHandler)
                .addLast(heartbeatHandler)
                .addLast(new WebSocketServerProtocolHandler("/chat", null, true, 65536))
                .addLast(webSocketServerHandler);
    }
}
