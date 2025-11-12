package com.example.embabeldemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import com.embabel.agent.config.annotation.EnableAgents;

@SpringBootApplication
@EnableAgents(loggingTheme = "STAR_WARS")
public class EmbabelTextToolsApplication {
    public static void main(String[] args) {
        SpringApplication.run(EmbabelTextToolsApplication.class, args);
    }
}
