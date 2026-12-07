
package com.splitexpense.controller;

import com.splitexpense.model.User;
import com.splitexpense.model.ExpenseGroup;
import com.splitexpense.service.BalanceService;
import com.splitexpense.service.ExpenseGroupService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class BalanceController {

    private final BalanceService balanceService;
    private final ExpenseGroupService groupService;

    public BalanceController(BalanceService balanceService,
                             ExpenseGroupService groupService) {
        this.balanceService = balanceService;
        this.groupService = groupService;
    }

    @GetMapping("/groups/{id}/balances")
    public String balances(@PathVariable("id") Long id,
                           HttpSession session,
                           Model model) {

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        ExpenseGroup group = groupService.getGroupById(id);

        model.addAttribute("group", group);

        model.addAttribute("balances",
                balanceService.calculateBalances(group));

        model.addAttribute("settlements",
                balanceService.getSettlementDetails(group));

        return "balances";
    }
}
