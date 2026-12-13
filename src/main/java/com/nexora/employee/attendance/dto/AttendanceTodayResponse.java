package com.nexora.employee.attendance.dto;

import java.time.LocalTime;

public class AttendanceTodayResponse {

    private final Long employeeId;
    private final String employeeName;
    private final LocalTime checkIn;
    private final LocalTime checkOut;
    private final String status;

    public AttendanceTodayResponse(
            Long employeeId,
            String employeeName,
            LocalTime checkIn,
            LocalTime checkOut,
            String status) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.status = status;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public LocalTime getCheckIn() {
        return checkIn;
    }

    public LocalTime getCheckOut() {
        return checkOut;
    }

    public String getStatus() {
        return status;
    }
}
