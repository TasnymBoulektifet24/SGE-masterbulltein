package com.example.sge.controller;

import com.example.sge.model.Note;
import com.example.sge.service.NoteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notes")
public class NoteController {

    @Autowired
    private NoteService noteService;

    // POST /notes — ajouter une note
    @PostMapping
    public ResponseEntity<Note> ajouterNote(@RequestBody Note note) {
        Note saved = noteService.ajouterNote(note);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // GET /notes/etudiant/{id} — notes d'un étudiant
    @GetMapping("/etudiant/{id}")
    public ResponseEntity<List<Note>> listerParEtudiant(@PathVariable Long id) {
        return ResponseEntity.ok(noteService.listerParEtudiant(id));
    }

    // GET /notes/module/{id} — notes d'un module
    @GetMapping("/module/{id}")
    public ResponseEntity<List<Note>> listerParModule(@PathVariable Long id) {
        return ResponseEntity.ok(noteService.listerParModule(id));
    }

    // GET /notes/moyenne/{etudiantId} — moyenne calculée
    @GetMapping("/moyenne/{etudiantId}")
    public ResponseEntity<Double> calculerMoyenne(@PathVariable Long etudiantId) {
        return ResponseEntity.ok(noteService.calculerMoyenne(etudiantId));
    }

    // PUT /notes/{id} — modifier une note
    @PutMapping("/{id}")
    public ResponseEntity<Note> modifierNote(@PathVariable Long id,
                                              @RequestBody Note note) {
        return ResponseEntity.ok(noteService.modifier(id, note));
    }

    // DELETE /notes/{id} — supprimer une note
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerNote(@PathVariable Long id) {
        noteService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
