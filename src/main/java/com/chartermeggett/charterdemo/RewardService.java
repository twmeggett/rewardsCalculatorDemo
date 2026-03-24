package com.chartermeggett.charterdemo;

import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class RewardService {

    public static final List<RewardBreak> DEFAULT_REWARD_BREAKS = List.of(
        new RewardBreak(50, 1),
        new RewardBreak(100, 2)
    );

    public int computeRewards(int transactionAmount) {
        return computeRewards(transactionAmount, DEFAULT_REWARD_BREAKS);
    }

    public int computeRewards(int transactionAmount, List<RewardBreak> rewardBreaks) {

        int zeroRewardThresh = rewardBreaks.stream()
            .mapToInt(RewardBreak::thresh)
            .min()
            .orElse(0);

        if (transactionAmount < zeroRewardThresh) {
            return 0;
        }

        int initialAcc = transactionAmount - zeroRewardThresh;

        return rewardBreaks.stream()
            .sorted(Comparator.comparingInt(RewardBreak::thresh))
            .reduce(
                new RewardAcc(initialAcc, 0),
                (acc, breakpoint) -> {

                    boolean hasNext = rewardBreaks.indexOf(breakpoint) < rewardBreaks.size() - 1;

                    int rewardablePoints = hasNext
                        ? Math.min(acc.acc(), breakpoint.thresh())
                        : acc.acc();

                    int newPoints = acc.points() + rewardablePoints * breakpoint.multi();
                    int newAcc = Math.max(acc.acc() - rewardablePoints, 0);

                    return new RewardAcc(newAcc, newPoints);
                },
                (a, b) -> a
            )
            .points();
    }

    public Stream<RewardTransaction> sortedRewardTransactions(List<CustomerTransaction> transactions) {
        return transactions.stream()
            .map(t -> new RewardTransaction(
                t.date(),
                t.description(),
                t.amount(),
                computeRewards((int) t.amount())
            ))
            .sorted(Comparator.comparing(RewardTransaction::date)); // ensures chronological order
    }

    public Map<String, SpendingSummary> rewardTransactionTotalsByQuarter(List<CustomerTransaction> transactions) {
        Map<String, SpendingSummary> monthly = sortedRewardTransactions(transactions) // ensures chronological order
            .collect(Collectors.groupingBy(
                t -> t.date().getMonth().toString(),
                LinkedHashMap::new,   // preserves month order
                Collectors.collectingAndThen(
                    Collectors.toList(),
                    list -> {
                        double totalAmount = list.stream()
                          .mapToDouble(RewardTransaction::amount)
                          .sum();

                        int totalPoints = list.stream()
                            .mapToInt(RewardTransaction::rewardPoints)
                            .sum();

                        return new SpendingSummary(totalAmount, totalPoints);
                    }
                )
            ));

        double totalAmount = monthly.values().stream()
            .mapToDouble(SpendingSummary::totalAmount)
            .sum();

        int totalPoints = monthly.values().stream()
            .mapToInt(SpendingSummary::totalPoints)
            .sum();

        SpendingSummary totalSummary = new SpendingSummary(totalAmount, totalPoints);

        Map<String, SpendingSummary> result = new LinkedHashMap<>(monthly);

        result.put("TOTAL", totalSummary);

        return result;
    }
}
