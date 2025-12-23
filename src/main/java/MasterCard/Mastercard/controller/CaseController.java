package MasterCard.Mastercard.controller;

import MasterCard.Mastercard.model.CaseEntity;
import MasterCard.Mastercard.model.TransactionEntity;
import MasterCard.Mastercard.service.CaseService;
import MasterCard.Mastercard.service.CaseServiceImpl;
import MasterCard.Mastercard.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/cases")
@Tag(name = "Case Management", description = "APIs for managing fraud cases")
public class CaseController {

    private final CaseService caseService;
    private final TransactionService transactionService;

    public CaseController(CaseService caseService,
                          TransactionService transactionService) {
        this.caseService = caseService;
        this.transactionService = transactionService;
    }

    // -------------------------------------------------
    // GET /api/cases?status=OPEN&assigneeId=1&teamId=1
    // -------------------------------------------------
    @GetMapping
    @Operation(summary = "Search cases", description = "Search cases with filters and pagination")
    @ApiResponse(responseCode = "200", description = "Cases found")
    public ResponseEntity<List<CaseEntity>> searchCases(
            @Parameter(description = "Case status") @RequestParam(required = false) String status,
            @Parameter(description = "Assignee ID") @RequestParam(required = false) Long assigneeId,
            @Parameter(description = "Team ID") @RequestParam(required = false) Long teamId,
            @Parameter(description = "From date (ISO format)") @RequestParam(required = false) String from,
            @Parameter(description = "To date (ISO format)") @RequestParam(required = false) String to,
            Pageable pageable
    ) {
        if (status != null) {
            return ResponseEntity.ok(((CaseServiceImpl) caseService).findByStatus(status));
        }
        // Additional filtering logic can be added here
        return ResponseEntity.ok(List.of());
    }

    // -------------------------------------------------
    // GET /api/cases/{id}
    // -------------------------------------------------
    @GetMapping("/{id}")
    @Operation(summary = "Get case by ID", description = "Retrieves a case by its unique identifier")
    @ApiResponse(responseCode = "200", description = "Case found")
    @ApiResponse(responseCode = "404", description = "Case not found")
    public ResponseEntity<CaseEntity> getCaseById(
            @Parameter(description = "Case ID", required = true) @PathVariable Long id) {
        Optional<CaseEntity> opt = caseService.findById(id);
        return opt.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // -------------------------------------------------
    // POST /api/cases/from-transaction/{transactionId}
    // body: { "caseType": "...", "priority": 1 }
    // -------------------------------------------------
    @PostMapping("/from-transaction/{transactionId}")
    @Operation(summary = "Create case from transaction", description = "Opens a new fraud case from a transaction")
    @ApiResponse(responseCode = "200", description = "Case created successfully")
    @ApiResponse(responseCode = "404", description = "Transaction not found")
    public ResponseEntity<CaseEntity> openCaseFromTransaction(
            @Parameter(description = "Transaction ID", required = true) @PathVariable Long transactionId,
            @RequestBody OpenCaseRequest request
    ) {
        Optional<TransactionEntity> txnOpt = transactionService.findById(transactionId);
        if (txnOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        CaseEntity created = caseService.openCaseFromTransaction(
                txnOpt.get(), request.getCaseType(), request.getPriority()
        );
        return ResponseEntity.ok(created);
    }

    // -------------------------------------------------
    // PATCH /api/cases/{id}/status
    // body: { "status": "UNDER_REVIEW", "comment": "..." }
    // -------------------------------------------------
    @PatchMapping("/{id}/status")
    @Operation(summary = "Change case status", description = "Updates the status of a case")
    @ApiResponse(responseCode = "200", description = "Status updated successfully")
    @ApiResponse(responseCode = "404", description = "Case not found")
    public ResponseEntity<CaseEntity> changeStatus(
            @Parameter(description = "Case ID", required = true) @PathVariable Long id,
            @RequestBody ChangeStatusRequest request
    ) {
        CaseEntity updated = caseService.changeStatus(id, request.getStatus(), request.getComment());
        return ResponseEntity.ok(updated);
    }

    // -------------------------------------------------
    // PATCH /api/cases/{id}/assign
    // body: { "assigneeUserId": 2, "assignedByUserId": 1, "comment": "Routing to L2" }
    // -------------------------------------------------
    @PatchMapping("/{id}/assign")
    @Operation(summary = "Assign case", description = "Assigns a case to an analyst")
    @ApiResponse(responseCode = "200", description = "Case assigned successfully")
    @ApiResponse(responseCode = "404", description = "Case or user not found")
    public ResponseEntity<CaseEntity> assignCase(
            @Parameter(description = "Case ID", required = true) @PathVariable Long id,
            @RequestBody AssignCaseRequest request
    ) {
        CaseEntity updated = caseService.assignCase(
                id,
                request.getAssigneeUserId(),
                request.getAssignedByUserId(),
                request.getComment()
        );
        return ResponseEntity.ok(updated);
    }

    // -------------------------------------------------
    // POST /api/cases/{id}/notes
    // body: { "authorUserId": 1, "text": "...", "visibility": "INTERNAL" }
    // -------------------------------------------------
    @PostMapping("/{id}/notes")
    @Operation(summary = "Add note to case", description = "Adds a note to a case")
    @ApiResponse(responseCode = "200", description = "Note added successfully")
    @ApiResponse(responseCode = "404", description = "Case or user not found")
    public ResponseEntity<Void> addNote(
            @Parameter(description = "Case ID", required = true) @PathVariable Long id,
            @RequestBody AddNoteRequest request
    ) {
        caseService.addNote(id, request.getAuthorUserId(), request.getText(), request.getVisibility());
        return ResponseEntity.ok().build();
    }

    // ---------------------------------------
    // DTOs for request payloads
    // ---------------------------------------

    public static class OpenCaseRequest {
        private String caseType;
        private Short priority;

        public String getCaseType() {
            return caseType;
        }

        public void setCaseType(String caseType) {
            this.caseType = caseType;
        }

        public Short getPriority() {
            return priority;
        }

        public void setPriority(Short priority) {
            this.priority = priority;
        }
    }

    public static class ChangeStatusRequest {
        private String status;
        private String comment;

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getComment() {
            return comment;
        }

        public void setComment(String comment) {
            this.comment = comment;
        }
    }

    public static class AssignCaseRequest {
        private Long assigneeUserId;
        private Long assignedByUserId;
        private String comment;

        public Long getAssigneeUserId() {
            return assigneeUserId;
        }

        public void setAssigneeUserId(Long assigneeUserId) {
            this.assigneeUserId = assigneeUserId;
        }

        public Long getAssignedByUserId() {
            return assignedByUserId;
        }

        public void setAssignedByUserId(Long assignedByUserId) {
            this.assignedByUserId = assignedByUserId;
        }

        public String getComment() {
            return comment;
        }

        public void setComment(String comment) {
            this.comment = comment;
        }
    }

    public static class AddNoteRequest {
        private Long authorUserId;
        private String text;
        private String visibility; // INTERNAL / EXTERNAL

        public Long getAuthorUserId() {
            return authorUserId;
        }

        public void setAuthorUserId(Long authorUserId) {
            this.authorUserId = authorUserId;
        }

        public String getText() {
            return text;
        }

        public void setText(String text) {
            this.text = text;
        }

        public String getVisibility() {
            return visibility;
        }

        public void setVisibility(String visibility) {
            this.visibility = visibility;
        }
    }
}
