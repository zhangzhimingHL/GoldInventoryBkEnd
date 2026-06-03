package com.gold.goldinventory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("gold_inventory_summary")
public class GoldInventorySummary {
    @TableId(type = IdType.AUTO)
    private Long summaryId;
    private Integer specId;
    private BigDecimal totalWeight;
    private Integer totalPieces;
    private LocalDateTime lastTradeTime;
    private LocalDateTime updateTime;

    // 加这一行！告诉MP：这不是数据库字段！
    @TableField(exist = false)
    private GoldSpec goldSpec;
}