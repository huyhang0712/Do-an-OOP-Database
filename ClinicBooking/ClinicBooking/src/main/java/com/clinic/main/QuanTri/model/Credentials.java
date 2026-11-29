package com.clinic.main.QuanTri.model;

/** Thông tin đăng nhập vừa được cấp/đặt lại; mật khẩu chỉ hiển thị một lần cho Admin. */
public class Credentials {
    public final String login;
    public final String password;

    public Credentials(String login, String password) {
        this.login = login;
        this.password = password;
    }
}
