package com.rallyapp.rallymaster;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.AutoConfigurationPackage;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import com.github.hwc2243.upgrade.entity.UpgradeEntity;

@SpringBootApplication
@AutoConfigurationPackage(basePackageClasses = {RallyMasterServerApplication.class, UpgradeEntity.class})
@EnableJpaRepositories(basePackages = {
    "com.rallyapp.rallymaster.persistence",
    "com.rallyapp.rallymaster.competition",
    "com.github.hwc2243.upgrade.persistence"})
public class RallyMasterServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(RallyMasterServerApplication.class, args);
	}

}
