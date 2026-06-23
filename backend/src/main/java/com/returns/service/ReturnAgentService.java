package com.returns.service;

import com.returns.model.Order;
import com.returns.model.ReturnRequest;
import com.returns.model.ReturnStatus;
import com.returns.repository.OrderRepository;
import com.returns.repository.ReturnRequestRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Slf4j
@Service
@Transactional
public class ReturnAgentService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private ReturnRequestRepository returnRequestRepository;
    
    /**
     * 第1步: 意图识别
     */
    public boolean recognizeIntent(String message) {
        log.info("🔍 第1步: AI意图识别 - {}", message);
        
        if (message.contains("退货") || message.contains("退钱") || message.contains("不要")) {
            log.info("✓ 意图识别成功: 申请退货");
            return true;
        }
        
        log.warn("❌ 无法识别意图");
        return false;
    }
    
    /**
     * 第2步: 信息提取
     */
    public ReturnRequest extractInfo(String orderId, String reason, String condition, String comments) {
        log.info("📝 第2步: 提取用户信息");
        
        Order order = orderRepository.findByOrderId(orderId);
        if (order == null) {
            log.error("❌ 订单{}不存在", orderId);
            throw new RuntimeException("订单不存在");
        }
        
        ReturnRequest request = new ReturnRequest();
        request.setOrderId(orderId);
        request.setReason(reason);
        request.setCondition(condition);
        request.setComments(comments);
        request.setStatus(ReturnStatus.PENDING_REVIEW);
        request.setCreatedAt(LocalDateTime.now());
        request.setUpdatedAt(LocalDateTime.now());
        
        log.info("  📌 订单号: {}", orderId);
        log.info("  📌 商品: {}", order.getProductName());
        log.info("  📌 退货原因: {}", reason);
        log.info("  📌 商品状态: {}", condition);
        
        return request;
    }
    
    /**
     * 第3步: 退货规则校验 ⭐ 核心逻辑
     */
    public ReturnValidationResult validateReturnPolicy(ReturnRequest request) {
        log.info("🔍 第3步: 检查退货规则");
        
        Order order = orderRepository.findByOrderId(request.getOrderId());
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        
        LocalDate currentDate = LocalDate.now();
        long daysSinceDelivery = ChronoUnit.DAYS.between(order.getDeliveryDate(), currentDate);
        long daysSinceOrder = ChronoUnit.DAYS.between(order.getOrderDate(), currentDate);
        
        log.info("  📅 下单日期: {}", order.getOrderDate());
        log.info("  📅 收货日期: {}", order.getDeliveryDate());
        log.info("  📅 距离下单: {}天", daysSinceOrder);
        log.info("  📅 距离收货: {}天", daysSinceDelivery);
        
        // 规则1: 7天无理由退货
        if (daysSinceDelivery <= 7) {
            log.info("✓ 符合7天无理由退货政策");
            return new ReturnValidationResult(
                true,
                "符合7天无理由退货",
                order.getPrice()
            );
        }
        
        // 规则2: 超期但质量问题可申请
        if (daysSinceDelivery <= 30 && request.getReason().contains("质量问题")) {
            log.info("✓ 虽超7天，但因质量问题可申请特殊处理");
            BigDecimal discountedPrice = order.getPrice().multiply(new BigDecimal("0.8"));
            return new ReturnValidationResult(
                true,
                "质量问题特殊退货（打8折）",
                discountedPrice
            );
        }
        
        // 规则3: 超期拒绝
        log.error("❌ 已超出7天退货期限（已收货{}天）", daysSinceDelivery);
        return new ReturnValidationResult(
            false,
            "超出退货期限",
            BigDecimal.ZERO
        );
    }
    
    /**
     * 第4步: 生成退货单
     */
    public ReturnRequest createReturnOrder(ReturnRequest request, BigDecimal refundAmount) {
        log.info("📋 第4步: 生成退货单");
        
        String returnId = generateReturnId();
        request.setReturnId(returnId);
        request.setRefundAmount(refundAmount);
        request.setStatus(ReturnStatus.APPROVED);
        request.setReturnDeadline(LocalDate.now().plusDays(7));
        request.setReturnAddress("北京中关村仓库，朝阳区XXX街道");
        request.setTrackingNumber("ZTO" + returnId.replace("-", ""));
        
        ReturnRequest saved = returnRequestRepository.save(request);
        
        log.info("✓ 退货单已生成");
        log.info("  📋 退货单号: {}", returnId);
        log.info("  💰 退款金额: ¥{}", refundAmount);
        log.info("  📫 收货截止: {}", request.getReturnDeadline());
        log.info("  📦 物流单号: {}", request.getTrackingNumber());
        
        return saved;
    }
    
    /**
     * 第5步: 模拟收货
     */
    public boolean simulateReceive(String returnId) {
        log.info("📦 第5步: 仓库收货模拟");
        
        ReturnRequest request = returnRequestRepository.findByReturnId(returnId);
        if (request == null) {
            log.error("❌ 未找到退货单{}", returnId);
            return false;
        }
        
        log.info("  📦 商品状态检查: 通过");
        request.setStatus(ReturnStatus.RECEIVED);
        request.setReceivedDate(LocalDate.now());
        request.setUpdatedAt(LocalDateTime.now());
        returnRequestRepository.save(request);
        
        log.info("✓ 商品验收通过");
        return true;
    }
    
    /**
     * 第6步: 处理退款
     */
    public void processRefund(String returnId) {
        log.info("💰 第6步: 处理退款");
        
        ReturnRequest request = returnRequestRepository.findByReturnId(returnId);
        if (request == null) {
            throw new RuntimeException("退货单不存在");
        }
        
        String refundTransaction = "REFUND-" + returnId.replace("-", "");
        request.setStatus(ReturnStatus.REFUNDED);
        request.setRefundDate(LocalDate.now());
        request.setRefundTransaction(refundTransaction);
        request.setUpdatedAt(LocalDateTime.now());
        
        returnRequestRepository.save(request);
        
        log.info("✓ 退款已提交");
        log.info("  💰 退款金额: ¥{}", request.getRefundAmount());
        log.info("  🔢 交易ID: {}", refundTransaction);
        log.info("  📅 预计到账: {}（1-2个工作日）", LocalDate.now().plusDays(2));
    }
    
    /**
     * 完整流程处理
     */
    public ReturnRequest processReturn(String orderId, String reason, String condition, String comments) {
        log.info("🚀 开始处理退货申请");
        log.info("════════════════════════════════════════════════");
        
        if (!recognizeIntent(reason)) {
            throw new RuntimeException("无法识别意图");
        }
        
        ReturnRequest request = extractInfo(orderId, reason, condition, comments);
        
        ReturnValidationResult validationResult = validateReturnPolicy(request);
        if (!validationResult.isCanReturn()) {
            log.error("❌ 退货申请被拒绝: {}", validationResult.getMessage());
            request.setStatus(ReturnStatus.REJECTED);
            returnRequestRepository.save(request);
            throw new RuntimeException("拒绝原因: " + validationResult.getMessage());
        }
        
        ReturnRequest returnOrder = createReturnOrder(request, validationResult.getRefundAmount());
        
        if (simulateReceive(returnOrder.getReturnId())) {
            processRefund(returnOrder.getReturnId());
        }
        
        log.info("════════════════════════════════════════════════");
        log.info("✓ 退货流程全部完成");
        
        return returnOrder;
    }
    
    /**
     * 生成退货单号
     */
    private String generateReturnId() {
        LocalDate today = LocalDate.now();
        long count = returnRequestRepository.count();
        return String.format("RET-%04d%02d%02d-%04d", 
            today.getYear(), 
            today.getMonthValue(), 
            today.getDayOfMonth(), 
            count + 1);
    }
    
    /**
     * 验证结果DTO
     */
    public static class ReturnValidationResult {
        private final boolean canReturn;
        private final String message;
        private final BigDecimal refundAmount;
        
        public ReturnValidationResult(boolean canReturn, String message, BigDecimal refundAmount) {
            this.canReturn = canReturn;
            this.message = message;
            this.refundAmount = refundAmount;
        }
        
        public boolean isCanReturn() { return canReturn; }
        public String getMessage() { return message; }
        public BigDecimal getRefundAmount() { return refundAmount; }
    }
}