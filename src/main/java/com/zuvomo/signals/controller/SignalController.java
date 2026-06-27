package com.zuvomo.signals.controller;

import java.util.List;

import com.zuvomo.signals.dto.CreateSignalRequest;
import com.zuvomo.signals.dto.SignalResponse;
import com.zuvomo.signals.dto.SignalStatusResponse;
import com.zuvomo.signals.service.TradingSignalService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/signals")
public class SignalController {

    private final TradingSignalService service;

    public SignalController(TradingSignalService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SignalResponse create(@Valid @RequestBody CreateSignalRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<SignalResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public SignalResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/{id}/status")
    public SignalStatusResponse findStatusById(@PathVariable Long id) {
        return service.findStatusById(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
