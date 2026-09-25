package com.justin.app.home_inventory.infra.logging;

import ch.qos.logback.classic.LoggerContext;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

@Component
@Slf4j
class EcsTaskIdLogger {

    private final String ecsTaskMetadataUrl;

    EcsTaskIdLogger(
            @Value("${ecs.container.metadata.uri.v4:na}")
            String ecsTaskMetadataUrl) {
        this.ecsTaskMetadataUrl = ecsTaskMetadataUrl;
    }

    @PostConstruct
    void init() {
        String taskId = "na";
        if (!"na".equals(ecsTaskMetadataUrl)) {
            try {
                RestClient restClient = RestClient.create();
                final TaskData body = restClient.get()
                        .uri(ecsTaskMetadataUrl + "/task")
                        .retrieve()
                        .body(TaskData.class);
                if (body != null && StringUtils.hasLength(body.taskArn)) {
                    final int lastSlash = body.taskArn.lastIndexOf("/");
                    taskId = body.taskArn.substring(lastSlash + 1);
                }
            } catch (Exception e) {
                log.warn("Error while finding the task id", e);
            }
        }
        ((LoggerContext) LoggerFactory.getILoggerFactory())
                .putProperty("taskId", taskId);

    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record TaskData(
            @JsonProperty("TaskARN")
            String taskArn) {

    }
}
