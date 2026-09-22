package com.gold.goldinventory.service;

import com.gold.goldinventory.dto.CreateTradeRequest;
import com.gold.goldinventory.entity.GoldCustomer;
import com.gold.goldinventory.entity.GoldInventorySummary;
import com.gold.goldinventory.entity.GoldSpec;
import com.gold.goldinventory.entity.GoldTradeFlow;
import com.gold.goldinventory.exception.BusinessException;
import com.gold.goldinventory.mapper.GoldCustomerMapper;
import com.gold.goldinventory.mapper.GoldInventorySummaryMapper;
import com.gold.goldinventory.mapper.GoldSpecMapper;
import com.gold.goldinventory.mapper.GoldTradeFlowMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class GoldTradeFlowServiceIntegrationTests {

    @Autowired
    private GoldTradeFlowService tradeService;
    @Autowired
    private GoldTradeFlowMapper tradeMapper;
    @Autowired
    private GoldInventorySummaryMapper inventoryMapper;
    @Autowired
    private GoldSpecMapper specMapper;
    @Autowired
    private GoldCustomerMapper customerMapper;
    @Autowired
    private MockMvc mockMvc;

    private Integer specId;
    private Integer customerId;

    @BeforeEach
    void setUp() {
        tradeMapper.delete(null);
        inventoryMapper.delete(null);
        customerMapper.delete(null);
        specMapper.delete(null);

        GoldSpec spec = new GoldSpec();
        spec.setProductName("足金测试金条");
        spec.setProductType("金条");
        spec.setPureGoldRate(new BigDecimal("99.99"));
        spec.setMarketPrice(new BigDecimal("500.00"));
        specMapper.insert(spec);
        specId = spec.getSpecId();

        GoldCustomer customer = new GoldCustomer();
        customer.setCustomerName("测试客户");
        customer.setCustomerPhone("13800000000");
        customerMapper.insert(customer);
        customerId = customer.getCustomerId();
    }

    @Test
    void purchaseShouldCreateTradeAndIncreaseInventory() {
        GoldTradeFlow trade = tradeService.createTrade(request(1, "5.00", 2, "10.00", "0.00", null));

        GoldInventorySummary inventory = inventoryMapper.selectBySpecIdForUpdate(specId);
        assertThat(trade.getTotalAmount()).isEqualByComparingTo("50.00");
        assertThat(trade.getProfit()).isEqualByComparingTo("0.00");
        assertThat(inventory.getTotalWeight()).isEqualByComparingTo("5.00");
        assertThat(inventory.getTotalPieces()).isEqualTo(2);
        assertThat(tradeMapper.selectById(trade.getFlowId())).isNotNull();
    }

    @Test
    void saleShouldFailWhenInventoryIsInsufficient() {
        assertThatThrownBy(() -> tradeService.createTrade(
                request(2, "5.00", 1, "8.00", "12.00", customerId)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("库存");

        assertThat(tradeMapper.selectCount(null)).isZero();
    }

    @Test
    void saleShouldDecreaseInventoryAndUpdateCustomer() {
        tradeService.createTrade(request(1, "5.00", 2, "10.00", "0.00", null));

        GoldTradeFlow sale = tradeService.createTrade(
                request(2, "2.00", 1, "10.00", "15.00", customerId));

        GoldInventorySummary inventory = inventoryMapper.selectBySpecIdForUpdate(specId);
        GoldCustomer customer = customerMapper.selectById(customerId);
        assertThat(sale.getTotalAmount()).isEqualByComparingTo("30.00");
        assertThat(sale.getProfit()).isEqualByComparingTo("10.00");
        assertThat(inventory.getTotalWeight()).isEqualByComparingTo("3.00");
        assertThat(inventory.getTotalPieces()).isEqualTo(1);
        assertThat(customer.getLastTradeTime()).isNotNull();
    }

    @Test
    void lossShouldDecreaseWeightWithoutChangingPieces() {
        tradeService.createTrade(request(1, "5.00", 2, "10.00", "0.00", null));

        GoldTradeFlow loss = tradeService.createTrade(
                request(3, "1.50", 9, "0.00", "0.00", null));

        GoldInventorySummary inventory = inventoryMapper.selectBySpecIdForUpdate(specId);
        assertThat(loss.getPieceCount()).isZero();
        assertThat(loss.getTotalAmount()).isEqualByComparingTo("0.00");
        assertThat(inventory.getTotalWeight()).isEqualByComparingTo("3.50");
        assertThat(inventory.getTotalPieces()).isEqualTo(2);
    }

    @Test
    void lossShouldFailWhenInventoryWeightIsInsufficient() {
        tradeService.createTrade(request(1, "2.00", 1, "10.00", "0.00", null));

        assertThatThrownBy(() -> tradeService.createTrade(
                request(3, "3.00", 0, "0.00", "0.00", null)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("库存重量不足");

        GoldInventorySummary inventory = inventoryMapper.selectBySpecIdForUpdate(specId);
        assertThat(inventory.getTotalWeight()).isEqualByComparingTo("2.00");
        assertThat(tradeMapper.selectCount(null)).isEqualTo(1);
    }

    @Test
    void apiShouldRejectZeroWeight() throws Exception {
        String body = "{\"specId\":" + specId +
                ",\"businessType\":1,\"weightG\":0,\"pieceCount\":1," +
                "\"purchasePrice\":10,\"sellPrice\":0,\"remark\":\"test\"}";

        mockMvc.perform(post("/trade/add")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("交易重量必须大于 0"));
    }

    @Test
    void databaseFailureShouldRollBackInventoryChange() {
        tradeService.createTrade(request(1, "5.00", 2, "10.00", "0.00", null));
        GoldInventorySummary before = inventoryMapper.selectBySpecIdForUpdate(specId);

        assertThatThrownBy(() -> tradeService.createTrade(
                request(1, "100.00", 1, "100.00", "0.00", null)))
                .isInstanceOf(DataIntegrityViolationException.class);

        GoldInventorySummary after = inventoryMapper.selectBySpecIdForUpdate(specId);
        assertThat(after.getTotalWeight()).isEqualByComparingTo(before.getTotalWeight());
        assertThat(after.getTotalPieces()).isEqualTo(before.getTotalPieces());
        assertThat(tradeMapper.selectCount(null)).isEqualTo(1);
    }

    @Test
    void saleDatabaseFailureShouldRollBackInventoryAndCustomer() {
        tradeService.createTrade(request(1, "5.00", 2, "10.00", "0.00", null));

        assertThatThrownBy(() -> tradeService.createTrade(
                request(2, "1.00", 1, "10.00", "1000.00", customerId)))
                .isInstanceOf(DataIntegrityViolationException.class);

        GoldInventorySummary inventory = inventoryMapper.selectBySpecIdForUpdate(specId);
        GoldCustomer customer = customerMapper.selectById(customerId);
        assertThat(inventory.getTotalWeight()).isEqualByComparingTo("5.00");
        assertThat(inventory.getTotalPieces()).isEqualTo(2);
        assertThat(customer.getLastTradeTime()).isNull();
        assertThat(tradeMapper.selectCount(null)).isEqualTo(1);
    }

    @Test
    void lossDatabaseFailureShouldRollBackInventoryChange() {
        tradeService.createTrade(request(1, "5.00", 2, "10.00", "0.00", null));
        CreateTradeRequest loss = request(3, "1.00", 0, "0.00", "0.00", null);
        loss.setRemark("x".repeat(501));

        assertThatThrownBy(() -> tradeService.createTrade(loss))
                .isInstanceOf(DataIntegrityViolationException.class);

        GoldInventorySummary inventory = inventoryMapper.selectBySpecIdForUpdate(specId);
        assertThat(inventory.getTotalWeight()).isEqualByComparingTo("5.00");
        assertThat(inventory.getTotalPieces()).isEqualTo(2);
        assertThat(tradeMapper.selectCount(null)).isEqualTo(1);
    }

    private CreateTradeRequest request(int type, String weight, int pieces,
                                       String purchasePrice, String sellPrice, Integer customer) {
        CreateTradeRequest request = new CreateTradeRequest();
        request.setSpecId(specId);
        request.setBusinessType(type);
        request.setWeightG(new BigDecimal(weight));
        request.setPieceCount(pieces);
        request.setPurchasePrice(new BigDecimal(purchasePrice));
        request.setSellPrice(new BigDecimal(sellPrice));
        request.setCustomerId(customer);
        request.setRemark("测试交易");
        return request;
    }
}
