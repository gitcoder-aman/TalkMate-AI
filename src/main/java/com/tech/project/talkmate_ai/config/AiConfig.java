package com.tech.project.talkmate_ai.config;

import com.google.genai.Client;
import com.google.genai.types.ContentEmbedding;
import com.google.genai.types.EmbedContentConfig;
import com.google.genai.types.EmbedContentResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class AiConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder){
        return builder
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
    }

    @Bean
    public EmbeddingModel embeddingModel(Client client) {
        return new EmbeddingModel() {
            @Override
            public EmbeddingResponse call(EmbeddingRequest request) {
                List<Embedding> embeddings = new ArrayList<>();
                int idx = 0;
                for (String text : request.getInstructions()) {
                    float[] vec = embed(text);
                    embeddings.add(new Embedding(vec, idx++));
                }
                return new EmbeddingResponse(embeddings);
            }

            @Override
            public float[] embed(Document document) {
                return embed(document.getText());
            }

            @Override
            public float[] embed(String text) {
                try {
                    EmbedContentConfig config = EmbedContentConfig.builder()
                            .outputDimensionality(768)
                            .build();
                    EmbedContentResponse res = client.models.embedContent("gemini-embedding-001", text, config);
                    if (res != null && res.embeddings().isPresent()) {
                        List<ContentEmbedding> list = res.embeddings().get();
                        if (!list.isEmpty() && list.get(0).values().isPresent()) {
                            List<Float> floats = list.get(0).values().get();
                            float[] arr = new float[floats.size()];
                            for (int i = 0; i < floats.size(); i++) {
                                arr[i] = floats.get(i);
                            }
                            return arr;
                        }
                    }
                } catch (Exception e) {
                    // Fallback to empty vector if embedding call fails
                }
                return new float[768];
            }

            @Override
            public int dimensions() {
                return 768;
            }
        };
    }
}
