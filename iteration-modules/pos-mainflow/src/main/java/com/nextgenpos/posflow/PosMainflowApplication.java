package com.nextgenpos.posflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * NextGenPos POS 主流程验证模块。
 *
 * <p>该模块是 s10 课程报告整理阶段（2026-12-24）依据第四、六、七迭代学习笔记中
 * 的用例文本、领域模型与数据库设计重新实现的可运行验证版本，并非学期中原始工程。
 * 覆盖：销售开单（现金/微信/支付宝）、挂单/取单、退货与退款记录、经营仪表盘。
 */
@SpringBootApplication
public class PosMainflowApplication {

    public static void main(String[] args) {
        SpringApplication.run(PosMainflowApplication.class, args);
    }
}
