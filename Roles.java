package com.example.nickwilliamscs360project2.data;

/** Role names (match res/values/strings.xml roles_array) and what each role may do. */
public final class Roles {

    public static final String FLOOR_WORKER = "Floor Worker";
    public static final String MANAGER = "Manager";
    public static final String OWNER = "Business Owner";

    private Roles() { }

    public static boolean isValid(String role) {
        return FLOOR_WORKER.equals(role) || MANAGER.equals(role) || OWNER.equals(role);
    }

    /** Every signed-in role can count stock up or down. */
    public static boolean canAdjustQuantity(String role) {
        return isValid(role);
    }

    public static boolean canAddItems(String role) {
        return MANAGER.equals(role) || OWNER.equals(role);
    }

    public static boolean canDeleteItems(String role) {
        return OWNER.equals(role);
    }
}
