package com.dm.mule.logger.internal.config;

import static org.mule.runtime.api.i18n.I18nMessageFactory.createStaticMessage;

import com.dm.mule.logger.api.processor.EncryptionAlgorithm;
import com.dm.mule.logger.internal.CustomLogger;
import com.dm.mule.logger.internal.CustomLoggerOperation;
import com.dm.mule.logger.internal.CustomLoggerRegistrationService;
import javax.inject.Inject;
import org.mule.runtime.api.exception.MuleException;
import org.mule.runtime.api.lifecycle.Initialisable;
import org.mule.runtime.api.lifecycle.InitialisationException;
import org.mule.runtime.api.lifecycle.Startable;
import org.mule.runtime.api.meta.ExpressionSupport;
import org.mule.runtime.extension.api.annotation.Expression;
import org.mule.runtime.extension.api.annotation.Operations;
import org.mule.runtime.extension.api.annotation.param.Optional;
import org.mule.runtime.extension.api.annotation.param.Parameter;
import org.mule.runtime.extension.api.annotation.param.display.*;
import org.mule.runtime.extension.api.runtime.parameter.ParameterResolver;
import org.slf4j.LoggerFactory;

/**
 * This class represents an extension configuration, values set in this class
 * are commonly used across multiple
 * operations since they represent something core from the extension.
 */
@Operations({ CustomLoggerOperation.class })
public class CustomLoggerConfiguration implements Startable, Initialisable {

  private final org.slf4j.Logger classLogger = LoggerFactory.getLogger(CustomLoggerConfiguration.class);
  public static final String DEFAULT_CATEGORY = "com.dm.api";
  public static final String DEFAULT_APP_NAME = "#[app.name]";
  public static final String DEFAULT_ENV = "#[p('mule.env')]";
  public static final String EXAMPLE_APP_VERSION = "#[p('app.version')]";
  public static final String ENCRYPTION_KEY = "#[p('encrypt.key')]";

  @Parameter
  @DisplayName("Application Name")
  @Summary("Name of the MuleSoft Application")
  @Optional(defaultValue = DEFAULT_APP_NAME)
  private String applicationName;

  @Parameter
  @DisplayName("Application Version")
  @Summary("Version of the MuleSoft Application")
  @Example(EXAMPLE_APP_VERSION)
  private String applicationVersion;

  @Parameter
  @DisplayName("Environment")
  @Summary("MuleSoft Environment")
  @Optional(defaultValue = DEFAULT_ENV)
  private String environment;

  @Parameter
  @DisplayName("Base Log Category")
  @Summary("A string which will be prefixed to all log category suffixes defined in the loggers")
  @Optional(defaultValue = DEFAULT_CATEGORY)
  private String defaultCategory;

  @Parameter
  @DisplayName("Format as JSON")
  @Summary("Writes the Log message as JSON String. This can be useful where appenders (eg. OpenTelemetry) does not support using layouts but backend system requires a JSON formatted message.")
  @Optional(defaultValue = "false")
  @Expression(ExpressionSupport.NOT_SUPPORTED)
  private boolean formatAsJson;

  @Parameter
  @DisplayName("Encryption Algorithm (AES CBC mode)")
  @Summary("Choose AES-128-CBC or AES-256-CBC to encrypt the payload before logging. Requires an encryption key.")
  @Optional()
  @Expression(ExpressionSupport.NOT_SUPPORTED)
  @Placement(tab = "Encryption", order = 1)
  private EncryptionAlgorithm encryptionAlgorithm;

  @Parameter
  @DisplayName("Encryption Key (script supported)")
  @Summary("Key to use with encryption algorithm to encrypt payload value (expressions supported)")
  @Optional(defaultValue = ENCRYPTION_KEY)
  @Expression(ExpressionSupport.SUPPORTED)
  @Placement(tab = "Encryption", order = 2)
  private ParameterResolver<String> encryptionKey;

  @Inject
  CustomLoggerRegistrationService customLoggerRegistrationService;

  private CustomLogger logger;

  public String getApplicationName() {
    return applicationName;
  }

  public String getApplicationVersion() {
    return applicationVersion;
  }

  public String getEnvironment() {
    return environment;
  }

  public String getDefaultCategory() {
    return defaultCategory;
  }

  public CustomLogger getLogger() {
    return logger;
  }

  public boolean isFormatAsJson() {
    return formatAsJson;
  }

  public EncryptionAlgorithm getEncryptionAlgorithm() {
    return encryptionAlgorithm;
  }

  public ParameterResolver<String> getEncryptionKey() {
    return encryptionKey;
  }

  /**
   * This method is invoked by the MuleSoft application when the DM Custom
   * Logger is invoked to create the connection.
   * It creates a CustomLogger object based on the config properties provided by
   * configuration provided in MuleSoft application.
   *
   * @throws MuleException
   *
   */
  @Override
  public void start() throws MuleException {
    this.logger = new CustomLogger();
    customLoggerRegistrationService.setConfig(this);
  }

  /**
   * Validation for any parameters. Such as, two optional parameters that, when
   * used, are depdendent on each other
   *
   * @since 2.1.0
   * @throws InitialisationException
   */
  @Override
  public void initialise() throws InitialisationException {
    EncryptionAlgorithm encryptionAlgorithm = this.getEncryptionAlgorithm();
    ParameterResolver<String> encryptionKey = this.getEncryptionKey();
    if (encryptionAlgorithm != null && encryptionKey == null) {
      throw new InitialisationException(
          createStaticMessage("Encryption Key must be provided if encryption algorithm is being used"),
          this);
    } else if (encryptionAlgorithm == null && encryptionKey != null) {
      throw new InitialisationException(createStaticMessage(
          "Encryption Algorithm must be provided if encryption key is being supplied"), this);
    }
  }
}
