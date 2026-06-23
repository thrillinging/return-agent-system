package com.returns.controller;

import com.returns.model.ReturnRequest;
import com.returns.service.ReturnAgentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/returns")
@CrossOrigin(origins = "*")
public class ReturnController {
    
    @Autowired
    private ReturnAgentService returnAgentService;
    
    /**
     * 提交退货申请
     */
    @PostMapping("/submit")
    public ResponseEntity<?> submitReturn(@RequestBody ReturnRequestDTO dto) {
        try {
            ReturnRequest result = returnAgentService.processReturn(
                dto.getOrderId(),
                dto.getReason(),
                dto.getCondition(),
                dto.getComments()
            );
            
            Map<String, Object> response = new HashMap<>();
            response.put("code", 200);
            response.put("message", "退货申请成功");
            response.put("data", result);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("处理退货申请失败", e);
            
            Map<String, Object> response = new HashMap<>();
            response.put("code", 400);
            response.put("message", e.getMessage());
            
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * 健康检查
     */
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "系统运行正常");
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }
    
    /**
     * DTO: 退货申请请求
     */
    public static class ReturnRequestDTO {
        private String orderId;
        private String reason;
        private String condition;
        private String comments;
        
        public String getOrderId() { return orderId; }
        public void setOrderId(String orderId) { this.orderId = orderId; }
        
        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
        
        public String getCondition() { return condition; }
        public void setCondition(String condition) { this.condition = condition; }
        
        public String getComments() { return comments; }
        public void setComments(String comments) { this.comments = comments; }
    }
}