import java.time.DateTimeException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class App
{
    private static final DateTimeFormatter INPUT_TIME_FORMATTER =
        DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT);
private static final DateTimeFormatter DISPLAY_TIME_FORMATTER =
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
private static final DateTimeFormatter CLOCK_FORMATTER =
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private static final int CONTENT_COL_WIDTH = 34;
    
    private final ReminderManager reminderManager;
    private final NotificationThread notificationThread;
    private final Scanner scanner;
    private int nextId;

    this.reminderManager = new ReminderManager();
    this.notificationThread = new NotificationThread(reminderManager);
    this.scanner = new Scanner(System.in);
    this.nextId = 1;

    public static void main(String[] args) {
        App app = new Main();
        app.chayUngDung();
    }

    public void chayUngDung()
    {
        Runtime.getRuntime().addShutdownHook(new Thread(notificationThread::stop));
        notificationThread.start();

        inBannerKhoiDong();

        boolean dangChay = true;
        while(dangChay)
        {
            inMenuChinh();
            String luaChon = docDong("Chon chuc nang: ");
            if(luaChon == null)
            {
                break;
            }

            switch(luaChon)
            {
                case "1":
                    XuLyThemLoiNhac();
                    tamDung();
                    break;
                case "2":
                    xuLyHienThiSapToi();
                    tamDung();
                    break;
                case "3":
                    xuLyHienThiTatCa();
                    tamDung();
                    break;
                case "4":
                    xuLyXoaTheoId();
                    tamDung();
                    break;
                case "5":
                    xuLyTatCaDaHoanThanh();
                    tamDung();
                    break;
                case "0":
                    if(xacNhan("Thoat ung dung?: "))
                    {
                        dangChay = false;
                    }
                    break;
                default:
                    System.out.println("Lua chon khong hop le.");
                    break;
            }
        }
        ketThucUngDung();
    }

    private void inBannerKhoiDong()
    {
        System.out.println("================================================================================");
        System.out.println("                                UNG DUNG NHAC NHO                               ");
        System.out.println("================================================================================");
        System.out.println("[OK] Da khoi chay.");
    }

    private void inMenuChinh()
    {
        List<Reminder> tatCa = reminderManager.layTatCaLoiNhac();
        List<Reminder> sapToi = reminderManager.layDanhSachSapToi();
        String trangThaiLuong = notificationThread.isRunning() ? "DANG CHAY" : "DA DUNG";

        System.out.println();
        System.out.println("+------------------------------------------------------------------------------+");
        System.out.printf("| %-76s |%n", "BANG DIEU KHIEN CHINH");
        System.out.println("+------------------------------------------------------------------------------+");
        System.out.printf("| Thoi gian: %-19s | Sap toi: %-4d | Tong: %-4d | Nen: %-9s |%n", LocalDateTime.now().format(CLOCK_FORMATTER), sapToi.size(), tatCa.size(), trangThaiLuong);
        System.out.println("+------------------------------------------------------------------------------+");
        System.out.printf("| %-76s |%n", "1. Them loi nhac moi");
        System.out.printf("| %-76s |%n", "2. Danh sach loi nhac sap toi");
        System.out.printf("| %-76s |%n", "3. Tat ca loi nhac");
        System.out.printf("| %-76s |%n", "4. Xoa loi nhac theo ID");
        System.out.printf("| %-76s |%n", "5. Xoa tat ca loi nhac da thong bao");
        System.out.printf("| %-76s |%n", "0. Thoat ung dung");
        System.out.println("+------------------------------------------------------------------------------+");
    }

    private void XuLyThemLoiNhac()
    {
        System.out.println("-- THEM LOI NHAC MOI");
        System.out.println("(Nhap 0 de huy va tro ve menu)");
        System.out.println("");

        String noiDung;
        while (true)
        { 
            noiDung = docDong("Nhap noi dung loi nhac: ");
            if(noiDung == null || noiDung.equals("0"))
            {
                System.out.println("Da huy thao tac.");
                return;
            }
            if(noiDung.isEmpty())
            {
                System.out.println("Noi dung khong duoc de trong.");
                continue;
            }
            break;
        }

        LocalDateTime thoiGian = null;
        while(thoiGian == null)
        {
            LocalDateTime hienTai = LocalDateTime.now();
            String goiY = hienTai.plusMinutes(2).format(DISPLAY_TIME_FORMATTER);
            System.out.println("Thoi gian hien tai: " + hienTai.format(CLOCK_FORMATTER));
            String chuoiThoiGian = docDong("Nhap thoi gian (dd/mm/yyyy hh:mm): ");

            if(chuoiThoiGian == null || chuoiThoiGian.equals("0"))
            {
                System.out.println("Da huy thao tac.");
                return;
            }

            try
            {
                LocalDateTime parsed = LocalDateTime.parse(chuoiThoiGian, INPUT_TIME_FORMATTER);
                if(!parsed.isAfter(LocalDateTime.now()))
                {
                    System.out.println("Thoi gian khong hop le.");
                }
                else
                {
                    thoiGian = parsed;
                }
            }
            catch(DateTimeParseException e)
            {
                System.out.println("Dinh dang ngay gio khong hop le.");
            }
        }

        Reminder reminder = new Reminder(nextId++, noiDung, thoiGian);
        reminderManager.themLoiNhac(reminder);

        System.out.println();
        System.out.println("+------------------------------------------------------------------------------+");
        System.out.printf("| %-76s |%n", "[THANH CONG] Da tao loi nhac moi");
        System.out.println("+------------------------------------------------------------------------------+");
        System.out.printf("| Ma ID     : %-64d |%n", reminder.getId());
        System.out.printf("| Thoi gian : %-64s |%n", reminder.getTime().format(DISPLAY_TIME_FORMATTER));
        System.out.printf("| Con lai   : %-64s |%n", dinhDangConLai(reminder));

        List<String> dongNoiDung = catDong(reminder.getContent(), 64);
        for(int i=0; i < dongNoiDung.size(); i++)
        {
            String nhan = (i==0) ? "Noi dung  : " : "            ";
            System.out.printf("| %s%-64s |%n", nhan, dongNoiDung.get(i));
        }
        System.out.println("+------------------------------------------------------------------------------+");
    }

    private void xuLyHienThiSapToi()
    {
        System.out.println("-- DANH SACH LOI NHAC SAP TOI");
        List<Reminder> danhSach = reminderManager.layDanhSachSapToi();
        if(danhSach.isEmpty())
        {
            System.out.println("Khong co loi nhac.");
            return;
        }
        inBangLoiNhac(danhSach);
        System.out.println("Tong so loi nhac sap toi: " + danhSach.size());
    }

    private void xuLyHienThiTatCa()
    {
        System.out.println("-- TAT CA LOI NHAC");
        List<Reminder> danhSach = reminderManager.layTatCaLoiNhac();
        if(danhSach.isEmpty())
        {
            System.out.println("Khong co loi nhac.");
            return;
        }
        inBangLoiNhac(danhSach);
        System.out.println("Tong so loi nhac: " + danhSach.size());
    }

    private void xuLyXoaTheoId()
    {
        System.out.println("-- XOA LOI NHAC THEO ID");
        List<Reminder> danhSach = reminderManager.layTatCaLoiNhac();
        if(danhSach.isEmpty())
        {
            System.out.println("Khong co loi nhac.");
            return;
        }

        inBangLoiNhac(danhSach);
        System.out.println("Nhan 0 de quay lai menu.");

        while(true)
        {
            String input = docDong("Nhap ID loi nhac can xoa: ");
            if(input == null || input.equals("0"))
            {
                System.out.println("Da huy thao tac.");
                return;
            }

            int id;
            try
            {
                id = Integer.parseInt(input);
            }
            catch(NumberFormatException e)
            {
                System.out.println("ID phai la so nguyen duong.");
                continue;
            }

            if(id <= 0)
            {
                System.out.println("ID phai lon hon 0");
                continue;
            }

            Reminder mucCanXoa = timTheoId(danhSach, id);
            if(mucCanXoa == null)
            {
                System.out.println("Khong tim thay loi nhac.");
                continue;
            }

            System.out.println("Thong tin muc chon xoa:");
            System.out.println("  - ID       : " + mucCanXoa.getId());
            System.out.println("  - Thoi gian: " + mucCanXoa.getTime().format(DISPLAY_TIME_FORMATTER));
            System.out.println("  - Noi dung : " + mucCanXoa.getContent());

            if(!xacNhan("Xoa loi nhac nay? "))
            {
                System.out.println("Da huy thao tac");
                return;
            }

            Reminder daXoa = reminderManager.xoaTheoId(id);
            if(daXoa != null)
            {
                System.out.println("Da xoa loi nhac.");
            }
            else
            {
                System.out.println("Loi nhac khong ton tai.");
            }
            return;
        }
    }

    private void xuLyTatCaDaHoanThanh()
    {
        System.out.println("-- XOA TAT CA LOI NHAC DA THONG BAO");
        List<Reminder> tatCa = reminderManager.layTatCaLoiNhac();

        int soDaThongBao = 0;
        for(Reminder r: tatCa)
        {
            if(r.isNotified())
            {
                soDaThongBao++;
            }
        }

        if(soDaThongBao == 0)
        {
            System.out.println("Khong co loi nhac nao.");
            return;
        }

        if(!xacNhan("Xoa " + soDaThongBao + " loi nhac da thong bao?"))
        {
            System.out.println("Da huy thao tac.");
            return;
        }

        int soLuongXoa = reminderManager.xoaTatCaDaHoanThanh();
        System.out.println("Da xoa " + soLuongXoa + " loi nhac da thong bao.");
    }

    private void inBangLoiNhac(List<Reminder> danhSach)
    {
        String duongKe = "+------+------------------+------------------------------------+---------------+";
        System.out.println(duongKe);
        System.out.printf("| %-4s | %-16s | %-34s | %-13s |%n",
                "ID", "THOI GIAN", "NOI DUNG", "TRANG THAI");
        System.out.println(duongKe);

        for(Reminder r: danhSach)
        {
            String idStr = String.valueOf(r.getId());
            String timeStr = r.getTime().format(DISPLAY_TIME_FORMATTER);
            String statusStr = layTrangThai(r);
            List<String> dongNoiDung = catDong(r.getContent(), CONTENT_COL_WIDTH);

            for(int i=0; i < dongNoiDung.size(); i++)
            {
                if(i==0)
                {
                    System.out.printf("| %-4s | %-16s | %-34s | %-13s |%n", idStr, timeStr, dongNoiDung.get(i), statusStr);
                }
                else
                {
                    System.out.printf("| %-4s | %-16s | %-34s | %-13s |%n", "", "", dongNoiDung.get(i), "");
                }
            }
        }
        System.out.println(duongKe);
    }

    private String layTrangThai(Reminder reminder)
    {
        if(reminder.isNotified())
        {
            return "Da thong bao";
        }

        LocalDateTime now = LocalDateTime.now();
        if(!reminder.getTime().isAfter(now))
        {
            return "Den han";
        }
        Duration conLai = Duration.between(now, reminder.getTime());
        long tongGiay = conLai.getSeconds();
        if(tongGiay < 60)
        {
            return "Con " + tongGiay + "s";
        }
        long tongPhut = tongGiay / 60;
        if(tongPhut < 60)
        {
            return "Con " + tongPhut + "phut";
        }
        long tongGio = tongPhut / 60;
        long phuDu = tongPhut % 60;
        if(tongGio < 24)
        {
            return "Con " + tongGio + "h " + phuDu + "p";
        }
        long ngay = tongGio / 24;
        long gioDu = tongGio % 24;
        return "Con " + ngay + "d " + gioDu + "h";
    }

    private String dinhDangConLai(Reminder reminder)
    {
        Duration conLai = Duration.between(LocalDateTime.now(), reminder.getTime());
        long tongGiay = Math.max(0, conLai.getSeconds());
        long ngay = tongGiay / 86400;
        long gio = (tongGiay % 86400)/3600;
        long phut = (tongGiay % 3600)/60;
        long giay = tongGiay % 60;

        StringBuilder sb = new StringBuilder();
        if(ngay > 0)
        {
            sb.append(ngay).append(" ngay ");
        }
        if(gio > 0)
        {
            sb.append(gio).append(" gio ");
        }
        if(phut > 0)
        {
            sb.append(phut).append(" phut ");
        }
        if(sb.length() == 0)
        {
            sb.append(giay).append(" giay");
        }
        return sb.toString().trim();
    }

    private Reminder timTheoId(List<Reminder> danhDach, int id)
    {
        for(Reminder r: danhDach)
        {
            if(r.getId() == id)
            {
                return r;
            }
        }
        return null;
    }

    private List<String> catDong(String text, int maxWidth)
    {
        List<String> lines = new ArrayList<>();
        if(text == null || text.isEmpty())
        {
            lines.add("");
            return lines;
        }

        String[] words = text.trim().split("\\s+");
        StringBuilder currentLine = new StringBuilder();

        for(String word: words)
        {
            while(word.length() > maxWidth)
            {
                if(currentLine.length() > 0)
                {
                    lines.add(currentLine.toString());
                    currentLine.setLength(0);
                }
                lines.add(word.substring(0, maxWidth));
                word = word.substring(maxWidth);
            }

            if(currentLine.length() == 0)
            {
                currentLine.append(word);
            }
            else
                if(currentLine.length() + 1 + word.length() <= maxWidth)
                {
                    currentLine.append(" ").append(word);
                }
                else
                {
                    lines.add(currentLine.toString());
                    currentLine.setLength(0);
                    currentLine.append(word);
                }
        }

        if(currentLine.length() > 0)
        {
            lines.add(currentLine.toString());
        }
        return lines;
    }

    private boolean xacNhan(String cauHoi)
    {
        while(true)
        {
            String traLoi = docDong(cauHoi + " (y/n): ");
            if(traLoi == null)
            {
                return false;
            }
            if(traLoi.equalsIgnoreCase("y") || traLoi.equalsIgnoreCase("yes"))
            {
                return true;
            }
            if(traLoi.equalsIgnoreCase("n") || traLoi.equalsIgnoreCase("no"))
            {
                return false;
            }
            System.out.println("Nhap y hoac n.");
        }
    }

    private String docDong(String prompt)
    {
        System.out.println(prompt);
        System.out.flush();
        if(!scanner.hasNextLine())
        {
            return null;
        }
        return scanner.nextLine().trim();
    }

    private void tamDung()
    {
        System.out.println();
        docDong("Nhan Enter de ve menu");
    }

    private void ketThucUngDung()
    {
        notificationThread.stop();
        scanner.close();
        System.out.println();
        System.out.println("================================================================================");
        System.out.println("  Da dung luong thong bao nen. Tam biet!");
        System.out.println("================================================================================");
    }
}