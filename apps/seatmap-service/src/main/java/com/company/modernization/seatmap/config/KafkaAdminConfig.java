package com.company.modernization.seatmap.config;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.errors.TopicExistsException;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaAdmin;

import java.util.List;
import java.util.concurrent.ExecutionException;

@Configuration
public class KafkaAdminConfig {

    @Bean
    public AdminClient adminClient(KafkaAdmin kafkaAdmin) {
        return AdminClient.create(kafkaAdmin.getConfigurationProperties());
    }

    @Bean
    public CommandLineRunner verifyKafka(AdminClient adminClient) {
        return args -> {

            System.out.println("========== CONNECTING TO KAFKA ==========");

            System.out.println("Existing topics:");

            adminClient.listTopics().names().get()
                    .forEach(System.out::println);

            try {
                adminClient.createTopics(
                        List.of(new NewTopic("seatmap.requested", 1, (short) 1))
                ).all().get();

                System.out.println("Topic created successfully.");

            } catch (ExecutionException ex) {

                if (ex.getCause() instanceof TopicExistsException) {
                    System.out.println("Topic already exists.");
                } else {
                    throw ex;
                }
            }

            System.out.println("Kafka verification completed.");
        };
    }
}
 