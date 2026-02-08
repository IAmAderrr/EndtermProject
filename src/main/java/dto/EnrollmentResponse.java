package dto;

public record EnrollmentResponse(int id, int studentId, CourseResponse course, double finalPrice) {}
