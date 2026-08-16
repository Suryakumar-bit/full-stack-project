package com.campus.complaint.entity;

/**
 * Complaint lifecycle.
 *
 * SUBMITTED -> ASSIGNED -> IN_PROGRESS -> RESOLVED -> CLOSED
 *
 * Every status carries an integer ordering so the workflow can be
 * validated (staff move to the next step; admins may jump forward).
 */
public enum ComplaintStatus {

    SUBMITTED(0),
    ASSIGNED(1),
    IN_PROGRESS(2),
    RESOLVED(3),
    CLOSED(4);

    private final int order;

    ComplaintStatus(int order) {
        this.order = order;
    }

    public int getOrder() {
        return order;
    }

    /** True when this status comes after (further in the workflow) than another. */
    public boolean isAfter(ComplaintStatus other) {
        return this.order > other.order;
    }

    /** True when this status is the exact next step after the given one. */
    public boolean isNext(ComplaintStatus current) {
        return this.order == current.order + 1;
    }
}
