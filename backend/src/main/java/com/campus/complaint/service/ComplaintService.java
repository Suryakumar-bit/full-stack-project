package com.campus.complaint.service;

import com.campus.complaint.dto.ApiResponse;
import com.campus.complaint.dto.CategoryResponse;
import com.campus.complaint.dto.ComplaintRequest;
import com.campus.complaint.dto.ComplaintResponse;
import com.campus.complaint.dto.DashboardStats;
import com.campus.complaint.dto.FeedbackRequest;
import com.campus.complaint.entity.Category;
import com.campus.complaint.entity.Complaint;
import com.campus.complaint.entity.ComplaintComment;
import com.campus.complaint.entity.ComplaintStatus;
import com.campus.complaint.entity.ComplaintStatusHistory;
import com.campus.complaint.entity.Feedback;
import com.campus.complaint.entity.Priority;
import com.campus.complaint.entity.Role;
import com.campus.complaint.entity.Staff;
import com.campus.complaint.entity.Student;
import com.campus.complaint.entity.User;
import com.campus.complaint.exception.BadRequestException;
import com.campus.complaint.exception.ResourceNotFoundException;
import com.campus.complaint.repository.CategoryRepository;
import com.campus.complaint.repository.ComplaintRepository;
import com.campus.complaint.repository.FeedbackRepository;
import com.campus.complaint.repository.StaffRepository;
import com.campus.complaint.repository.StudentRepository;
import com.campus.complaint.repository.UserRepository;
import com.campus.complaint.util.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final CategoryRepository categoryRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final FeedbackRepository feedbackRepository;
    private final FileStorageService fileStorageService;
    private final NotificationService notificationService;
    private final StaffRepository staffRepository;

    @Value("${app.upload.url-prefix}")
    private String urlPrefix;

    @Transactional
    public ComplaintResponse create(User user, ComplaintRequest request, List<MultipartFile> files) {
        Student student = studentRepository.findByUserId(user.getId())
                .orElseThrow(() -> new BadRequestException("Only students can raise complaints"));

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> ResourceNotFoundException.of("Category", request.categoryId()));

        Complaint complaint = Complaint.builder()
                .complaintNo(generateComplaintNo())
                .title(request.title().trim())
                .description(request.description().trim())
                .location(request.location().trim())
                .priority(request.priority())
                .status(ComplaintStatus.SUBMITTED)
                .category(category)
                .student(student)
                .build();

        List<com.campus.complaint.entity.ComplaintImage> images =
                fileStorageService.store(files, complaint.getComplaintNo());
        images.forEach(complaint::addImage);

        complaint = complaintRepository.saveAndFlush(complaint);

        notificationService.notifyUser(user.getId(), "Complaint submitted",
                "Your complaint " + complaint.getComplaintNo() + " was submitted successfully.");

        return ComplaintResponse.from(complaint, urlPrefix);
    }

    @Transactional(readOnly = true)
    public Page<ComplaintResponse> getMyComplaints(Long userId, ComplaintStatus status,
                                                   Priority priority, int page, int size) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new BadRequestException("User is not a student"));
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return complaintRepository.findByStudentIdFiltered(student.getId(), status, priority, pageable)
                .map(c -> ComplaintResponse.from(c, urlPrefix));
    }

    @Transactional(readOnly = true)
    public ComplaintResponse getComplaint(Long complaintId, User currentUser) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> ResourceNotFoundException.of("Complaint", complaintId));
        assertCanView(complaint, currentUser);
        return ComplaintResponse.from(complaint, urlPrefix);
    }

    @Transactional
    public ComplaintResponse addComment(Long complaintId, User currentUser, String commentText) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> ResourceNotFoundException.of("Complaint", complaintId));
        assertCanView(complaint, currentUser);

        ComplaintComment comment = ComplaintComment.builder()
                .complaint(complaint)
                .author(currentUser)
                .comment(commentText.trim())
                .resolution(false)
                .build();
        complaint.addComment(comment);
        complaintRepository.save(complaint);

        notifyInvolved(complaint, currentUser, "New comment",
                currentUser.getName() + " commented on " + complaint.getComplaintNo());

        return ComplaintResponse.from(complaint, urlPrefix);
    }

    @Transactional
    public ApiResponse submitFeedback(Long complaintId, User currentUser, FeedbackRequest request) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> ResourceNotFoundException.of("Complaint", complaintId));

        if (!complaint.getStudent().getUser().getId().equals(currentUser.getId())) {
            throw new BadRequestException("Only the complaint owner can provide feedback");
        }
        if (complaint.getStatus() != ComplaintStatus.RESOLVED) {
            throw new BadRequestException("Feedback can only be given for resolved complaints");
        }
        if (feedbackRepository.existsByComplaintId(complaintId)) {
            throw new BadRequestException("Feedback already submitted for this complaint");
        }

        feedbackRepository.save(Feedback.builder()
                .complaint(complaint)
                .rating(request.rating())
                .comment(request.comment())
                .build());

        return ApiResponse.ok("Thank you for your feedback");
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> listCategories() {
        return categoryRepository.findAll(Sort.by("name")).stream()
                .map(CategoryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public DashboardStats studentDashboard(Long userId) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new BadRequestException("User is not a student"));

        List<Complaint> complaints =
                complaintRepository.findByStudentIdOrderByCreatedAtDesc(student.getId());

        long total = complaints.size();
        long submitted = countByStatus(complaints, ComplaintStatus.SUBMITTED);
        long assigned = countByStatus(complaints, ComplaintStatus.ASSIGNED);
        long inProgress = countByStatus(complaints, ComplaintStatus.IN_PROGRESS);
        long resolved = countByStatus(complaints, ComplaintStatus.RESOLVED);
        long closed = countByStatus(complaints, ComplaintStatus.CLOSED);

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (ComplaintStatus status : ComplaintStatus.values()) {
            byStatus.put(status.name(), countByStatus(complaints, status));
        }
        Map<String, Long> byPriority = new LinkedHashMap<>();
        for (Priority priority : Priority.values()) {
            long count = complaints.stream()
                    .filter(c -> c.getPriority() == priority).count();
            byPriority.put(priority.name(), count);
        }

        List<ComplaintResponse> recent = complaints.stream()
                .limit(5)
                .map(c -> ComplaintResponse.from(c, urlPrefix))
                .toList();

        return DashboardStats.of(total, submitted + assigned, inProgress, resolved, closed,
                byStatus, byPriority, recent);
    }

    // ------------------------------------------------------------
    // Workflow: assignment + status transitions (staff & admin)
    // ------------------------------------------------------------

    @Transactional
    public ComplaintResponse assign(Long complaintId, Long staffId, Long departmentId,
                                    User actor) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> ResourceNotFoundException.of("Complaint", complaintId));

        if (staffId != null) {
            Staff staff = staffRepository.findById(staffId)
                    .orElseThrow(() -> ResourceNotFoundException.of("Staff", staffId));
            complaint.setAssignedStaff(staff);
            if (complaint.getDepartment() == null) {
                complaint.setDepartment(staff.getDepartment());
            }
        }

        if (departmentId != null) {
            complaint.setDepartment(com.campus.complaint.entity.Department.builder()
                    .id(departmentId).build());
        }

        if (complaint.getStatus() == ComplaintStatus.SUBMITTED
                && complaint.getAssignedStaff() != null) {
            complaint.setStatus(ComplaintStatus.ASSIGNED);
            recordHistory(complaint, ComplaintStatus.ASSIGNED, actor, "Complaint assigned");
        }

        complaintRepository.save(complaint);

        notificationService.notifyUser(complaint.getStudent().getUser().getId(),
                "Complaint assigned",
                "Complaint " + complaint.getComplaintNo() + " has been assigned to "
                        + (complaint.getDepartment() != null ? complaint.getDepartment().getName()
                        : "a department"));
        if (complaint.getAssignedStaff() != null) {
            notificationService.notifyUser(complaint.getAssignedStaff().getUser().getId(),
                    "New complaint assigned",
                    "Complaint " + complaint.getComplaintNo() + " has been assigned to you");
        }

        return ComplaintResponse.from(complaint, urlPrefix);
    }

    @Transactional
    public ComplaintResponse updateStatus(Long complaintId, User actor,
                                          ComplaintStatus toStatus, String comment) {
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> ResourceNotFoundException.of("Complaint", complaintId));

        if (toStatus == complaint.getStatus()) {
            throw new BadRequestException("Complaint is already " + toStatus);
        }
        if (toStatus.isAfter(complaint.getStatus())) {
            if (actor.getRole() == Role.STAFF && !toStatus.isNext(complaint.getStatus())) {
                throw new BadRequestException("Invalid status transition: " +
                        complaint.getStatus() + " -> " + toStatus);
            }
        } else {
            throw new BadRequestException("Cannot move a complaint backwards");
        }

        assertCanUpdate(complaint, actor);

        complaint.setStatus(toStatus);
        if (toStatus == ComplaintStatus.RESOLVED) {
            complaint.setResolvedAt(LocalDateTime.now());
            if (comment != null && !comment.isBlank()) {
                complaint.setResolutionNotes(comment.trim());
                complaint.addComment(ComplaintComment.builder()
                        .complaint(complaint)
                        .author(actor)
                        .comment(comment.trim())
                        .resolution(true)
                        .build());
            }
        }
        recordHistory(complaint, toStatus, actor, comment);
        complaintRepository.save(complaint);

        notificationService.notifyUser(complaint.getStudent().getUser().getId(),
                "Complaint " + toStatus.name().replace('_', ' '),
                "Complaint " + complaint.getComplaintNo() + " is now " +
                        toStatus.name().replace('_', ' ').toLowerCase());
        if (complaint.getAssignedStaff() != null
                && !complaint.getAssignedStaff().getUser().getId().equals(actor.getId())) {
            notificationService.notifyUser(complaint.getAssignedStaff().getUser().getId(),
                    "Status updated",
                    "Complaint " + complaint.getComplaintNo() + " is now " +
                            toStatus.name().replace('_', ' ').toLowerCase());
        }

        return ComplaintResponse.from(complaint, urlPrefix);
    }

    @Transactional(readOnly = true)
    public DashboardStats staffDashboard(Long userId) {
        Staff staff = staffRepository.findByUserId(userId)
                .orElseThrow(() -> new BadRequestException("User is not a staff member"));

        List<Complaint> complaints =
                complaintRepository.findByAssignedStaffIdOrderByCreatedAtDesc(staff.getId());

        long total = complaints.size();
        long pending = countByStatus(complaints, ComplaintStatus.SUBMITTED)
                + countByStatus(complaints, ComplaintStatus.ASSIGNED);
        long inProgress = countByStatus(complaints, ComplaintStatus.IN_PROGRESS);
        long resolved = countByStatus(complaints, ComplaintStatus.RESOLVED);
        long closed = countByStatus(complaints, ComplaintStatus.CLOSED);

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (ComplaintStatus status : ComplaintStatus.values()) {
            byStatus.put(status.name(), countByStatus(complaints, status));
        }
        Map<String, Long> byPriority = new LinkedHashMap<>();
        for (Priority priority : Priority.values()) {
            byPriority.put(priority.name(),
                    complaints.stream().filter(c -> c.getPriority() == priority).count());
        }

        List<ComplaintResponse> recent = complaints.stream()
                .limit(5)
                .map(c -> ComplaintResponse.from(c, urlPrefix))
                .toList();

        return DashboardStats.of(total, pending, inProgress, resolved, closed,
                byStatus, byPriority, recent);
    }

    private void recordHistory(Complaint complaint, ComplaintStatus toStatus,
                               User actor, String comment) {
        ComplaintStatusHistory history = ComplaintStatusHistory.builder()
                .complaint(complaint)
                .fromStatus(complaint.getStatusHistory().isEmpty()
                        ? ComplaintStatus.SUBMITTED
                        : complaint.getStatus())
                .toStatus(toStatus)
                .changedBy(actor)
                .comment(comment)
                .build();
        complaint.addStatusHistory(history);
    }

    private void assertCanUpdate(Complaint complaint, User user) {
        if (user.getRole() == Role.ADMIN) {
            return;
        }
        if (user.getRole() == Role.STUDENT) {
            throw new BadRequestException("Students cannot change complaint status");
        }
        boolean isAssigned = complaint.getAssignedStaff() != null
                && complaint.getAssignedStaff().getUser().getId().equals(user.getId());
        boolean sameDepartment = complaint.getDepartment() != null
                && staffRepository.findByUserId(user.getId())
                        .map(s -> s.getDepartment() != null
                                && s.getDepartment().getId().equals(complaint.getDepartment().getId()))
                        .orElse(false);
        if (!isAssigned && !sameDepartment) {
            throw new BadRequestException("You are not assigned to this complaint");
        }
    }

    // ------------------------------------------------------------

    private String generateComplaintNo() {
        int year = Year.now().getValue();
        LocalDateTime start = LocalDate.ofYearDay(year, 1).atStartOfDay();
        LocalDateTime end = start.plusYears(1);
        long count = complaintRepository.countByCreatedAtBetween(start, end);
        return String.format("CMP-%d-%05d", year, count + 1);
    }

    private void assertCanView(Complaint complaint, User user) {
        if (user.getRole() == Role.ADMIN) {
            return;
        }
        if (user.getRole() == Role.STUDENT) {
            if (!complaint.getStudent().getUser().getId().equals(user.getId())) {
                throw new BadRequestException("You can only view your own complaints");
            }
            return;
        }
        // STAFF: assigned staff or a member of the assigned department
        boolean isAssigned = complaint.getAssignedStaff() != null
                && complaint.getAssignedStaff().getUser().getId().equals(user.getId());
        boolean sameDepartment = complaint.getDepartment() != null
                && userRepository.findById(user.getId())
                        .flatMap(u -> u.getStaff() == null ? java.util.Optional.<com.campus.complaint.entity.Staff>empty()
                                : java.util.Optional.ofNullable(u.getStaff()))
                        .map(s -> s.getDepartment() != null
                                && s.getDepartment().getId().equals(complaint.getDepartment().getId()))
                        .orElse(false);
        if (!isAssigned && !sameDepartment) {
            throw new BadRequestException("You do not have access to this complaint");
        }
    }

    private void notifyInvolved(Complaint complaint, User actor, String title, String message) {
        notificationService.notifyUser(complaint.getStudent().getUser().getId(), title, message);
        if (complaint.getAssignedStaff() != null
                && !complaint.getAssignedStaff().getUser().getId().equals(actor.getId())) {
            notificationService.notifyUser(
                    complaint.getAssignedStaff().getUser().getId(), title, message);
        }
    }

    private long countByStatus(List<Complaint> complaints, ComplaintStatus status) {
        return complaints.stream().filter(c -> c.getStatus() == status).count();
    }
}
