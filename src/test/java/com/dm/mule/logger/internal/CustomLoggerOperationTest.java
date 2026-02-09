package com.dm.mule.logger.internal;

import static org.mockito.Mockito.*;

import com.dm.mule.logger.api.processor.*;
import com.dm.mule.logger.internal.config.CustomLoggerConfiguration;
import java.io.InputStream;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mule.runtime.api.component.location.ComponentLocation;
import org.mule.runtime.api.exception.MuleException;
import org.mule.runtime.extension.api.runtime.operation.Result;
import org.mule.runtime.extension.api.runtime.parameter.CorrelationInfo;
import org.mule.runtime.extension.api.runtime.parameter.ParameterResolver;
import org.mule.runtime.extension.api.runtime.streaming.StreamingHelper;

public class CustomLoggerOperationTest {

  private String examplePayload;

  @Before
  public void init() {

    examplePayload = "Example Payload Text";

  }

  @Test
  public void log_verifyNoPayloadTransformation_test() {
    CustomLoggerOperation customLoggerOperation = new CustomLoggerOperation();

    // create mock for custom logger and mock log() method so it's never called
    CustomLoggerConfiguration loggerConfig = mock(CustomLoggerConfiguration.class);
    CustomLogger logger = mock(CustomLogger.class);
    doNothing().when(logger).log(any(), any(), any(), any(), any());
    when(loggerConfig.getLogger()).thenReturn(logger);

    LogProperties logProperties = mock(LogProperties.class);
    when(logProperties.getPayload()).thenReturn(null);

    customLoggerOperation.log(logProperties,
        mock(AdditionalProperties.class),
        loggerConfig,
        mock(ComponentLocation.class),
        mock(CorrelationInfo.class),
        mock(StreamingHelper.class));

    // Verify that logger.log() was called
    verify(logger).log(any(), any(), any(), any(), any());
  }

  @Test
  public void log_encryptedPayloadIsSet_compressionNull_test() throws MuleException {
    // mock and spy inits
    CustomLoggerOperation customLoggerOperation = new CustomLoggerOperation();
    CustomLoggerOperation spyCustomLoggerOperation = spy(customLoggerOperation);
    LogProperties logProperties = new LogProperties();
    LogProperties spyLogProperties = spy(logProperties);
    Result<InputStream, Void> executeCompress = null;
    ParameterResolver<String> resolver = mock(ParameterResolver.class);
    String encryptionKey = "example-password";
    ParameterResolver<String> encryptionKeyResolver = mock(ParameterResolver.class);

    // create mock for custom logger and mock log() method so it's never called
    CustomLoggerConfiguration loggerConfig = mock(CustomLoggerConfiguration.class);
    CustomLogger logger = mock(CustomLogger.class);
    doNothing().when(logger).log(any(), any(), any(), any(), any());
    when(loggerConfig.getLogger()).thenReturn(logger);

    // Mock payload and encryption algorithm values, compression is null
    when(resolver.resolve()).thenReturn(examplePayload);
    when(spyLogProperties.getPayload()).thenReturn(resolver);
    when(loggerConfig.getEncryptionAlgorithm()).thenReturn(EncryptionAlgorithm.AES_256_CBC);
    when(loggerConfig.getEncryptionKey()).thenReturn(encryptionKeyResolver);
    when(encryptionKeyResolver.resolve()).thenReturn(encryptionKey);

    // mock response from convertToByteArray
    doReturn(examplePayload.getBytes()).when(spyCustomLoggerOperation)
        .convertToByteArray(any(), any());

    // call method
    spyCustomLoggerOperation.setEncryptedPayloadIfNeeded(spyLogProperties,
        loggerConfig,
        mock(StreamingHelper.class),
        executeCompress);

    // assertions - verify encrypted payload is set
    Assert.assertNotNull(spyLogProperties.getEncryptedPayload());
  }

  @Test
  public void log_encryptedPayloadIsSet_compressionNotNull_test() throws MuleException {
    // mock and spy inits
    CustomLoggerOperation customLoggerOperation = new CustomLoggerOperation();
    CustomLoggerOperation spyCustomLoggerOperation = spy(customLoggerOperation);
    LogProperties logProperties = new LogProperties();
    LogProperties spyLogProperties = spy(logProperties);
    ParameterResolver<String> resolver = mock(ParameterResolver.class);
    String encryptionKey = "example-password";
    ParameterResolver<String> encryptionKeyResolver = mock(ParameterResolver.class);

    // create mock for custom logger and mock log() method so it's never called
    CustomLoggerConfiguration loggerConfig = mock(CustomLoggerConfiguration.class);
    CustomLogger logger = mock(CustomLogger.class);
    doNothing().when(logger).log(any(), any(), any(), any(), any());
    when(loggerConfig.getLogger()).thenReturn(logger);

    // Mock payload and encryption algorithm values
    when(resolver.resolve()).thenReturn(examplePayload);
    when(spyLogProperties.getPayload()).thenReturn(resolver);
    when(loggerConfig.getEncryptionAlgorithm()).thenReturn(EncryptionAlgorithm.AES_256_CBC);
    when(loggerConfig.getEncryptionKey()).thenReturn(encryptionKeyResolver);
    when(encryptionKeyResolver.resolve()).thenReturn(encryptionKey);

    // mock response from convertToByteArray
    Result<InputStream, Void> executeCompress = mock(Result.class);
    doReturn(examplePayload.getBytes()).when(spyCustomLoggerOperation)
        .convertToByteArray(any(), any());

    // call method
    spyCustomLoggerOperation.setEncryptedPayloadIfNeeded(spyLogProperties,
        loggerConfig,
        mock(StreamingHelper.class),
        executeCompress);

    // assertions - verify encrypted payload is set
    Assert.assertNotNull(spyLogProperties.getEncryptedPayload());
  }
}
