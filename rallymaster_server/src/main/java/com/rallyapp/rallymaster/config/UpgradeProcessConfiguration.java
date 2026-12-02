package com.rallyapp.rallymaster.config;

import com.github.hwc2243.upgrade.service.UpgradeRunnerService;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan("com.github.hwc2243.upgrade")
public class UpgradeProcessConfiguration {
  @Bean ApplicationRunner databaseUpgrades(UpgradeRunnerService runner) {
    return arguments -> runner.doUpgrade();
  }
}
