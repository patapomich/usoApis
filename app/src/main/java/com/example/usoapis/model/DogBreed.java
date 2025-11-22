package com.example.usoapis.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import com.google.gson.annotations.SerializedName;

@Entity(tableName = "dog_breeds")
public class DogBreed {
    @PrimaryKey(autoGenerate = true)
    private int id;

    @SerializedName("breed_name")
    private String breedName;

    @SerializedName("action_type")
    private String actionType; // "original", "modified", "deleted"

    @SerializedName("timestamp")
    private long timestamp;

    private boolean isModified; // Para saber si fue modificado localmente

    public DogBreed() {}

    public DogBreed(String breedName) {
        this.breedName = breedName;
        this.actionType = "original";
        this.timestamp = System.currentTimeMillis();
        this.isModified = false;
    }

    // Getters y Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getBreedName() {
        return breedName;
    }

    public void setBreedName(String breedName) {
        this.breedName = breedName;
    }

    public String getActionType() {
        return actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isModified() {
        return isModified;
    }

    public void setModified(boolean modified) {
        isModified = modified;
    }
}