package com.tecnocampus.stickercollectionapp.application.service;

import com.tecnocampus.stickercollectionapp.application.exceptions.NotFoundException;
import com.tecnocampus.stickercollectionapp.domain.Trade;
import com.tecnocampus.stickercollectionapp.persistence.TradeRepository;
import com.tecnocampus.stickercollectionapp.util.ServiceHelper;
import jakarta.annotation.PreDestroy;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.concurrent.*;

@Service
public class TradeExpirationService {

    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private final ConcurrentHashMap<Long, ScheduledFuture<?>> scheduledTasks = new ConcurrentHashMap<>();

    private final TradeRepository tradeRepository;
    private final ServiceHelper helper;

    public TradeExpirationService(TradeRepository tradeRepository, ServiceHelper helper) {
        this.tradeRepository = tradeRepository;
        this.helper = helper;
    }


    @Transactional
    public synchronized void tradeExpirationTimer(Trade trade) {
        // Cancel existing timer for this trade
        ScheduledFuture<?> previousTask = scheduledTasks.get(trade.getId());
        if (previousTask != null && !previousTask.isDone()) {
            previousTask.cancel(false);
        }

        // Schedule a new expiration task
        ScheduledFuture<?> newTask = scheduler.schedule(() -> expireTrade(trade), 5, TimeUnit.MINUTES);
        scheduledTasks.put(trade.getId(), newTask);
    }

    @Transactional
    protected void expireTrade(Trade trade) {
        try {
            Trade dbTrade = helper.findEntityOrThrow(trade.getId(), tradeRepository, "Trade");
            dbTrade.expireTrade();
            tradeRepository.save(dbTrade);
        } catch (Exception e) {
            handleException(e);
        }
    }

    @PreDestroy
    public void shutdownScheduler() {
        scheduler.shutdown();
        scheduledTasks.forEach((_, task) -> task.cancel(false));
        scheduledTasks.clear();
    }

    private void handleException(Exception e) {
        System.err.println("Error in expireTrade" + ": " + e.getMessage());
    }
}
