package com.zuvomo.signals.service;

import java.util.List;

import com.zuvomo.signals.domain.TradingSignal;
import com.zuvomo.signals.dto.CreateSignalRequest;
import com.zuvomo.signals.dto.SignalResponse;
import com.zuvomo.signals.dto.SignalStatusResponse;
import com.zuvomo.signals.exception.ResourceNotFoundException;
import com.zuvomo.signals.repository.TradingSignalRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TradingSignalService {

    private final TradingSignalRepository repository;
    private final SignalValidationService validationService;
    private final SignalStatusService statusService;

    public TradingSignalService(
            TradingSignalRepository repository,
            SignalValidationService validationService,
            SignalStatusService statusService
    ) {
        this.repository = repository;
        this.validationService = validationService;
        this.statusService = statusService;
    }

    @Transactional
    public SignalResponse create(CreateSignalRequest request) {
        validationService.validateForCreate(request);
        TradingSignal signal = new TradingSignal(
                request.symbol(),
                request.direction(),
                request.entryPrice(),
                request.stopLoss(),
                request.targetPrice(),
                request.entryTime(),
                request.expiryTime()
        );
        return SignalResponse.from(repository.save(signal));
    }

    @Transactional
    public List<SignalResponse> findAll() {
        return repository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::refreshAndMap)
                .toList();
    }

    @Transactional
    public SignalResponse findById(Long id) {
        return SignalResponse.from(refreshAndSave(findEntity(id)));
    }

    @Transactional
    public SignalStatusResponse findStatusById(Long id) {
        return SignalStatusResponse.from(refreshAndSave(findEntity(id)));
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Signal not found: " + id);
        }
        repository.deleteById(id);
    }

    private SignalResponse refreshAndMap(TradingSignal signal) {
        return SignalResponse.from(refreshAndSave(signal));
    }

    private TradingSignal refreshAndSave(TradingSignal signal) {
        TradingSignal refreshed = statusService.refreshStatus(signal);
        return repository.save(refreshed);
    }

    private TradingSignal findEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Signal not found: " + id));
    }
}
