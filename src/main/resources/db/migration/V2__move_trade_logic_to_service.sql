-- Trade rules are now handled atomically by GoldTradeFlowServiceImpl.
-- Drop all three triggers in the same release so Java and MySQL never update inventory twice.
DROP TRIGGER IF EXISTS `trg_calc_profit`;
DROP TRIGGER IF EXISTS `trg_update_inventory`;
DROP TRIGGER IF EXISTS `trg_update_customer_trade_time`;
