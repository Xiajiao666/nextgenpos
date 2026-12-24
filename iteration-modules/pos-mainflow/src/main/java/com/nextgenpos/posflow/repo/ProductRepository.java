package com.nextgenpos.posflow.repo;

import com.nextgenpos.posflow.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findBySkuContainingIgnoreCaseOrNameContainingIgnoreCaseOrderByIdAsc(
            String sku, String name);

    /**
     * 条件式原子扣库存（s04 笔记 ProductMapper.deductStock 的 JPA 版本）：
     * 只有库存足够时更新行数才为 1，防止超卖。
     */
    @Modifying
    @Query("update Product p set p.stock = p.stock - :qty "
            + "where p.id = :id and p.stock >= :qty")
    int deductStock(@Param("id") Long id, @Param("qty") int qty);

    /** 退货入库 */
    @Modifying
    @Query("update Product p set p.stock = p.stock + :qty where p.id = :id")
    int addStock(@Param("id") Long id, @Param("qty") int qty);
}
