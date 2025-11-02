package com.adsummarybeast.adsummarybeast.service.ai.streaming;

import com.adsummarybeast.adsummarybeast.service.ai.AiEnhancementRequest;

public interface DifyStreamingClient {

    DifyChatResponse stream(AiEnhancementRequest request);
}
