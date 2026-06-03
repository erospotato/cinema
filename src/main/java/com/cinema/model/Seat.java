package com.cinema.model;

import jakarta.persistence.*;

@Entity
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Hall hall;

    private int rowIndex;
    private int colIndex;
    private char rowLabel;
    private int number;

    @Enumerated(EnumType.STRING)
    private SeatType type = SeatType.STANDARD;

    @Enumerated(EnumType.STRING)
    private SeatStatus status = SeatStatus.AVAILABLE;

    public enum SeatType {
        STANDARD, VIP
    }

    public enum SeatStatus {
        AVAILABLE, BOOKED
    }

    public Seat() {}

    public Seat(Hall hall, char rowLabel, int number, SeatType type) {
        this.hall = hall;
        this.rowIndex = rowLabel - 'A';
        this.colIndex = number - 1;
        this.rowLabel = rowLabel;
        this.number = number;
        this.type = type;
        this.status = SeatStatus.AVAILABLE;
    }

    public Seat(int rowIndex, int colIndex, char rowLabel, int number, SeatType type) {
        this.rowIndex = rowIndex;
        this.colIndex = colIndex;
        this.rowLabel = rowLabel;
        this.number = number;
        this.type = type;
        this.status = SeatStatus.AVAILABLE;
    }

    public Long getId() { return id; }

    public Hall getHall() { return hall; }
    public void setHall(Hall hall) { this.hall = hall; }

    public Long getHallId() {
        return hall != null ? hall.getId() : null;
    }

    public int getRowIndex() { return rowIndex; }
    public void setRowIndex(int rowIndex) { this.rowIndex = rowIndex; }

    public int getColIndex() { return colIndex; }
    public void setColIndex(int colIndex) { this.colIndex = colIndex; }

    public char getRowLabel() { return rowLabel; }
    public void setRowLabel(char rowLabel) { this.rowLabel = rowLabel; }

    public int getNumber() { return number; }
    public void setNumber(int number) { this.number = number; }

    public SeatType getType() { return type; }
    public void setType(SeatType type) { this.type = type; }

    public SeatStatus getStatus() { return status; }
    public void setStatus(SeatStatus status) { this.status = status; }

    public boolean isAvailable() {
        return status == SeatStatus.AVAILABLE;
    }

    public String getCode() {
        return rowLabel + String.valueOf(number);
    }
}
