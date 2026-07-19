package lk.webpoint.service;

import lk.webpoint.dto.CustomerCreditDTO;
import lk.webpoint.repo.CustomerCreditRepo;
import lk.webpoint.repo.CustomerCreditRepoImpl;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class CustomerReportService {

    private final CustomerCreditRepo customerCreditRepo = new CustomerCreditRepoImpl();

    public List<CustomerCreditDTO> getCustomersByDateRange(LocalDate startDate, LocalDate endDate) {
        try {
            List<CustomerCreditDTO> allCustomers = customerCreditRepo.getAllCustomerCredits();

            return allCustomers.stream()
                    .filter(customer -> {
                        LocalDate lastBillDate = customer.getLastbilldate();
                        return lastBillDate != null &&
                                !lastBillDate.isBefore(startDate) &&
                                !lastBillDate.isAfter(endDate);
                    })
                    .collect(Collectors.toList());
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    public double getTotalPaidAmount(LocalDate startDate, LocalDate endDate) {
        return getCustomersByDateRange(startDate, endDate).stream()
                .filter(customer -> "Completed".equalsIgnoreCase(customer.getStatus()) ||
                        "Paid".equalsIgnoreCase(customer.getStatus()))
                .mapToDouble(CustomerCreditDTO::getPaybillamount)
                .sum();
    }

    public double getTotalCreditAmount(LocalDate startDate, LocalDate endDate) {
        return getCustomersByDateRange(startDate, endDate).stream()
                .filter(customer -> "Pending".equalsIgnoreCase(customer.getStatus()) ||
                        customer.getCreditbalance() > 0)
                .mapToDouble(CustomerCreditDTO::getCreditbalance)
                .sum();
    }

    public int getPaidCustomerCount(LocalDate startDate, LocalDate endDate) {
        return (int) getCustomersByDateRange(startDate, endDate).stream()
                .filter(customer -> "Completed".equalsIgnoreCase(customer.getStatus()) ||
                        "Paid".equalsIgnoreCase(customer.getStatus()))
                .count();
    }

    public int getCreditCustomerCount(LocalDate startDate, LocalDate endDate) {
        return (int) getCustomersByDateRange(startDate, endDate).stream()
                .filter(customer -> "Pending".equalsIgnoreCase(customer.getStatus()) ||
                        customer.getCreditbalance() > 0)
                .count();
    }
}