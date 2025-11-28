package com.example.gamestore1.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.gamestore1.R;
import com.example.gamestore1.adapter.GameAdapter;
import com.example.gamestore1.database.DBHelper;
import com.example.gamestore1.model.Game;
import com.example.gamestore1.utils.SessionManager;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private GameAdapter gameAdapter;
    private List<Game> gameList;
    private DBHelper dbHelper;
    private SessionManager sessionManager;
    private ImageButton btnAdd, btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DBHelper(this);
        sessionManager = new SessionManager(this);

        // Check if user is logged in
        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        }

        initViews();
        loadGames();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        btnAdd = findViewById(R.id.btnAdd);
        btnLogout = findViewById(R.id.btnLogout);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        gameList = dbHelper.getAllGames();
        gameAdapter = new GameAdapter(this, gameList);
        recyclerView.setAdapter(gameAdapter);

        btnAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditGameActivity.class);
            intent.putExtra("mode", "add");
            startActivity(intent);
        });

        btnLogout.setOnClickListener(v -> {
            sessionManager.logout();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        });

        gameAdapter.setOnItemClickListener(new GameAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(int position) {
                // Show game details (optional)
                Game game = gameList.get(position);
                Toast.makeText(MainActivity.this, game.getTitle(), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onEditClick(int position) {
                Game game = gameList.get(position);
                Intent intent = new Intent(MainActivity.this, AddEditGameActivity.class);
                intent.putExtra("mode", "edit");
                intent.putExtra("game_id", game.getId());
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(int position) {
                Game game = gameList.get(position);
                dbHelper.deleteGame(game.getId());
                loadGames(); // Refresh list
                Toast.makeText(MainActivity.this, "Game deleted", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadGames() {
        gameList.clear();
        gameList.addAll(dbHelper.getAllGames());
        gameAdapter.updateData(gameList);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadGames();
    }
}