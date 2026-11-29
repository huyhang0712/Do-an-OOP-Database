package com.clinic.DungChung.view.component;

import com.clinic.DungChung.view.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.BorderLayout;

/**
 * Lớp cha của mọi màn hình chức năng trong khu vực nội dung chính.
 * Lớp con thêm giao diện vào getBody() và ghi đè onShow() để nạp lại dữ liệu mỗi khi màn hình được mở.
 */
public abstract class ContentPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final String title;
    private final JPanel body = new JPanel(new BorderLayout());

    protected ContentPanel(String title) {
        this.title = title;
        setLayout(new BorderLayout());
        setBackground(Theme.SURFACE);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        body.setBackground(Theme.SURFACE);
        add(body, BorderLayout.CENTER);
    }

    public String getTitle() {
        return title;
    }

    /** Vùng chứa nội dung riêng của từng chức năng. */
    protected JPanel getBody() {
        return body;
    }

    /** Được gọi mỗi khi màn hình được hiển thị; mặc định không làm gì. */
    public void onShow() {
    }
}
