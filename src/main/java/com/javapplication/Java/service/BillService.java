package com.javapplication.Java.service;

import com.javapplication.Java.entity.*;
import com.javapplication.Java.enums.AccountStatus;
import com.javapplication.Java.enums.BillStatus;
import com.javapplication.Java.exception.BusinessRuleException;
import com.javapplication.Java.exception.ResourceNotFoundException;
import com.javapplication.Java.repository.BillRepository;
import com.javapplication.Java.repository.NotificationRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

/**
 * Postpaid bill generation, approval, due dates and late payment penalties.
 */
@Service
@RequiredArgsConstructor
public class BillService {

    private static final int PAYMENT_DUE_DAYS = 30;

    private final BillRepository billRepository;
    private final TariffService tariffService;
    private final NotificationRepository notificationRepository;
    private final NotificationService notificationService;

    @PersistenceContext
    private EntityManager entityManager;

    public List<Bill> getAllBills() {
        return billRepository.findAll();
    }

    public Bill getBillById(Long id) {
        return billRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bill not found"));
    }

    public Bill getBillByReference(String reference) {
        return billRepository.findByBillReference(reference)
                .orElseThrow(() -> new ResourceNotFoundException("Bill not found: " + reference));
    }

    public List<Bill> getBillsByCustomer(Long customerId) {
        return billRepository.findByCustomerId(customerId);
    }

    public List<Bill> getPendingBills() {
        return billRepository.findByStatus(BillStatus.PENDING);
    }

    @Transactional
    public Bill generateBill(MeterReading reading) {
        if (billRepository.existsByReadingId(reading.getId())) {
            throw new BusinessRuleException("Bill already generated for this reading");
        }

        Meter meter = reading.getMeter();
        Customer customer = meter.getCustomer();

        if (customer.getStatus() == AccountStatus.INACTIVE) {
            throw new BusinessRuleException("Inactive customers cannot receive bills");
        }
        if (meter.getStatus() == AccountStatus.INACTIVE) {
            throw new BusinessRuleException("Inactive meters cannot be billed");
        }

        Tariff tariff = tariffService.getApplicableTariff(meter.getMeterType(), reading.getReadingDate());
        BigDecimal consumptionCharge = tariffService.calculateConsumptionCharge(tariff, reading.getConsumption());
        BigDecimal fixedCharge = tariff.getFixedCharge();
        BigDecimal subtotal = consumptionCharge.add(fixedCharge);
        BigDecimal taxAmount = subtotal.multiply(tariff.getVatRate())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal penaltyAmount = BigDecimal.ZERO;
        BigDecimal totalAmount = subtotal.add(taxAmount).add(penaltyAmount);

        String billReference = "BILL-" + YearMonth.of(reading.getBillingYear(), reading.getBillingMonth())
                + "-" + meter.getMeterNumber() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        Bill bill = Bill.builder()
                .billReference(billReference)
                .customer(customer)
                .meter(meter)
                .reading(reading)
                .tariff(tariff)
                .billingMonth(reading.getBillingMonth())
                .billingYear(reading.getBillingYear())
                .dueDate(reading.getReadingDate().plusDays(PAYMENT_DUE_DAYS))
                .consumptionCharge(consumptionCharge)
                .fixedCharge(fixedCharge)
                .taxAmount(taxAmount)
                .penaltyAmount(penaltyAmount)
                .totalAmount(totalAmount)
                .amountPaid(BigDecimal.ZERO)
                .outstandingBalance(totalAmount)
                .status(BillStatus.PENDING)
                .build();

        Bill saved = billRepository.save(bill);
        entityManager.flush();
        notificationRepository.findTopByBillIdOrderByCreatedAtDesc(saved.getId())
                .ifPresent(notificationService::sendEmailForNotification);
        return saved;
    }

    @Transactional
    public Bill approveBill(Long billId) {
        Bill bill = getBillById(billId);
        if (bill.getStatus() != BillStatus.PENDING) {
            throw new BusinessRuleException("Only pending bills can be approved");
        }
        bill.setStatus(BillStatus.APPROVED);
        if (bill.getDueDate() == null) {
            bill.setDueDate(LocalDate.now().plusDays(PAYMENT_DUE_DAYS));
        }
        return billRepository.save(bill);
    }

    /** Applies late payment penalty from tariff when bill is overdue. */
    @Transactional
    public void applyLatePenaltyIfOverdue(Bill bill) {
        if (bill.getStatus() != BillStatus.APPROVED || bill.getDueDate() == null) {
            return;
        }
        if (!LocalDate.now().isAfter(bill.getDueDate())) {
            return;
        }

        Tariff tariff = bill.getTariff();
        BigDecimal penalty = bill.getOutstandingBalance()
                .multiply(tariff.getPenaltyRate())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        if (penalty.compareTo(BigDecimal.ZERO) <= 0) {
            bill.setStatus(BillStatus.OVERDUE);
            billRepository.save(bill);
            return;
        }

        bill.setPenaltyAmount(bill.getPenaltyAmount().add(penalty));
        bill.setTotalAmount(bill.getTotalAmount().add(penalty));
        bill.setOutstandingBalance(bill.getOutstandingBalance().add(penalty));
        bill.setStatus(BillStatus.OVERDUE);
        billRepository.save(bill);
    }
}
