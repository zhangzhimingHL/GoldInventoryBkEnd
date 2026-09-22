package com.gold.goldinventory.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@Data
public class CreateCustomerRequest {
    @NotBlank(message = "客户姓名不能为空")
    @Size(max = 50, message = "客户姓名不能超过 50 个字符")
    private String customerName;

    @NotBlank(message = "客户手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入有效的 11 位手机号")
    private String customerPhone;

    @Size(max = 200, message = "客户地址不能超过 200 个字符")
    private String customerAddress;

    @Size(max = 50, message = "客户来源不能超过 50 个字符")
    private String customerSource;
}
