package com.example.mhike.model;

public class Observation {
    private long id;
    private long hikeId;
    private String observationText;
    private String time;
    private String comments;

    public Observation() {}

    public Observation(long id, long hikeId, String observationText,
                       String time, String comments) {
        this.id = id;
        this.hikeId = hikeId;
        this.observationText = observationText;
        this.time = time;
        this.comments = comments;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getHikeId() { return hikeId; }
    public void setHikeId(long hikeId) { this.hikeId = hikeId; }

    public String getObservationText() { return observationText; }
    public void setObservationText(String observationText) { this.observationText = observationText; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }
}
