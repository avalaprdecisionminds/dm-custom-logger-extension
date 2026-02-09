package com.dm.mule.logger.api.processor;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to mark a parameter as conditionally enabled based on another parameter value.
 * This annotation is used to indicate that a field should only be enabled for specific values
 * of another parameter in the same parameter group.
 * 
 * Example usage:
 * @EnabledFor(parameterName = "level", values = {"DEBUG", "ERROR"})
 * private ParameterResolver<String> payload;
 * 
 * This would enable the payload field only when the level parameter is set to DEBUG or ERROR.
 * The field would be disabled when level is set to INFO.
 */
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface EnabledFor {
  /**
   * Name of the parameter that controls the enabled state
   */
  String parameterName();

  /**
   * Values of the controlling parameter for which this field should be enabled
   */
  String[] values();
}

