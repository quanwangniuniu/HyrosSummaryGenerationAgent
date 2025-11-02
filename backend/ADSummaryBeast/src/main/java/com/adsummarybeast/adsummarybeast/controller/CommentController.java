//package com.adsummarybeast.adsummarybeast.controller;
//
//import com.adsummarybeast.adsummarybeast.model.Comment;
//import com.adsummarybeast.adsummarybeast.repository.CommentRepository;
//import org.springframework.http.HttpStatus;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.server.ResponseStatusException;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/api/comments")
//public class CommentController {
//
//    private final CommentRepository repo;
//
//    public CommentController(CommentRepository repo) {
//        this.repo = repo;
//    }
//
//    @GetMapping
//    public List<Comment> getAll() {
//        return repo.findAll();
//    }
//
//    @GetMapping("/summary/{summaryId}")
//    public List<Comment> getBySummary(@PathVariable Long summaryId) {
//        return repo.findBySummaryId(summaryId);
//    }
//
//    @GetMapping("/summary/{summaryId}/unresolved")
//    public List<Comment> getUnresolved(@PathVariable Long summaryId) {
//        return repo.findBySummaryIdAndResolvedFalse(summaryId);
//    }
//
//    @PostMapping
//    public Comment create(@RequestBody Comment comment) {
//        return repo.save(comment);
//    }
//
//    @PutMapping("/{id}")
//    public Comment update(@PathVariable Long id, @RequestBody Comment update) {
//        Comment comment = repo.findById(id)
//                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comment not found: " + id));
//
//        comment.setResolved(update.getResolved());
//        comment.setBody(update.getBody());
//        return repo.save(comment);
//    }
//
//    @DeleteMapping("/{id}")
//    public void delete(@PathVariable Long id) {
//        repo.deleteById(id);
//    }
//}
