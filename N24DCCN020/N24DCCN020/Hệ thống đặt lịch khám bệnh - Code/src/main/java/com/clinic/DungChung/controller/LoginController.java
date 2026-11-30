package com.clinic.DungChung.controller;

import com.clinic.DungChung.exception.DataAccessException;
import com.clinic.DungChung.exception.ServiceException;
import com.clinic.DungChung.model.User;
import com.clinic.DungChung.service.AuthService;
import com.clinic.DungChung.session.SessionManager;
import com.clinic.DungChung.view.LoginView;
import com.clinic.main.BenhNhan.controller.AuthDialogController;
import com.clinic.main.BenhNhan.service.AccountService;

import javax.swing.SwingWorker;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Điều khiển màn hình đăng nhập: nhận sự kiện từ LoginView, gọi AuthService, chuyển màn hình.
 * Việc xác thực chạy trong SwingWorker để không làm treo giao diện.
 */
public class LoginController {

    private static final Logger LOG = Logger.getLogger(LoginController.class.getName());

    private final LoginView view;
    private final AuthService authService;
    private final AccountService accountService = new AccountService();

    public LoginController(LoginView view, AuthService authService) {
        this.view = view;
        this.authService = authService;
        this.view.addLoginListener(e -> handleLogin());
        this.view.addRegisterListener(e -> AuthDialogController.openRegister(view, accountService));
        this.view.addConnectionSettingsListener(e -> ConnectionSettingsController.open(view));
        this.view.addForgotPasswordListener(e -> AuthDialogController.openForgotPassword(view));
    }

    private void handleLogin() {
        final String identifier = view.getIdentifier();
        final String password = view.getPassword();
        view.setError(null);
        view.setBusy(true);

        new SwingWorker<User, Void>() {
            @Override
            protected User doInBackground() throws Exception {
                return authService.login(identifier, password);
            }

            @Override
            protected void done() {
                view.setBusy(false);
                try {
                    User user = get();
                    SessionManager.getInstance().login(user);
                    AppNavigator.showMain();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    handleFailure(e.getCause());
                }
            }
        }.execute();
    }

    private void handleFailure(Throwable cause) {
        view.clearPassword();
        if (cause instanceof ServiceException) {
            view.setError(cause.getMessage());
        } else if (cause instanceof DataAccessException) {
            LOG.log(Level.SEVERE, "Lỗi CSDL khi đăng nhập", cause);
            view.setError("Không thể kết nối cơ sở dữ liệu. Bấm \"Cấu hình kết nối\" bên dưới để kiểm tra.");
        } else {
            LOG.log(Level.SEVERE, "Lỗi không xác định khi đăng nhập", cause);
            view.setError("Đã xảy ra lỗi, vui lòng thử lại.");
        }
    }
}
