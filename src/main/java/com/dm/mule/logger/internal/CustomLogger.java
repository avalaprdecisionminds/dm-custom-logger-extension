package com.dm.mule.logger.internal;

import com.dm.mule.logger.api.processor.AdditionalProperties;
import com.dm.mule.logger.api.processor.LogProperties;
import com.dm.mule.logger.internal.config.CustomLoggerConfiguration;
import com.dm.mule.logger.internal.utils.CustomLoggerUtils;
import com.google.gson.Gson;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.message.MapMessage;
import org.apache.logging.log4j.message.Message;
import org.apache.logging.log4j.message.ObjectMessage;
import org.apache.logging.log4j.message.SimpleMessage;
import org.mule.runtime.api.component.location.ComponentLocation;
import org.mule.runtime.extension.api.runtime.parameter.ParameterResolver;
import org.slf4j.LoggerFactory;

public class CustomLogger {

  private static final org.slf4j.Logger classLogger = LoggerFactory.getLogger(CustomLogger.class);
  // TODO: Create Logger Cache

  private static final Map<LogProperties.LogLevel, Level> levelMap = new HashMap<LogProperties.LogLevel, Level>() {
    {
      put(LogProperties.LogLevel.INFO, Level.INFO);
      put(LogProperties.LogLevel.DEBUG, Level.DEBUG);
      put(LogProperties.LogLevel.ERROR, Level.ERROR);
    }
  };

  /**
   * Formats dates in ISO 8601 format with milliseconds and UTC timezone.
   */
  private static final DateTimeFormatter dateTimeFormatter = DateTimeFormatter
      .ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneId.of("UTC"));

  public void log(LogProperties logProperties,
      AdditionalProperties additionalProperties,
      CustomLoggerConfiguration loggerConfig,
      ComponentLocation location,
      String correlationId) {
    log(logProperties,
        additionalProperties,
        location, correlationId,
        loggerConfig.getApplicationName(),
        loggerConfig.getApplicationVersion(),
        loggerConfig.getEnvironment(),
        loggerConfig.getDefaultCategory(),
        loggerConfig.isFormatAsJson());
  }

  public void log(LogProperties logProperties,
      AdditionalProperties additionalProperties,
      ComponentLocation location,
      String correlationId,
      String applicationName,
      String applicationVersion,
      String environment,
      String defaultCategory,
      boolean formatAsJson) {
    Logger logger = CustomLoggerUtils.initLogger(defaultCategory, logProperties.getCategory());
    Level level = levelMap.get(logProperties.getLevel());
    String correlation = logProperties.getCorrelationId() != null ? logProperties.getCorrelationId()
        : correlationId;

    Map<String, Object> logContext = new LinkedHashMap<>();
    logContext.put("timestamp", dateTimeFormatter.format(Instant.now()));
    logContext.put("appName", applicationName);
    logContext.put("appVersion", applicationVersion);
    logContext.put("env", environment);
    logContext.put("correlationId", correlation);
    logContext.put("message", logProperties.getMessage());

    /*
     * Evaluate payload only when we actually need it
     * Conditionally set payload to log, if encrypted or compressed,
     * base64 encode string being logged
     */
    ParameterResolver<String> payload = logProperties.getPayload();
    if (payload != null && LogProperties.isPayloadEnabled(logProperties.getLevel())) {
      String payloadToLog;
      String encryptedString = logProperties.getEncryptedPayload();
      String compressedString = logProperties.getCompressedPayload();
      String payloadString = payload.resolve();
      if (encryptedString != null) {
        payloadToLog = encryptedString;
      } else if (compressedString != null) {
        payloadToLog = compressedString;
      } else {
        payloadToLog = payloadString;
      }
      logContext.put("payload", payloadToLog);
    }

    if (additionalProperties.isIncludeLocationInfo()) {
      logContext.put("location", getLocationInformation(location));
    }

    writeLog(logContext, logger, level, formatAsJson);
  }

  private void writeLog(Map<String, Object> logContext, Logger logger, Level level, boolean formatAsJson) {
    /*
     * Check system property DM.logger.useMapMessage to turn on MapMessage usage
     * in studio.
     * This allows pattern layout to display specific attributes of the MapMessage
     */
    Message message;
    if ("true".equalsIgnoreCase(System.getProperty("DM.logger.useMapMessage"))) {
      message = new MapMessage<>(logContext);
    } else if (formatAsJson) {
      Gson gson = new Gson();
      String json = gson.toJson(logContext);
      message = new SimpleMessage(json);
    } else {
      message = new ObjectMessage(logContext);
    }
    logger.log(level, message);
  }

  public static Map<String, String> getLocationInformation(ComponentLocation location) {
    Map<String, String> locationInfo = new LinkedHashMap<>();
    locationInfo.put("component", location.getComponentIdentifier().getIdentifier().toString());
    locationInfo.put("rootContainer", location.getRootContainerName());
    locationInfo.put("location", location.getLocation());
    locationInfo.put("fileName", location.getFileName().orElse(""));
    locationInfo.put("lineInFile", String.valueOf(location.getLineInFile().orElse(null)));
    return locationInfo;
  }

}
