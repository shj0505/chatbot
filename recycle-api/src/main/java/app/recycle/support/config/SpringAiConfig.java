package app.recycle.support.config;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring AI 설정 (spring-ai-core 1.0.0-M6 기준)
 * InMemoryChatMemory: 세션별 대화 이력 인메모리 관리
 */
@Configuration
public class SpringAiConfig {

    @Bean
    public ChatMemory chatMemory() {
        return new InMemoryChatMemory();
    }
}
