package dto;

public record CourseRequest(
        String name,
        double price,
        String type,
        Integer instructorId,
        Integer videoHours,
        Integer liveSessions
) {}
