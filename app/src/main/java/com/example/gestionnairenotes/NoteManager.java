package com.example.gestionnairenotes;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;

public class NoteManager {

    private static final String PREFS_NAME = "notes_prefs";
    private static final String NOTES_KEY = "notes_list";

    private SharedPreferences prefs;
    private Gson gson;
    private ArrayList<Note> notes;

    public NoteManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
        notes = chargerNotes();
    }

    // Charger les notes depuis SharedPreferences
    private ArrayList<Note> chargerNotes() {
        String json = prefs.getString(NOTES_KEY, null);
        if (json == null) return new ArrayList<>();
        Type type = new TypeToken<ArrayList<Note>>() {}.getType();
        return gson.fromJson(json, type);
    }

    // Sauvegarder les notes
    private void sauvegarderNotes() {
        String json = gson.toJson(notes);
        prefs.edit().putString(NOTES_KEY, json).apply();
    }

    // Obtenir toutes les notes
    public ArrayList<Note> getNotes() {
        return notes;
    }

    // Ajouter une note
    public void ajouterNote(Note note) {
        int newId = (int) (System.currentTimeMillis() % 100000);
        note.setId(newId);
        notes.add(note);
        sauvegarderNotes();
    }

    // Modifier une note
    public void modifierNote(Note noteModifiee) {
        for (int i = 0; i < notes.size(); i++) {
            if (notes.get(i).getId() == noteModifiee.getId()) {
                notes.set(i, noteModifiee);
                break;
            }
        }
        sauvegarderNotes();
    }

    // Supprimer une note
    public void supprimerNote(int id) {
        for (int i = 0; i < notes.size(); i++) {
            if (notes.get(i).getId() == id) {
                notes.remove(i);
                break;
            }
        }
        sauvegarderNotes();
    }

    // Basculer favori
    public void toggleFavori(int id) {
        for (Note note : notes) {
            if (note.getId() == id) {
                note.setFavori(!note.isFavori());
                break;
            }
        }
        sauvegarderNotes();
    }

    // Rechercher par titre
    public ArrayList<Note> rechercher(String query) {
        ArrayList<Note> resultats = new ArrayList<>();
        for (Note note : notes) {
            if (note.getTitre().toLowerCase().contains(query.toLowerCase())) {
                resultats.add(note);
            }
        }
        return resultats;
    }

    // Obtenir uniquement les favoris
    public ArrayList<Note> getFavoris() {
        ArrayList<Note> favoris = new ArrayList<>();
        for (Note note : notes) {
            if (note.isFavori()) {
                favoris.add(note);
            }
        }
        return favoris;
    }
}