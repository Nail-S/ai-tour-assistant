package dev.ai.tourassistant.configuration;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientsConfiguration {
    public static final String CC_RESSEARCH = "cc.ressearch";
    public static final String CC_BUDGET = "cc.budgetState";
    public static final String CC_ITINERARY = "cc.itineraryState";
    public static final String CC_REVIEW = "cc.review";

    private final String PROMPT_SYSTEM_DEFAULT_RESEARCH = """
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
    public Advisor commonSimpleLoggerAdvisor() {
        return new SimpleLoggerAdvisor();
    }

    @Bean(CC_RESSEARCH)
    ChatClient researchChatClient(ChatModel model) {
        return buildChatClient(
                model,
                PROMPT_SYSTEM_DEFAULT_RESEARCH,
                commonSimpleLoggerAdvisor()
        );
    }

    @Bean(CC_BUDGET)
    ChatClient budgetChatClient(ChatModel model) {
        return buildChatClient(
                model,
                PROMPT_SYSTEM_DEFAULT_BUDGET,
                commonSimpleLoggerAdvisor()
        );
    }

    @Bean(CC_ITINERARY)
    ChatClient itineraryChatClient(ChatModel model) {
        return buildChatClient(
                model,
                PROMPT_SYSTEM_DEFAULT_ITINERARY,
                commonSimpleLoggerAdvisor()
        );
    }

    @Bean(CC_REVIEW)
    ChatClient reviewerChatClient(ChatModel model) {
        return buildChatClient(
                model,
                PROMPT_SYSTEM_DEFAULT_REVIEW,
                commonSimpleLoggerAdvisor()
        );
    }

    private  ChatClient buildChatClient(
            ChatModel model,
            String defaultSystemPrompt,
            Advisor... advisors
    ) {
        return ChatClient.builder(model)
                .defaultSystem(defaultSystemPrompt)
                .defaultAdvisors(advisors)
                .build();
    }
}
