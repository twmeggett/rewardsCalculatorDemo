package com.chartermeggett.charterdemo;

import java.time.LocalDate;

public record RewardTransaction(
        LocalDate date,
        String description,
        double amount,
        int rewardPoints
) {}

