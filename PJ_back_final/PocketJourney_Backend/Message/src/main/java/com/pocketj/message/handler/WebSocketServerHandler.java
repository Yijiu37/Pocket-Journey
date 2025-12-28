package com.pocketj.message.handler;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pocketj.message.config.NettyChannelManager;
import com.pocketj.message.config.UserAttr;
import com.pocketj.message.dao.MessageRepository;
import com.pocketj.message.model.*;
import com.pocketj.message.mq.MessageSender;
import com.pocketj.message.service.UserStatusService;
import com.pocketj.message.util.Util;
import io.netty.channel.*;
import io.netty.handler.codec.http.websocketx.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
@ChannelHandler.Sharable
public class WebSocketServerHandler extends SimpleChannelInboundHandler<TextWebSocketFrame> {

    @Autowired
    private NettyChannelManager channelManager;
    @Autowired
    private UserStatusService userStatusService;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private MessageSender messageSender;
    @Autowired
    private MessageRepository messageRepository;
    @Autowired
    private RedisTemplate<String,String> redisTemplate;
    @Override
    public void handlerAdded(ChannelHandlerContext ctx) {
        log.info("WebSocket 连接建立: {}", ctx.channel().id().asShortText());
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) {
        // 连接活跃
        log.info("连接活跃");
    }

    @Override
    public void handlerRemoved(ChannelHandlerContext ctx) {
        // 用户断开处理
        log.info("通过在channel的attr中获取userId");
        String userId = ctx.channel().attr(UserAttr.USER_ID_KEY).get();
        if (userId != null) {
            channelManager.removeChannel(userId);
            userStatusService.setUserOffline(userId);
        }
    }
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, TextWebSocketFrame frame) throws Exception {
        String text = frame.text();
        // 使用 ObjectMapper 将 JSON 转换为 Map，判断消息类型
        Map<String, Object> jsonMap = objectMapper.readValue(text, new TypeReference<Map<String, Object>>() {});

        if (jsonMap.containsKey("read") && jsonMap.containsKey("messageIds")) {
            // 已读回执消息
            ReadReceiptDTO readReceipt = objectMapper.readValue(text, ReadReceiptDTO.class);
            log.info("收到已读回执: {}", readReceipt);

            if (readReceipt.isRead()) {
                // TODO 更新已读状态
                messageRepository.markMessageAsRead(ctx.channel().attr(UserAttr.USER_ID_KEY).get(),readReceipt.getToUserId(), readReceipt.getMessageIds());
                log.info("消息 {} 的已读状态已更新为 true", readReceipt.getMessageIds());
                // 发送给发送方
                Channel fromChannel = channelManager.getChannel(readReceipt.getToUserId());
                fromChannel.writeAndFlush(new io.netty.handler.codec.http.websocketx.TextWebSocketFrame(objectMapper.writeValueAsString(readReceipt)));
            } else {
                log.warn("收到 read 为 false 的回执: {}", readReceipt);
            }
            return;
        }
        else{
            SendMessageDTO msg = objectMapper.readValue(text, SendMessageDTO.class);
            // 处理接收到的消息，通常为心跳或发送消息动作

            if ("PING".equalsIgnoreCase(msg.getContent())) {
                ctx.channel().writeAndFlush(new TextWebSocketFrame("PONG"));
                return;
            }
            else{
                log.info("WebsocketServerHandler 收到消息:{}",msg);
                // 构造 ChatMessage 对象并发送到 MQ
                if(msg.getContent()==null&&msg.getToUserId()==null){
                    channelManager.addChannel(msg.getFromUserId(), ctx.channel());
                    ctx.channel().attr(UserAttr.USER_ID_KEY).set(msg.getFromUserId());
                    return;
                }
                ChatMessage chatMessage = ChatMessage.builder()
                        .messageId(Util.generateMessageId())
                        .fromUserId(ctx.channel().attr(UserAttr.USER_ID_KEY).get())
                        .toUserId(msg.getToUserId())
                        .content(msg.getContent())
                        .timestamp(Util.getCurrentTimestamp())
                        .read(false)
                        .build();

                log.info("收到来自用户 {} 的消息: {}", ctx.channel().attr(UserAttr.USER_ID_KEY).get(), chatMessage);
                String processedKey = "processed_message:" + chatMessage.getMessageId();
                redisTemplate.opsForValue().set(processedKey,chatMessage.getContent());
                //下面这句代码应该用rabbitMQ异步存储
                messageRepository.saveChatMessage(chatMessage);
                messageSender.sendMessage(chatMessage);
                log.info("将此消息发送到RabbitMQ进行异步处理");
            }
        }
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        log.error("WebSocket 异常: {}", cause.getMessage());
        ctx.close();
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        // channel失效, 用户下线处理
        String userId = ctx.channel().attr(UserAttr.USER_ID_KEY).get();
        if (userId != null) {
            channelManager.removeChannel(userId);
            userStatusService.setUserOffline(userId);
            log.info("用户 {} 已下线", userId);
        }
    }
}
