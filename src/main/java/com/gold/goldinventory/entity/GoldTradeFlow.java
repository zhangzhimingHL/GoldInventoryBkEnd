package com.gold.goldinventory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("gold_trade_flow")
public class GoldTradeFlow {
    @TableId(type = IdType.AUTO)
    private Long flowId;
    private Integer specId;
    private Integer businessType; // 1=进货 2=卖出 3=损耗
    private BigDecimal weightG;
    private Integer pieceCount;
    private BigDecimal purchasePrice;
    private BigDecimal sellPrice;
    private BigDecimal profit;
    private BigDecimal totalAmount;
    private LocalDateTime businessTime;
    private String operator;
    private Integer operatorId;
    private Integer customerId;
    private String remark;
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String productName;

    @TableField(exist = false)
    private String customerName;
}
