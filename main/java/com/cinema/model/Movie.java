package com.cinema.model;

public class Movie {
    private int id;
    private String title;
    private String genre;
    private int durationMinutes;
    private String posterUrl;
    private Status status;

    public enum Status { NOW_SHOWING, COMING_SOON, ENDED }

    public Movie(int id, String title, String genre, int durationMinutes, String posterUrl, Status status) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.durationMinutes = durationMinutes;
        this.posterUrl = posterUrl;
        this.status = status;
    }

    // Getters & Setters
    public int getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }
    public String getPosterUrl() { return posterUrl; }
    public void setPosterUrl(String posterUrl) { this.posterUrl = posterUrl; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public String getFormattedDuration() {
        return durationMinutes / 60 + "h " + durationMinutes % 60 + "m";
    }

    @Override
    public String toString() {
        return String.format("Movie{id=%d, title='%s', genre='%s', duration=%s, status=%s}",
                id, title, genre, getFormattedDuration(), status);
    }
}
