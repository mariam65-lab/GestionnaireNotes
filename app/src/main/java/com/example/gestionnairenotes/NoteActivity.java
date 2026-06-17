package com.example.gestionnairenotes;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class NoteActivity extends AppCompatActivity {

    private EditText etTitre, etContenu;
    private LinearLayout layoutNoteForm;
    private Button btnSauvegarder;
    private NoteManager noteManager;
    private String couleurChoisie = "#219653";
    private Note noteAModifier = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note);

        etTitre = findViewById(R.id.etTitre);
        etContenu = findViewById(R.id.etContenu);
        layoutNoteForm = findViewById(R.id.layoutNoteForm);
        btnSauvegarder = findViewById(R.id.btnSauvegarder);
        noteManager = new NoteManager(this);

        // Récupérer la couleur choisie
        String couleur = getIntent().getStringExtra("COULEUR");
        if (couleur != null) {
            couleurChoisie = couleur;
            layoutNoteForm.setBackgroundColor(Color.parseColor(couleurChoisie));
        }

        // Récupérer la note à modifier
        int noteId = getIntent().getIntExtra("NOTE_ID", -1);
        if (noteId != -1) {
            for (Note note : noteManager.getNotes()) {
                if (note.getId() == noteId) {
                    noteAModifier = note;
                    break;
                }
            }
        }

        // Si modification, pré-remplir
        if (noteAModifier != null) {
            etTitre.setText(noteAModifier.getTitre());
            etContenu.setText(noteAModifier.getContenu());
            couleurChoisie = noteAModifier.getCouleur();
            layoutNoteForm.setBackgroundColor(Color.parseColor(couleurChoisie));
            btnSauvegarder.setText("Modifier");
        }

        btnSauvegarder.setOnClickListener(v -> sauvegarder());
    }

    private void sauvegarder() {
        String titre = etTitre.getText().toString().trim();
        String contenu = etContenu.getText().toString().trim();

        if (titre.isEmpty() || contenu.isEmpty()) {
            Toast.makeText(this, "Titre et contenu obligatoires !", Toast.LENGTH_SHORT).show();
            return;
        }

        String date = new SimpleDateFormat("dd MMMM yyyy", Locale.FRENCH).format(new Date());

        if (noteAModifier != null) {
            noteAModifier.setTitre(titre);
            noteAModifier.setContenu(contenu);
            noteAModifier.setCouleur(couleurChoisie);
            noteManager.modifierNote(noteAModifier);
        } else {
            Note note = new Note(0, titre, contenu, couleurChoisie, false, date);
            noteManager.ajouterNote(note);
        }

        setResult(RESULT_OK);
        finish();
    }
}