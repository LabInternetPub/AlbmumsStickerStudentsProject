package com.tecnocampus.stickercollectionapp.persistence;

import com.tecnocampus.stickercollectionapp.domain.Ban;
import com.tecnocampus.stickercollectionapp.domain.IDs.BanId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BanRepository extends JpaRepository<Ban, BanId> {




}
