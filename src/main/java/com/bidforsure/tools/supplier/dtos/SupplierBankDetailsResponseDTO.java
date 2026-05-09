package com.bidforsure.tools.supplier.dtos;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SupplierBankDetailsResponseDTO {
    private Long supplierId;
    private Long bankDetailsId;
    private String accountHolderName;
    private String bankName;
    private String accountNumber;
    private String ifscCode;
    private String accountType;
    private String branchName;
    private Boolean isVerified;
}
