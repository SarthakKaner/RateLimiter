package com.sarthak.ratelimiter.controller;

import com.sarthak.ratelimiter.model.dto.CreateRuleRequest;
import com.sarthak.ratelimiter.model.dto.RuleResponse;
import com.sarthak.ratelimiter.model.dto.UpdateRuleRequest;
import com.sarthak.ratelimiter.service.AdminRuleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/rules")
@RequiredArgsConstructor
public class AdminRuleController {

    private final AdminRuleService adminRuleService;

    @GetMapping
    public List<RuleResponse> listRules() {
        return adminRuleService.listAllRules();
    }

    @PostMapping
    public ResponseEntity<RuleResponse> createRule(@Valid @RequestBody CreateRuleRequest request) {
        RuleResponse created = adminRuleService.createRule(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public RuleResponse updateRule(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRuleRequest request
    ) {
        return adminRuleService.updateRule(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRule(@PathVariable Long id) {
        adminRuleService.deleteRule(id);
    }
}
