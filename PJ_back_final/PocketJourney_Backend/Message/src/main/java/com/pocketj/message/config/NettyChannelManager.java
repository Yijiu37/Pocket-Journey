package com.pocketj.message.config;

import io.netty.channel.Channel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class NettyChannelManager {

    private final ConcurrentHashMap<String, Channel> userChannels = new ConcurrentHashMap<>();

    public void addChannel(String userId, Channel channel) {
        userChannels.put(userId, channel);
        log.info("User {} connected.", userId);
    }

    public void removeChannel(String userId) {
        userChannels.remove(userId);
        log.info("User {} disconnected.", userId);
    }

    public Channel getChannel(String userId) {
        return userChannels.get(userId);
    }

    public boolean isOnline(String userId) {
        return userChannels.containsKey(userId);
    }
}
