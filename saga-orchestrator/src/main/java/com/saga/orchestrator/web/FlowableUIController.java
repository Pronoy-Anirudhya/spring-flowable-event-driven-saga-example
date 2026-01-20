package com.saga.orchestrator.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/ui")
public class FlowableUIController {

    @GetMapping("/")
    public String index() {
        return "dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard";
    }

    @GetMapping("/tasks")
    public String tasks() {
        return "tasks";
    }

    @GetMapping("/processes")
    public String processes() {
        return "processes";
    }

    @GetMapping("/metrics")
    public String metrics() {
        return "metrics";
    }

    @GetMapping("/admin")
    public String admin() {
        return "admin";
    }
}