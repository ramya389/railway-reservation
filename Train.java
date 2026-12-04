package railway;

public record Train(int trainNo, String name, String source, String destination,
                    String departure, int totalSeats, double fare) {}
