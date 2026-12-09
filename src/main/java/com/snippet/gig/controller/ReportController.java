package com.snippet.gig.controller;

import org.springframework.web.bind.annotation.PathVariable;
import com.snippet.gig.service.report.IReportService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("${api.prefix}/reports")
@Tag(name = "Report generate APIs")
public class ReportController {
    private final IReportService reportService;

    public ReportController(IReportService reportService) {
        this.reportService = reportService;
    }

    @PreAuthorize("hasAnyRole('ADMIN','MANAGER') or #username == authentication.name")
    @GetMapping("/users/{username}/productivity")
    public ResponseEntity<?> getPerformanceFile(@PathVariable String username) {
        byte[] pdfBytes = reportService.generateUserProductivityPdf(username);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename(username + "-productivity-report.pdf")
                .build());

        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
    }
}
