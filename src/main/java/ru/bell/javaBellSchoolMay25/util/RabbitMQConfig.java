package ru.bell.javaBellSchoolMay25.util;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${rabbitmq.queue.car}")
    private String carQueueName;

    @Value("${rabbitmq.queue.client}")
    private String clientQueueName;

    @Value("${rabbitmq.queue.contract}")
    private String contractQueueName;

    @Value("${rabbitmq.queue.payment}")
    private String paymentQueueName;

    @Value("${rabbitmq.routing-key.car}")
    private String carRoutingKey;

    @Value("${rabbitmq.routing-key.client}")
    private String clientRoutingKey;

    @Value("${rabbitmq.routing-key.contract}")
    private String contractRoutingKey;

    @Value("${rabbitmq.routing-key.payment}")
    private String paymentRoutingKey;

    @Value("${spring.rabbitmq.template.exchange}")
    private String exchange;

    @Bean
    public Queue carQueue() {
        return new Queue(carQueueName);
    }

    @Bean
    public Queue clientQueue() {
        return new Queue(clientQueueName);
    }

    @Bean
    public Queue contractQueue() {
        return new Queue(contractQueueName);
    }

    @Bean
    public Queue paymentQueue() {
        return new Queue(paymentQueueName);
    }

    @Bean
    public TopicExchange exchange() {
        return new TopicExchange(exchange);
    }

    @Bean
    public Binding carBinding() {
        return BindingBuilder
                .bind(carQueue())
                .to(exchange())
                .with(carRoutingKey);
    }

    @Bean
    public Binding clientBinding() {
        return BindingBuilder
                .bind(clientQueue())
                .to(exchange())
                .with(clientRoutingKey);
    }

    @Bean
    public Binding contractBinding() {
        return BindingBuilder
                .bind(contractQueue())
                .to(exchange())
                .with(contractRoutingKey);
    }

    @Bean
    public Binding paymentBinding() {
        return BindingBuilder
                .bind(paymentQueue())
                .to(exchange())
                .with(paymentRoutingKey);
    }

    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public AmqpTemplate amqpTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter());
        return rabbitTemplate;
    }

    @Bean
    @Value("${spring.rabbitmq.template.exchange}")
    public String exchangeName() {
        return "";
    }

    @Bean
    @Value("${rabbitmq.routing-key.car}")
    public String carRoutingKey() {
        return "";
    }

    @Bean
    @Value("${rabbitmq.routing-key.client}")
    public String clientRoutingKey() {
        return "";
    }

    @Bean
    @Value("${rabbitmq.routing-key.contract}")
    public String contractRoutingKey() {
        return "";
    }

    @Bean
    @Value("${rabbitmq.routing-key.payment}")
    public String paymentRoutingKey() {
        return "";
    }

//    @Bean
//    public TopicExchange globalDlxExchange() {
//        return new TopicExchange("global.dlx");
//    }
//
//    @Bean
//    public Queue carDlxQueue() {
//        return new Queue("car.dlx.queue");
//    }
//
//    @Bean
//    public Queue clientDlxQueue() {
//        return new Queue("client.dlx.queue");
//    }
//
//    @Bean
//    public Queue contractDlxQueue() {
//        return new Queue("contract.dlx.queue");
//    }
//
//    @Bean
//    public Queue paymentDlxQueue() {
//        return new Queue("payment.dlx.queue");
//    }
//
//    @Bean
//    public Binding carDlxBinding() {
//        return BindingBuilder
//                .bind(carDlxQueue())
//                .to(globalDlxExchange())
//                .with("car.dead");
//    }
//
//    @Bean
//    public Binding clientDlxBinding() {
//        return BindingBuilder
//                .bind(clientDlxQueue())
//                .to(globalDlxExchange())
//                .with("client.dead");
//    }
//
//    @Bean
//    public Binding contractDlxBinding() {
//        return BindingBuilder
//                .bind(contractDlxQueue())
//                .to(globalDlxExchange())
//                .with("contract.dead");
//    }
//
//    @Bean
//    public Binding paymentDlxBinding() {
//        return BindingBuilder
//                .bind(paymentDlxQueue())
//                .to(globalDlxExchange())
//                .with("payment.dead");
//    }


}
