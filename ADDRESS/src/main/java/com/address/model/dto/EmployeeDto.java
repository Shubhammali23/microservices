package com.address.model.dto;

import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class EmployeeDto {

    private Long id;
    private String empName;
    private String empEmail;
    private String empCode;
    private String companyName;

//    public EmployeeDto(Long id, String empName, String empEmail, String empCode, String companyName) {
//        this.id = id;
//        this.empName = empName;
//        this.empEmail = empEmail;
//        this.empCode = empCode;
//        this.companyName = companyName;
//    }
//
//    public EmployeeDto() {
//    }


    @Override
    public String toString() {
        return "Employee{" +
                "id=" + id +
                ", empName='" + empName + '\'' +
                ", empEmail='" + empEmail + '\'' +
                ", empCode='" + empCode + '\'' +
                ", companyName='" + companyName + '\'' +
                '}';
    }


}
