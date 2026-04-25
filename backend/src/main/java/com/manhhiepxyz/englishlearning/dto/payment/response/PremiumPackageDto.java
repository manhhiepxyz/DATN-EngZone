package com.manhhiepxyz.englishlearning.dto.payment.response;

import com.manhhiepxyz.englishlearning.enums.PremiumPackageType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Premium package response")
public class PremiumPackageDto {

    @Schema(description = "Package type", example = "MONTH_1")
    private PremiumPackageType packageType;

    @Schema(description = "Display name", example = "Goi 1 thang")
    private String name;

    @Schema(description = "Duration in days", example = "30")
    private Integer durationDays;

    @Schema(description = "Price in VND", example = "99000")
    private BigDecimal price;

    @Schema(description = "Discount percent", example = "0")
    private Integer discountPercent;

    @Schema(description = "Short package description")
    private String description;
}
