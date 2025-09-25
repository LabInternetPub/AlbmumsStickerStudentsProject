package com.tecnocampus.stickercollectionapp.persistence;

import com.tecnocampus.stickercollectionapp.domain.Achievement;
import com.tecnocampus.stickercollectionapp.domain.Collection;
import com.tecnocampus.stickercollectionapp.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AchievementRepository extends JpaRepository<Achievement, Long> {

    @Query("""
        SELECT a
        FROM Achievement a
        WHERE a.collection = :collection
    """)
    Optional<Achievement> findByCollection(Collection collection);

    @Query("""
        SELECT a
        FROM Achievement a
        WHERE a.collection.user = :user
    """)
    List<Achievement> findByCollection_User(User user);
}