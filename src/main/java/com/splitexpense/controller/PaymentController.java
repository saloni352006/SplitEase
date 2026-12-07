
package com.splitexpense.controller;

import com.splitexpense.model.User;
import com.splitexpense.service.PaymentService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/payments/add")
    public String addPayment(@RequestParam String fromMember,
                             @RequestParam String toMember,
                             @RequestParam Double amount,
                             @RequestParam Long groupId,
                             HttpSession session) {

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        paymentService.createPayment(
                fromMember, toMember, amount, groupId
        );

        return "redirect:/groups/" + groupId;
    }

    @PostMapping("/payments/{id}/paid")
    public String markAsPaid(@PathVariable Long id,
                             @RequestParam Long groupId,
                             HttpSession session) {

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        paymentService.markAsPaid(id);

        return "redirect:/groups/" + groupId;
    }
}