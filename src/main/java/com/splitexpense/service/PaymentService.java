
package com.splitexpense.service;

import com.splitexpense.model.Payment;
import com.splitexpense.repository.PaymentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public Payment createPayment(String fromMember,
                                 String toMember,
                                 Double amount,
                                 Long groupId) {

        Payment payment = new Payment();

        payment.setFromMember(fromMember);
        payment.setToMember(toMember);
        payment.setAmount(amount);
        payment.setGroupId(groupId);
        payment.setStatus("UNPAID");

        return paymentRepository.save(payment);
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public List<Payment> getPaymentsByGroupId(Long groupId) {
        return paymentRepository.findByGroupId(groupId);
    }

    public Payment markAsPaid(Long id) {

        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        payment.setStatus("PAID");
        payment.setPaymentDate(LocalDate.now());

        return paymentRepository.save(payment);
    }
}
