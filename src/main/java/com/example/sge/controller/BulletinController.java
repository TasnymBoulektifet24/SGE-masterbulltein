package com.example.sge.controller;

import com.example.sge.dto.BulletinDTO;
import com.example.sge.model.Etudiant;
import com.example.sge.model.Note;
import com.example.sge.service.EtudiantService;
import com.example.sge.service.NoteService;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/bulletins")
public class BulletinController {

    @Autowired
    private EtudiantService etudiantService;

    @Autowired
    private NoteService noteService;

    @GetMapping
    public ResponseEntity<List<BulletinDTO>> listeBulletins() {
        List<Etudiant> etudiants = etudiantService.listerTous();
        List<BulletinDTO> bulletins = etudiants.stream()
                .map(noteService::construireBulletin)
                .collect(Collectors.toList());
        return ResponseEntity.ok(bulletins);
    }

    @GetMapping("/{etudiantId}")
    public ResponseEntity<BulletinDTO> detailBulletin(@PathVariable Long etudiantId) {
        Etudiant etudiant = etudiantService.trouverParId(etudiantId)
                .orElseThrow(() -> new RuntimeException("Étudiant introuvable : " + etudiantId));
        BulletinDTO bulletin = noteService.construireBulletin(etudiant);
        return ResponseEntity.ok(bulletin);
    }

    @GetMapping("/{etudiantId}/pdf")
    public void exportPdf(@PathVariable Long etudiantId,
                          HttpServletResponse response) throws IOException, DocumentException {
        Etudiant etudiant = etudiantService.trouverParId(etudiantId)
                .orElseThrow(() -> new RuntimeException("Étudiant introuvable"));
        BulletinDTO bulletin = noteService.construireBulletin(etudiant);

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition",
                "inline; filename=bulletin_" + etudiantId + ".pdf");

        Document document = new Document();
        PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        Font titreFont = new Font(Font.FontFamily.HELVETICA, 16, Font.BOLD);
        Font normalFont = new Font(Font.FontFamily.HELVETICA, 11, Font.NORMAL);
        Font boldFont = new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD);

        Paragraph titre = new Paragraph("BULLETIN DE NOTES", titreFont);
        titre.setAlignment(Element.ALIGN_CENTER);
        document.add(titre);

        Paragraph annee = new Paragraph("Année Universitaire 2025 - 2026", normalFont);
        annee.setAlignment(Element.ALIGN_CENTER);
        document.add(annee);
        document.add(Chunk.NEWLINE);

        document.add(new Paragraph("Étudiant : " + etudiant.getPrenom() + " " + etudiant.getNom(), boldFont));
        document.add(new Paragraph("Groupe   : " + etudiant.getGroupe(), normalFont));
        if (etudiant.getFiliere() != null) {
            document.add(new Paragraph("Filière  : " + etudiant.getFiliere().getNom()
                    + " — " + etudiant.getFiliere().getNiveau(), normalFont));
        }
        document.add(Chunk.NEWLINE);

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{4, 1, 1, 1});

        for (String h : new String[]{"Module", "Coefficient", "Note", "Somme"}) {
            PdfPCell cell = new PdfPCell(new Phrase(h, boldFont));
            cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(cell);
        }

        for (Note note : bulletin.getNotes()) {
            if (note.getModule() != null) {
                int coeff = note.getModule().getCoefficient();
                double somme = note.getValeur() * coeff;
                table.addCell(new Phrase(note.getModule().getNom(), normalFont));
                table.addCell(new Phrase(String.valueOf(coeff), normalFont));
                table.addCell(new Phrase(String.valueOf(note.getValeur()), normalFont));
                table.addCell(new Phrase(String.format("%.2f", somme), normalFont));
            }
        }

        PdfPCell totalLabel = new PdfPCell(new Phrase("Total", boldFont));
        table.addCell(totalLabel);
        table.addCell(new Phrase(String.valueOf(bulletin.getTotalCoefficients()), boldFont));
        table.addCell(new Phrase("", normalFont));
        table.addCell(new Phrase(String.format("%.2f", bulletin.getTotalSomme()), boldFont));
        document.add(table);
        document.add(Chunk.NEWLINE);

        PdfPTable resultTable = new PdfPTable(2);
        resultTable.setWidthPercentage(100);
        resultTable.addCell(new Phrase("Moyenne Générale", boldFont));
        resultTable.addCell(new Phrase(String.valueOf(bulletin.getMoyenneGenerale()), boldFont));
        resultTable.addCell(new Phrase("Mention", boldFont));
        resultTable.addCell(new Phrase(bulletin.getMention(), normalFont));
        resultTable.addCell(new Phrase("Résultat", boldFont));
        resultTable.addCell(new Phrase(bulletin.isAdmis() ? "ADMIS" : "REFUSÉ", boldFont));
        document.add(resultTable);

        document.close();
    }
}