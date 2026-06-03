package com.gold.goldinventory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("gold_spec")
public class GoldSpec {
    @TableId(type = IdType.AUTO)
    private Integer specId;
    private String productName;
    private String productType;
    private BigDecimal pureGoldRate;
    private BigDecimal marketPrice;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}