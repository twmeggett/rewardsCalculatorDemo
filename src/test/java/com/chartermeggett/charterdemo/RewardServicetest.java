package com.chartermeggett.charterdemo;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RewardServiceTest {

  @Test
  void computeRewards_shouldCalculateCorrectPoints() {
    RewardService service = new RewardService();

    assertEquals(0, service.computeRewards(20));
    assertEquals(0, service.computeRewards(50));
    assertEquals(25, service.computeRewards(75));
    assertEquals(90, service.computeRewards(120));
    assertEquals(450, service.computeRewards(300));
  }

  @Test
  void rewardTransactionTotalsByMonth_shouldGroupAndSumCorrectly() {
    RewardService service = new RewardService();

    List<CustomerTransaction> tx = List.of(
        new CustomerTransaction(LocalDate.of(2024, 1, 5), "A", 50),
        new CustomerTransaction(LocalDate.of(2024, 1, 10), "B", 100),
        new CustomerTransaction(LocalDate.of(2024, 2, 1), "C", 200)
    );

    Map<String, SpendingSummary> result = service.rewardTransactionTotalsByQuarter(tx);

    SpendingSummary jan = result.get("JANUARY");
    SpendingSummary feb = result.get("FEBRUARY");
    SpendingSummary total = result.get("TOTAL");

    assertEquals(150.0, jan.totalAmount());
    assertEquals(50, jan.totalPoints());

    assertEquals(200.0, feb.totalAmount());
    assertEquals(250, feb.totalPoints());

    assertEquals(350.0, total.totalAmount());
    assertEquals(300, total.totalPoints());
  }
}

