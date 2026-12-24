package com.ecommerce.notification;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.cloud.stream.binder.test.EnableTestBinder;
import org.springframework.cloud.stream.binder.test.InputDestination;
import org.springframework.messaging.support.MessageBuilder;
import static org.assertj.core.api.Assertions.assertThat;

@EnableTestBinder
@SpringBootTest(properties = "spring.cloud.stream.defaultBinder=integration")
@ExtendWith(OutputCaptureExtension.class)
class OrderEventConsumerTest {
    @Test
    void runsWithoutHttp(@Autowired org.springframework.context.ApplicationContext context) {
        assertThat(context.containsBean("webServerStartStop")).isFalse();
        assertThat(context.getEnvironment().getProperty("spring.main.web-application-type")).isEqualTo("none");
    }

    @Test
    void receivesOrder(@Autowired InputDestination input, CapturedOutput output) {
        String json = """
                {"orderId":42,"userId":"abc","status":"CONFIRMED","totalAmount":200,
                 "createdAt":"2026-12-23T12:00:00","items":[
                 {"id":5,"productId":1,"quantity":2,"price":100,"subTotal":200}]}
                """;
        input.send(MessageBuilder.withPayload(json.getBytes(java.nio.charset.StandardCharsets.UTF_8))
                .setHeader("contentType", "application/json").build(), "order-created");
        assertThat(output.getOut()).contains("orderId=42, userId=abc, status=CONFIRMED, total=200");
    }
}
