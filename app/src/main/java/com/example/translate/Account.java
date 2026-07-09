package com.example.translate;

import java.io.Serializable;

public class Account implements Serializable {
    private String username;    // 用户名
    private String password;    // 密码（加密后存储）
    private boolean isLogin;    // 是否登录状态
    private String avatarPath;     // 头像路径
    private boolean isPasswordEncrypted; // 防止重复加密

    // 无参构造（Gson反序列化必须）
    public Account() {}

    // 有参构造
    public Account(String username, String password, boolean isLogin) {
        this.username = username;
        this.password = password;
        this.isLogin = isLogin;
        this.avatarPath = "";
        this.isPasswordEncrypted = false;
    }

    // Getter & Setter
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public boolean isLogin() { return isLogin; }
    public void setLogin(boolean login) { isLogin = login; }
    public String getAvatarPath() { return avatarPath; }
    public void setAvatarPath(String avatarPath) { this.avatarPath = avatarPath; }

    public boolean isPasswordEncrypted() { return isPasswordEncrypted; }
    public void setPasswordEncrypted(boolean passwordEncrypted) { isPasswordEncrypted = passwordEncrypted; }
}