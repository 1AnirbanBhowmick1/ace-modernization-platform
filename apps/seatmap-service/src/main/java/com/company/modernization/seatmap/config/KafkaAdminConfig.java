package com.company.modernization.seatmap.config;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaAdmin;

import java.util.List;

@Configuration
public class KafkaAdminConfig {

    @Bean
    public AdminClient adminClient(KafkaAdmin kafkaAdmin) {
        return AdminClient.create(kafkaAdmin.getConfigurationProperties());
    }

    @Bean
    public CommandLineRunner verifyKafka(AdminClient adminClient) {
        return args -> {

            System.out.println("========== CONNECTING TO MSK ==========");

            System.out.println("Topics:");

            adminClient.listTopics().names().get()
                    .forEach(System.out::println);

            System.out.println("Creating topic...");

            adminClient.createTopics(
                    List.of(new NewTopic("seatmap.requested", 1, (short) 1))
            ).all().get();

            System.out.println("Topic created.");

        };
    }
}