package com.example.usoapis.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.usoapis.model.DogBreed;
import java.util.List;

@Dao
public interface DogBreedDao {
    @Insert
    void insert(DogBreed breed);

    @Update
    void update(DogBreed breed);

    @Delete
    void delete(DogBreed breed);

    @Query("SELECT * FROM dog_breeds WHERE actionType != 'original'")
    List<DogBreed> getModifiedBreeds();

    @Query("SELECT * FROM dog_breeds")
    List<DogBreed> getAllBreeds();

    @Query("DELETE FROM dog_breeds")
    void deleteAll();

    @Query("SELECT * FROM dog_breeds WHERE breedName = :name")
    DogBreed getBreedByName(String name);
}