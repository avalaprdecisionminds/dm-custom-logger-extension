package com.dm.mule.logger.api.processor;

import org.mule.runtime.extension.api.annotation.param.Optional;
import org.mule.runtime.extension.api.annotation.param.Parameter;
import org.mule.runtime.extension.api.annotation.param.display.DisplayName;
import org.mule.runtime.extension.api.annotation.param.display.Example;
import org.mule.runtime.extension.api.annotation.param.display.Summary;
import org.mule.runtime.extension.api.runtime.parameter.ParameterResolver;

public class LogProperties {

  @Parameter
  @Optional(defaultValue = "#[correlationId]")
  @DisplayName("Correlation ID")
  @Summary("Correlation UUID. Defaults to current event's correlation id.")
  @Example("#[correlationId]")
  private String correlationId;

  @Parameter
  @Optional
  @DisplayName("Message")
  @Summary("Message to be logged")
  private String message;

  @Parameter
  @DisplayName("Level")
  @Optional(defaultValue = "INFO")
  private LogLevel level;

  @Parameter
  @Optional(defaultValue = "#[write(payload, \"application/json\")]")
  @DisplayName("Payload")
  @Summary("Payload to be logged (DEBUG and ERROR levels)")
  @Example("#[write(payload, \"application/json\")]")
  @EnabledFor(parameterName = "level", values = {"DEBUG", "ERROR"})
  private ParameterResolver<String> payload;

  @Parameter
  @Optional
  @DisplayName("Category")
  @Summary("Override the globally configured log category")
  private String category;

  private String compressedPayload;

  private String encryptedPayload;

  public String getEncryptedPayload() {
    return encryptedPayload;
  }

  public String getCompressedPayload() {
    return compressedPayload;
  }

  public void setCompressedPayload(String compressedPayload) {
    this.compressedPayload = compressedPayload;
  }

  public void setEncryptedPayload(String encryptedPayload) {
    this.encryptedPayload = encryptedPayload;
  }

  public enum LogLevel {
    DEBUG, INFO, ERROR
  }

  /**
   * Payload is enabled for DEBUG and ERROR logs.
   */
  public static boolean isPayloadEnabled(LogLevel level) {
    return level != null && (level == LogLevel.DEBUG || level == LogLevel.ERROR);
  }

  public String getMessage() {
    return message;
  }

  public LogLevel getLevel() {
    return level;
  }

  public String getCategory() {
    return category;
  }

  public String getCorrelationId() {
    return correlationId;
  }

  public ParameterResolver<String> getPayload() {
    return payload;
  }

  public void setCorrelationId(String correlationId) {
    this.correlationId = correlationId;
  }

  public void setMessage(String message) {
    this.message = message;
  }

  public void setPayload(ParameterResolver<String> payload) {
    this.payload = payload;
  }

  public void setLevel(LogLevel level) {
    this.level = level;
  }

  public void setCategory(String category) {
    this.category = category;
  }

  // public void setMessageAttributes(List<MessageAttribute> messageAttributes) {
  // this.messageAttributes = messageAttributes;
  // }
}
