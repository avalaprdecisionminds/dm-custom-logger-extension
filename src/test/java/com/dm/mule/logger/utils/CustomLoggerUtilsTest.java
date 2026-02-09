package com.dm.mule.logger.utils;

import com.dm.mule.logger.internal.config.CustomLoggerConfiguration;
import com.dm.mule.logger.internal.utils.CustomLoggerUtils;
import org.junit.Assert;
import org.junit.Test;

public class CustomLoggerUtilsTest {

  @Test
  public void initLogger() {

    // Default category with no override
    String logger = CustomLoggerUtils.initLogger(CustomLoggerConfiguration.DEFAULT_CATEGORY, "").getName();
    Assert.assertEquals(CustomLoggerConfiguration.DEFAULT_CATEGORY, logger);

    // Default category with leading and trailing periods to trim
    logger = CustomLoggerUtils.initLogger(CustomLoggerConfiguration.DEFAULT_CATEGORY + ".", "").getName();
    Assert.assertEquals(CustomLoggerConfiguration.DEFAULT_CATEGORY, logger);
    logger = CustomLoggerUtils.initLogger(".." + CustomLoggerConfiguration.DEFAULT_CATEGORY + "..", "").getName();
    Assert.assertEquals(CustomLoggerConfiguration.DEFAULT_CATEGORY, logger);

    // Default category with override category suffix
    logger = CustomLoggerUtils.initLogger(CustomLoggerConfiguration.DEFAULT_CATEGORY + ".", "com.test").getName();
    Assert.assertEquals("com.dm.api.com.test", logger);

    // Override category with leading and trailing periods
    logger = CustomLoggerUtils.initLogger(CustomLoggerConfiguration.DEFAULT_CATEGORY + ".", ".com.test.").getName();
    Assert.assertEquals("com.dm.api.com.test", logger);
  }
}
