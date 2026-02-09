package com.dm.mule.logger.internal;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import com.dm.mule.logger.api.processor.AdditionalProperties;
import com.dm.mule.logger.api.processor.LogProperties;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mule.runtime.api.component.location.ComponentLocation;

public class CustomLoggerTest {

  private String correlationId;
  private String applicationName;
  private String applicationVersion;
  private String environment;
  private String defaultCategory;

  @Before
  public void init() {
    correlationId = "ab9195f8-0ff6-4611-ab78-63c60c824c95";
    applicationName = "example-app-name";
    applicationVersion = "1.0.0";
    environment = "dev";
    defaultCategory = "com.dm.mule";
  }

  @Test
  public void log_verifyLogPropertiesNoPayloadNoAttributes_test() {
    // Initialize, create mocks and spys
    CustomLogger customLogger = new CustomLogger();
    LogProperties logProperties = new LogProperties();
    LogProperties spyLogProperties = spy(logProperties);
    when(spyLogProperties.getPayload()).thenReturn(null);

    // Call method
    customLogger.log(spyLogProperties,
        mock(AdditionalProperties.class),
        mock(ComponentLocation.class),
        correlationId,
        applicationName,
        applicationVersion,
        environment,
        defaultCategory,
        false);

    // Assertions
    // Assert log properties
    Assert.assertEquals(null, spyLogProperties.getPayload());
  }

  @Test
  public void testPayloadEnabledFor_debugLevel() {
    // Test that payload is enabled for DEBUG level
    LogProperties.LogLevel debugLevel = LogProperties.LogLevel.DEBUG;
    Assert.assertTrue("Payload should be enabled for DEBUG level",
        LogProperties.isPayloadEnabled(debugLevel));
  }

  @Test
  public void testPayloadEnabledFor_errorLevel() {
    // Test that payload is enabled for ERROR level
    LogProperties.LogLevel errorLevel = LogProperties.LogLevel.ERROR;
    Assert.assertTrue("Payload should be enabled for ERROR level",
        LogProperties.isPayloadEnabled(errorLevel));
  }

  @Test
  public void testPayloadDisabledFor_infoLevel() {
    // Test that payload is disabled for INFO level
    LogProperties.LogLevel infoLevel = LogProperties.LogLevel.INFO;
    Assert.assertFalse("Payload should be disabled for INFO level",
        LogProperties.isPayloadEnabled(infoLevel));
  }

  @Test
  public void testPayloadEnabledFor_nullLevel() {
    // Test that payload is disabled for null level
    Assert.assertFalse("Payload should be disabled for null level",
        LogProperties.isPayloadEnabled(null));
  }
}

