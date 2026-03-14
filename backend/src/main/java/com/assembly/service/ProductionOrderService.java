package com.assembly.service;

import com.assembly.dto.PageResult;
import com.assembly.dto.ProductionOrderDTO;
import com.assembly.entity.ProductionOrder;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * 生产订单服务接口
 */
public interface ProductionOrderService extends IService<ProductionOrder> {

    /**
     * 创建订单
     */
    ProductionOrder createOrder(ProductionOrderDTO orderDTO);

    /**
     * 审核订单
     */
    boolean approveOrder(String orderId);

    /**
     * 驳回订单
     */
    boolean rejectOrder(String orderId, String reason);

    /**
     * 取消订单
     */
    boolean cancelOrder(String orderId, String reason);

    /**
     * 开始生产
     */
    boolean startProduction(String orderId);

    /**
     * 分页查询订单
     */
    PageResult<ProductionOrder> getOrderPage(Integer pageNum, Integer pageSize, String status);

    /**
     * 获取订单状态统计
     */
    List<Map<String, Object>> getStatusStatistics();

    /**
     * 获取订单详情
     */
    ProductionOrder getOrderDetail(String orderId);

    /**
     * 删除订单（带状态校验）
     */
    boolean deleteOrder(String orderId);
}
