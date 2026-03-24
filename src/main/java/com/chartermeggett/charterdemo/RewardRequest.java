package com.chartermeggett.charterdemo;

import java.util.List;

public record RewardRequest(
        int transactionAmount,
        List<RewardBreak> rewardBreaks
) {}