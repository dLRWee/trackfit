package io.dlrwee.trackfit.security;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

public interface PersistentLoginRepository extends JpaRepository<PersistentLogin, String> {

    @Transactional
    void deleteByUsername(String username);
}
