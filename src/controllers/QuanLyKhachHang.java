package controllers;

/** Quy tắc nghiệp vụ xếp hạng và tích điểm khách hàng. */
public class QuanLyKhachHang {
    public static final int BRONZE_POINTS = 50;
    public static final int SILVER_POINTS = 100;
    public static final int GOLD_POINTS = 200;
    public QuanLyKhachHang() { }

    public String rank(int points) {
        return points >= GOLD_POINTS ? "Vàng" : points >= SILVER_POINTS ? "Bạc"
                : points >= BRONZE_POINTS ? "Đồng" : "Thành viên";
    }

    public int discountPercent(int points) {
        return points >= GOLD_POINTS ? 20 : points >= SILVER_POINTS ? 15
                : points >= BRONZE_POINTS ? 10 : 5;
    }

    public int nextTierTarget(int points) {
        return points < BRONZE_POINTS ? BRONZE_POINTS : points < SILVER_POINTS ? SILVER_POINTS
                : points < GOLD_POINTS ? GOLD_POINTS : 0;
    }

    public int pointsToNextTier(int points) {
        int target=nextTierTarget(points);
        return target==0?0:target-points;
    }
}
