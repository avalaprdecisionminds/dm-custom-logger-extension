package com.dm.mule.logger.internal;

import static org.mule.runtime.extension.api.annotation.param.MediaType.ANY;

import com.dm.mule.logger.api.processor.*;
import com.dm.mule.logger.internal.config.CustomLoggerConfiguration;
import java.io.InputStream;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.mule.runtime.api.component.location.ComponentLocation;
import org.mule.runtime.api.streaming.CursorProvider;
import org.mule.runtime.api.streaming.bytes.CursorStream;
import org.mule.runtime.core.api.util.IOUtils;
import org.mule.runtime.extension.api.annotation.param.Config;
import org.mule.runtime.extension.api.annotation.param.MediaType;
import org.mule.runtime.extension.api.annotation.param.ParameterGroup;
import org.mule.runtime.extension.api.annotation.param.display.DisplayName;
import org.mule.runtime.extension.api.runtime.operation.Result;
import org.mule.runtime.extension.api.runtime.parameter.CorrelationInfo;
import org.mule.runtime.extension.api.runtime.parameter.ParameterResolver;
import org.mule.runtime.extension.api.runtime.streaming.StreamingHelper;

/**
 * Author: Chakri Bonthala
 * 
 * Main logger operation that logs events with configurable parameters.
 */
public class CustomLoggerOperation {

  @MediaType(value = ANY, strict = false)
  @DisplayName("Logger")
  public void log(@ParameterGroup(name = "Logger") LogProperties logProperties,
      @ParameterGroup(name = "Additional Options") AdditionalProperties additionalProperties,
      @Config CustomLoggerConfiguration loggerConfig,
      ComponentLocation location,
      CorrelationInfo correlationInfo,
      StreamingHelper streamingHelper) {
    // Preserve payload for all levels so INFO logs can include it as well
    transformPayload(logProperties, loggerConfig, streamingHelper);
    loggerConfig.getLogger().log(logProperties, additionalProperties,
        loggerConfig, location, correlationInfo.getCorrelationId());
  }

  /**
   * Convert payload object to Byte Array when payload resolves to a
   * CursorProvider instance
   * otherwise, return null
   *
   * @since 2.1.0
   * @return byte array or null
   */
  byte[] convertToByteArray(Object payload, StreamingHelper streamingHelper) {
    Object resolved = streamingHelper.resolveCursorProvider(payload);
    if (resolved instanceof CursorProvider) {
      CursorStream cursorStream = ((CursorProvider<CursorStream>) resolved).openCursor();
      return IOUtils.toByteArray(cursorStream);
    } else {
      return null;
    }
  }

  /**
   * Make transformations to payload based on logger configuration
   *
   * @since 2.1.0
   */
  void transformPayload(LogProperties logProperties, CustomLoggerConfiguration loggerConfig,
      StreamingHelper streamingHelper) {
    ParameterResolver<String> payload = logProperties.getPayload();
    if (payload == null || logProperties.getLevel() == null)
      return;
    if (logProperties.getLevel() == LogProperties.LogLevel.DEBUG) {
      setEncryptedPayloadIfNeeded(logProperties, loggerConfig, streamingHelper, null);
    }
  }

  /**
   * If encryption algorithm configuration is not null, encrypt payload using AES CBC mode
   * Set the encryption payload in logProperties to base64 string
   *
   * @since 2.1.0
   */
  void setEncryptedPayloadIfNeeded(LogProperties logProperties, CustomLoggerConfiguration loggerConfig,
      StreamingHelper streamingHelper, Result<InputStream, Void> executeCompress) {
    /*
     * If encryption algorithm is not null, encrypt the payload using AES CBC mode
     * Check if payload has already been compressed, if so encrypt the compressed string.
     * If no compression, encrypt raw payload
     */
    EncryptionAlgorithm encryptionAlgorithm = loggerConfig.getEncryptionAlgorithm();
    ParameterResolver<String> encryptionKeyResolver = loggerConfig.getEncryptionKey();
    if (encryptionAlgorithm != null) {
      String encryptionKey = encryptionKeyResolver != null ? encryptionKeyResolver.resolve() : null;
      if (encryptionKey == null) {
        throw new RuntimeException("Encryption key must be provided when encryption algorithm is configured");
      }
      try {
        byte[] dataToEncrypt;
        if (executeCompress != null) {
          dataToEncrypt = convertToByteArray(executeCompress.getOutput(), streamingHelper);
        } else {
          dataToEncrypt = logProperties.getPayload().resolve().getBytes();
        }
        
        // Derive encryption key from configured secret
        int keySize = encryptionAlgorithm == EncryptionAlgorithm.AES_128_CBC ? 128 : 256;
        byte[] key = deriveKeyFromKey(encryptionKey, keySize);
        
        // Create cipher and encrypt
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        IvParameterSpec iv = new IvParameterSpec(new byte[16]); // Zero IV for deterministic encryption
        SecretKeySpec secretKey = new SecretKeySpec(key, 0, key.length, "AES");
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, iv);
        
        byte[] encryptedData = cipher.doFinal(dataToEncrypt);
        String encryptedString = java.util.Base64.getEncoder().encodeToString(encryptedData);
        logProperties.setEncryptedPayload(encryptedString);
      } catch (Exception e) {
        throw new RuntimeException("Encryption Error", e);
      }
    }
  }
  
  /**
   * Derive encryption key from configured value using simple hash-based derivation
   */
  private byte[] deriveKeyFromKey(String encryptionKey, int keySize) throws Exception {
    // Use MessageDigest to derive a consistent key from the provided key string
    java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
    byte[] keyBytes = encryptionKey.getBytes();
    byte[] digest = md.digest(keyBytes);
    
    // Use first 16 bytes for AES-128, all 32 bytes for AES-256
    int keyLength = keySize / 8; // Convert bits to bytes
    byte[] key = new byte[keyLength];
    System.arraycopy(digest, 0, key, 0, keyLength);
    return key;
  }
}
