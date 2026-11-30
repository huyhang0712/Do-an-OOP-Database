package com.clinic.DungChung.tools;

import com.clinic.DungChung.util.PasswordUtil;

/**
 * Công cụ dòng lệnh: sinh chuỗi băm để chèn tài khoản mẫu (ví dụ admin) vào bảng USER.
 * Chạy: java -cp target/classes com.clinic.DungChung.tools.HashPasswordTool MatKhau@123
 */
public final class HashPasswordTool {

    private HashPasswordTool() {
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            System.out.println("Cách dùng: HashPasswordTool <mật_khẩu>");
            return;
        }
        System.out.println(PasswordUtil.hash(args[0]));
    }
}
