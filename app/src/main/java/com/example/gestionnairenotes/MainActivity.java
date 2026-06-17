package com.example.gestionnairenotes;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private NoteAdapter adapter;
    private NoteManager noteManager;
    private TextView tvAucuneNote;
    private EditText etRecherche;
    private Button btnFavoris;
    private FloatingActionButton fabAjouter;
    private boolean afficherFavoris = false;

    private static final int REQUEST_NOTE = 1;
    private static final String[] COULEURS = {
            "#219653", "#EB5757", "#2F80ED", "#F2C94C", "#F2994A", "#828282"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerViewNotes);
        tvAucuneNote = findViewById(R.id.tvAucuneNote);
        etRecherche = findViewById(R.id.etRecherche);
        btnFavoris = findViewById(R.id.btnFavoris);
        fabAjouter = findViewById(R.id.fabAjouter);

        noteManager = new NoteManager(this);

        adapter = new NoteAdapter(new ArrayList<>(), new NoteAdapter.OnNoteClickListener() {
            @Override
            public void onNoteClick(Note note) {
                Intent intent = new Intent(MainActivity.this, NoteActivity.class);
                intent.putExtra("NOTE_ID", note.getId());
                startActivityForResult(intent, REQUEST_NOTE);
            }

            @Override
            public void onNoteDoubleClick(Note note) {
                noteManager.toggleFavori(note.getId());
                rafraichirListe();
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        rafraichirListe();

        etRecherche.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrerNotes(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnFavoris.setOnClickListener(v -> {
            afficherFavoris = !afficherFavoris;
            if (afficherFavoris) {
                btnFavoris.setBackgroundResource(R.drawable.bg_search);
            } else {
                btnFavoris.setBackgroundResource(R.drawable.bg_favoris);
            }
            filtrerNotes(etRecherche.getText().toString());
        });

        fabAjouter.setOnClickListener(v -> afficherPaletteCouleurs());
    }

    @Override
    protected void onResume() {
        super.onResume();
        noteManager = new NoteManager(this);
        rafraichirListe();
    }

    private void afficherPaletteCouleurs() {
        String[] nomsCouleurs = {"Vert", "Rouge", "Bleu", "Jaune", "Orange", "Gris"};
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Choisir une couleur");
        builder.setItems(nomsCouleurs, (dialog, which) -> {
            Intent intent = new Intent(MainActivity.this, NoteActivity.class);
            intent.putExtra("COULEUR", COULEURS[which]);
            startActivityForResult(intent, REQUEST_NOTE);
        });
        builder.show();
    }

    private void filtrerNotes(String query) {
        ArrayList<Note> baseNotes = afficherFavoris ?
                noteManager.getFavoris() : noteManager.getNotes();
        if (query.isEmpty()) {
            adapter.setNotes(baseNotes);
        } else {
            ArrayList<Note> resultats = new ArrayList<>();
            for (Note note : baseNotes) {
                if (note.getTitre().toLowerCase().contains(query.toLowerCase())) {
                    resultats.add(note);
                }
            }
            adapter.setNotes(resultats);
        }
        verifierListeVide();
    }

    private void rafraichirListe() {
        ArrayList<Note> notes = afficherFavoris ?
                noteManager.getFavoris() : noteManager.getNotes();
        adapter.setNotes(notes);
        verifierListeVide();
    }

    private void verifierListeVide() {
        if (adapter.getItemCount() == 0) {
            tvAucuneNote.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvAucuneNote.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_NOTE && resultCode == RESULT_OK) {
            noteManager = new NoteManager(this);
            rafraichirListe();
        }
    }
}