package com.gold.goldinventory.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("gold_customer")
public class GoldCustomer {
    @TableId(type = IdType.AUTO)
    private Integer customerId;
    private String customerName;
    private String customerPhone;
    private String customerAddress;
    private String customerSource;
    private LocalDateTime lastTradeTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}