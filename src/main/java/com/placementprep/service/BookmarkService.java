package com.placementprep.service;

import com.placementprep.dto.ExperienceDto;
import com.placementprep.exception.ResourceNotFoundException;
import com.placementprep.model.Bookmark;
import com.placementprep.model.InterviewExperience;
import com.placementprep.model.User;
import com.placementprep.repository.BookmarkRepository;
import com.placementprep.repository.InterviewExperienceRepository;
import com.placementprep.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Handles saving and removing bookmarked interview experiences for students.
 */
@Service
public class BookmarkService {

    private final BookmarkRepository bookmarkRepository;
    private final UserRepository userRepository;
    private final InterviewExperienceRepository experienceRepository;
    private final ExperienceService experienceService;

    public BookmarkService(BookmarkRepository bookmarkRepository,
                           UserRepository userRepository,
                           InterviewExperienceRepository experienceRepository,
                           ExperienceService experienceService) {
        this.bookmarkRepository = bookmarkRepository;
        this.userRepository = userRepository;
        this.experienceRepository = experienceRepository;
        this.experienceService = experienceService;
    }

    @Transactional(readOnly = true)
    public List<ExperienceDto> getUserBookmarks(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        return bookmarkRepository.findByUserIdWithExperience(user.getId()).stream()
                .map(bookmark -> experienceService.toDto(bookmark.getExperience(), true))
                .toList();
    }

    @Transactional
    public Map<String, Object> toggleBookmark(String email, Long experienceId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        InterviewExperience experience = experienceRepository.findById(experienceId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview experience not found."));

        Optional<Bookmark> existing = bookmarkRepository.findByUserIdAndExperienceId(user.getId(), experienceId);
        if (existing.isPresent()) {
            bookmarkRepository.delete(existing.get());
            return Map.of("bookmarked", false, "message", "Removed from bookmarks");
        } else {
            Bookmark bookmark = new Bookmark();
            bookmark.setUser(user);
            bookmark.setExperience(experience);
            bookmarkRepository.save(bookmark);
            return Map.of("bookmarked", true, "message", "Saved to bookmarks");
        }
    }

    @Transactional
    public void removeBookmark(String email, Long experienceId) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        bookmarkRepository.findByUserIdAndExperienceId(user.getId(), experienceId)
                .ifPresent(bookmarkRepository::delete);
    }
}
