
package com.splitexpense.service;

import com.splitexpense.model.ExpenseGroup;
import com.splitexpense.model.User;
import com.splitexpense.repository.ExpenseGroupRepository;
import com.splitexpense.repository.UserRepository;
import com.splitexpense.repository.ExpenseRepository;
import com.splitexpense.repository.PaymentRepository;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExpenseGroupService {

    private final ExpenseGroupRepository groupRepository;
    private final UserRepository userRepository;
    private final ExpenseRepository expenseRepository;
    private final PaymentRepository paymentRepository;

    public ExpenseGroupService(
            ExpenseGroupRepository groupRepository,
            UserRepository userRepository,
            ExpenseRepository expenseRepository,
            PaymentRepository paymentRepository) {

        this.groupRepository = groupRepository;
        this.userRepository = userRepository;
        this.expenseRepository = expenseRepository;
        this.paymentRepository = paymentRepository;
    }

    public ExpenseGroup createGroup(String name, User user) {
        ExpenseGroup group = new ExpenseGroup();
        group.setName(name);
        group.setCreatedBy(user);
        group.getMembers().add(user);
        return groupRepository.save(group);
    }

    public List<ExpenseGroup> getAllGroups() {
        return groupRepository.findAll();
    }

    public ExpenseGroup getGroupById(Long id) {
        return groupRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Group not found!"));
    }

    public ExpenseGroup addMember(Long groupId, String email) {
        ExpenseGroup group = getGroupById(groupId);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found!"));

        boolean exists = group.getMembers().stream()
                .anyMatch(member -> member.getId().equals(user.getId()));

        if (!exists) {
            group.getMembers().add(user);
        }

        return groupRepository.save(group);
    }

    @Transactional
    public void deleteGroup(Long groupId, User loggedInUser) {

        ExpenseGroup group = getGroupById(groupId);

        if (group.getCreatedBy() == null ||
                !group.getCreatedBy().getId().equals(loggedInUser.getId())) {
            throw new RuntimeException("You are not authorized to delete this group!");
        }

        // Delete payment records
        paymentRepository.deleteAll(
                paymentRepository.findByGroupId(groupId));

        // Delete expenses and their custom splits
        expenseRepository.deleteAll(
                expenseRepository.findByExpenseGroupId(groupId));

        // Remove member relationships
        group.getMembers().clear();

        // Delete group
        groupRepository.delete(group);
    }
}
