package com.adityasingh.agent;

import com.adityasingh.agent.cli.CommandLineInterpreter;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

// Checks that Spring can create all the beans. Fake keys are used, so no real service is called
@SpringBootTest(properties = {
		"spring.ai.openai.api-key=test-key",
		"tavily.api-key=test-key",
		"logging.file.name=target/test-logs/agent.log"
})
class CompetitiveLandscapeAgentApplicationTests {

	// Replaced by a mock, otherwise the test would start the interactive prompt
	@MockitoBean
	CommandLineInterpreter commandLineInterpreter;

	@Test
	void contextLoads() {
	}

}
