package com.cinema.model;

public class Seat {
    private int id;
    private int hallId;
    private char rowLabel;
    private int number;
    private SeatType type;
    private SeatStatus status;

    public enum SeatType { STANDARD, VIP }
    public enum SeatStatus { AVAILABLE, BOOKED, LOCKED }

    public Seat(int id, int hallId, char rowLabel, int number, SeatType type) {
        this.id = id;
        this.hallId = hallId;
        this.rowLabel = rowLabel;
        this.number = number;
        this.type = type;
        this.status = SeatStatus.AVAILABLE;
    }

    public int getId() { return id; }
    public int getHallId() { return hallId; }
    public char getRowLabel() { return rowLabel; }
    public int getNumber() { return number; }
    public SeatType getType() { return type; }
    public void setType(SeatType type) { this.type = type; }
    public SeatStatus getStatus() { return status; }
    public void setStatus(SeatStatus status) { this.status = status; }

    public boolean isAvailable() { return status == SeatStatus.AVAILABLE; }

    public String getCode() { return rowLabel + "-" + number; }

    @Override
    public String toString() {
        return String.format("%s [%s|%s]", getCode(), type, status);
    }
}
