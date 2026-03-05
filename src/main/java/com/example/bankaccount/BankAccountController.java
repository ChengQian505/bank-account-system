package com.example.bankaccount;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 银行账户核心接口（修复字符串越界问题）
 */
@RestController
public class BankAccountController {

    @Resource
    private DataSource dataSource;

    @Resource
    private RedisUtil redisUtil;

    @GetMapping("/account/balance/{userId}")
    public String queryAccountBalance(@PathVariable String userId) {
        // 1. 定义Redis键（银行规范：业务前缀+用户ID）
        String redisKey = "account:balance:" + userId;

        // 2. 优先查Redis缓存
        Object cacheBalance = redisUtil.getCacheObject(redisKey);
        if (cacheBalance != null) {
            return String.format("[银行账户查询-缓存命中] 用户ID：%s，账户余额：¥%s", userId, cacheBalance);
        }

        // 3. 缓存未命中，查询MySQL
        String querySql = "SELECT balance FROM bank_account WHERE user_id = ?";
        BigDecimal balance = null;
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(querySql)) {

            ps.setString(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                balance = rs.getBigDecimal("balance");
                // 4. 写入Redis，设置5分钟过期（避免缓存数据过期）
                redisUtil.setCacheObject(redisKey, balance, 300);
            }

        } catch (SQLException e) {
            // 修复核心：先判断异常信息长度，再截取（最多50个字符）
            String errorMsg = e.getMessage() == null ? "未知数据库异常" : e.getMessage();
            String shortErrorMsg = errorMsg.length() > 50 ? errorMsg.substring(0, 50) : errorMsg;
            return String.format("[银行账户查询] 系统异常：%s（流水号：%s）",
                    shortErrorMsg, System.currentTimeMillis());
        }

        // 5. 返回结果
        if (balance != null) {
            return String.format("[银行账户查询-数据库查询] 用户ID：%s，账户余额：¥%.2f", userId, balance);
        } else {
            return String.format("[银行账户查询] 用户ID：%s，未查询到有效账户", userId);
        }
    }
}