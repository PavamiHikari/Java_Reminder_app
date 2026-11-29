import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ReminderManager {
    private final ArrayList<Reminder> danhSach;

    public ReminderManager() {
        this.danhSach = new ArrayList<>();
    }

    // Thêm lời nhắc mới và tự động sắp xếp theo thời gian tăng dần
    public synchronized void themLoiNhac(Reminder reminder) {
        danhSach.add(reminder);
        danhSach.sort(Comparator.comparing(Reminder::getTime));
    }

    // Lấy danh sách các lời nhắc sắp tới (chưa thông báo và thời gian sau hiện tại)
    public synchronized List<Reminder> layDanhSachSapToi() {
        List<Reminder> dsSapToi = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (Reminder r : danhSach) {
            if (!r.isNotified() && r.getTime().isAfter(now)) {
                dsSapToi.add(r);
            }
        }
        dsSapToi.sort(Comparator.comparing(Reminder::getTime));
        return dsSapToi;
    }

    // Lấy bản sao toàn bộ danh sách lời nhắc
    public synchronized List<Reminder> layTatCaLoiNhac() {
        return new ArrayList<>(danhSach);
    }

    // Xóa lời nhắc theo ID
    public synchronized Reminder xoaTheoId(int id) {
        for (int i = 0; i < danhSach.size(); i++) {
            if (danhSach.get(i).getId() == id) {
                return danhSach.remove(i);
            }
        }
        return null;
    }

    // Xóa tất cả lời nhắc đã hoàn thành / đã thông báo
    public synchronized int xoaTatCaDaHoanThanh() {
        int truocKhiXoa = danhSach.size();
        danhSach.removeIf(Reminder::isNotified);
        return truocKhiXoa - danhSach.size();
    }

    // Kiểm tra và lấy các lời nhắc đến hạn để NotificationThread thông báo
    public synchronized List<Reminder> kiemTraVaLayLoiNhacDenHan() {
        LocalDateTime now = LocalDateTime.now();
        List<Reminder> canBao = new ArrayList<>();
        for (Reminder r : danhSach) {
            if (!r.isNotified() && !now.isBefore(r.getTime())) {
                r.setNotified(true);
                canBao.add(r);
            }
        }
        return canBao;
    }
}
