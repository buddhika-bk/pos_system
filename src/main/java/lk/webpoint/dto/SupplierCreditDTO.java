package lk.webpoint.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SupplierCreditDTO {
    private int supplierId;
    private String companyName;
    private String contact;
    private LocalDate lastBillDate;
    private double amount;
    private double payAmount;
    private double creditBalance;
    private String status;
    private String paymentMethod;
}