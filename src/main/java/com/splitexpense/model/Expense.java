
package com.splitexpense.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Entity
@Table(name = "expenses")
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String description;
    private Double amount;
    private LocalDate expenseDate;

    private String splitType = "EQUAL";

    @ElementCollection
    @CollectionTable(
        name = "expense_custom_splits",
        joinColumns = @JoinColumn(name = "expense_id")
    )
    @MapKeyColumn(name = "member_id")
    @Column(name = "share_amount")
    private Map<Long, Double> customSplits = new HashMap<>();

    @ManyToOne
    private User paidBy;

    @ManyToOne
    private ExpenseGroup expenseGroup;

    public Expense() {
    }

    public Long getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public LocalDate getExpenseDate() {
        return expenseDate;
    }

    public void setExpenseDate(LocalDate expenseDate) {
        this.expenseDate = expenseDate;
    }

    public User getPaidBy() {
        return paidBy;
    }

    public void setPaidBy(User paidBy) {
        this.paidBy = paidBy;
    }

    public ExpenseGroup getExpenseGroup() {
        return expenseGroup;
    }

    public void setExpenseGroup(ExpenseGroup expenseGroup) {
        this.expenseGroup = expenseGroup;
    }

    public String getSplitType() {
        return splitType;
    }

    public void setSplitType(String splitType) {
        this.splitType = splitType;
    }

    public Map<Long, Double> getCustomSplits() {
        return customSplits;
    }

    public void setCustomSplits(Map<Long, Double> customSplits) {
        this.customSplits = customSplits;
    }
}
