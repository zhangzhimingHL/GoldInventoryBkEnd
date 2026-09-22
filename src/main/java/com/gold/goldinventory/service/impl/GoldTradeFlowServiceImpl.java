package com.gold.goldinventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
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
import com.gold.goldinventory.service.GoldTradeFlowService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class GoldTradeFlowServiceImpl extends ServiceImpl<GoldTradeFlowMapper, GoldTradeFlow> implements GoldTradeFlowService {

    private static final int PURCHASE = 1;
    private static final int SALE = 2;
    private static final int LOSS = 3;
    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

    private final GoldTradeFlowMapper tradeMapper;
    private final GoldInventorySummaryMapper inventoryMapper;
    private final GoldSpecMapper specMapper;
    private final GoldCustomerMapper customerMapper;

    public GoldTradeFlowServiceImpl(GoldTradeFlowMapper tradeMapper,
                                    GoldInventorySummaryMapper inventoryMapper,
                                    GoldSpecMapper specMapper,
                                    GoldCustomerMapper customerMapper) {
        this.tradeMapper = tradeMapper;
        this.inventoryMapper = inventoryMapper;
        this.specMapper = specMapper;
        this.customerMapper = customerMapper;
    }

    @Override
    @Transactional
    public GoldTradeFlow createTrade(CreateTradeRequest request) {
        int businessType = request.getBusinessType();
        if (businessType < PURCHASE || businessType > LOSS) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "交易类型只能是进货、卖出或损耗");
        }

        GoldSpec spec = specMapper.selectById(request.getSpecId());
        if (spec == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "所选商品规格不存在");
        }

        BigDecimal weight = money(request.getWeightG());
        int pieces = request.getPieceCount();
        LocalDateTime tradeTime = LocalDateTime.now();

        GoldTradeFlow trade = new GoldTradeFlow();
        trade.setSpecId(request.getSpecId());
        trade.setBusinessType(businessType);
        trade.setWeightG(weight);
        trade.setPieceCount(pieces);
        trade.setRemark(normalizeRemark(request.getRemark()));
        trade.setBusinessTime(tradeTime);

        if (businessType == PURCHASE) {
            createPurchase(request, trade, weight, pieces, tradeTime);
        } else if (businessType == SALE) {
            createSale(request, trade, weight, pieces, tradeTime);
        } else {
            createLoss(trade, weight, tradeTime);
        }

        if (tradeMapper.insert(trade) != 1) {
            throw new IllegalStateException("交易流水保存失败");
        }
        trade.setProductName(spec.getProductName());
        return trade;
    }

    @Override
    public List<GoldTradeFlow> listTrades() {
        return tradeMapper.selectTradeList();
    }

    private void createPurchase(CreateTradeRequest request, GoldTradeFlow trade,
                                BigDecimal weight, int pieces, LocalDateTime tradeTime) {
        if (pieces <= 0) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "进货件数必须大于 0");
        }
        BigDecimal purchasePrice = positivePrice(request.getPurchasePrice(), "进货单价必须大于 0");
        trade.setPurchasePrice(purchasePrice);
        trade.setSellPrice(ZERO);
        trade.setTotalAmount(amount(purchasePrice, weight));
        trade.setProfit(ZERO);
        trade.setCustomerId(null);

        GoldInventorySummary inventory = inventoryMapper.selectBySpecIdForUpdate(trade.getSpecId());
        if (inventory == null) {
            inventory = new GoldInventorySummary();
            inventory.setSpecId(trade.getSpecId());
            inventory.setTotalWeight(weight);
            inventory.setTotalPieces(pieces);
            inventory.setLastTradeTime(tradeTime);
            if (inventoryMapper.insert(inventory) != 1) {
                throw new IllegalStateException("库存创建失败");
            }
            return;
        }

        inventory.setTotalWeight(inventory.getTotalWeight().add(weight));
        inventory.setTotalPieces(inventory.getTotalPieces() + pieces);
        inventory.setLastTradeTime(tradeTime);
        if (inventoryMapper.updateById(inventory) != 1) {
            throw new IllegalStateException("库存更新失败");
        }
    }

    private void createSale(CreateTradeRequest request, GoldTradeFlow trade,
                            BigDecimal weight, int pieces, LocalDateTime tradeTime) {
        if (pieces <= 0) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "卖出件数必须大于 0");
        }
        if (request.getCustomerId() == null || request.getCustomerId() <= 0) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "卖出交易必须选择客户");
        }
        GoldCustomer customer = customerMapper.selectById(request.getCustomerId());
        if (customer == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "所选客户不存在");
        }

        BigDecimal purchasePrice = nonNegativePrice(request.getPurchasePrice(), "成本单价不能小于 0");
        BigDecimal sellPrice = positivePrice(request.getSellPrice(), "卖出单价必须大于 0");
        trade.setPurchasePrice(purchasePrice);
        trade.setSellPrice(sellPrice);
        trade.setTotalAmount(amount(sellPrice, weight));
        trade.setProfit(amount(sellPrice.subtract(purchasePrice), weight));
        trade.setCustomerId(customer.getCustomerId());

        GoldInventorySummary inventory = requireInventory(trade.getSpecId());
        if (inventory.getTotalWeight().compareTo(weight) < 0 || inventory.getTotalPieces() < pieces) {
            throw new BusinessException(HttpStatus.CONFLICT, "库存不足，无法完成卖出");
        }
        inventory.setTotalWeight(inventory.getTotalWeight().subtract(weight));
        inventory.setTotalPieces(inventory.getTotalPieces() - pieces);
        inventory.setLastTradeTime(tradeTime);
        if (inventoryMapper.updateById(inventory) != 1) {
            throw new IllegalStateException("库存更新失败");
        }

        customer.setLastTradeTime(tradeTime);
        if (customerMapper.updateById(customer) != 1) {
            throw new IllegalStateException("客户最后交易时间更新失败");
        }
    }

    private void createLoss(GoldTradeFlow trade, BigDecimal weight, LocalDateTime tradeTime) {
        trade.setPieceCount(0);
        trade.setPurchasePrice(ZERO);
        trade.setSellPrice(ZERO);
        trade.setTotalAmount(ZERO);
        trade.setProfit(ZERO);
        trade.setCustomerId(null);

        GoldInventorySummary inventory = requireInventory(trade.getSpecId());
        if (inventory.getTotalWeight().compareTo(weight) < 0) {
            throw new BusinessException(HttpStatus.CONFLICT, "库存重量不足，无法登记损耗");
        }
        inventory.setTotalWeight(inventory.getTotalWeight().subtract(weight));
        inventory.setLastTradeTime(tradeTime);
        if (inventoryMapper.updateById(inventory) != 1) {
            throw new IllegalStateException("库存更新失败");
        }
    }

    private GoldInventorySummary requireInventory(Integer specId) {
        GoldInventorySummary inventory = inventoryMapper.selectBySpecIdForUpdate(specId);
        if (inventory == null) {
            throw new BusinessException(HttpStatus.CONFLICT, "该商品尚无库存");
        }
        return inventory;
    }

    private BigDecimal positivePrice(BigDecimal value, String message) {
        BigDecimal normalized = money(value);
        if (normalized.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, message);
        }
        return normalized;
    }

    private BigDecimal nonNegativePrice(BigDecimal value, String message) {
        BigDecimal normalized = money(value);
        if (normalized.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, message);
        }
        return normalized;
    }

    private BigDecimal money(BigDecimal value) {
        return value == null ? ZERO : value.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal amount(BigDecimal unitPrice, BigDecimal weight) {
        return unitPrice.multiply(weight).setScale(2, RoundingMode.HALF_UP);
    }

    private String normalizeRemark(String remark) {
        return remark == null ? "" : remark.trim();
    }
}
