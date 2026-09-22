-- MySQL dump 10.13  Distrib 8.0.19, for Win64 (x86_64)
--
-- Host: localhost    Database: gold_inventory
-- ------------------------------------------------------
-- Server version	9.6.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;


--
-- Table structure for table `gold_customer`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `gold_customer` (
  `customer_id` int NOT NULL AUTO_INCREMENT COMMENT '客户ID（主键）',
  `customer_name` varchar(50) NOT NULL COMMENT '客户姓名',
  `customer_phone` varchar(20) NOT NULL COMMENT '客户手机号（唯一）',
  `customer_address` varchar(200) DEFAULT '' COMMENT '客户地址',
  `customer_source` varchar(50) DEFAULT '' COMMENT '客户来源（如：到店/介绍/线上）',
  `last_trade_time` datetime DEFAULT NULL COMMENT '最后一次购买时间（自动更新）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`customer_id`),
  UNIQUE KEY `uk_customer_phone` (`customer_phone`),
  KEY `idx_customer_name` (`customer_name`),
  KEY `idx_customer_source` (`customer_source`),
  KEY `idx_last_trade_time` (`last_trade_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='客户表（购买客户信息管理）';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `gold_inventory_summary`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `gold_inventory_summary` (
  `summary_id` bigint NOT NULL AUTO_INCREMENT COMMENT '库存汇总ID（主键）',
  `spec_id` int NOT NULL COMMENT '关联产品规格表ID',
  `total_weight` decimal(12,2) NOT NULL DEFAULT '0.00' COMMENT '当前库存总重量（克）',
  `total_pieces` int NOT NULL DEFAULT '0' COMMENT '当前库存总件数',
  `last_trade_time` datetime DEFAULT NULL COMMENT '最后一次交易时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`summary_id`),
  UNIQUE KEY `uk_spec_id` (`spec_id`),
  KEY `idx_update_time` (`update_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='库存汇总表（仅统计重量/件数）';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `gold_operator`
--
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `gold_operator` (
  `operator_id` int NOT NULL AUTO_INCREMENT COMMENT '操作员ID（主键）',
  `operator_name` varchar(50) NOT NULL COMMENT '操作员姓名',
  `operator_phone` varchar(20) DEFAULT '' COMMENT '操作员手机号',
  `operator_role` tinyint NOT NULL DEFAULT '1' COMMENT '操作人角色：1=普通操作员（进货/卖出），2=管理员（盘点/改权限）',
  `password` varchar(100) DEFAULT '' COMMENT '登录密码（建议加密存储）',
  `is_active` tinyint NOT NULL DEFAULT '1' COMMENT '是否启用：1=启用，0=禁用',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`operator_id`),
  UNIQUE KEY `uk_operator_name` (`operator_name`),
  KEY `idx_operator_role` (`operator_role`),
  KEY `idx_is_active` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='操作员表（系统权限管理）';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `gold_spec`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `gold_spec` (
  `spec_id` int NOT NULL AUTO_INCREMENT COMMENT '产品唯一ID（主键）',
  `product_name` varchar(100) NOT NULL COMMENT '产品名称（如：足金999手链）',
  `product_type` varchar(50) DEFAULT '' COMMENT '产品类型（如：手链/戒指/项链）',
  `pure_gold_rate` decimal(5,2) NOT NULL DEFAULT '99.99' COMMENT '黄金纯度（%）',
  `market_price` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '市场参考价（元/克，仅参考）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`spec_id`),
  UNIQUE KEY `uk_product_name` (`product_name`),
  KEY `idx_product_type` (`product_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='产品规格表（黄金产品基础信息）';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `gold_trade_flow`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `gold_trade_flow` (
  `flow_id` bigint NOT NULL AUTO_INCREMENT COMMENT '交易流水ID（主键）',
  `spec_id` int NOT NULL COMMENT '关联产品规格表ID',
  `business_type` tinyint NOT NULL COMMENT '交易类型：1=进货/2=卖出/3=损耗',
  `weight_g` decimal(10,2) NOT NULL COMMENT '交易重量（克，进货+，卖出/损耗-）',
  `piece_count` int NOT NULL COMMENT '交易件数（进货+，卖出-）',
  `purchase_price` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '实际进货价（元/克，进货必填，其他填0）',
  `sell_price` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '实际出售价（元/克，卖出必填，其他填0）',
  `profit` decimal(12,2) NOT NULL DEFAULT '0.00' COMMENT '单笔利润（元，自动计算）',
  `total_amount` decimal(12,2) NOT NULL DEFAULT '0.00' COMMENT '交易总金额（元，自动计算）',
  `business_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '交易时间',
  `operator` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '操作人姓名（冗余字段）',
  `operator_id` int DEFAULT NULL COMMENT '关联操作员表ID',
  `customer_id` int DEFAULT NULL COMMENT '关联客户表ID（仅卖出记录填）',
  `remark` varchar(500) DEFAULT '' COMMENT '备注（如：金价波动调整）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`flow_id`),
  KEY `idx_spec_id` (`spec_id`),
  KEY `idx_business_type` (`business_type`),
  KEY `idx_business_time` (`business_time`),
  KEY `idx_operator_id` (`operator_id`),
  KEY `idx_customer_id` (`customer_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='交易流水表（进货/卖出/损耗核心记录）';
/*!40101 SET character_set_client = @saved_cs_client */;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/  /*!50003 TRIGGER `trg_calc_profit` BEFORE INSERT ON `gold_trade_flow` FOR EACH ROW BEGIN

  -- 进货交易：计算总金额，利润为0

  IF NEW.business_type=1 THEN

    SET NEW.total_amount = NEW.purchase_price * NEW.weight_g;

    SET NEW.profit = 0;

  -- 卖出交易：计算总金额和利润（重量为负，取绝对值）

  ELSEIF NEW.business_type=2 THEN

    SET NEW.total_amount = NEW.sell_price * ABS(NEW.weight_g);

    SET NEW.profit = (NEW.sell_price - NEW.purchase_price) * ABS(NEW.weight_g);

  -- 损耗交易：金额和利润都为0

  ELSE

    SET NEW.total_amount = 0;

    SET NEW.profit = 0;

  END IF;

END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/  /*!50003 TRIGGER `trg_update_inventory` AFTER INSERT ON `gold_trade_flow` FOR EACH ROW BEGIN

  -- 计算库存重量/件数变动

  SET @weight_change = CASE 

    WHEN NEW.business_type=1 THEN NEW.weight_g 

    ELSE -NEW.weight_g 

  END;

  SET @piece_change = CASE 

    WHEN NEW.business_type=1 THEN NEW.piece_count

    WHEN NEW.business_type=2 THEN -NEW.piece_count

    ELSE 0 

  END;

  

  -- 新增/更新库存记录

  INSERT INTO `gold_inventory_summary` (spec_id, total_weight, total_pieces, last_trade_time)

  VALUES (NEW.spec_id, @weight_change, @piece_change, NEW.business_time)

  ON DUPLICATE KEY UPDATE

    total_weight = total_weight + @weight_change,

    total_pieces = total_pieces + @piece_change,

    last_trade_time = NEW.business_time;

END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8mb4 */ ;
/*!50003 SET character_set_results = utf8mb4 */ ;
/*!50003 SET collation_connection  = utf8mb4_0900_ai_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/  /*!50003 TRIGGER `trg_update_customer_trade_time` AFTER INSERT ON `gold_trade_flow` FOR EACH ROW BEGIN

  IF NEW.business_type=2 AND NEW.customer_id IS NOT NULL THEN

    UPDATE `gold_customer` 

    SET `last_trade_time` = NEW.business_time 

    WHERE `customer_id` = NEW.customer_id;

  END IF;

END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Dumping routines for database 'gold_inventory'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-09-19 15:31:05
