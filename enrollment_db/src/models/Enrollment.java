package models;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "enrollment")
public class Enrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "enrollment_id")
    private int enrollmentId;

    @Column(name = "student_id", nullable = false, length = 50)
    private String studentId;

    @Column(name = "course_id", nullable = false, length = 50)
    private String courseId;

    @Column(name = "enrollment_date", nullable = false)
    private LocalDate enrollmentDate;

    public Enrollment() {
    }

    public Enrollment(String studentId, String courseId, LocalDate enrollmentDate) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.enrollmentDate = enrollmentDate;
    }

    public Enrollment(int enrollmentId, String studentId, String courseId, LocalDate enrollmentDate) {
        this.enrollmentId = enrollmentId;
        this.studentId = studentId;
        this.courseId = courseId;
        this.enrollmentDate = enrollmentDate;
    }

    public int getEnrollmentId() {
        return enrollmentId;
    }

    public void setEnrollmentId(int id) {
        this.enrollmentId = id;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String s) {
        this.studentId = s;
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String c) {
        this.courseId = c;
    }

    public LocalDate getEnrollmentDate() {
        return enrollmentDate;
    }

    public void setEnrollmentDate(LocalDate d) {
        this.enrollmentDate = d;
    }
}
