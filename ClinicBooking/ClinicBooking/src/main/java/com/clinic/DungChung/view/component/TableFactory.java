package com.clinic.DungChung.view.component;

import com.clinic.DungChung.view.theme.Theme;

import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/**
 * Dựng bảng chỉ đọc với giao diện thống nhất.
 */
public final class TableFactory {

    private TableFactory() {
    }

    public static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    /** Đặt độ rộng ưu tiên cho từng cột (đóng vai trò tỉ lệ khi bảng co giãn). */
    public static void setColumnWidths(JTable table, int... widths) {
        for (int i = 0; i < widths.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    public static JTable create(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(Theme.FONT_BASE);
        table.getTableHeader().setFont(Theme.FONT_BOLD);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setGridColor(Theme.BORDER);
        return table;
    }
}
