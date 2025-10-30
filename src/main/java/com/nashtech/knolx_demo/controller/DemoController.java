package com.nashtech.knolx_demo.controller;
import com.nashtech.knolx_demo.service.DemoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class DemoController {

    private static final Logger logger = LoggerFactory.getLogger(DemoController.class);
    private final DemoService demoService;

    public DemoController(DemoService demoService) {
        this.demoService = demoService;
    }

    @GetMapping("/process")
    public String process(@RequestParam(defaultValue = "Hello") String payload) {
        logger.info("Received request to process payload of size {}", payload.length());
        String result = demoService.processRequest(payload);
        logger.debug("Processing result: {}", result);
        return result;
    }
}
