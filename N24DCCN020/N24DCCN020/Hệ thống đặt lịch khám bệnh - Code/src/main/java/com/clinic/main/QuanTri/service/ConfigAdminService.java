package com.clinic.main.QuanTri.service;

import com.clinic.DungChung.dao.SystemConfigDAO;
import com.clinic.DungChung.dao.impl.SystemConfigDAOImpl;
import com.clinic.DungChung.exception.ServiceException;
import com.clinic.DungChung.exception.ValidationException;
import com.clinic.DungChung.service.ConfigKeys;
import com.clinic.DungChung.service.ConfigService;
import com.clinic.DungChung.util.TransactionManager;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Cài đặt hệ thống (giờ làm việc, thời lượng ca khám, số bệnh nhân tối đa mỗi ca, quy định hủy/dời lịch, thông tin phòng khám).
 * Các service khác đọc giá trị trực tiếp từ SYSTEM_CONFIG nên thay đổi có hiệu lực ngay cho các thao tác sau đó.
 */
public class ConfigAdminService {
    private final SystemConfigDAO configDAO;
    private final ConfigService configService;

    public ConfigAdminService() {
        this(new SystemConfigDAOImpl(), new ConfigService());
    }

    public ConfigAdminService(SystemConfigDAO configDAO, ConfigService configService) {
        this.configDAO = configDAO;
        this.configService = configService;
    }

    /** Đọc các giá trị hiện hành (đã có mặc định nếu thiếu khóa). */
    public Map<String, String> load() {
        Map<String, String> m = new LinkedHashMap<>();
        m.put(ConfigKeys.WORK_OPEN_TIME, configService.getString(ConfigKeys.WORK_OPEN_TIME, "08:00"));
        m.put(ConfigKeys.WORK_CLOSE_TIME, configService.getString(ConfigKeys.WORK_CLOSE_TIME, "17:00"));
        m.put(ConfigKeys.MIN_SLOT_MINUTES, configService.getString(ConfigKeys.MIN_SLOT_MINUTES, "30"));
        m.put(ConfigKeys.MAX_PATIENTS_PER_SLOT, configService.getString(ConfigKeys.MAX_PATIENTS_PER_SLOT, "10"));
        m.put(ConfigKeys.CANCEL_MIN_HOURS, configService.getString(ConfigKeys.CANCEL_MIN_HOURS, "2"));
        m.put(ConfigKeys.RESCHEDULE_MIN_HOURS, configService.getString(ConfigKeys.RESCHEDULE_MIN_HOURS, "2"));
        m.put(ConfigKeys.SCHEDULE_MIN_ADVANCE_DAYS, configService.getString(ConfigKeys.SCHEDULE_MIN_ADVANCE_DAYS, "0"));
        m.put(ConfigKeys.PASSWORD_MIN_LENGTH, configService.getString(ConfigKeys.PASSWORD_MIN_LENGTH, "8"));
        return m;
    }

    /** Kiểm tra toàn bộ giá trị; ném ValidationException với thông báo cụ thể. */
    public void validate(Map<String, String> v) throws ValidationException {
        LocalTime open = time(v.get(ConfigKeys.WORK_OPEN_TIME), "Giờ mở cửa");
        LocalTime close = time(v.get(ConfigKeys.WORK_CLOSE_TIME), "Giờ đóng cửa");
        if (!open.isBefore(close)) {
            throw new ValidationException("Giờ mở cửa phải nhỏ hơn giờ đóng cửa.");
        }
        long openMinutes = java.time.Duration.between(open, close).toMinutes();
        int slot = positive(v.get(ConfigKeys.MIN_SLOT_MINUTES), "Thời lượng ca khám", 5, (int) openMinutes);
        positive(v.get(ConfigKeys.MAX_PATIENTS_PER_SLOT), "Số bệnh nhân tối đa mỗi ca", 1, 500);
        positive(v.get(ConfigKeys.CANCEL_MIN_HOURS), "Số giờ tối thiểu để hủy lịch", 1, 720);
        positive(v.get(ConfigKeys.RESCHEDULE_MIN_HOURS), "Số giờ tối thiểu để dời lịch", 1, 720);
        nonNegative(v.get(ConfigKeys.SCHEDULE_MIN_ADVANCE_DAYS), "Số ngày đăng ký ca trước", 365);
        positive(v.get(ConfigKeys.PASSWORD_MIN_LENGTH), "Độ dài mật khẩu tối thiểu", 8, 64);
        if (slot > openMinutes) {
            throw new ValidationException("Thời lượng ca khám không được dài hơn thời gian mở cửa trong ngày.");
        }
    }

    /** Số ca làm việc từ hôm nay nằm ngoài khung giờ mới (để cảnh báo trước khi lưu). */
    public int countSchedulesOutside(Map<String, String> v) throws ValidationException {
        return configDAO.countFutureSchedulesOutside(time(v.get(ConfigKeys.WORK_OPEN_TIME), "Giờ mở cửa"),
                time(v.get(ConfigKeys.WORK_CLOSE_TIME), "Giờ đóng cửa"));
    }

    /** Lưu tất cả trong một transaction. */
    public void save(Map<String, String> v) throws ServiceException {
        validate(v);
        TransactionManager.execute(conn -> {
            for (Map.Entry<String, String> e : v.entrySet()) {
                String value = e.getValue() == null ? "" : e.getValue().trim();
                if (e.getKey().equals(ConfigKeys.WORK_OPEN_TIME) || e.getKey().equals(ConfigKeys.WORK_CLOSE_TIME)) {
                    value = LocalTime.parse(value).toString(); // chuẩn hóa HH:mm
                }
                configDAO.upsert(conn, e.getKey(), value);
            }
            return null;
        });
    }

    private static LocalTime time(String s, String label) throws ValidationException {
        try {
            return LocalTime.parse(s == null ? "" : s.trim());
        } catch (DateTimeParseException e) {
            throw new ValidationException(label + " không đúng định dạng HH:mm (ví dụ 08:00).");
        }
    }

    private static int positive(String s, String label, int min, int max) throws ValidationException {
        int n = parse(s, label);
        if (n < min || n > max) {
            throw new ValidationException(label + " phải là số nguyên từ " + min + " đến " + max + ".");
        }
        return n;
    }

    private static int nonNegative(String s, String label, int max) throws ValidationException {
        int n = parse(s, label);
        if (n < 0 || n > max) {
            throw new ValidationException(label + " phải là số nguyên từ 0 đến " + max + ".");
        }
        return n;
    }

    private static int parse(String s, String label) throws ValidationException {
        try {
            return Integer.parseInt(s == null ? "" : s.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException(label + " phải là số nguyên.");
        }
    }
}
