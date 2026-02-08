package dto;

public record CourseResponse(
        int id,
        String name,
        double price,
        String type,
        InstructorResponse instructor,
        Integer videoHours,
        Integer liveSessions,
        double finalPrice
) {}
