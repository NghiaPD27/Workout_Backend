package mss.workout_backend.progress;

import java.util.List;
import mss.workout_backend.progress.dto.ProgressSummaryResponse;
import mss.workout_backend.progress.dto.WeeklyProgressResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/progress")
public class ProgressController {
    private final ProgressService progressService;

    public ProgressController(ProgressService progressService) {
        this.progressService = progressService;
    }

    @GetMapping("/summary")
    public ProgressSummaryResponse summary() {
        return progressService.getSummary();
    }

    @GetMapping("/weekly")
    public List<WeeklyProgressResponse> weekly(@RequestParam(defaultValue = "8") int weeks) {
        return progressService.getWeeklyProgress(weeks);
    }
}
