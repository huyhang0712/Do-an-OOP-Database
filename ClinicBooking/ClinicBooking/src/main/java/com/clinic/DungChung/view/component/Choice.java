package com.clinic.DungChung.view.component;

/**
 * Phần tử cho JComboBox: nhãn hiển thị kèm giá trị (có thể null, ví dụ mục "Tất cả").
 */
public final class Choice<T> {

    private final String label;
    private final T value;

    public Choice(String label, T value) {
        this.label = label;
        this.value = value;
    }

    public T getValue() {
        return value;
    }

    @Override
    public String toString() {
        return label;
    }
}
