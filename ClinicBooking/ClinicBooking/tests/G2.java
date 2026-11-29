import com.clinic.DungChung.controller.*;
import com.clinic.DungChung.model.*;
import com.clinic.DungChung.session.SessionManager;
import com.clinic.DungChung.view.MainFrame;
import com.clinic.DungChung.view.theme.Theme;
import com.clinic.DungChung.view.component.MenuItem;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.imageio.ImageIO;
import javax.swing.*;

public class G2 {
    static List<String> problems = new CopyOnWriteArrayList<>();
    static int clicks = 0, dialogs = 0;

    static void collect(Container c, List<AbstractButton> out) {
        for (Component k : c.getComponents()) {
            if (k instanceof AbstractButton && !(k instanceof JCheckBox) && k.isShowing() && k.isEnabled()) out.add((AbstractButton) k);
            if (k instanceof Container) collect((Container) k, out);
        }
    }
    public static void main(String[] a) throws Exception {
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> { problems.add("UNCAUGHT " + e); e.printStackTrace(); });
        String[][] who = {{"admin", "admin@clinic.vn", "Admin@123"}, {"doctor", "bs.nguyen@clinic.vn", "Doctor@123"}, {"patient", "0911000001", "Patient@123"}};
        Robot robot = new Robot();
        for (String[] w : who) {
            User u = new com.clinic.DungChung.service.AuthService().login(w[1], w[2]);
            SessionManager.getInstance().login(u);
            final MainFrame[] fr = new MainFrame[1]; final MainController[] mc = new MainController[1];
            SwingUtilities.invokeAndWait(() -> { Theme.install(); fr[0] = new MainFrame(); mc[0] = new MainController(fr[0]); mc[0].init(); fr[0].setSize(1280, 800); fr[0].setLocation(0, 0); fr[0].setVisible(true); });
            for (MenuItem mi : MenuFactory.forRole(u.getRole())) {
                SwingUtilities.invokeAndWait(() -> mc[0].navigate(mi.getKey()));
                Thread.sleep(1400);
                ImageIO.write(robot.createScreenCapture(fr[0].getBounds()), "png", new File("/tmp/shots2/" + w[0] + "_" + mi.getKey() + ".png"));
                // bấm từng nút trong khu vực nội dung; hộp thoại bật lên được chụp rồi đóng
                List<AbstractButton> btns = new ArrayList<>();
                SwingUtilities.invokeAndWait(() -> collect(fr[0].getContentPane(), btns));
                int idx = 0;
                for (AbstractButton b : btns) {
                    String text = b.getText();
                    if (text == null || text.isEmpty()) continue;
                    // bỏ menu bên trái (nút điều hướng) và đăng xuất
                    if (b.getLocationOnScreen().x < 260 || text.contains("Đăng xuất")) continue;
                    if (text.contains("Lưu cấu hình")) continue; // không đổi dữ liệu thật qua GUI
                    clicks++;
                    SwingUtilities.invokeLater(b::doClick);
                    Thread.sleep(900);
                    for (Window win : Window.getWindows()) {
                        if (win != fr[0] && win.isShowing()) {
                            dialogs++;
                            String title = win instanceof Dialog ? ((Dialog) win).getTitle() : win.getClass().getSimpleName();
                            Rectangle r = win.getBounds();
                            try { ImageIO.write(robot.createScreenCapture(r), "png", new File("/tmp/shots2/" + w[0] + "_" + mi.getKey() + "_btn" + (idx) + ".png")); } catch (Exception e) { }
                            System.out.println("    [" + w[0] + "/" + mi.getKey() + "] bấm '" + text + "' -> hộp thoại: " + title);
                            SwingUtilities.invokeAndWait(win::dispose);
                        }
                    }
                    idx++;
                }
                System.out.println("OK " + w[0] + " " + mi.getKey() + " (" + btns.size() + " nút)");
            }
            SwingUtilities.invokeAndWait(() -> fr[0].dispose());
            SessionManager.getInstance().logout();
        }
        System.out.println("Tổng: " + clicks + " lần bấm nút, " + dialogs + " hộp thoại/ thông báo bật lên, vấn đề: " + problems);
        System.exit(problems.isEmpty() ? 0 : 1);
    }
}
