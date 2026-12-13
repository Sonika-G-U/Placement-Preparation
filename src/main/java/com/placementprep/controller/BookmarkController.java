package com.placementprep.controller;

import com.placementprep.dto.ExperienceDto;
import com.placementprep.service.BookmarkService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST endpoints for managing a student's bookmarked interview experiences.
 */
@RestController
@RequestMapping("/api/bookmarks")
public class BookmarkController {

    private final BookmarkService bookmarkService;

    public BookmarkController(BookmarkService bookmarkService) {
        this.bookmarkService = bookmarkService;
    }

    @GetMapping
    public ResponseEntity<List<ExperienceDto>> getMyBookmarks(Authentication authentication) {
        return ResponseEntity.ok(bookmarkService.getUserBookmarks(authentication.getName()));
    }

    @PostMapping("/toggle/{experienceId}")
    public ResponseEntity<Map<String, Object>> toggleBookmark(
            @PathVariable Long experienceId,
            Authentication authentication) {
        return ResponseEntity.ok(bookmarkService.toggleBookmark(authentication.getName(), experienceId));
    }

    @DeleteMapping("/{experienceId}")
    public ResponseEntity<Map<String, String>> removeBookmark(
            @PathVariable Long experienceId,
            Authentication authentication) {
        bookmarkService.removeBookmark(authentication.getName(), experienceId);
        return ResponseEntity.ok(Map.of("message", "Bookmark removed"));
    }
}
