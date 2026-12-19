package com.ayush.supplychaintracing.controller;

import com.ayush.supplychaintracing.entity.NoteEntity;
import com.ayush.supplychaintracing.service.NoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
@CrossOrigin(origins = "${app.cors-origins}")
public class NoteController {

    private final NoteService noteService;

    @PostMapping
    public ResponseEntity<NoteEntity> addNote(@RequestBody Map<String, String> body) {
        NoteEntity note = noteService.addNote(
                body.get("batchId"),
                body.get("authorAddress"),
                body.get("authorName"),
                body.get("content")
        );
        return ResponseEntity.ok(note);
    }

    @GetMapping("/batch/{batchId}")
    public ResponseEntity<List<NoteEntity>> getNotesForBatch(@PathVariable String batchId) {
        return ResponseEntity.ok(noteService.getNotesForBatch(batchId));
    }

    @GetMapping("/author/{address}")
    public ResponseEntity<List<NoteEntity>> getNotesByAuthor(@PathVariable String address) {
        return ResponseEntity.ok(noteService.getNotesByAuthor(address));
    }

    @DeleteMapping("/{noteId}")
    public ResponseEntity<Void> deleteNote(@PathVariable Long noteId) {
        noteService.deleteNote(noteId);
        return ResponseEntity.ok().build();
    }
}
