package com.banking.config;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import java.util.Properties;

/**
 * Provides a no-op JavaMailSender when email alerts are disabled (default).
 * Without this, Spring Boot fails to start when spring.mail.host is not configured.
 * When banking.alert.email-enabled=true, Spring Boot auto-config takes over.
 */
@Configuration
public class MailConfig {
    @Bean
    @ConditionalOnProperty(name = "banking.alert.email-enabled", havingValue = "false", matchIfMissing = true)
    public JavaMailSender noOpMailSender() {
        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        sender.setHost("localhost");
        sender.setPort(25);
        Properties props = sender.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        return sender;
    }
}
