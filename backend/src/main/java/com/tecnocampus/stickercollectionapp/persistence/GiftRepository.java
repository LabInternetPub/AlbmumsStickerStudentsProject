package com.tecnocampus.stickercollectionapp.persistence;

import com.tecnocampus.stickercollectionapp.domain.Gift;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GiftRepository extends JpaRepository<Gift, Long> {

}