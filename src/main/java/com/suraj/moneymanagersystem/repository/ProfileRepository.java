package com.suraj.moneymanagersystem.repository;

import com.suraj.moneymanagersystem.entity.ProfileEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import javax.swing.text.html.Option;
import java.util.Optional;

public interface ProfileRepository extends JpaRepository<ProfileEntity,Long> {

    Optional<ProfileEntity> findByEmail(String email);
    Optional<ProfileEntity> findByActivationToken(String token);

    Optional<ProfileEntity> findByEmailAndIsActiveTrue(String email);
}
