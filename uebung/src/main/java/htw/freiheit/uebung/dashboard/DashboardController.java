package htw.freiheit.uebung.dashboard;

import htw.freiheit.uebung.entity.Priority;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /**
     * Dashboard eines Nutzers: GET /dashboard/anna, optional nur eine Priorität: GET /dashboard/anna?priority=HIGH
     */
    @GetMapping("/{username}")
    public ResponseEntity<DashboardDTO> dashboard(@PathVariable String username,
                                                  @RequestParam(name = "prio", required = false) Priority priority) {
        return ResponseEntity.ok(dashboardService.dashboardFor(username, priority));
    }
}
