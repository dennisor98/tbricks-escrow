package tbricks.escrow.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class RabbitMqConfig {
    @Bean
    JacksonJsonMessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean(name="stkPushInitQueue")
    Queue stkPushInitQueue() {
        return new Queue("stkPushInitQueue", true);
    }

    @Bean(name="checkOutIdConfirmationQueue")
    Queue checkOutIdConfirmationQueue() {
        return new Queue("checkOutIdConfirmationQueue", true);
    }


    @Bean
    TopicExchange stkPushExchange() {
        return new TopicExchange("stkPushExchange");
    }

    @Bean
    Binding bindingStkPushInit(
            @Qualifier("stkPushInitQueue") Queue stkPushInitQueue,
            TopicExchange stkPushExchange) {
        return BindingBuilder.bind(stkPushInitQueue).to(stkPushExchange).with("stkPush.init");
    }

    @Bean
    Binding bindingCheckOutIdConfirmation(
            @Qualifier("checkOutIdConfirmationQueue") Queue checkOutIdConfirmationQueue,
            TopicExchange stkPushExchange) {
        return BindingBuilder.bind(checkOutIdConfirmationQueue).to(stkPushExchange()).with("transaction.confirm");
    }
}
