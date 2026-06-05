package com.javapplication.Java.service;

import com.javapplication.Java.dto.request.PaymentRequest;
import com.javapplication.Java.entity.Bill;
import com.javapplication.Java.entity.Payment;
import com.javapplication.Java.enums.BillStatus;
import com.javapplication.Java.exception.BusinessRuleException;
import com.javapplication.Java.repository.NotificationRepository;
import com.javapplication.Java.repository.PaymentRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Records bill payments, updates bill status, and triggers notifications.
 */
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BillService billService;
    private final NotificationRepository notificationRepository;
    private final NotificationService notificationService;

    @PersistenceContext
    private EntityManager entityManager;

    public List<Payment> getPaymentsByBill(Long billId) {
        return paymentRepository.findByBillId(billId);
    }

    public List<Payment> getPaymentsByCustomer(Long customerId) {
        return paymentRepository.findByBillCustomerId(customerId);
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    @Transactional
    public Payment recordPayment(PaymentRequest request) {
        Bill bill = billService.getBillByReference(request.getBillReference());

        if (bill.getStatus() == BillStatus.PAID) {
            throw new BusinessRuleException("Bill is already fully paid");
        }
        if (bill.getStatus() == BillStatus.PENDING) {
            throw new BusinessRuleException("Bill must be approved before payment");
        }
        if (request.getAmountPaid().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("Payment amount must be positive");
        }
        billService.applyLatePenaltyIfOverdue(bill);
        bill = billService.getBillById(bill.getId());

        if (request.getAmountPaid().compareTo(bill.getOutstandingBalance()) > 0) {
            throw new BusinessRuleException("Payment exceeds outstanding balance");
        }

        LocalDateTime paymentDate = request.getPaymentDate() != null
                ? request.getPaymentDate()
                : LocalDateTime.now();

        entityManager.createNativeQuery(
                        "CALL process_payment(:billId, :amount, :method, :paymentDate)")
                .setParameter("billId", bill.getId())
                .setParameter("amount", request.getAmountPaid())
                .setParameter("method", request.getPaymentMethod().name())
                .setParameter("paymentDate", paymentDate)
                .executeUpdate();

        entityManager.flush();
        entityManager.clear();

        Payment payment = paymentRepository.findByBillId(bill.getId()).stream()
                .reduce((first, second) -> second)
                .orElseThrow(() -> new BusinessRuleException("Payment processing failed"));

        Bill updatedBill = billService.getBillById(bill.getId());
        if (updatedBill.getStatus() == BillStatus.PAID) {
            notificationRepository.findTopByBillIdOrderByCreatedAtDesc(bill.getId())
                    .ifPresent(notificationService::sendEmailForNotification);
        }

        return payment;
    }
}
