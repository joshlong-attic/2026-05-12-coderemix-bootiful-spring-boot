package com.example.adoptions.cats;

import org.springframework.context.annotation.Configuration;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.service.registry.ImportHttpServices;

import java.util.concurrent.atomic.AtomicInteger;

@Configuration
@ImportHttpServices(CatFactsClient.class)
class CatsConfiguration {
}

@Controller
@ResponseBody
class CatsFactsController {


    private final CatFactsClient client;

    private final AtomicInteger counter = new AtomicInteger(0);

    CatsFactsController(CatFactsClient client) {
        this.client = client;
    }

    @Retryable(maxRetries = 5, includes = IllegalStateException.class)
    @GetMapping("/cats")
    CatFacts facts() {

        if (this.counter.getAndIncrement() < 5) {
            IO.println("no facts!");
            throw new IllegalStateException("Boom!");
        }
        IO.println("facts!");
        return client.facts();
    }
}
