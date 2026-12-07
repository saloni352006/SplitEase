
package com.splitexpense.controller;

import com.splitexpense.model.User;
import com.splitexpense.service.ExpenseGroupService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class GroupController {

    private final ExpenseGroupService groupService;

    public GroupController(ExpenseGroupService groupService) {
        this.groupService = groupService;
    }

    @GetMapping({"/dashboard"})
    public String dashboard(HttpSession session, Model model) {

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("groups", groupService.getAllGroups());
        model.addAttribute("user", user);

        return "dashboard";
    }

    @PostMapping({"/groups/create"})
    public String createGroup(@RequestParam String name, HttpSession session) {

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        groupService.createGroup(name, user);

        return "redirect:/dashboard";
    }

    @PostMapping({"/groups/{id}/members/add"})
    public String addMember(
            @PathVariable Long id,
            @RequestParam String email,
            HttpSession session) {

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        groupService.addMember(id, email);

        return "redirect:/groups/" + id;
    }

    @PostMapping("/groups/{id}/delete")
    public String deleteGroup(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        try {
            groupService.deleteGroup(id, user);
            redirectAttributes.addFlashAttribute(
                    "success", "Group deleted successfully!");

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/dashboard";
    }
}
