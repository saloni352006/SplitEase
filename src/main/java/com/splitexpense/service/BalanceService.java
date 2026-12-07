
package com.splitexpense.service;

import com.splitexpense.model.Expense;
import com.splitexpense.model.ExpenseGroup;
import com.splitexpense.model.User;
import com.splitexpense.repository.ExpenseRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class BalanceService {

    private final ExpenseRepository expenseRepository;

    public BalanceService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    public Map<String, Double> calculateBalances(ExpenseGroup group) {

        List<Expense> expenses =
                expenseRepository.findByExpenseGroupId(group.getId());

        Map<String, Double> balances = new LinkedHashMap<>();

        List<User> members = group.getMembers();

        if (members.isEmpty()) {
            return balances;
        }

        for (User member : members) {
            balances.put(member.getName(), 0.0);
        }

        for (Expense expense : expenses) {

            String payer = expense.getPaidBy().getName();

            balances.put(
                    payer,
                    balances.getOrDefault(payer, 0.0)
                            + expense.getAmount()
            );

            if ("CUSTOM".equalsIgnoreCase(expense.getSplitType())
                    && expense.getCustomSplits() != null
                    && !expense.getCustomSplits().isEmpty()) {

                for (User member : members) {

                    Double share = expense.getCustomSplits()
                            .get(member.getId());

                    if (share != null) {
                        balances.put(
                                member.getName(),
                                balances.get(member.getName()) - share
                        );
                    }
                }

            } else {

                double share = expense.getAmount() / members.size();

                for (User member : members) {

                    String name = member.getName();

                    balances.put(
                            name,
                            balances.get(name) - share
                    );
                }
            }
        }

        return balances;
    }

    public Map<String, String> getSettlementDetails(ExpenseGroup group) {

        Map<String, Double> balances = calculateBalances(group);

        Map<String, String> settlements = new LinkedHashMap<>();

        List<Map.Entry<String, Double>> debtors = new ArrayList<>();
        List<Map.Entry<String, Double>> creditors = new ArrayList<>();

        for (Map.Entry<String, Double> entry : balances.entrySet()) {

            if (entry.getValue() < -0.01) {
                debtors.add(new AbstractMap.SimpleEntry<>(
                        entry.getKey(), -entry.getValue()));
            }

            if (entry.getValue() > 0.01) {
                creditors.add(new AbstractMap.SimpleEntry<>(
                        entry.getKey(), entry.getValue()));
            }
        }

        int i = 0;
        int j = 0;

        while (i < debtors.size() && j < creditors.size()) {

            double amount = Math.min(
                    debtors.get(i).getValue(),
                    creditors.get(j).getValue());

            String message = debtors.get(i).getKey()
                    + " owes ₹"
                    + String.format("%.2f", amount)
                    + " to "
                    + creditors.get(j).getKey();

            settlements.put(
                    "Settlement " + (settlements.size() + 1),
                    message
            );

            double debtLeft = debtors.get(i).getValue() - amount;
            double creditLeft = creditors.get(j).getValue() - amount;

            debtors.get(i).setValue(debtLeft);
            creditors.get(j).setValue(creditLeft);

            if (debtLeft < 0.01) i++;
            if (creditLeft < 0.01) j++;
        }

        return settlements;
    }
}
