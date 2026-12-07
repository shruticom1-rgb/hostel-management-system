package com.hostel.controller;

import com.hostel.service.FeeService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.hostel.model.User;

@Controller
public class PaymentController {
    private final FeeService feeService;

    public PaymentController(FeeService feeService) {
        this.feeService = feeService;
    }

    @GetMapping("/fees")
    public String fees(HttpSession session, Model model) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("fees",
                user.getUserId() != null
                        ? feeService.getFeesForUser(user.getUserId())
                        : feeService.getFeesForUser(user.getUsername()));
        model.addAttribute("user", user);
        return "fees";
    }

    @PostMapping("/fees/pay")
    public String payFee(@RequestParam long feeId,
                         @RequestParam String paymentMode,
                         HttpSession session,
                         RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("loggedInUser");
        if (user == null) {
            return "redirect:/login";
        }

        boolean paid = user.getUserId() != null
                ? feeService.payFee(feeId, user.getUserId(), paymentMode)
                : feeService.payFee(feeId, user.getUsername(), paymentMode);

        if (paid) {
            redirectAttributes.addFlashAttribute("success", "Payment recorded successfully.");
        } else {
            redirectAttributes.addFlashAttribute("error", "Unable to record payment. Please select a mode.");
        }

        return "redirect:/fees";
    }

}
