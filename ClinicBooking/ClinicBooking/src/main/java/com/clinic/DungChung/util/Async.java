package com.clinic.DungChung.util;

import com.clinic.DungChung.exception.DataAccessException;
import com.clinic.DungChung.exception.ServiceException;

import javax.swing.SwingWorker;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Chạy tác vụ nặng (truy vấn CSDL) ngoài Event Dispatch Thread rồi trả kết quả về EDT,
 * để giao diện không bị treo. onSuccess/onError luôn chạy trên EDT.
 */
public final class Async {

    private static final Logger LOG = Logger.getLogger(Async.class.getName());

    private Async() {
    }

    public static <T> void run(Callable<T> work, Consumer<T> onSuccess, Consumer<String> onError) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return work.call();
            }

            @Override
            protected void done() {
                try {
                    onSuccess.accept(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    onError.accept(messageOf(e.getCause()));
                }
            }
        }.execute();
    }

    /** Thông điệp lỗi an toàn để hiển thị cho người dùng. */
    public static String messageOf(Throwable cause) {
        if (cause instanceof ServiceException) {
            return cause.getMessage();
        }
        if (cause instanceof DataAccessException) {
            LOG.log(Level.SEVERE, "Lỗi CSDL", cause);
            return "Không thể truy cập cơ sở dữ liệu. Hãy mở \"Cấu hình kết nối\" ở màn hình đăng nhập để kiểm tra.";
        }
        LOG.log(Level.SEVERE, "Lỗi không xác định", cause);
        return "Đã xảy ra lỗi, vui lòng thử lại.";
    }
}
