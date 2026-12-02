package com.rallyapp.rallymaster.upgrade;

import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

/** Gives no-argument UpgradeAction implementations controlled access to Spring services. */
@Component
public final class UpgradeApplicationContext {
  private static ApplicationContext context;
  public UpgradeApplicationContext(ApplicationContext context) { UpgradeApplicationContext.context = context; }
  public static <T> T getBean(Class<T> type) { return context.getBean(type); }
}
