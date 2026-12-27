package com.example.tracksandroid;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TrackDetailActivity extends AppCompatActivity {

    private String trackId;
    private EditText editTitle;
    private EditText editSinger;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_track_detail);

        TextView txtHeader = findViewById(R.id.txtHeader);
        editTitle = findViewById(R.id.editTitle);
        editSinger = findViewById(R.id.editSinger);
        Button btnSave = findViewById(R.id.btnSave);
        Button btnCancel = findViewById(R.id.btnCancel);

        trackId = getIntent().getStringExtra("trackId");
        if (trackId != null) {
            txtHeader.setText("Editar Track");
            editTitle.setText(getIntent().getStringExtra("title"));
            editSinger.setText(getIntent().getStringExtra("singer"));
        }

        btnSave.setOnClickListener(v -> guardar());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void guardar() {
        String title = editTitle.getText().toString().trim();
        String singer = editSinger.getText().toString().trim();

        if (title.isEmpty() || singer.isEmpty()) {
            Toast.makeText(this, "Pon título y cantante!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (trackId == null) {
            // Añadir nuevo track (POST)
            Track nuevo = new Track(null, title, singer);
            ApiClient.getApi().addTrack(nuevo).enqueue(new Callback<Track>() {
                @Override
                public void onResponse(Call<Track> call, Response<Track> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(TrackDetailActivity.this,
                                "Track añadido", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(TrackDetailActivity.this,
                                "Error al añadir: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Track> call, Throwable t) {
                    Toast.makeText(TrackDetailActivity.this,
                            "Fallo de conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        } else {
            // Editar track existente (PUT)
            Track editado = new Track(trackId, title, singer);
            ApiClient.getApi().updateTrack(editado).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(Call<Void> call, Response<Void> response) {
                    if (response.isSuccessful()) {
                        Toast.makeText(TrackDetailActivity.this,
                                "Track actualizado", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(TrackDetailActivity.this,
                                "Error al actualizar: " + response.code(), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<Void> call, Throwable t) {
                    Toast.makeText(TrackDetailActivity.this,
                            "Fallo de conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        }
    }
}