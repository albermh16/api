package com.gestion.eventos.api.service;

import com.gestion.eventos.api.domain.Speaker;
import com.gestion.eventos.api.dto.SpeakerRequestDto;
import com.gestion.eventos.api.exception.ResourceNotFoundException;
import com.gestion.eventos.api.mapper.SpeakerMapper;
import com.gestion.eventos.api.repository.SpeakerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SpeakerServiceTest {

    @Mock
    private SpeakerRepository speakerRepository;

    @Mock
    private SpeakerMapper speakerMapper;

    @InjectMocks
    private SpeakerServiceImpl speakerService;

    private Speaker speaker;
    private SpeakerRequestDto request;

    @BeforeEach
    void setUp() {
        speaker = new Speaker(1L, "Ada Lovelace", "ada@example.com", "Computer science pioneer", new HashSet<>());
        request = new SpeakerRequestDto();
        request.setName("Ada Lovelace");
        request.setEmail("ada@example.com");
        request.setBio("Computer science pioneer");
    }

    @Test
    void findAllReturnsSpeakers() {
        when(speakerRepository.findAll()).thenReturn(List.of(speaker));

        assertEquals(List.of(speaker), speakerService.findAll());
        verify(speakerRepository).findAll();
    }

    @Test
    void findByIdReturnsSpeakerWhenItExists() {
        when(speakerRepository.findById(1L)).thenReturn(Optional.of(speaker));

        assertEquals(speaker, speakerService.findById(1L));
    }

    @Test
    void findByIdThrowsWhenSpeakerDoesNotExist() {
        when(speakerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> speakerService.findById(99L));
    }

    @Test
    void saveMapsAndPersistsSpeaker() {
        when(speakerMapper.toEntity(request)).thenReturn(speaker);
        when(speakerRepository.save(speaker)).thenReturn(speaker);

        assertEquals(speaker, speakerService.save(request));

        verify(speakerMapper).toEntity(request);
        verify(speakerRepository).save(speaker);
    }

    @Test
    void updateChangesExistingSpeaker() {
        SpeakerRequestDto changes = new SpeakerRequestDto();
        changes.setName("Ada Byron");
        changes.setEmail("ada.byron@example.com");
        changes.setBio("Updated biography");
        when(speakerRepository.findById(1L)).thenReturn(Optional.of(speaker));
        doAnswer(invocation -> {
            SpeakerRequestDto dto = invocation.getArgument(0);
            Speaker target = invocation.getArgument(1);
            target.setName(dto.getName());
            target.setEmail(dto.getEmail());
            target.setBio(dto.getBio());
            return null;
        }).when(speakerMapper).updateSpeakerFromDto(changes, speaker);
        when(speakerRepository.save(speaker)).thenReturn(speaker);

        Speaker result = speakerService.update(1L, changes);

        assertEquals("Ada Byron", result.getName());
        assertEquals("ada.byron@example.com", result.getEmail());
        assertEquals("Updated biography", result.getBio());
        verify(speakerRepository).save(speaker);
    }

    @Test
    void updateThrowsWhenSpeakerDoesNotExist() {
        when(speakerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> speakerService.update(99L, request));
        verify(speakerRepository, never()).save(any(Speaker.class));
    }

    @Test
    void deleteRemovesExistingSpeaker() {
        when(speakerRepository.existsById(1L)).thenReturn(true);

        speakerService.deleteById(1L);

        verify(speakerRepository).deleteById(1L);
    }

    @Test
    void deleteThrowsWhenSpeakerDoesNotExist() {
        when(speakerRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> speakerService.deleteById(99L));
        verify(speakerRepository, never()).deleteById(anyLong());
    }
}
