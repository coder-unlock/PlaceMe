package com.c2c.placeme.service;

import com.c2c.placeme.dto.Dtos.JobAskResponse;
import com.c2c.placeme.dto.Dtos.JobSourceDto;
import com.c2c.placeme.model.Job;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.util.List;

@Service
public class JobRagService {

    private static final Logger log = LoggerFactory.getLogger(JobRagService.class);
    private final RestClient restClient;

    public JobRagService(
            @Value("${placeme.rag.service-url:http://localhost:8000}") String ragServiceUrl,
            @Value("${placeme.rag.timeout-seconds:30}") int timeoutSeconds) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(5));
        factory.setReadTimeout(Duration.ofSeconds(timeoutSeconds));

        this.restClient = RestClient.builder()
                .baseUrl(ragServiceUrl)
                .requestFactory(factory)
                .build();
    }

    public void indexJobSafely(Job job) {
        try {
            restClient.post()
                    .uri("/api/v1/index")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new FastApiIndexRequest(FastApiJobPayload.from(job)))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException ex) {
            log.warn("Failed to pre-index job {} in RAG service: {}", job.getId(), ex.getMessage());
        }
    }

    public JobAskResponse askQuestion(Job job, String question) {
        FastApiAskResponse response;
        try {
            response = restClient.post()
                    .uri("/api/v1/ask")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new FastApiAskRequest(FastApiJobPayload.from(job), question))
                    .retrieve()
                    .body(FastApiAskResponse.class);
        } catch (RestClientException ex) {
            throw new RagServiceException("Job intelligence service is currently unavailable", ex);
        }

        if (response == null) {
            throw new RagServiceException("Empty response received from job intelligence service");
        }

        List<JobSourceDto> sources = response.sources() == null
                ? List.of()
                : response.sources().stream()
                        .map(source -> new JobSourceDto(source.chunkId(), source.content()))
                        .toList();

        return new JobAskResponse(job.getId(), response.question(), response.answer(), sources);
    }

    record FastApiJobPayload(
            Long id,
            String title,
            String company,
            String description,
            String skills,
            @JsonProperty("min_cgpa") Double minCgpa,
            @JsonProperty("ctc_lakhs") Integer ctcLakhs) {
        static FastApiJobPayload from(Job job) {
            return new FastApiJobPayload(
                    job.getId(),
                    job.getTitle(),
                    job.getCompany(),
                    job.getDescription(),
                    job.getSkills(),
                    job.getMinCgpa(),
                    job.getCtcLakhs());
        }
    }

    record FastApiIndexRequest(FastApiJobPayload job) {}
    record FastApiAskRequest(FastApiJobPayload job, String question) {}
    record FastApiSourceChunk(@JsonProperty("chunk_id") String chunkId, String content) {}
    record FastApiAskResponse(
            @JsonProperty("job_id") Long jobId,
            String question,
            String answer,
            List<FastApiSourceChunk> sources) {}

    public static class RagServiceException extends RuntimeException {
        public RagServiceException(String message) {
            super(message);
        }

        public RagServiceException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
