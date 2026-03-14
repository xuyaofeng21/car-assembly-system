package com.assembly.controller;

import com.assembly.dto.Result;
import com.assembly.entity.Employee;
import com.assembly.mapper.EmployeeMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 员工管理控制器
 */
@RestController
@RequestMapping("/employees")
@Tag(name = "员工管理", description = "员工信息相关接口")
public class EmployeeController {

    @Autowired
    private EmployeeMapper employeeMapper;

    @GetMapping
    @Operation(summary = "获取员工列表")
    public Result<List<Employee>> getEmployeeList() {
        List<Employee> list = employeeMapper.selectEmployeeList();
        return Result.success(list);
    }

    @PostMapping
    @Operation(summary = "新增员工")
    public Result<Employee> createEmployee(@RequestBody Employee employee) {
        try {
            if (employee == null || employee.getEmployeeNo() == null || employee.getEmployeeName() == null) {
                return Result.error("员工信息不完整");
            }
            LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Employee::getEmployeeNo, employee.getEmployeeNo());
            if (employeeMapper.selectCount(wrapper) > 0) {
                return Result.error("员工编号已存在");
            }
            if (employee.getStatus() == null) {
                employee.setStatus("IDLE");
            }
            employeeMapper.insert(employee);
            return Result.success("新增成功", employee);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{employeeId}")
    @Operation(summary = "更新员工")
    public Result<Employee> updateEmployee(@PathVariable String employeeId, @RequestBody Employee employee) {
        try {
            if (employee == null) {
                return Result.error("员工信息不能为空");
            }
            employee.setEmployeeId(employeeId);
            if (employee.getEmployeeNo() != null) {
                LambdaQueryWrapper<Employee> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(Employee::getEmployeeNo, employee.getEmployeeNo());
                Employee exist = employeeMapper.selectOne(wrapper);
                if (exist != null && !employeeId.equals(exist.getEmployeeId())) {
                    return Result.error("员工编号已存在");
                }
            }
            employeeMapper.updateById(employee);
            return Result.success("更新成功", employeeMapper.selectById(employeeId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{employeeId}")
    @Operation(summary = "删除员工")
    public Result<String> deleteEmployee(@PathVariable String employeeId) {
        boolean success = employeeMapper.deleteById(employeeId) > 0;
        return success ? Result.success("删除成功") : Result.error("删除失败");
    }

}
