package com.clinic.DungChung.controller;

import com.clinic.DungChung.service.DatabaseSetupService;
import com.clinic.DungChung.util.Async;
import com.clinic.DungChung.util.DBConnection;
import com.clinic.DungChung.util.DbSettings;
import com.clinic.DungChung.view.ConnectionSettingsDialog;
import com.clinic.DungChung.view.ConnectionSettingsDialog.Level;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.awt.Window;
import java.io.IOException;

/** Điều khiển hộp thoại cấu hình kết nối và quy trình khởi động (kiểm tra kết nối trước khi hiện màn hình đăng nhập). */
public final class ConnectionSettingsController {
    private ConnectionSettingsController() {
    }

    /** Khởi động ứng dụng: kiểm tra kết nối; nếu chưa sẵn sàng thì hiện hộp thoại cấu hình, xong mới vào màn hình đăng nhập. */
    public static void startApplication() {
        final DatabaseSetupService setup = new DatabaseSetupService();
        final DbSettings settings = DBConnection.currentSettings();
        Async.run(() -> setup.check(settings), status -> {
            if (status.state == DatabaseSetupService.State.READY) {
                AppNavigator.showLogin();
            } else if (show(null, settings, status.message, status.state, true)) {
                AppNavigator.showLogin();
            } else {
                System.exit(0);
            }
        }, message -> {
            if (show(null, settings, message, DatabaseSetupService.State.CANNOT_CONNECT, true)) {
                AppNavigator.showLogin();
            } else {
                System.exit(0);
            }
        });
    }

    /** Mở hộp thoại từ màn hình đăng nhập. @return true nếu đã lưu cấu hình mới thành công */
    public static boolean open(Window owner) {
        return show(owner, DBConnection.currentSettings(), null, null, false);
    }

    /** @return true nếu người dùng đã lưu cấu hình và kết nối sẵn sàng */
    static boolean show(Window owner, DbSettings initial, String initialMessage,
                        DatabaseSetupService.State initialState, boolean startup) {
        final DatabaseSetupService setup = new DatabaseSetupService();
        final ConnectionSettingsDialog dialog = new ConnectionSettingsDialog(owner, startup);
        final boolean[] saved = {false};
        dialog.load(initial);
        if (initialMessage != null) {
            applyStatus(dialog, initialState == null ? DatabaseSetupService.State.CANNOT_CONNECT : initialState, initialMessage);
        }

        dialog.getTestButton().addActionListener(e -> {
            DbSettings s = dialog.readSettings();
            String err = s.validate();
            if (err != null) {
                dialog.setStatus(err, Level.ERROR);
                return;
            }
            dialog.setStatus("Đang kiểm tra kết nối...", Level.INFO);
            dialog.setBusy(true);
            Async.run(() -> setup.check(s), st -> {
                dialog.setBusy(false);
                applyStatus(dialog, st.state, st.message);
            }, msg -> {
                dialog.setBusy(false);
                dialog.setStatus(msg, Level.ERROR);
            });
        });

        dialog.getInitButton().addActionListener(e -> {
            DbSettings s = dialog.readSettings();
            String err = s.validate();
            if (err != null) {
                dialog.setStatus(err, Level.ERROR);
                return;
            }
            if (JOptionPane.showConfirmDialog(dialog, "Tạo database \"" + DbSettings.DATABASE + "\" và nạp dữ liệu mẫu trên "
                    + s.describeServer() + "?\nDữ liệu đã có sẽ được giữ nguyên.", "Xác nhận",
                    JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                return;
            }
            final boolean big = dialog.isBigSeedSelected();
            dialog.setBusy(true);
            Async.run(() -> {
                setup.initialize(s, big, text -> SwingUtilities.invokeLater(() -> dialog.setStatus(text, Level.INFO)));
                return setup.check(s);
            }, st -> {
                dialog.setBusy(false);
                applyStatus(dialog, st.state, st.message);
            }, msg -> {
                dialog.setBusy(false);
                dialog.setStatus(msg, Level.ERROR);
            });
        });

        dialog.getSaveButton().addActionListener(e -> {
            DbSettings s = dialog.readSettings();
            String err = s.validate();
            if (err != null) {
                dialog.setStatus(err, Level.ERROR);
                return;
            }
            dialog.setStatus("Đang kiểm tra kết nối trước khi lưu...", Level.INFO);
            dialog.setBusy(true);
            Async.run(() -> setup.check(s), st -> {
                dialog.setBusy(false);
                if (st.state != DatabaseSetupService.State.READY) {
                    applyStatus(dialog, st.state, st.message);
                    return;
                }
                try {
                    s.save();
                } catch (IOException ex) {
                    dialog.setStatus("Không lưu được cấu hình: " + ex.getMessage(), Level.ERROR);
                    return;
                }
                DBConnection.reload();
                saved[0] = true;
                dialog.dispose();
            }, msg -> {
                dialog.setBusy(false);
                dialog.setStatus(msg, Level.ERROR);
            });
        });

        dialog.getCancelButton().addActionListener(e -> dialog.dispose());
        dialog.setVisible(true);
        return saved[0];
    }

    private static void applyStatus(ConnectionSettingsDialog dialog, DatabaseSetupService.State state, String message) {
        switch (state) {
            case READY:
                dialog.setStatus(message, Level.SUCCESS);
                dialog.setInitEnabled(false);
                break;
            case NEEDS_INIT:
                dialog.setStatus(message, Level.WARNING);
                dialog.setInitEnabled(true);
                break;
            default:
                dialog.setStatus(message, Level.ERROR);
                dialog.setInitEnabled(false);
                break;
        }
    }
}
