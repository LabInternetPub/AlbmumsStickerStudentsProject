package com.tecnocampus.stickercollectionapp.persistence;

import com.tecnocampus.stickercollectionapp.domain.Trade;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TradeRepository extends JpaRepository<Trade, Long> {

}