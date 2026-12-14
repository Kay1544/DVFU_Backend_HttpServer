package app.domain.model;

import app.domain.exception.ConflictException;
import app.domain.exception.ValidationException;

import java.time.Instant;

public abstract class Session {
    private final long id;
    private final long movieId;
    private Instant startTime;
    private double price;
    private int soldTickets;

    protected Session(long id, long movieId, Instant startTime, double price) {
        this.id = id;
        this.movieId = movieId;
        this.startTime = startTime;
        this.price = price;
        this.soldTickets = 0;
    }

    public long getId() { return id; }
    public long getMovieId() { return movieId; }
    public Instant getStartTime() { return startTime; }
    public double getPrice() { return price; }
    public int getSoldTickets() { return soldTickets; }

    public abstract HallType getHallType();
    public abstract int getCapacity();
    public abstract void validateBuy(int count, Instant now);

    public synchronized void update(Instant newStartTime, Double newPrice) {
        if (newPrice != null) {
            if (newPrice < 0) {
                throw new ValidationException("Price cannot be negative");
            }
            this.price = newPrice;
        }
        if (newStartTime != null) {
            if (newStartTime.isBefore(Instant.now())) {
                throw new ValidationException("Start time must be in the future");
            }
            this.startTime = newStartTime;
        }
    }

    public synchronized void buyTickets(int count) {
        if (count <= 0) {
            throw new ValidationException("Count must be positive");
        }
        if ((long) soldTickets + count > getCapacity()) {
            throw new ConflictException("Not enough seats available. Left: " + (getCapacity() - soldTickets));
        }
        soldTickets += count;
    }
}