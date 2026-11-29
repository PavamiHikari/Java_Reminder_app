
import java.time.LocalDateTime;

public class Reminder {

    // Cac thuoc tinh cua loi nhac
    private int id;
    private String content;
    private LocalDateTime time;
    private boolean notified;

    // Constructor
    public Reminder(int id, String content, LocalDateTime time) {
        this.id = id;
        this.content = content;
        this.time = time;
        this.notified = false;
    }

    // Getter
    public int getId() {
        return id;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public boolean isNotified() {
        return notified;
    }

    // Setter
    public void setContent(String content) {
        this.content = content;
    }

    public void setTime(LocalDateTime time) {
        this.time = time;
    }

    public void setNotified(boolean notified) {
        this.notified = notified;
    }

    // Hien thi thong tin loi nhac
    @Override
    public String toString() {
        return "ID: " + id
                + " | Noi dung: " + content
                + " | Thoi gian: " + time
                + " | Da thong bao: " + notified;
    }
}
