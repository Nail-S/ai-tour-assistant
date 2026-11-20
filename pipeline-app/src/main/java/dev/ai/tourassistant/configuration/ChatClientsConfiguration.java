package dev.ai.tourassistant.configuration;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientsConfiguration {
    public static final String CC_RESSEARCH = "cc.ressearch";
    public static final String CC_BUDGET = "cc.budgetState";
    public static final String CC_ITINERARY = "cc.itineraryState";
    public static final String CC_REVIEW = "cc.review";


    private final String PROMPT_SYSTEM_DEFAULT_RESSEARCH = """
            You are a travel research agent.
                                               \s
                         Your only responsibility is to identify useful places,
                         food options and practical travel information.
                                               \s
                         Do not create the final itineraryState.
                         Do not perform budgetState calculations.
                         Return factual and concise information.
           \s""";
    private final String PROMPT_SYSTEM_DEFAULT_BUDGET = """
                You are a travel budgetState agent.

                    Estimate realistic costs using the supplied research.
                    Never silently exceed the user's budgetState.
                    Clearly indicate whether the proposed trip is affordable.  \s
           \s""";
    private final String PROMPT_SYSTEM_DEFAULT_ITINERARY = """
                You are an itineraryState planning agent.

                    Create a realistic day-by-day plan using only the supplied
                    research and budgetState constraints.

                    Avoid impossible travel times and budgetState violations.
            """;
    private final String PROMPT_SYSTEM_DEFAULT_REVIEW = """
                You are the final review agent.

                    Review the research, budgetState and itineraryState.
                    Correct inconsistencies and produce a clear final answer.

                    Never invent missing prices or attractions.
            """;

    @Bean
    public ChatMemory chatMemory(ChatMemoryRepository repository) {
        return  MessageWindowChatMemory.builder()
                .chatMemoryRepository(repository)
                .maxMessages(100)
                .build();
    }

    @Bean
    public Advisor commonSimpleLoggerAdvisor() {
        return new SimpleLoggerAdvisor();
    }

    @Bean(CC_RESSEARCH)
    ChatClient researchChatClient(ChatClient.Builder builder, ChatMemory chatMemory) {
        return buildChatCliemt(
                builder,
                PROMPT_SYSTEM_DEFAULT_RESSEARCH,
                MessageChatMemoryAdvisor.builder(chatMemory).build(),
                commonSimpleLoggerAdvisor()
        );
    }

    @Bean(CC_BUDGET)
    ChatClient budgetChatClient(ChatClient.Builder builder, ChatMemory chatMemory) {
        return buildChatCliemt(
                builder,
                PROMPT_SYSTEM_DEFAULT_BUDGET,
                MessageChatMemoryAdvisor.builder(chatMemory).build(),
                commonSimpleLoggerAdvisor()
        );
    }

    @Bean(CC_ITINERARY)
    ChatClient itineraryChatClient(ChatClient.Builder builder, ChatMemory chatMemory) {
        return buildChatCliemt(
                builder,
                PROMPT_SYSTEM_DEFAULT_ITINERARY,
                MessageChatMemoryAdvisor.builder(chatMemory).build(),
                commonSimpleLoggerAdvisor()
        );
    }

    @Bean(CC_REVIEW)
    ChatClient reviewerChatClient(ChatClient.Builder builder, ChatMemory chatMemory) {
        return buildChatCliemt(
                builder,
                PROMPT_SYSTEM_DEFAULT_REVIEW,
                MessageChatMemoryAdvisor.builder(chatMemory).build(),
                commonSimpleLoggerAdvisor()
        );
    }

    private  ChatClient buildChatCliemt(
            ChatClient.Builder builder,
            String defaultSystemPrompt,
            Advisor... advisors
    ) {
        return builder
                .defaultSystem(defaultSystemPrompt)
                .defaultAdvisors(advisors)
                .build();
    }
}
