package com.justin.app.home_inventory.infra.logging;

import ch.qos.logback.classic.LoggerContext;
import jakarta.annotation.PostConstruct;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.info.GitProperties;
import org.springframework.stereotype.Component;

@Component
public class GitInfoLoggingInitializer {

    @Autowired GitProperties gitProperties;

  @PostConstruct
  public void init() {
      final String shortCommitId = gitProperties.getShortCommitId();
      ((LoggerContext)LoggerFactory.getILoggerFactory())
              .putProperty("commitHash", shortCommitId);
  }
}
