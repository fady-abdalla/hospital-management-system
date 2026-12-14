package com.hms.model;

/**
 * OOP CONCEPT - INHERITANCE.
 * Administrative staff add no extra stored fields, so this subclass exists purely
 * to supply the three abstract answers {@link User} demands. It inherits every
 * field and accessor unchanged.
 */
public class AdminStaff extends User {

    public AdminStaff(String userId, String username, String password, String fullName,
                      String email, String phone) {
        super(userId, username, password, fullName, email, phone);
    }

    @Override
    public String getRole() { return "AdminStaff"; }

    /** POLYMORPHISM: the admin's own set of navigation destinations. */
    @Override
    public String[] getMenuOptions() {
        return new String[]{
                "Dashboard", "Hospital Overview", "My Profile", "Manage Users",
                "Doctor Assignments", "Hospital Assets", "Ward & Beds",
                "Rates & Insurance", "Lab / Imaging Requests", "Billing",
                "Emergency Cases", "Doctor Workload", "Audit Trail",
                "Notifications", "Hospital Assistant"
        };
    }

    @Override
    public String getRoleDescription() { return "Administrative Staff"; }

    // toFileString() is inherited unchanged - the base columns are all an admin needs.
}
