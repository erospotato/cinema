package com.cinema.model;

public class Hall {
    private int id;
    private String name;
    private int rows;
    private int columns;

    public Hall(int id, String name, int rows, int columns) {
        this.id = id;
        this.name = name;
        this.rows = rows;
        this.columns = columns;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getRows() { return rows; }
    public void setRows(int rows) { this.rows = rows; }
    public int getColumns() { return columns; }
    public void setColumns(int columns) { this.columns = columns; }
    public int getTotalSeats() { return rows * columns; }

    @Override
    public String toString() {
        return String.format("Hall{id=%d, name='%s', rows=%d, cols=%d, total=%d seats}",
                id, name, rows, columns, getTotalSeats());
    }
}
