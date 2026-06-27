package com.zuvomo.signals.repository;

import java.util.List;

import com.zuvomo.signals.domain.TradingSignal;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TradingSignalRepository extends JpaRepository<TradingSignal, Long> {

    List<TradingSignal> findAllByOrderByCreatedAtDesc();
}
