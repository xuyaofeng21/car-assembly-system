package com.assembly.mapper;

import com.assembly.entity.ProductionOrder;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

/**
 * 生产订单Mapper
 */
@Mapper
public interface ProductionOrderMapper extends BaseMapper<ProductionOrder> {
    
    @Select("SELECT status, COUNT(*) as count FROM production_order GROUP BY status")
    List<Map<String, Object>> selectStatusStatistics();
    
    @Select("SELECT COUNT(*) FROM production_order WHERE status = #{status}")
    Integer countByStatus(@Param("status") String status);
    
    @Update("UPDATE production_order SET status = #{status}, approve_by = #{approveBy}, " +
            "approve_time = NOW() WHERE order_id = #{orderId}")
    int updateStatus(@Param("orderId") String orderId, @Param("status") String status, 
                     @Param("approveBy") String approveBy);
    
    @Select("SELECT DATE_FORMAT(create_time, '%m-%d') as date, COUNT(*) as count " +
            "FROM production_order WHERE create_time >= DATE_SUB(NOW(), INTERVAL 7 DAY) " +
            "GROUP BY DATE(create_time) ORDER BY date")
    List<Map<String, Object>> selectRecentOrderTrend();

    @Select("SELECT order_id, order_no, car_model, quantity, completed_quantity, status " +
            "FROM production_order " +
            "WHERE status IN ('PRODUCING', 'APPROVED') " +
            "ORDER BY create_time DESC")
    List<Map<String, Object>> selectProductionProgress();

    @Select("SELECT MAX(order_no) FROM production_order WHERE order_no LIKE CONCAT(#{prefix}, '%')")
    String selectMaxOrderNoByPrefix(@Param("prefix") String prefix);
}
