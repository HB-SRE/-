package com.example.pojo;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("employee")
public class Employee {
    private Long id;
    private String name;
    private String gender;
    private String contactInfo;
    private String position;
}
