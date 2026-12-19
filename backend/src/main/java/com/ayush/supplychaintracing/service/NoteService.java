package com.ayush.supplychaintracing.service;

import com.ayush.supplychaintracing.entity.NoteEntity;
import com.ayush.supplychaintracing.repository.NoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NoteService {

    private final NoteRepository noteRepository;

    public NoteEntity addNote(String batchId, String authorAddress, String authorName, String content) {
        NoteEntity note = NoteEntity.builder()
                .batchId(batchId)
                .authorAddress(authorAddress.toLowerCase())
                .authorName(authorName)
                .content(content)
                .build();
        return noteRepository.save(note);
    }

    public List<NoteEntity> getNotesForBatch(String batchId) {
        return noteRepository.findByBatchIdOrderByCreatedAtDesc(batchId);
    }

    public List<NoteEntity> getNotesByAuthor(String authorAddress) {
        return noteRepository.findByAuthorAddressOrderByCreatedAtDesc(authorAddress);
    }

    public long getNoteCount(String batchId) {
        return noteRepository.countByBatchId(batchId);
    }

    public void deleteNote(Long noteId) {
        noteRepository.deleteById(noteId);
    }
}
