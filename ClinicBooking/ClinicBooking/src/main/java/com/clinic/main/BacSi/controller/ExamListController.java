package com.clinic.main.BacSi.controller;

import com.clinic.DungChung.model.AppointmentStatus;
import com.clinic.DungChung.session.SessionManager;
import com.clinic.DungChung.util.Async;
import com.clinic.main.BacSi.model.DoctorAppointment;
import com.clinic.main.BacSi.model.ScheduleSummary;
import com.clinic.main.BacSi.service.AppointmentManagementService;
import com.clinic.main.BacSi.service.ExaminationService;
import com.clinic.main.BacSi.service.PatientRecordService;
import com.clinic.main.BacSi.view.ExamListPanel;
import com.clinic.main.BacSi.view.MedicalRecordDialog;
import com.clinic.main.BacSi.view.PrescriptionDialog;
import com.clinic.main.BacSi.view.RescheduleDialog;

import javax.swing.SwingUtilities;
import java.awt.print.PrinterException;

/**
 * Điều khiển màn hình danh sách bệnh nhân cần khám: bắt đầu khám, phiếu khám, đơn thuốc, hoàn thành, dời và hủy lịch.
 */
public class ExamListController {

    private final ExamListPanel view;
    private final AppointmentManagementService appointmentService;
    private final ExaminationService examinationService;
    private final PatientRecordService patientService;

    public ExamListController(ExamListPanel view, AppointmentManagementService appointmentService,
                              ExaminationService examinationService, PatientRecordService patientService) {
        this.view = view;
        this.appointmentService = appointmentService;
        this.examinationService = examinationService;
        this.patientService = patientService;
        view.setOnShowListener(this::reload);
        view.getSearchButton().addActionListener(e -> reload());
        view.getStartButton().addActionListener(e -> startExam());
        view.getRecordButton().addActionListener(e -> openRecord());
        view.getPrescriptionButton().addActionListener(e -> openPrescription());
        view.getCompleteButton().addActionListener(e -> complete());
        view.getRescheduleButton().addActionListener(e -> reschedule());
        view.getCancelButton().addActionListener(e -> cancel());
        view.getPatientButton().addActionListener(e -> openPatient());
    }

    private int userId() {
        return SessionManager.getInstance().getCurrentUser().getUserId();
    }

    private void reload() {
        final int userId = userId();
        Async.run(() -> appointmentService.listExamQueue(userId, view.getFrom(), view.getTo()),
                view::setAppointments, view::showError);
    }

    /** Lấy lịch đang chọn; trả null (kèm thông báo) nếu chưa chọn. */
    private DoctorAppointment selected() {
        DoctorAppointment a = view.getSelected();
        if (a == null) {
            view.showError("Vui lòng chọn một lịch hẹn.");
        }
        return a;
    }

    /** Lấy lịch đang chọn và kiểm tra đang "Đang khám"; trả null (kèm thông báo) nếu không hợp lệ. */
    private DoctorAppointment selectedInProgress(String action) {
        DoctorAppointment a = selected();
        if (a != null && a.getStatus() != AppointmentStatus.IN_PROGRESS) {
            view.showError("Chỉ " + action + " khi lịch hẹn đang ở trạng thái \"Đang khám\".");
            return null;
        }
        return a;
    }

    private void startExam() {
        final DoctorAppointment a = selected();
        if (a == null) {
            return;
        }
        final int userId = userId();
        Async.run(() -> {
            appointmentService.startExam(userId, a.getAppointmentId());
            return Boolean.TRUE;
        }, ok -> reload(), message -> {
            view.showError(message);
            reload();
        });
    }

    private void openRecord() {
        final DoctorAppointment a = selectedInProgress("ghi phiếu khám");
        if (a == null) {
            return;
        }
        final int userId = userId();
        Async.run(() -> examinationService.getRecord(userId, a.getAppointmentId()), record -> {
            final MedicalRecordDialog dialog = new MedicalRecordDialog(SwingUtilities.getWindowAncestor(view), a, record);
            dialog.getSaveButton().addActionListener(e -> Async.run(() -> {
                examinationService.saveRecord(userId, a.getAppointmentId(), dialog.getRecord());
                return Boolean.TRUE;
            }, ok -> {
                dialog.showInfo("Đã lưu phiếu khám.");
                dialog.dispose();
                reload();
            }, dialog::showError));
            dialog.setVisible(true);
        }, view::showError);
    }

    private void openPrescription() {
        final DoctorAppointment a = selectedInProgress("kê đơn thuốc");
        if (a == null) {
            return;
        }
        if (!a.hasRecord()) {
            view.showError("Hãy lưu phiếu khám trước khi kê đơn thuốc.");
            return;
        }
        final int userId = userId();
        Async.run(() -> examinationService.findPrescription(userId, a.getAppointmentId()), existing -> {
            final PrescriptionDialog dialog = new PrescriptionDialog(SwingUtilities.getWindowAncestor(view), a, existing);
            dialog.getFindButton().addActionListener(e -> searchMedicines(dialog));
            dialog.getSaveButton().addActionListener(e -> Async.run(() -> {
                examinationService.savePrescription(userId, a.getAppointmentId(), dialog.getNote(), dialog.getLines());
                return Boolean.TRUE;
            }, ok -> {
                dialog.showInfo("Đã lưu đơn thuốc.");
                dialog.dispose();
                reload();
            }, dialog::showError));
            searchMedicines(dialog);
            dialog.setVisible(true);
        }, view::showError);
    }

    private void searchMedicines(final PrescriptionDialog dialog) {
        final String keyword = dialog.getSearchText();
        Async.run(() -> examinationService.searchMedicines(keyword), dialog::setMedicines, dialog::showError);
    }

    private void complete() {
        final DoctorAppointment a = selectedInProgress("hoàn thành lượt khám");
        if (a == null || !view.confirm("Hoàn thành lượt khám của bệnh nhân " + a.getPatientName() + "?",
                "Hoàn thành lượt khám")) {
            return;
        }
        final int userId = userId();
        Async.run(() -> {
            examinationService.complete(userId, a.getAppointmentId());
            return Boolean.TRUE;
        }, ok -> {
            view.showInfo("Đã hoàn thành lượt khám.");
            reload();
        }, message -> {
            view.showError(message);
            reload();
        });
    }

    private void cancel() {
        final DoctorAppointment a = selected();
        if (a == null) {
            return;
        }
        if (a.getStatus() != AppointmentStatus.CONFIRMED) {
            view.showError("Chỉ hủy được lịch hẹn ở trạng thái \"Đã xác nhận\".");
            return;
        }
        final String reason = view.askReason("Hủy lịch hẹn", "Lý do hủy lịch (bắt buộc)");
        if (reason == null) {
            return;
        }
        final int userId = userId();
        Async.run(() -> appointmentService.cancel(userId, a.getAppointmentId(), reason), cancelled -> {
            view.showInfo("Đã hủy lịch và lưu lịch sử thay đổi.");
            reload();
        }, message -> {
            view.showError(message);
            reload();
        });
    }

    private void reschedule() {
        final DoctorAppointment a = selected();
        if (a == null) {
            return;
        }
        if (a.getStatus() != AppointmentStatus.CONFIRMED) {
            view.showError("Chỉ dời được lịch hẹn ở trạng thái \"Đã xác nhận\".");
            return;
        }
        final int userId = userId();
        Async.run(() -> appointmentService.findSlotsForReschedule(userId, a.getAppointmentId()), slots -> {
            if (slots.isEmpty()) {
                view.showError("Bạn chưa có ca tương lai nào còn chỗ để dời lịch. Hãy thêm ca làm việc trước.");
                return;
            }
            final RescheduleDialog dialog = new RescheduleDialog(SwingUtilities.getWindowAncestor(view), a);
            dialog.setSlots(slots);
            dialog.getConfirmButton().addActionListener(e -> {
                final ScheduleSummary slot = dialog.getSelectedSlot();
                if (slot == null) {
                    dialog.showError("Vui lòng chọn ca mới.");
                    return;
                }
                final String reason = dialog.getReason();
                Async.run(() -> appointmentService.reschedule(
                        userId, a.getAppointmentId(), slot.getSchedule().getScheduleId(), reason), result -> {
                    dialog.showInfo("Đã dời lịch và lưu lịch sử thay đổi.");
                    dialog.dispose();
                    reload();
                }, dialog::showError);
            });
            dialog.setVisible(true);
        }, view::showError);
    }

    private void openPatient() {
        DoctorAppointment a = selected();
        if (a != null) {
            PatientHistoryController.openDetail(view, patientService, userId(), a.getPatientId());
        }
    }
}
