package com.campus.complaint.service;

import com.campus.complaint.dto.ComplaintResponse;
import com.campus.complaint.entity.ComplaintStatus;
import com.campus.complaint.entity.Priority;
import com.campus.complaint.entity.Staff;
import com.campus.complaint.exception.BadRequestException;
import com.campus.complaint.repository.ComplaintRepository;
import com.campus.complaint.repository.StaffRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StaffService {

    private final ComplaintRepository complaintRepository;
    private final StaffRepository staffRepository;

    @Value("${app.upload.url-prefix}")
    private String urlPrefix;

    @Transactional(readOnly = true)
    public Page<ComplaintResponse> assignedComplaints(Long userId, ComplaintStatus status,
                                                      Priority priority, int page, int size) {
        Staff staff = staffRepository.findByUserId(userId)
                .orElseThrow(() -> new BadRequestException("User is not a staff member"));
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return complaintRepository
                .findByAssignedStaffFiltered(staff.getId(), status, priority, pageable)
                .map(c -> ComplaintResponse.from(c, urlPrefix));
    }
}
