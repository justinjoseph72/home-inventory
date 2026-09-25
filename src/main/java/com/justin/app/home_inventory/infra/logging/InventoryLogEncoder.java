package com.justin.app.home_inventory.infra.logging;

import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.Map;

import ch.qos.logback.classic.pattern.TargetLengthBasedClassNameAbbreviator;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.spi.IThrowableProxy;
import ch.qos.logback.classic.spi.ThrowableProxyUtil;
import ch.qos.logback.core.encoder.EncoderBase;
import tools.jackson.databind.ObjectMapper;

public class InventoryLogEncoder extends EncoderBase<ILoggingEvent> {

    private final ObjectMapper mapper = new ObjectMapper();
    private final TargetLengthBasedClassNameAbbreviator abbreviator = new TargetLengthBasedClassNameAbbreviator(36);

    @Override
    public byte[] headerBytes() {
        return new byte[0];
    }

    @Override
    public byte[] encode(ILoggingEvent event) {
        try {

            var commitId = getContext().getProperty("commitHash");
            var taskId = getContext().getProperty("taskId");
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("timestamp", event.getInstant().atZone(ZoneId.of("UTC")).toInstant().toString());
            map.put("level", event.getLevel().toString());
            map.put("logger", abbreviator.abbreviate(event.getLoggerName()));
            map.put("commit", commitId);
            map.put("thread", event.getThreadName());
            if (!"na".equals(taskId)) {
                map.put("taskId", taskId);
            }
            map.put("message", event.getFormattedMessage());
            if (!event.getMDCPropertyMap().isEmpty()) {
                map.put("mdc", event.getMDCPropertyMap());
            }

            IThrowableProxy throwable = event.getThrowableProxy();
            if (throwable != null) {
                map.put("exception", ThrowableProxyUtil.asString(throwable));
            }

            return (mapper.writeValueAsString(map) + System.lineSeparator())
                    .getBytes(StandardCharsets.UTF_8);
        } catch (Exception e) {
            return new byte[0];
        }
    }

    @Override
    public byte[] footerBytes() {
        return new byte[0];
    }
}
