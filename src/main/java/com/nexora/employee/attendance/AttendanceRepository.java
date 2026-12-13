
package com.nexora.employee.attendance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface AttendanceRepository
        extends JpaRepository<Attendance, Long> {

    List<Attendance> findByEmployeeId(Long employeeId);

    List<Attendance> findByEmployeeIdAndAttendanceDate(Long employeeId, LocalDate attendanceDate);

    @Query("""
            SELECT a.employee.id AS employeeId, a.checkIn AS checkIn, a.checkOut AS checkOut
            FROM Attendance a
            WHERE a.attendanceDate = :attendanceDate
            ORDER BY a.id DESC
            """)
    List<DailyAttendanceProjection> findDailyAttendanceByDate(
            @Param("attendanceDate") LocalDate attendanceDate);

    interface DailyAttendanceProjection {
        Long getEmployeeId();

        LocalTime getCheckIn();

        LocalTime getCheckOut();
    }
}
