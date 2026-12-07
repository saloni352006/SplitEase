
package com.splitexpense.controller;

import com.splitexpense.model.User;
import com.splitexpense.service.ExpenseGroupService;
import com.splitexpense.service.ExpenseService;
import com.splitexpense.service.PaymentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
public class ExpenseController {

    private final ExpenseService expenseService;
    private final ExpenseGroupService groupService;
    private final PaymentService paymentService;

    public ExpenseController(ExpenseService expenseService,
                             ExpenseGroupService groupService,
                             PaymentService paymentService) {
        this.expenseService = expenseService;
        this.groupService = groupService;
        this.paymentService = paymentService;
    }

    @GetMapping("/groups/{id}")
    public String groupDetails(@PathVariable Long id,
                               HttpSession session,
                               Model model) {

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        var group = groupService.getGroupById(id);

        model.addAttribute("group", group);
        model.addAttribute("expenses",
                expenseService.getGroupExpenses(id));

        model.addAttribute("payments",
                paymentService.getPaymentsByGroupId(id));

        return "group-details";
    }

    @PostMapping("/groups/{id}/expenses/add")
    public String addExpense(@PathVariable Long id,
                             @RequestParam String description,
                             @RequestParam Double amount,
                             @RequestParam(defaultValue = "EQUAL") String splitType,
                             @RequestParam Map<String, String> formData,
                             HttpSession session) {

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        var group = groupService.getGroupById(id);

        Map<Long, Double> customSplits = new HashMap<>();

        if ("CUSTOM".equalsIgnoreCase(splitType)) {

            double totalSplit = 0;

            for (User member : group.getMembers()) {

                String key = "share_" + member.getId();
                String value = formData.get(key);

                if (value == null || value.trim().isEmpty()) {
                    return "redirect:/groups/" + id;
                }

                double share = Double.parseDouble(value);

                if (share < 0) {
                    return "redirect:/groups/" + id;
                }

                customSplits.put(member.getId(), share);
                totalSplit += share;
            }

            if (Math.abs(totalSplit - amount) > 0.01) {
                return "redirect:/groups/" + id;
            }
        }

        expenseService.addExpense(
                description, amount, user, group,
                splitType, customSplits
        );

        return "redirect:/groups/" + id;
    }

    @PostMapping("/groups/{groupId}/expenses/{expenseId}/edit")
    public String editExpense(@PathVariable Long groupId,
                              @PathVariable Long expenseId,
                              @RequestParam String description,
                              @RequestParam Double amount,
                              HttpSession session) {

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        expenseService.updateExpense(expenseId, description, amount);

        return "redirect:/groups/" + groupId;
    }

    @PostMapping("/groups/{groupId}/expenses/{expenseId}/delete")
    public String deleteExpense(@PathVariable Long groupId,
                                @PathVariable Long expenseId,
                                HttpSession session) {

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        expenseService.deleteExpense(expenseId);

        return "redirect:/groups/" + groupId;
    }
}
