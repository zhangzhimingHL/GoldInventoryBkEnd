package com.gold.goldinventory.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;

@Data
public class CreateSpecRequest {
    @NotBlank(message = "产品名称不能为空")
    @Size(max = 100, message = "产品名称不能超过 100 个字符")
    private String productName;

    @NotBlank(message = "产品类型不能为空")
    @Size(max = 50, message = "产品类型不能超过 50 个字符")
    private String productType;

    @NotNull(message = "黄金纯度不能为空")
    @DecimalMin(value = "0.01", message = "黄金纯度必须大于 0")
    @DecimalMax(value = "100.00", message = "黄金纯度不能超过 100")
    @Digits(integer = 3, fraction = 2, message = "黄金纯度最多保留两位小数")
    private BigDecimal pureGoldRate;

    @NotNull(message = "市场单价不能为空")
    @DecimalMin(value = "0.01", message = "市场单价必须大于 0")
    @Digits(integer = 8, fraction = 2, message = "市场单价最多保留两位小数")
    private BigDecimal marketPrice;
}
