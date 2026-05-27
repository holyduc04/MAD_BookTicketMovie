package com.example.Android.Controllers;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.Android.Models.Showtime;
import com.example.Android.Services.ShowtimeService;

/**
 * Controller xử lý các request về Suất chiếu (Showtime).
 * Chức năng:
 * 1. Lọc danh sách suất chiếu kết hợp movieId, cinemaId, date (/api/showtimes).
 * 2. Lấy chi tiết 1 suất chiếu (/api/showtimes/{id}).
 * 3. Tạo mới, cập nhật, xóa suất chiếu dành cho Admin.
 */
@RestController
@RequestMapping("/api/showtimes")
@CrossOrigin(origins = "*")
public class ShowtimeController {

    @Autowired
    private ShowtimeService showtimeService;

    /**
     * API: Lấy danh sách suất chiếu (hỗ trợ lọc kết hợp)
     * Method: GET /api/showtimes
     * Params: movieId, cinemaId, date
     * Logic kết hợp 7 trường hợp trả về dữ liệu.
     */
    @GetMapping
    public ResponseEntity<List<Showtime>> getShowtimes(
            @RequestParam(required = false) Long movieId,
            @RequestParam(required = false) Long cinemaId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        if (movieId != null && cinemaId != null && date != null) {
            return ResponseEntity.ok(showtimeService.getShowtimesByMovieAndCinemaAndDate(movieId, cinemaId, date));
        } else if (movieId == null && cinemaId != null && date != null) {
            return ResponseEntity.ok(showtimeService.getShowtimesByCinemaAndDate(cinemaId, date));
        } else if (movieId != null && date != null) {
            return ResponseEntity.ok(showtimeService.getShowtimesByMovieAndDate(movieId, date));
        } else if (movieId != null && cinemaId != null) {
            return ResponseEntity.ok(showtimeService.getShowtimesByMovieAndCinema(movieId, cinemaId));
        } else if (movieId != null) {
            return ResponseEntity.ok(showtimeService.getShowtimesByMovie(movieId));
        } else if (cinemaId != null) {
            return ResponseEntity.ok(showtimeService.getShowtimesByCinema(cinemaId));
        } else {
            return ResponseEntity.ok(showtimeService.getAllShowtimes());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Showtime> getShowtimeById(@PathVariable Long id) {
        return ResponseEntity.ok(showtimeService.getShowtimeById(id));
    }

    @PostMapping
    public ResponseEntity<Showtime> createShowtime(@RequestBody Showtime showtime) {
        try {
            return ResponseEntity.ok(showtimeService.createShowtime(showtime));
        } catch (RuntimeException ex) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Showtime> updateShowtime(@PathVariable Long id, @RequestBody Showtime showtime) {
        try {
            return ResponseEntity.ok(showtimeService.updateShowtime(id, showtime));
        } catch (RuntimeException ex) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteShowtime(@PathVariable Long id) {
        showtimeService.deleteShowtime(id);
        return ResponseEntity.noContent().build();
    }
}
