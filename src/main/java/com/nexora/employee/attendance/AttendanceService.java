
package com.nexora.employee.attendance;

import com.nexora.employee.entity.Employee;
import com.nexora.employee.attendance.dto.AttendanceTodayResponse;
import com.nexora.employee.exception.DuplicateResourceException;
import com.nexora.employee.exception.ResourceNotFoundException;
import com.nexora.employee.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AttendanceService {

    private static final ZoneId AMMAN_ZONE = ZoneId.of("Asia/Amman");

    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;

    public AttendanceService(
            AttendanceRepository attendanceRepository,
            EmployeeRepository employeeRepository) {
        this.attendanceRepository = attendanceRepository;
        this.employeeRepository = employeeRepository;
    }

    public List<Attendance> getAllAttendance() {
        return attendanceRepository.findAll();
    }

    public List<AttendanceTodayResponse> getTodayAttendance() {
        LocalDate today = ZonedDateTime.now(AMMAN_ZONE).toLocalDate();
        Map<Long, AttendanceRepository.DailyAttendanceProjection> attendanceByEmployeeId =
                new HashMap<>();

        for (AttendanceRepository.DailyAttendanceProjection attendance
                : attendanceRepository.findDailyAttendanceByDate(today)) {
            attendanceByEmployeeId.putIfAbsent(attendance.getEmployeeId(), attendance);
        }

        return employeeRepository.findAllEmployeeNames().stream()
                .map(employee -> toTodayResponse(
                        employee,
                        attendanceByEmployeeId.get(employee.getEmployeeId())))
                .toList();
    }

    private AttendanceTodayResponse toTodayResponse(
            EmployeeRepository.EmployeeNameProjection employee,
            AttendanceRepository.DailyAttendanceProjection attendance) {
        LocalTime checkIn = attendance == null ? null : attendance.getCheckIn();
        LocalTime checkOut = checkIn == null ? null : attendance.getCheckOut();
        String status = checkIn == null
                ? "Not Checked In"
                : checkOut == null ? "Checked In" : "Completed";

        return new AttendanceTodayResponse(
                employee.getEmployeeId(),
                employee.getFirstName() + " " + employee.getLastName(),
                checkIn,
                checkOut,
                status
        );
    }

    public List<Attendance> getEmployeeAttendance(Long employeeId) {
        if (!employeeRepository.existsById(employeeId)) {
            throw new ResourceNotFoundException("Employee", employeeId);
        }
        return attendanceRepository.findByEmployeeId(employeeId);
    }

    public Attendance addAttendance(Attendance attendance) {
        if (attendance.getEmployee() == null || attendance.getEmployee().getId() == null
                || !employeeRepository.existsById(attendance.getEmployee().getId())) {
            throw new ResourceNotFoundException(
                    "Employee",
                    attendance.getEmployee() == null ? null : attendance.getEmployee().getId()
            );
        }
        return attendanceRepository.save(attendance);
    }

    @Transactional
    public Attendance checkIn(Long employeeId) {
        Employee employee = employeeRepository.findByIdForUpdate(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", employeeId));

        ZonedDateTime now = ZonedDateTime.now(AMMAN_ZONE);
        LocalDate attendanceDate = now.toLocalDate();
        LocalTime checkInTime = now.toLocalTime();

        if (!attendanceRepository.findByEmployeeIdAndAttendanceDate(employeeId, attendanceDate).isEmpty()) {
            throw new DuplicateResourceException("Attendance already exists for this employee today");
        }

        Attendance attendance = new Attendance();
        attendance.setEmployee(employee);
        attendance.setAttendanceDate(attendanceDate);
        attendance.setCheckIn(checkInTime);
        attendance.setCheckOut(null);

        return attendanceRepository.save(attendance);
    }

    @Transactional
    public Attendance checkOut(Long employeeId) {
        employeeRepository.findByIdForUpdate(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", employeeId));

        ZonedDateTime now = ZonedDateTime.now(AMMAN_ZONE);
        LocalDate attendanceDate = now.toLocalDate();
        LocalTime checkOutTime = now.toLocalTime();

        List<Attendance> dailyAttendance =
                attendanceRepository.findByEmployeeIdAndAttendanceDate(employeeId, attendanceDate);

        if (dailyAttendance.isEmpty()) {
            throw new DuplicateResourceException("Check-in is required before check-out");
        }

        Comparator<Attendance> byId = Comparator.comparing(Attendance::getId);
        Attendance latestAttendance = dailyAttendance.stream()
                .max(byId)
                .orElseThrow(() -> new DuplicateResourceException(
                        "Check-in is required before check-out"));
        Attendance attendance = latestAttendance.getCheckIn() != null
                ? latestAttendance
                : dailyAttendance.stream()
                        .filter(record -> record.getCheckIn() != null)
                        .max(byId)
                        .orElseThrow(() -> new DuplicateResourceException(
                                "Check-in is required before check-out"));

        if (attendance.getCheckOut() != null) {
            throw new DuplicateResourceException("Check-out has already been recorded today");
        }

        attendance.setCheckOut(checkOutTime);
        return attendanceRepository.save(attendance);
    }

    public void deleteAttendance(Long id) {
        if (!attendanceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Attendance", id);
        }
        attendanceRepository.deleteById(id);
    }
}
