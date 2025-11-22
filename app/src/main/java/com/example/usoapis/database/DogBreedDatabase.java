package com.example.usoapis.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.example.usoapis.model.DogBreed;

@Database(entities = {DogBreed.class}, version = 1, exportSchema = false)
public abstract class DogBreedDatabase extends RoomDatabase {
    public abstract DogBreedDao dogBreedDao();

    private static volatile DogBreedDatabase instance;

    public static DogBreedDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (DogBreedDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            DogBreedDatabase.class,
                            "dog_breeds.db"
                    ).build();
                }
            }
        }
        return instance;
    }
}