package com.clinic.main.BenhNhan.service;

import com.clinic.DungChung.exception.ValidationException;
import com.clinic.DungChung.model.Service;
import com.clinic.DungChung.model.Specialty;
import com.clinic.main.BenhNhan.dao.DoctorDAO;
import com.clinic.main.BenhNhan.dao.ScheduleDAO;
import com.clinic.main.BenhNhan.dao.ServiceDAO;
import com.clinic.main.BenhNhan.dao.SpecialtyDAO;
import com.clinic.main.BenhNhan.dao.impl.DoctorDAOImpl;
import com.clinic.main.BenhNhan.dao.impl.ScheduleDAOImpl;
import com.clinic.main.BenhNhan.dao.impl.ServiceDAOImpl;
import com.clinic.main.BenhNhan.dao.impl.SpecialtyDAOImpl;
import com.clinic.main.BenhNhan.model.DoctorInfo;
import com.clinic.main.BenhNhan.model.ScheduleSlot;

import java.time.LocalDate;
import java.util.List;

/**
 * Tra cứu danh mục: chuyên khoa, bác sĩ, dịch vụ và lịch làm việc của bác sĩ.
 * Chỉ trả dữ liệu đang hoạt động (do DAO lọc).
 */
public class CatalogService {

    /** Số ngày tối đa của một lần xem lịch làm việc. */
    public static final int SCHEDULE_DAYS = 30;

    private final SpecialtyDAO specialtyDAO;
    private final DoctorDAO doctorDAO;
    private final ServiceDAO serviceDAO;
    private final ScheduleDAO scheduleDAO;

    public CatalogService() {
        this(new SpecialtyDAOImpl(), new DoctorDAOImpl(), new ServiceDAOImpl(), new ScheduleDAOImpl());
    }

    public CatalogService(SpecialtyDAO specialtyDAO, DoctorDAO doctorDAO, ServiceDAO serviceDAO,
                          ScheduleDAO scheduleDAO) {
        this.specialtyDAO = specialtyDAO;
        this.doctorDAO = doctorDAO;
        this.serviceDAO = serviceDAO;
        this.scheduleDAO = scheduleDAO;
    }

    public List<Specialty> listSpecialties() {
        return specialtyDAO.findAllActive();
    }

    public List<DoctorInfo> listDoctors(Integer specialtyId, String keyword) {
        return doctorDAO.search(specialtyId, keyword);
    }

    public List<Service> listServices() {
        return serviceDAO.findAllActive();
    }

    /** Lịch làm việc của bác sĩ trong {@value #SCHEDULE_DAYS} ngày kể từ ngày {@code from}. */
    public List<ScheduleSlot> listDoctorSchedule(int doctorId, LocalDate from) throws ValidationException {
        if (from == null) {
            throw new ValidationException("Vui lòng chọn ngày bắt đầu xem lịch.");
        }
        if (from.isBefore(LocalDate.now())) {
            from = LocalDate.now();
        }
        return scheduleDAO.findSlots(doctorId, null, from, from.plusDays(SCHEDULE_DAYS - 1L));
    }
}
