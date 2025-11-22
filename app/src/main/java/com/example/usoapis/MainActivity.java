package com.example.usoapis;

import android.app.AlertDialog;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.usoapis.adapter.DogBreedAdapter;
import com.example.usoapis.api.DogApiService;
import com.example.usoapis.api.RetrofitClient;
import com.example.usoapis.database.DogBreedDatabase;
import com.example.usoapis.model.ApiResponse;
import com.example.usoapis.model.DogBreed;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity implements DogBreedAdapter.OnItemClickListener {
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView noDataText;
    private DogBreedAdapter adapter;
    private List<DogBreed> breedList;
    private DogBreedDatabase database;
    private DogApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        noDataText = findViewById(R.id.noDataText);

        breedList = new ArrayList<>();
        database = DogBreedDatabase.getInstance(this);
        apiService = RetrofitClient.getDogApiService();

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DogBreedAdapter(breedList, this, this);
        recyclerView.setAdapter(adapter);

        loadBreeds();
    }

    private void loadBreeds() {
        if (isNetworkAvailable()) {
            fetchBreedsFromApi();
        } else {
            loadBreedsFromDatabase();
        }
    }

    private void fetchBreedsFromApi() {
        progressBar.setVisibility(android.view.View.VISIBLE);
        recyclerView.setVisibility(android.view.View.GONE);
        noDataText.setVisibility(android.view.View.GONE);

        apiService.getDogBreeds().enqueue(new Callback<ApiResponse>() {
            @Override
            public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> breeds = response.body().getMessage();
                    breedList.clear();

                    for (String breedName : breeds.keySet()) {
                        DogBreed breed = new DogBreed(breedName);
                        breedList.add(breed);
                    }

                    applyLocalModifications();
                    adapter.updateList(breedList);
                    progressBar.setVisibility(android.view.View.GONE);
                    recyclerView.setVisibility(android.view.View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse> call, Throwable t) {
                progressBar.setVisibility(android.view.View.GONE);
                loadBreedsFromDatabase();
            }
        });
    }

    private void loadBreedsFromDatabase() {
        new Thread(() -> {
            List<DogBreed> modifiedBreeds = database.dogBreedDao().getModifiedBreeds();
            runOnUiThread(() -> {
                breedList.clear();
                breedList.addAll(modifiedBreeds);
                adapter.updateList(breedList);

                progressBar.setVisibility(android.view.View.GONE);
                if (breedList.isEmpty()) {
                    recyclerView.setVisibility(android.view.View.GONE);
                    noDataText.setVisibility(android.view.View.VISIBLE);
                } else {
                    recyclerView.setVisibility(android.view.View.VISIBLE);
                    noDataText.setVisibility(android.view.View.GONE);
                }
            });
        }).start();
    }

    private void applyLocalModifications() {
        new Thread(() -> {
            List<DogBreed> modifiedBreeds = database.dogBreedDao().getModifiedBreeds();

            for (DogBreed modified : modifiedBreeds) {
                if (modified.getActionType().equals("deleted")) {
                    breedList.removeIf(b -> b.getBreedName().equals(modified.getBreedName()));
                } else if (modified.getActionType().equals("modified")) {
                    for (int i = 0; i < breedList.size(); i++) {
                        if (breedList.get(i).getBreedName().equals(modified.getBreedName())) {
                            breedList.set(i, modified);
                            break;
                        }
                    }
                }
            }
        }).start();
    }

    @Override
    public void onEditClick(DogBreed breed, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Editar raza");

        EditText input = new EditText(this);
        input.setText(breed.getBreedName());
        builder.setView(input);

        builder.setPositiveButton("Guardar", (dialog, which) -> {
            String newName = input.getText().toString().trim();
            if (!newName.isEmpty()) {
                breed.setBreedName(newName);
                breed.setActionType("modified");
                breed.setTimestamp(System.currentTimeMillis());

                new Thread(() -> {
                    database.dogBreedDao().insert(breed);
                    runOnUiThread(() -> {
                        adapter.notifyItemChanged(position);
                        Toast.makeText(MainActivity.this, "Cambios guardados", Toast.LENGTH_SHORT).show();
                    });
                }).start();
            }
        });

        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    @Override
    public void onDeleteClick(DogBreed breed, int position) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Confirmar eliminación");
        builder.setMessage("¿Estás seguro de que deseas eliminar " + breed.getBreedName() + "?");

        builder.setPositiveButton("Eliminar", (dialog, which) -> {
            breed.setActionType("deleted");
            breed.setTimestamp(System.currentTimeMillis());

            new Thread(() -> {
                database.dogBreedDao().insert(breed);
                runOnUiThread(() -> {
                    breedList.remove(position);
                    adapter.notifyItemRemoved(position);
                    Toast.makeText(MainActivity.this, "Eliminado", Toast.LENGTH_SHORT).show();
                });
            }).start();
        });

        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm != null) {
            NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
            return activeNetwork != null && activeNetwork.isConnectedOrConnecting();
        }
        return false;
    }
}