package com.careerconnect.config;

import com.careerconnect.eligibility.CompositeEligibilityPolicy;
import com.careerconnect.eligibility.EligibilityPolicy;
import com.careerconnect.repository.*;
import com.careerconnect.service.*;
import com.careerconnect.chat.ChatClient;
import com.careerconnect.chat.OllamaChatClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Composition root. The domain/service/repository classes carry NO Spring
 * annotations — they were built and tested on Day 1-2 without any framework.
 * Spring only wires them together here (dependency-inversion talking point).
 */
@Configuration
public class AppConfig {

    @Bean public StudentRepository studentRepository() { return new InMemoryStudentRepository(); }
    @Bean public CompanyRepository companyRepository() { return new InMemoryCompanyRepository(); }
    @Bean public DriveRepository driveRepository() { return new InMemoryDriveRepository(); }
    @Bean public ApplicationRepository applicationRepository() { return new InMemoryApplicationRepository(); }

    @Bean public EligibilityPolicy eligibilityPolicy() { return CompositeEligibilityPolicy.standard(); }

    @Bean public StudentService studentService(StudentRepository students) {
        return new StudentService(students);
    }
    @Bean public DriveService driveService(CompanyRepository companies, DriveRepository drives) {
        return new DriveService(companies, drives);
    }
    @Bean public ApplicationService applicationService(StudentRepository students, DriveRepository drives,
                                                       ApplicationRepository applications, EligibilityPolicy policy) {
        return new ApplicationService(students, drives, applications, policy);
    }

    /** NFR-06: all Ollama settings come from application.properties, never hard-coded. */
    @Bean
    public ChatClient chatClient(@Value("${ollama.base-url}") String baseUrl,
                                 @Value("${ollama.model}") String model,
                                 @Value("${ollama.connect-timeout-seconds}") int connectTimeout,
                                 @Value("${ollama.read-timeout-seconds}") int readTimeout,
                                 ObjectMapper mapper) {
        return new OllamaChatClient(baseUrl, model, connectTimeout, readTimeout, mapper);
    }

    @Bean
    public CareerAssistantService careerAssistantService(ChatClient chatClient,
                                                         StudentRepository students,
                                                         DriveRepository drives,
                                                         EligibilityPolicy policy,
                                                         @Value("${ollama.model}") String model) {
        return new CareerAssistantService(chatClient, students, drives, policy, model);
    }
}
