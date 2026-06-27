package com.bidforsure.tools.settings.repositories;

import com.bidforsure.tools.settings.models.AppConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AppConfigRepo extends JpaRepository<AppConfig, Long> {
    Optional<AppConfig> findByKey(String sendOtpDisabled);
}
