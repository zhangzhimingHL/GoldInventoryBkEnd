package com.gold.goldinventory.controller;

import com.gold.goldinventory.dto.CreateCustomerRequest;
import com.gold.goldinventory.entity.GoldCustomer;
import com.gold.goldinventory.service.GoldCustomerService;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/customer")
public class GoldCustomerController {
    private final GoldCustomerService customerService;

    public GoldCustomerController(GoldCustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/list")
    public List<GoldCustomer> list(){
        return customerService.list();
    }

    @PostMapping("/add")
    public GoldCustomer add(@Valid @RequestBody CreateCustomerRequest request){
        return customerService.createCustomer(request);
    }
}
