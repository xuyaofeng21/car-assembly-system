package com.assembly.controller;

import com.assembly.dto.PageResult;
import com.assembly.dto.ProductionOrderDTO;
import com.assembly.dto.Result;
import com.assembly.entity.ProductionOrder;
import com.assembly.service.ProductionOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 生产订单控制器
 */
@Slf4j
@RestController
@RequestMapping("/orders")
@Tag(name = "生产订单管理", description = "生产订单的增删改查接口")
public class ProductionOrderController {

    @Autowired
    private ProductionOrderService orderService;

    @PostMapping
    @Operation(summary = "创建生产订单")
    public Result<ProductionOrder> createOrder(@RequestBody ProductionOrderDTO orderDTO) {
        try {
            ProductionOrder order = orderService.createOrder(orderDTO);
            return Result.success("创建成功", order);
        } catch (Exception e) {
            log.error("创建订单失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @GetMapping
    @Operation(summary = "分页查询订单")
    public Result<PageResult<ProductionOrder>> getOrderPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String status) {
        PageResult<ProductionOrder> result = orderService.getOrderPage(pageNum, pageSize, status);
        return Result.success(result);
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "获取订单详情")
    public Result<ProductionOrder> getOrderDetail(@PathVariable String orderId) {
        ProductionOrder order = orderService.getOrderDetail(orderId);
        if (order == null) {
            return Result.error("订单不存在");
        }
        return Result.success(order);
    }

    @PutMapping("/{orderId}/approve")
    @Operation(summary = "审核订单")
    public Result<String> approveOrder(@PathVariable String orderId) {
        try {
            boolean success = orderService.approveOrder(orderId);
            return success ? Result.success("审核成功") : Result.error("审核失败");
        } catch (Exception e) {
            log.error("审核订单失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{orderId}/reject")
    @Operation(summary = "驳回订单")
    public Result<String> rejectOrder(@PathVariable String orderId, @RequestBody Map<String, String> body) {
        try {
            String reason = body == null ? null : body.get("reason");
            boolean success = orderService.rejectOrder(orderId, reason);
            return success ? Result.success("驳回成功") : Result.error("驳回失败");
        } catch (Exception e) {
            log.error("驳回订单失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{orderId}/cancel")
    @Operation(summary = "取消订单")
    public Result<String> cancelOrder(@PathVariable String orderId, @RequestBody Map<String, String> body) {
        try {
            String reason = body == null ? null : body.get("reason");
            boolean success = orderService.cancelOrder(orderId, reason);
            return success ? Result.success("取消成功") : Result.error("取消失败");
        } catch (Exception e) {
            log.error("取消订单失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{orderId}/start")
    @Operation(summary = "开始生产")
    public Result<String> startProduction(@PathVariable String orderId) {
        try {
            boolean success = orderService.startProduction(orderId);
            return success ? Result.success("开始生产成功") : Result.error("开始生产失败");
        } catch (Exception e) {
            log.error("开始生产失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/statistics/status")
    @Operation(summary = "获取订单状态统计")
    public Result<List<Map<String, Object>>> getStatusStatistics() {
        List<Map<String, Object>> statistics = orderService.getStatusStatistics();
        return Result.success(statistics);
    }

    @DeleteMapping("/{orderId}")
    @Operation(summary = "删除订单")
    public Result<String> deleteOrder(@PathVariable String orderId) {
        try {
            boolean success = orderService.deleteOrder(orderId);
            return success ? Result.success("删除成功") : Result.error("删除失败");
        } catch (Exception e) {
            log.error("删除订单失败: {}", e.getMessage());
            return Result.error(e.getMessage());
        }
    }
}
