package com.assembly.dto;

import com.assembly.entity.DeviceInfo;
import com.assembly.entity.Employee;
import lombok.Data;

import java.util.List;

/**
 * 可用资源DTO
 */
@Data
public class AvailableResourcesDTO {
    
    private List<EmployeeResourceDTO> workers;
    
    private List<DeviceResourceDTO> devices;
    
    @Data
    public static class EmployeeResourceDTO {
        private String employeeId;
        private String employeeName;
        private Integer skillLevel;
        private String status;
        private Boolean available;
        private Boolean recommended;
        private String statusText;
    }
    
    @Data
    public static class DeviceResourceDTO {
        private String deviceId;
        private String deviceName;
        private String deviceType;
        private String status;
        private Boolean available;
        private Boolean recommended;
        private String statusText;
    }
}
