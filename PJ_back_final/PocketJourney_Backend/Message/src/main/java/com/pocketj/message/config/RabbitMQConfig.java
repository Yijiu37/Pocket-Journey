package com.pocketj.message.config;

import org.springframework.amqp.core.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${message.queue.name:chat_message_queue}")
    private String queueName;

    @Value("${message.exchange.name:chat_exchange}")
    private String exchangeName;

    @Value("${message.routing.key:chat_message}")
    private String routingKey;

    @Bean
    public Queue chatQueue() {
        return QueueBuilder.durable(queueName)
                .withArgument("x-dead-letter-exchange", exchangeName + ".dlx")
                .build();
    }

    @Bean
    public DirectExchange chatExchange() {
        return ExchangeBuilder.directExchange(exchangeName).durable(true).build();
    }

    @Bean
    public Binding chatBinding() {
        return BindingBuilder.bind(chatQueue()).to(chatExchange()).with(routingKey);
    }

    @Bean
    public DirectExchange dlxExchange(){
        return new DirectExchange(exchangeName+".dlx");
    }
}
