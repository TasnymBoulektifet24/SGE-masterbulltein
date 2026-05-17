package com.example.sge.dto;

import com.example.sge.model.Etudiant;
import com.example.sge.model.Note;

import java.util.List;

public class BulletinDTO {

    private Etudiant etudiant;
    private List<Note> notes;
    private double moyenneGenerale;
    private String mention;
    private boolean admis; // true si moyenne >= 10

    // Totaux pour l'affichage dans detail.html
    private int totalCoefficients;
    private double totalSomme;

    public BulletinDTO() {}

    public BulletinDTO(Etudiant etudiant, List<Note> notes,
                       double moyenneGenerale, String mention,
                       int totalCoefficients, double totalSomme) {
        this.etudiant = etudiant;
        this.notes = notes;
        this.moyenneGenerale = moyenneGenerale;
        this.mention = mention;
        this.admis = moyenneGenerale >= 10;
        this.totalCoefficients = totalCoefficients;
        this.totalSomme = totalSomme;
    }

    public Etudiant getEtudiant()                   { return etudiant; }
    public void setEtudiant(Etudiant etudiant)       { this.etudiant = etudiant; }

    public List<Note> getNotes()                     { return notes; }
    public void setNotes(List<Note> notes)           { this.notes = notes; }

    public double getMoyenneGenerale()               { return moyenneGenerale; }
    public void setMoyenneGenerale(double m)         { this.moyenneGenerale = m; }

    public String getMention()                       { return mention; }
    public void setMention(String mention)           { this.mention = mention; }

    public boolean isAdmis()                         { return admis; }
    public void setAdmis(boolean admis)              { this.admis = admis; }

    public int getTotalCoefficients()                { return totalCoefficients; }
    public void setTotalCoefficients(int t)          { this.totalCoefficients = t; }

    public double getTotalSomme()                    { return totalSomme; }
    public void setTotalSomme(double t)              { this.totalSomme = t; }
}
