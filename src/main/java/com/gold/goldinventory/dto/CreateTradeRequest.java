package com.gold.goldinventory.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;

@Data
public class CreateTradeRequest {
    @NotNull(message = "必须选择商品规格")
    @Min(value = 1, message = "商品规格无效")
    private Integer specId;

    @NotNull(message = "必须选择交易类型")
    @Min(value = 1, message = "交易类型无效")
    @Max(value = 3, message = "交易类型无效")
    private Integer businessType;

    @NotNull(message = "交易重量不能为空")
    @DecimalMin(value = "0.01", message = "交易重量必须大于 0")
    @Digits(integer = 8, fraction = 2, message = "交易重量最多保留两位小数")
    private BigDecimal weightG;

    @NotNull(message = "交易件数不能为空")
    @Min(value = 0, message = "交易件数不能小于 0")
    private Integer pieceCount;

    @DecimalMin(value = "0.00", message = "进货单价不能小于 0")
    @Digits(integer = 8, fraction = 2, message = "进货单价最多保留两位小数")
    private BigDecimal purchasePrice;

    @DecimalMin(value = "0.00", message = "卖出单价不能小于 0")
    @Digits(integer = 8, fraction = 2, message = "卖出单价最多保留两位小数")
    private BigDecimal sellPrice;

    private Integer customerId;

    @Size(max = 500, message = "备注不能超过 500 个字符")
    private String remark;
}
