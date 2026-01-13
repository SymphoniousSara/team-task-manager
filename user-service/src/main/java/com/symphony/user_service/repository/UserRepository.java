package com.symphony.user_service.repository;


import com.symphony.user_service.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByGoogleId(String googleId);

    //Custom JPQL (Java Persistence Query Language)
    @Query("SELECT u FROM User u JOIN FETCH u.roles WHERE u.email = :email")
    Optional<User> findByEmailWithRoles(String email);
    boolean existsByEmail(String email);

    @Query(value = "SELECT team_id FROM team_members WHERE user_id = :userId",
            nativeQuery = true)
    List<Long> findTeamIdsByUserId(@Param("userId") Long userId);
}
