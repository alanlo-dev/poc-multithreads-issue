package com.example.multithread.controller;

import com.example.multithread.service.CounterService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/counter")
public class CounterController {

    private final CounterService counterService;

    public CounterController(CounterService counterService) {
        this.counterService = counterService;
    }

    @PostMapping("/run")
    public CounterService.CounterResult runTest(
            @RequestParam(defaultValue = "10") int threads,
            @RequestParam(defaultValue = "1000") int increments) throws InterruptedException {
        counterService.setThreadCount(threads);
        counterService.setIncrementsPerThread(increments);
        return counterService.runTest();
    }
}
