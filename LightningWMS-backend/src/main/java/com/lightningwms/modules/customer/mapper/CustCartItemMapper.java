package com.lightningwms.modules.customer.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lightningwms.modules.customer.entity.CustCartItem;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;

@Mapper
public interface CustCartItemMapper extends BaseMapper<CustCartItem> {

    @Select("""
        SELECT *
        FROM cust_cart_item
        WHERE user_id = #{userId}
          AND product_id = #{productId}
        ORDER BY deleted ASC, id ASC
        LIMIT 1
        """)
    CustCartItem selectAnyByUserAndProduct(
        @Param("userId") Long userId,
        @Param("productId") Long productId
    );

    @Update("""
        UPDATE cust_cart_item
        SET quantity = #{quantity},
            deleted = 0,
            update_time = NOW()
        WHERE id = #{id}
        """)
    int restoreOrUpdateQuantity(
        @Param("id") Long id,
        @Param("quantity") BigDecimal quantity
    );

    @Delete("""
        DELETE FROM cust_cart_item
        WHERE id = #{id}
          AND user_id = #{userId}
        """)
    int physicalDeleteByIdAndUser(
        @Param("id") Long id,
        @Param("userId") Long userId
    );

    @Delete("""
        DELETE FROM cust_cart_item
        WHERE user_id = #{userId}
        """)
    int physicalDeleteByUser(@Param("userId") Long userId);
}
