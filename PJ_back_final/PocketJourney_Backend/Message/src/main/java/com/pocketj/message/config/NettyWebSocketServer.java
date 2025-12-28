package com.pocketj.message.config;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 基于Netty的WebSocket服务器启动
 */
@Slf4j
@Component
public class NettyWebSocketServer {

    @Value("${server.port}")
    private int serverPort; // 实际中可能单独指定Netty端口,这里简化

    private EventLoopGroup bossGroup;
    private EventLoopGroup workerGroup;
    private Channel channel;

    private final NettyWebSocketInitializer initializer;

    public NettyWebSocketServer(NettyWebSocketInitializer initializer) {
        this.initializer = initializer;
    }

    @PostConstruct
    public void start() {
        int port = serverPort + 1; // 假设WebSocket使用8081端口，如果8080给HTTP REST使用
        bossGroup = new NioEventLoopGroup(1);
        workerGroup = new NioEventLoopGroup();
        try {
            ServerBootstrap bootstrap = new ServerBootstrap();
            bootstrap.group(bossGroup,workerGroup)
                    .channel(NioServerSocketChannel.class)
                    .childHandler(initializer)
                    .childOption(ChannelOption.SO_KEEPALIVE,true);

            ChannelFuture future = bootstrap.bind(port).sync();
            if(future.isSuccess()){
                channel = future.channel();
                log.info("Netty WebSocket Server started at port {}", port);
            }
        } catch (Exception e) {
            log.error("Start Netty WebSocket server error",e);
        }
    }

    @PreDestroy
    public void stop() {
        if(channel != null){
            channel.close();
        }
        bossGroup.shutdownGracefully();
        workerGroup.shutdownGracefully();
    }
}
