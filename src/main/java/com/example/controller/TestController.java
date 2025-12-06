package com.example.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("test")
public class TestController {

    /**
     * - Does NOT block the Netty event-loop thread.
     * - If multiple requests hit this API at the same time,
     *   they are handled CONCURRENTLY using reactive scheduling.
     * - Data is sent as a STREAM (Server-Sent Events), not as one full response.
     * - Each client receives elements every 2 seconds independently.
     */
    @GetMapping(value = "/hello/async", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> helloWorldTest() {

        List<String> strList = List.of("hello", "how", "are", "you", "this", "is", "example");

        return Flux.fromIterable(strList)
                .delayElements(Duration.ofSeconds(2))
                .log()
                .doOnComplete(this::onComplete);
    }

    public void onComplete() {
        System.out.println("api done");
    }

    /**
     * - Uses Thread.sleep → blocks the request-handling thread.
     * - While this request is sleeping, the same thread cannot handle other requests.
     * - Under load, this can reduce throughput and scalability.
     * - This behaves like Spring MVC style blocking calls.
     */
    @GetMapping(value = "/hello/sync")
    public List<String> helloWorldTestSync() throws InterruptedException {

        List<String> strList = List.of("hello", "how", "are", "you", "this", "is", "example");

        TimeUnit.SECONDS.sleep(10); // ❌ Blocking call
        return strList;
    }
}

