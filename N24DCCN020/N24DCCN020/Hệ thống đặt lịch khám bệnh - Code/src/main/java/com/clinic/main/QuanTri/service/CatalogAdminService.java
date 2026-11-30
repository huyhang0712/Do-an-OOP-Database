package com.clinic.main.QuanTri.service;

import com.clinic.DungChung.exception.BusinessException;
import com.clinic.DungChung.exception.ServiceException;
import com.clinic.DungChung.exception.ValidationException;
import com.clinic.DungChung.model.Medicine;
import com.clinic.DungChung.model.Service;
import com.clinic.DungChung.model.Specialty;
import com.clinic.DungChung.util.TransactionManager;
import com.clinic.DungChung.util.Validator;
import com.clinic.main.QuanTri.dao.MedicineAdminDAO;
import com.clinic.main.QuanTri.dao.ServiceAdminDAO;
import com.clinic.main.QuanTri.dao.SpecialtyAdminDAO;
import com.clinic.main.QuanTri.dao.impl.MedicineAdminDAOImpl;
import com.clinic.main.QuanTri.dao.impl.ServiceAdminDAOImpl;
import com.clinic.main.QuanTri.dao.impl.SpecialtyAdminDAOImpl;
import com.clinic.main.QuanTri.model.MedicineRow;
import com.clinic.main.QuanTri.model.ServiceRow;
import com.clinic.main.QuanTri.model.SpecialtyRow;
import java.math.BigDecimal;
import java.util.List;

/**
 * Quản lý danh mục: chuyên khoa, dịch vụ (giá khám), thuốc. Không có thao tác xóa cứng: mục đã dùng được vô hiệu hóa
 * để bảo toàn dữ liệu lịch sử. Giá dịch vụ/thuốc phải > 0. Lịch hẹn lưu đơn giá tại thời điểm đặt nên đổi giá không
 * ảnh hưởng lịch cũ.
 */
public class CatalogAdminService {
    private static final BigDecimal MAX_PRICE = new BigDecimal("1000000000");

    private final SpecialtyAdminDAO specialtyDAO;
    private final ServiceAdminDAO serviceDAO;
    private final MedicineAdminDAO medicineDAO;

    public CatalogAdminService() {
        this(new SpecialtyAdminDAOImpl(), new ServiceAdminDAOImpl(), new MedicineAdminDAOImpl());
    }

    public CatalogAdminService(SpecialtyAdminDAO specialtyDAO, ServiceAdminDAO serviceDAO, MedicineAdminDAO medicineDAO) {
        this.specialtyDAO = specialtyDAO;
        this.serviceDAO = serviceDAO;
        this.medicineDAO = medicineDAO;
    }

    // ------------------------------------------------------------------ chuyên khoa
    public List<SpecialtyRow> searchSpecialties(String keyword) {
        return specialtyDAO.search(keyword);
    }

    /** id = 0 để thêm mới. */
    public void saveSpecialty(int id, String name, String description) throws ServiceException {
        final String n = required(name, 100, "Tên chuyên khoa");
        final String d = optional(description, 1000, "Mô tả");
        if (specialtyDAO.existsByName(n, id)) {
            throw new ValidationException("Đã có chuyên khoa tên \"" + n + "\".");
        }
        TransactionManager.execute(conn -> {
            if (id == 0) {
                specialtyDAO.insert(conn, n, d);
            } else if (!specialtyDAO.update(conn, id, n, d)) {
                throw new BusinessException("Chuyên khoa không tồn tại.");
            }
            return null;
        });
    }

    public boolean toggleSpecialty(int id) throws ServiceException {
        Specialty s = specialtyDAO.findById(id);
        if (s == null) {
            throw new BusinessException("Chuyên khoa không tồn tại.");
        }
        final boolean target = !s.isActive();
        TransactionManager.execute(conn -> specialtyDAO.setActive(conn, id, target));
        return target;
    }

    // ------------------------------------------------------------------ dịch vụ
    public List<ServiceRow> searchServices(String keyword) {
        return serviceDAO.search(keyword);
    }

    public void saveService(int id, String name, String description, BigDecimal price) throws ServiceException {
        final String n = required(name, 100, "Tên dịch vụ");
        final String d = optional(description, 255, "Mô tả");
        final BigDecimal p = validPrice(price, "Giá dịch vụ");
        if (serviceDAO.existsByName(n, id)) {
            throw new ValidationException("Đã có dịch vụ tên \"" + n + "\".");
        }
        TransactionManager.execute(conn -> {
            if (id == 0) {
                serviceDAO.insert(conn, n, d, p);
            } else if (!serviceDAO.update(conn, id, n, d, p)) {
                throw new BusinessException("Dịch vụ không tồn tại.");
            }
            return null;
        });
    }

    public boolean toggleService(int id) throws ServiceException {
        Service s = serviceDAO.findById(id);
        if (s == null) {
            throw new BusinessException("Dịch vụ không tồn tại.");
        }
        final boolean target = !s.isActive();
        TransactionManager.execute(conn -> serviceDAO.setActive(conn, id, target));
        return target;
    }

    // ------------------------------------------------------------------ thuốc
    public List<MedicineRow> searchMedicines(String keyword) {
        return medicineDAO.search(keyword);
    }

    public void saveMedicine(int id, String name, String activeIng, String unit, BigDecimal price, String instruction)
            throws ServiceException {
        Medicine m = new Medicine();
        m.setMedicineId(id);
        m.setName(required(name, 100, "Tên thuốc"));
        m.setActiveIng(optional(activeIng, 150, "Hoạt chất"));
        m.setUnit(required(unit, 30, "Đơn vị tính"));
        m.setPrice(validPrice(price, "Giá thuốc"));
        m.setInstruction(optional(instruction, 255, "Hướng dẫn sử dụng"));
        if (medicineDAO.existsByNameAndUnit(m.getName(), m.getUnit(), id)) {
            throw new ValidationException("Đã có thuốc \"" + m.getName() + "\" với đơn vị \"" + m.getUnit() + "\".");
        }
        TransactionManager.execute(conn -> {
            if (id == 0) {
                medicineDAO.insert(conn, m);
            } else if (!medicineDAO.update(conn, m)) {
                throw new BusinessException("Thuốc không tồn tại.");
            }
            return null;
        });
    }

    public boolean toggleMedicine(int id) throws ServiceException {
        Medicine m = medicineDAO.findById(id);
        if (m == null) {
            throw new BusinessException("Thuốc không tồn tại.");
        }
        final boolean target = !m.isActive();
        TransactionManager.execute(conn -> medicineDAO.setActive(conn, id, target));
        return target;
    }

    // ------------------------------------------------------------------ kiểm tra chung
    private static String required(String s, int max, String label) throws ValidationException {
        if (Validator.isBlank(s)) {
            throw new ValidationException("Vui lòng nhập " + label.toLowerCase() + ".");
        }
        String v = s.trim().replaceAll("\\s+", " ");
        if (v.length() > max) {
            throw new ValidationException(label + " tối đa " + max + " ký tự.");
        }
        return v;
    }

    private static String optional(String s, int max, String label) throws ValidationException {
        if (Validator.isBlank(s)) {
            return null;
        }
        String v = s.trim();
        if (v.length() > max) {
            throw new ValidationException(label + " tối đa " + max + " ký tự.");
        }
        return v;
    }

    private static BigDecimal validPrice(BigDecimal price, String label) throws ValidationException {
        if (price == null || price.signum() <= 0) {
            throw new ValidationException(label + " phải lớn hơn 0.");
        }
        if (price.compareTo(MAX_PRICE) > 0) {
            throw new ValidationException(label + " quá lớn (tối đa 1.000.000.000 đ).");
        }
        return price.setScale(0, java.math.RoundingMode.HALF_UP);
    }
}
