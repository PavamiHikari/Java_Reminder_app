import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ReminderManager {
    private final ArrayList<Reminder> danhSach;

    public ReminderManager() {
        this.danhSach = new ArrayList<>();
    }

    public synchronized void themLoiNhac(Reminder reminder) {
        danhSach.add(reminder);
        danhSach.sort(Comparator.comparing(Reminder::getThoiGian));
    }

    public synchronized List<Reminder> layDanhSachSapToi() {
        List<Reminder> dsSapToi = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        for (Reminder r : danhSach) {
            if (!r.isDaThongBao() && r.getThoiGian().isAfter(now)) {
                dsSapToi.add(r);
            }
        }
        dsSapToi.sort(Comparator.comparing(Reminder::getThoiGian));
        return dsSapToi;
    }

    public synchronized List<Reminder> layTatCaLoiNhac() {
        return new ArrayList<>(danhSach);
    }

    public synchronized boolean isEmpty() {
        return danhSach.isEmpty();
    }

    public synchronized Reminder xoaTheoViTri(int index) {
        if (index >= 0 && index < danhSach.size()) {
            return danhSach.remove(index);
        }
        return null;
    }

    public synchronized int xoaTatCaDaHoanThanh() {
        int truocKhiXoa = danhSach.size();
        danhSach.removeIf(Reminder::isDaThongBao);
        return truocKhiXoa - danhSach.size();
    }

    public synchronized List<Reminder> kiemTraVaLayLoiNhacDenHan() {
        LocalDateTime now = LocalDateTime.now();
        List<Reminder> canBao = new ArrayList<>();
        for (Reminder r : danhSach) {
            if (!r.isDaThongBao() && !now.isBefore(r.getThoiGian())) {
                r.setDaThongBao(true);
                canBao.add(r);
            }
        }
        return canBao;
    }
}