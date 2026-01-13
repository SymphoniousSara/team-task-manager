package com.symphony.user_service.repository;

import com.symphony.user_service.model.Team;
import com.symphony.user_service.model.User;
import io.micrometer.common.KeyValues;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TeamRepository extends JpaRepository<Team, Long> {

    List<Team> findByCreatedBy(User user);

    @Query("SELECT t FROM Team t JOIN t.members m WHERE m.id = :userId")
    List<Team> findTeamsByMemberId(Long userId);

    @Query(value = "SELECT CASE WHEN COUNT(*) > 0 THEN true ELSE false END " +
            "FROM team_members tm " +
            "WHERE tm.team_id = :teamId AND tm.user_id = :userId",
            nativeQuery = true)
    boolean existsByIdAndMembers_Id(@Param("teamId") Long teamId, @Param("userId") Long userId);
}
