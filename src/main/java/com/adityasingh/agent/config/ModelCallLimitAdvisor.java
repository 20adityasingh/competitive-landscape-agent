package com.adityasingh.agent.config;

import com.adityasingh.agent.limiter.RunLimit;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.stereotype.Component;

import static lombok.AccessLevel.PRIVATE;

@RequiredArgsConstructor
@Component
@FieldDefaults(makeFinal = true, level = PRIVATE)
public class ModelCallLimitAdvisor implements CallAdvisor {

    RunLimit runLimit;

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain callAdvisorChain) {
        if (!runLimit.tryModelCall()) {
            throw new IllegalStateException("Model request limit reached for this step or goal.");
        }
        return callAdvisorChain.nextCall(chatClientRequest);
    }

    @Override
    public String getName() {
        return "ModelCallLimitAdvisor";
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
