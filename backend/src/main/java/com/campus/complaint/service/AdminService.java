package com.campus.complaint.service;

import com.campus.complaint.dto.AnalyticsResponse;
import com.campus.complaint.dto.ApiResponse;
import com.campus.complaint.dto.CategoryRequest;
import com.campus.complaint.dto.CategoryResponse;
import com.campus.complaint.dto.ComplaintResponse;
import com.campus.complaint.dto.DepartmentRequest;
import com.campus.complaint.dto.DepartmentResponse;
import com.campus.complaint.dto.DashboardStats;
import com.campus.complaint.dto.StaffCreateRequest;
import com.campus.complaint.dto.StaffResponse;
import com.campus.complaint.dto.StaffUpdateRequest;
import com.campus.complaint.dto.StudentResponse;
import com.campus.complaint.entity.Category;
import com.campus.complaint.entity.Complaint;
import com.campus.complaint.entity.ComplaintStatus;
import com.campus.complaint.entity.Department;
import com.campus.complaint.entity.Priority;
import com.campus.complaint.entity.Role;
import com.campus.complaint.entity.Staff;
import com.campus.complaint.entity.User;
import com.campus.complaint.exception.BadRequestException;
import com.campus.complaint.exception.ResourceNotFoundException;
import com.campus.complaint.repository.CategoryRepository;
import com.campus.complaint.repository.ComplaintRepository;
import com.campus.complaint.repository.DepartmentRepository;
import com.campus.complaint.repository.StaffRepository;
import com.campus.complaint.repository.StudentRepository;
import com.campus.complaint.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.Year;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final StaffRepository staffRepository;
    private final DepartmentRepository departmentRepository;
    private final CategoryRepository categoryRepository;
    private final ComplaintService complaintService;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.upload.url-prefix}")
    private String urlPrefix;

    @Transactional(readOnly = true)
    public DashboardStats dashboard() {
        long total = complaintRepository.count();
        long submitted = complaintRepository.countByStatus(ComplaintStatus.SUBMITTED);
        long assigned = complaintRepository.countByStatus(ComplaintStatus.ASSIGNED);
        long inProgress = complaintRepository.countByStatus(ComplaintStatus.IN_PROGRESS);
        long resolved = complaintRepository.countByStatus(ComplaintStatus.RESOLVED);
        long closed = complaintRepository.countByStatus(ComplaintStatus.CLOSED);

        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (ComplaintStatus status : ComplaintStatus.values()) {
            byStatus.put(status.name(), complaintRepository.countByStatus(status));
        }
        Map<String, Long> byPriority = new LinkedHashMap<>();
        for (Priority priority : Priority.values()) {
            byPriority.put(priority.name(), complaintRepository.countByPriority(priority));
        }

        List<ComplaintResponse> recent = complaintRepository
                .findAll(PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "createdAt")))
                .stream()
                .map(c -> ComplaintResponse.from(c, urlPrefix))
                .toList();

        return DashboardStats.of(total, submitted + assigned, inProgress, resolved, closed,
                byStatus, byPriority, recent);
    }

    @Transactional(readOnly = true)
    public Page<ComplaintResponse> listComplaints(String keyword, ComplaintStatus status,
                                                  Priority priority, Long departmentId,
                                                  int page, int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return complaintRepository.search(keyword, status, priority, departmentId, pageable)
                .map(c -> ComplaintResponse.from(c, urlPrefix));
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> listStudents() {
        return studentRepository.findAll(Sort.by("id")).stream()
                .map(s -> StudentResponse.from(s, complaintRepository.countByStudentId(s.getId())))
                .toList();
    }

    @Transactional
    public ApiResponse toggleStudentActive(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ResourceNotFoundException.of("Student", userId));
        if (user.getRole() != Role.STUDENT) {
            throw new BadRequestException("User is not a student");
        }
        user.setActive(!user.isActive());
        userRepository.save(user);
        return ApiResponse.ok(user.isActive() ? "Student activated" : "Student deactivated");
    }

    @Transactional(readOnly = true)
    public List<StaffResponse> listStaff() {
        return staffRepository.findAll(Sort.by("id")).stream()
                .map(StaffResponse::from)
                .toList();
    }

    @Transactional
    public StaffResponse createStaff(StaffCreateRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new BadRequestException("Email is already registered");
        }
        Department department = departmentRepository.findById(request.departmentId())
                .orElseThrow(() -> ResourceNotFoundException.of("Department", request.departmentId()));

        User user = User.builder()
                .name(request.name().trim())
                .email(request.email().trim().toLowerCase())
                .password(passwordEncoder.encode(request.password()))
                .phone(request.phone())
                .role(Role.STAFF)
                .active(true)
                .build();
        user = userRepository.save(user);

        Staff staff = Staff.builder()
                .user(user)
                .department(department)
                .designation(request.designation())
                .build();
        staff = staffRepository.save(staff);
        return StaffResponse.from(staff);
    }

    @Transactional
    public StaffResponse updateStaff(Long staffId, StaffUpdateRequest request) {
        Staff staff = staffRepository.findById(staffId)
                .orElseThrow(() -> ResourceNotFoundException.of("Staff", staffId));
        User user = staff.getUser();

        user.setName(request.name().trim());
        user.setPhone(request.phone());
        if (request.active() != null) {
            user.setActive(request.active());
        }
        userRepository.save(user);

        staff.setDesignation(request.designation());
        if (request.departmentId() != null) {
            Department department = departmentRepository.findById(request.departmentId())
                    .orElseThrow(() -> ResourceNotFoundException.of("Department", request.departmentId()));
            staff.setDepartment(department);
        }
        staffRepository.save(staff);
        return StaffResponse.from(staff);
    }

    @Transactional
    public ApiResponse toggleStaffActive(Long staffId) {
        Staff staff = staffRepository.findById(staffId)
                .orElseThrow(() -> ResourceNotFoundException.of("Staff", staffId));
        User user = staff.getUser();
        user.setActive(!user.isActive());
        userRepository.save(user);
        return ApiResponse.ok(user.isActive() ? "Staff activated" : "Staff deactivated");
    }

    @Transactional
    public ApiResponse deleteStaff(Long staffId) {
        Staff staff = staffRepository.findById(staffId)
                .orElseThrow(() -> ResourceNotFoundException.of("Staff", staffId));
        staffRepository.delete(staff);
        userRepository.delete(staff.getUser());
        return ApiResponse.ok("Staff deleted");
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> listDepartments() {
        return departmentRepository.findAll(Sort.by("name")).stream()
                .map(d -> DepartmentResponse.from(d, staffRepository.countByDepartmentId(d.getId())))
                .toList();
    }

    @Transactional
    public DepartmentResponse createDepartment(DepartmentRequest request) {
        if (departmentRepository.existsByNameIgnoreCase(request.name())) {
            throw new BadRequestException("Department already exists");
        }
        Department department = departmentRepository.save(
                Department.builder().name(request.name().trim()).description(request.description()).build());
        return DepartmentResponse.from(department, 0);
    }

    @Transactional
    public DepartmentResponse updateDepartment(Long id, DepartmentRequest request) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Department", id));
        if (!department.getName().equalsIgnoreCase(request.name())
                && departmentRepository.existsByNameIgnoreCase(request.name())) {
            throw new BadRequestException("Department name already exists");
        }
        department.setName(request.name().trim());
        department.setDescription(request.description());
        departmentRepository.save(department);
        return DepartmentResponse.from(department, staffRepository.countByDepartmentId(id));
    }

    @Transactional
    public ApiResponse deleteDepartment(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Department", id));
        departmentRepository.delete(department);
        return ApiResponse.ok("Department deleted");
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> listCategories() {
        return categoryRepository.findAll(Sort.by("name")).stream()
                .map(CategoryResponse::from)
                .toList();
    }

    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        if (categoryRepository.existsByNameIgnoreCase(request.name())) {
            throw new BadRequestException("Category already exists");
        }
        Category category = categoryRepository.save(
                Category.builder().name(request.name().trim()).description(request.description()).build());
        return CategoryResponse.from(category);
    }

    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Category", id));
        if (!category.getName().equalsIgnoreCase(request.name())
                && categoryRepository.existsByNameIgnoreCase(request.name())) {
            throw new BadRequestException("Category name already exists");
        }
        category.setName(request.name().trim());
        category.setDescription(request.description());
        categoryRepository.save(category);
        return CategoryResponse.from(category);
    }

    @Transactional
    public ApiResponse deleteCategory(Long id) {
        if (complaintRepository.countByCategoryId(id) > 0) {
            throw new BadRequestException("Cannot delete a category in use by complaints");
        }
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Category", id));
        categoryRepository.delete(category);
        return ApiResponse.ok("Category deleted");
    }

    @Transactional(readOnly = true)
    public AnalyticsResponse analytics() {
        long total = complaintRepository.count();
        Double avg = complaintRepository.averageRating();
        double avgRating = avg == null ? 0 : avg;

        long resolved = complaintRepository.countByStatus(ComplaintStatus.RESOLVED)
                + complaintRepository.countByStatus(ComplaintStatus.CLOSED);
        double resolutionRate = total == 0 ? 0 : (double) resolved / total;

        Map<String, Long> byCategory = toMap(complaintRepository.countGroupByCategory());
        Map<String, Long> byStatus = toMap(complaintRepository.countGroupByStatus());
        Map<String, Long> byDepartment = toMap(complaintRepository.countGroupByDepartment());

        Map<String, Long> byPriority = new LinkedHashMap<>();
        for (Priority priority : Priority.values()) {
            byPriority.put(priority.name(), complaintRepository.countByPriority(priority));
        }

        List<AnalyticsResponse.MonthlyCount> byMonth = monthlyCounts();

        return new AnalyticsResponse(total, avgRating, resolutionRate,
                byCategory, byStatus, byDepartment, byPriority, byMonth);
    }

    private List<AnalyticsResponse.MonthlyCount> monthlyCounts() {
        int year = Year.now().getValue();
        LocalDateTime start = LocalDateTime.of(year, 1, 1, 0, 0);
        LocalDateTime end = start.plusYears(1);

        Map<YearMonth, Long> counts = complaintRepository
                .findByCreatedAtBetween(start, end)
                .stream()
                .collect(Collectors.groupingBy(
                        c -> YearMonth.from(c.getCreatedAt()), Collectors.counting()));

        return java.util.stream.Stream.iterate(YearMonth.of(year, 1), ym -> ym.plusMonths(1))
                .limit(12)
                .map(ym -> new AnalyticsResponse.MonthlyCount(
                        ym.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                        counts.getOrDefault(ym, 0L)))
                .toList();
    }

    private Map<String, Long> toMap(List<Object[]> rows) {
        Map<String, Long> map = new LinkedHashMap<>();
        for (Object[] row : rows) {
            map.put(String.valueOf(row[0]), ((Number) row[1]).longValue());
        }
        return map;
    }
}
