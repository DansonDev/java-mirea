package ru.edu.pr03;

public class ApprovalRouter {
    public static final long FINANCE_LIMIT = 500_000L;
    private static final long BOARD_LIMIT = 1_000_000L;

    public ApprovalRoute route(long amount, boolean urgent, RiskLevel risk, boolean containsPersonalData) {
        if (amount < 0) {
            throw new IllegalArgumentException("amount must be >= 0, got " + amount);
        }
        if (risk == null) {
            throw new IllegalArgumentException("risk is null");
        }
        if (containsPersonalData) return ApprovalRoute.SECURITY_REVIEW;
        if (addBoardEligibility(amount, risk)) return ApprovalRoute.BOARD_REVIEW;
        if (risk == RiskLevel.HIGH) return ApprovalRoute.DIRECTOR_REVIEW;
        if (amount >= FINANCE_LIMIT) return ApprovalRoute.FINANCE_REVIEW;
        if (urgent) return ApprovalRoute.FAST_TRACK;
        return ApprovalRoute.STANDARD;
    }

    public boolean addBoardEligibility(long amount, RiskLevel risk) {
        return amount > BOARD_LIMIT && risk == RiskLevel.HIGH;
    }
}
