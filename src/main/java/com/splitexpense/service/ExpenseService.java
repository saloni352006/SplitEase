
package com.splitexpense.service;

import com.splitexpense.model.Expense;
import com.splitexpense.model.ExpenseGroup;
import com.splitexpense.model.User;
import com.splitexpense.repository.ExpenseRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    public ExpenseService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    public Expense addExpense(String description, Double amount,
                              User paidBy, ExpenseGroup group) {

        return addExpense(
                description, amount, paidBy, group,
                "EQUAL", Map.of()
        );
    }

    public Expense addExpense(String description, Double amount,
                              User paidBy, ExpenseGroup group,
                              String splitType,
                              Map<Long, Double> customSplits) {

        Expense expense = new Expense();

        expense.setDescription(description);
        expense.setAmount(amount);
        expense.setPaidBy(paidBy);
        expense.setExpenseGroup(group);
        expense.setExpenseDate(LocalDate.now());

        expense.setSplitType(splitType);

        if ("CUSTOM".equalsIgnoreCase(splitType)) {
            expense.setCustomSplits(customSplits);
        }

        return expenseRepository.save(expense);
    }

    public List<Expense> getGroupExpenses(Long groupId) {
        return expenseRepository.findByExpenseGroupId(groupId);
    }

    public Expense updateExpense(Long expenseId,
                                 String description,
                                 Double amount) {

        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new RuntimeException("Expense not found!"));

        expense.setDescription(description);
        expense.setAmount(amount);

        return expenseRepository.save(expense);
    }

    public void deleteExpense(Long expenseId) {

        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new RuntimeException("Expense not found!"));

        expenseRepository.delete(expense);
    }
}
