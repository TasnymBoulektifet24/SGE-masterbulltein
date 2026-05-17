package com.example.sge.service;

import com.example.sge.dto.BulletinDTO;
import com.example.sge.model.Etudiant;
import com.example.sge.model.Note;
import com.example.sge.repository.EtudiantRepository;
import com.example.sge.repository.NoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NoteService {

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private EtudiantRepository etudiantRepository;

    // ── Ajouter une note (valeur doit être entre 0 et 20) ──────────────────
    public Note ajouterNote(Note note) {
        if (note.getValeur() < 0 || note.getValeur() > 20) {
            throw new IllegalArgumentException("La valeur de la note doit être entre 0 et 20.");
        }
        Note saved = noteRepository.save(note);
        mettreAJourMoyenne(saved.getEtudiant().getId());
        return saved;
    }

    // ── Lister toutes les notes d'un étudiant ──────────────────────────────
    public List<Note> listerParEtudiant(Long etudiantId) {
        return noteRepository.findByEtudiantId(etudiantId);
    }

    // ── Lister toutes les notes d'un module ───────────────────────────────
    public List<Note> listerParModule(Long moduleId) {
        return noteRepository.findByModuleId(moduleId);
    }

    // ── Calculer la moyenne d'un étudiant (JPQL) ──────────────────────────
    public Double calculerMoyenne(Long etudiantId) {
        Double moyenne = noteRepository.calculerMoyenne(etudiantId);
        return moyenne != null ? moyenne : 0.0;
    }

    // ── Recalculer et persister la moyenne pondérée dans Etudiant ─────────
    public void mettreAJourMoyenne(Long etudiantId) {
        List<Note> notes = noteRepository.findByEtudiantId(etudiantId);

        double totalSomme = 0;
        int totalCoeff = 0;

        for (Note n : notes) {
            if (n.getModule() != null && n.getModule().getCoefficient() != null) {
                int coeff = n.getModule().getCoefficient();
                totalSomme += n.getValeur() * coeff;
                totalCoeff += coeff;
            }
        }

        double moyenne = totalCoeff > 0 ? totalSomme / totalCoeff : 0.0;

        etudiantRepository.findById(etudiantId).ifPresent(e -> {
            e.setMoyenne(Math.round(moyenne * 100.0) / 100.0);
            etudiantRepository.save(e);
        });
    }

    // ── Modifier une note ─────────────────────────────────────────────────
    public Note modifier(Long id, Note noteData) {
        if (noteData.getValeur() < 0 || noteData.getValeur() > 20) {
            throw new IllegalArgumentException("La valeur de la note doit être entre 0 et 20.");
        }
        return noteRepository.findById(id).map(existing -> {
            existing.setValeur(noteData.getValeur());
            Note saved = noteRepository.save(existing);
            mettreAJourMoyenne(saved.getEtudiant().getId());
            return saved;
        }).orElseThrow(() -> new RuntimeException("Note introuvable : " + id));
    }

    // ── Supprimer une note et recalculer la moyenne ───────────────────────
    public void supprimer(Long id) {
        noteRepository.findById(id).ifPresent(note -> {
            Long etudiantId = note.getEtudiant().getId();
            noteRepository.deleteById(id);
            mettreAJourMoyenne(etudiantId);
        });
    }

    // ── Calculer la mention selon le barème ───────────────────────────────
    public String calculerMention(double moyenne) {
        if (moyenne >= 16)       return "Excellent";
        else if (moyenne >= 14)  return "Très bien";
        else if (moyenne >= 12)  return "Bien";
        else if (moyenne >= 10)  return "Passable";
        else                     return "Ajourné";
    }

    // ── Construire un BulletinDTO complet pour un étudiant ────────────────
    public BulletinDTO construireBulletin(Etudiant etudiant) {
        List<Note> notes = noteRepository.findByEtudiantId(etudiant.getId());

        int totalCoeff = 0;
        double totalSomme = 0;

        for (Note n : notes) {
            if (n.getModule() != null && n.getModule().getCoefficient() != null) {
                int coeff = n.getModule().getCoefficient();
                totalSomme += n.getValeur() * coeff;
                totalCoeff += coeff;
            }
        }

        double moyenne = totalCoeff > 0
                ? Math.round((totalSomme / totalCoeff) * 100.0) / 100.0
                : 0.0;

        String mention = calculerMention(moyenne);

        return new BulletinDTO(etudiant, notes, moyenne, mention, totalCoeff, totalSomme);
    }
}
