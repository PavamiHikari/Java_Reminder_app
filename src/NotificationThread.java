import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Luồng chạy nền tự động kiểm tra và phát thông báo khi lời nhắc đến hạn.
 * Phụ trách: Thành viên 3.
 */
public class NotificationThread implements Runnable {

    // Chu kỳ kiểm tra mặc định: 1000ms (1 giây)
    public static final long DEFAULT_CHECK_INTERVAL_MS = 1000L;

    // Định dạng hiển thị thời gian thông báo
    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final ReminderManager reminderManager;
    private final long checkIntervalMs;

    // Cờ điều khiển vòng lặp luồng, dùng volatile để đảm bảo đồng bộ bộ nhớ giữa các luồng
    private volatile boolean running;
    private Thread workerThread;

    /**
     * Khởi tạo luồng thông báo với chu kỳ kiểm tra mặc định (1 giây).
     *
     * @param reminderManager đối tượng quản lý danh sách lời nhắc dùng chung
     */
    public NotificationThread(ReminderManager reminderManager) {
        this(reminderManager, DEFAULT_CHECK_INTERVAL_MS);
    }

    /**
     * Khởi tạo luồng thông báo với chu kỳ kiểm tra tùy chỉnh.
     *
     * @param reminderManager đối tượng quản lý danh sách lời nhắc dùng chung
     * @param checkIntervalMs khoảng thời gian nghỉ giữa hai lần kiểm tra (ms)
     */
    public NotificationThread(ReminderManager reminderManager, long checkIntervalMs) {
        if (reminderManager == null) {
            throw new IllegalArgumentException("ReminderManager khong duoc null.");
        }
        if (checkIntervalMs <= 0) {
            throw new IllegalArgumentException("Chu ky kiem tra phai lon hon 0 ms.");
        }
        this.reminderManager = reminderManager;
        this.checkIntervalMs = checkIntervalMs;
        this.running = true;
    }

    /**
     * Khởi chạy luồng thông báo ở chế độ nền (daemon thread).
     * Thành viên 4 có thể gọi trực tiếp phương thức này hoặc bọc đối tượng này trong new Thread(...).
     */
    public synchronized void start() {
        if (workerThread != null && workerThread.isAlive()) {
            return;
        }
        this.running = true;
        this.workerThread = new Thread(this, "NotificationThread");
        this.workerThread.setDaemon(true);
        this.workerThread.start();
    }

    /**
     * Dừng luồng thông báo một cách an toàn.
     */
    public synchronized void stop() {
        this.running = false;
        if (workerThread != null) {
            workerThread.interrupt();
        }
    }

    /**
     * Kiểm tra luồng thông báo còn đang hoạt động hay không.
     */
    public boolean isRunning() {
        return running;
    }

    @Override
    public void run() {
        while (running && !Thread.currentThread().isInterrupted()) {
            try {
                kiemTraVaThongBao();
                Thread.sleep(checkIntervalMs);
            } catch (InterruptedException e) {
                // Khôi phục trạng thái ngắt và thoát vòng lặp gọn gàng
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                System.err.println("[NotificationThread] Loi khi kiem tra loi nhac: " + e.getMessage());
            }
        }
    }

    /**
     * Lấy các lời nhắc đến hạn từ ReminderManager (đã đồng bộ synchronized và đánh dấu notified = true)
     * rồi in thông báo ra màn hình Console.
     */
    public void kiemTraVaThongBao() {
        // Phương thức kiemTraVaLayLoiNhacDenHan() của ReminderManager là synchronized:
        // 1. Lấy thời gian hiện tại bằng LocalDateTime.now()
        // 2. So sánh thời gian hiện tại với thời gian của từng Reminder
        // 3. Đánh dấu notified = true cho lời nhắc đến hạn để không thông báo lặp lại
        List<Reminder> danhSachDenHan = reminderManager.kiemTraVaLayLoiNhacDenHan();
        if (danhSachDenHan.isEmpty()) {
            return;
        }

        LocalDateTime thoiDiemThongBao = LocalDateTime.now();
        for (Reminder reminder : danhSachDenHan) {
            if (reminder != null) {
                hienThiThongBao(reminder, thoiDiemThongBao);
            }
        }
    }

    /**
     * Định dạng và in thông báo BING! BING! BING! ra màn hình Console.
     */
    private void hienThiThongBao(Reminder reminder, LocalDateTime thoiDiemThongBao) {
        StringBuilder sb = new StringBuilder();
        sb.append(System.lineSeparator());
        sb.append("==================================================").append(System.lineSeparator());
        sb.append("BING! BING! BING!").append(System.lineSeparator());
        sb.append("Ma nhac nho  : ").append(reminder.getId()).append(System.lineSeparator());
        sb.append("Noi dung     : ").append(reminder.getContent()).append(System.lineSeparator());
        sb.append("Thoi gian hen: ").append(reminder.getTime().format(TIME_FORMATTER)).append(System.lineSeparator());
        sb.append("Thoi diem bao: ").append(thoiDiemThongBao.format(TIME_FORMATTER)).append(System.lineSeparator());
        sb.append("==================================================").append(System.lineSeparator());

        // In nguyên khối để hạn chế bị xen dòng khi luồng Main đang in menu
        System.out.print(sb.toString());
        System.out.flush();
    }
}
