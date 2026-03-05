package com.example.bankaccount;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 银行账户核心接口（面试可写进简历）
 */
@RestController
public class BankAccountController {

    // 注入数据源（银行项目标准写法，不使用ORM框架更贴合外包场景）
    private final DataSource dataSource;

    public BankAccountController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /**
     * 银行高频接口：根据用户ID查询账户余额
     * @param userId 用户ID
     * @return 余额信息
     */
    @GetMapping("/account/balance/{userId}")
    public String queryAccountBalance(@PathVariable String userId) {
        // 银行核心查询SQL
        String querySql = "SELECT balance FROM bank_account WHERE user_id = ?";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(querySql)) {

            ps.setString(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                // 银行场景返回格式：清晰、带业务标识
                return String.format("[银行账户查询] 用户ID：%s，账户余额：¥%.2f", userId, rs.getBigDecimal("balance"));
            } else {
                return String.format("[银行账户查询] 用户ID：%s，未查询到有效账户", userId);
            }

        } catch (SQLException e) {
            // 银行项目要求捕获异常，返回友好提示（避免暴露底层信息）
            return String.format("[银行账户查询] 系统异常：%s（流水号：%s）", e.getMessage().substring(0, 50), System.currentTimeMillis());
        }
    }
}