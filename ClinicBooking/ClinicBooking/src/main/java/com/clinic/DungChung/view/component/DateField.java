package com.clinic.DungChung.view.component;

import com.clinic.DungChung.util.Format;
import com.clinic.DungChung.view.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;

/**
 * Ô chọn ngày (định dạng dd/MM/yyyy) dựa trên JSpinner, dùng giá trị java.time.LocalDate.
 */
public class DateField extends JSpinner {

    private static final long serialVersionUID = 1L;

    public DateField(LocalDate initial) {
        super(new SpinnerDateModel(Format.toDate(initial), null, null, Calendar.DAY_OF_MONTH));
        setEditor(new JSpinner.DateEditor(this, "dd/MM/yyyy"));
        setFont(Theme.FONT_BASE);
        setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1, true));
    }

    public LocalDate getDate() {
        return Format.toLocalDate((Date) getValue());
    }

    public void setDate(LocalDate date) {
        setValue(Format.toDate(date));
    }
}
