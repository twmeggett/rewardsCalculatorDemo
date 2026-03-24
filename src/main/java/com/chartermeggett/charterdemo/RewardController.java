package com.chartermeggett.charterdemo;

import org.springframework.core.io.ClassPathResource;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@RestController
@RequestMapping("/rewards")
public class RewardController {

    private final RewardService rewardService;

    private Customer loadMockCustomer() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(
                new ClassPathResource("mock/customer.json").getFile(),
                Customer.class
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to load mock JSON", e);
        }
    }

    public RewardController(RewardService rewardService) {
        this.rewardService = rewardService;
    }

    @GetMapping("/sortedCustomerRewards")
    public Stream<RewardTransaction> sortedCustomerRewards() {
        Customer customer = loadMockCustomer();
        return rewardService.sortedRewardTransactions(List.of(customer.transactions()));

    }

    @GetMapping("/customerTotalsByQuarter")
    public Map<String, SpendingSummary> customerRewards() {
        Customer customer = loadMockCustomer();
        return rewardService.rewardTransactionTotalsByQuarter(List.of(customer.transactions()));
    }
}
