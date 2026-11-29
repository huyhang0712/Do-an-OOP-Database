package com.clinic.DungChung.view.component;

import com.clinic.DungChung.view.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;

/**
 * Màn hình danh sách dùng chung: ô tìm kiếm + nút Tìm/Làm mới, bảng chỉ đọc, hàng nút thao tác và dòng trạng thái.
 * Dùng cho các màn hình quản lý của Admin và danh sách thông báo.
 */
public class ListScreenPanel extends ReloadablePanel {
    private static final long serialVersionUID = 1L;

    private final JTextField tfSearch = Theme.textField(22);
    private final RoundedButton btnSearch = Theme.primaryButton("Tìm kiếm");
    private final RoundedButton btnRefresh = Theme.secondaryButton("Làm mới");
    private final JPanel filters = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 6));
    private final JPanel actions = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 6));
    private final DefaultTableModel model;
    private final JTable table;
    private final JLabel lbStatus = Theme.mutedLabel(" ");

    public ListScreenPanel(String title, String hint, String[] columns, int[] widths, boolean searchable) {
        super(title);
        model = TableFactory.readOnlyModel(columns);
        table = TableFactory.create(model);
        TableFactory.setColumnWidths(table, widths);

        filters.setOpaque(false);
        if (searchable) {
            filters.add(Theme.fieldLabel("Từ khóa"));
            filters.add(tfSearch);
            filters.add(btnSearch);
        }
        filters.add(btnRefresh);
        if (hint != null && !hint.isEmpty()) {
            filters.add(Theme.mutedLabel(hint));
        }
        actions.setOpaque(false);

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        JPanel south = new JPanel(new BorderLayout());
        south.setOpaque(false);
        south.add(lbStatus, BorderLayout.NORTH);
        south.add(actions, BorderLayout.CENTER);

        getBody().add(filters, BorderLayout.NORTH);
        getBody().add(sp, BorderLayout.CENTER);
        getBody().add(south, BorderLayout.SOUTH);
    }

    /** Thêm điều khiển lọc (ví dụ ô chọn vai trò) vào hàng bộ lọc, trước nút Làm mới. */
    public void addFilter(JComponent c) {
        int i = java.util.Arrays.asList(filters.getComponents()).indexOf(btnRefresh);
        filters.add(c, Math.max(i, 0));
    }

    public void addAction(RoundedButton b) {
        actions.add(b);
    }

    /** Gọi khi bấm Tìm kiếm, Làm mới hoặc nhấn Enter trong ô từ khóa. */
    public void setSearchHandler(Runnable r) {
        btnSearch.addActionListener(e -> r.run());
        btnRefresh.addActionListener(e -> r.run());
        tfSearch.addActionListener(e -> r.run());
    }

    public String getKeyword() {
        return tfSearch.getText().trim();
    }

    public void setRows(List<Object[]> rows) {
        model.setRowCount(0);
        for (Object[] r : rows) {
            model.addRow(r);
        }
        setStatus(rows.isEmpty() ? "Không có dữ liệu phù hợp." : rows.size() + " kết quả.");
    }

    /** Chỉ số dòng đang chọn (theo model), -1 nếu chưa chọn. */
    public int getSelectedIndex() {
        int v = table.getSelectedRow();
        return v < 0 ? -1 : table.convertRowIndexToModel(v);
    }

    public void selectIndex(int idx) {
        if (idx >= 0 && idx < model.getRowCount()) {
            table.setRowSelectionInterval(idx, idx);
        }
    }

    public JTable getTable() {
        return table;
    }

    public void setStatus(String text) {
        lbStatus.setText(text == null || text.isEmpty() ? " " : text);
    }
}
